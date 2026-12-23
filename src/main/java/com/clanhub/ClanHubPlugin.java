package com.clanhub;

import com.clanhub.ClanModels.BossProgressPayload;
import com.clanhub.ClanModels.ChallengeInfo;
import com.clanhub.ClanModels.ClanHubResponse;
import com.clanhub.ClanModels.ProgressUpdateResponse;
import com.clanhub.ClanModels.SkillProgressPayload;
import com.clanhub.ui.ClanHubPanel;
import com.clanhub.ui.IconHelper;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.loottracker.LootReceived;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
    name = "Rent Free Clan Hub",
    description = "Clan home panel with announcements, Skill of the Week, Boss of the Week, and Discord bot sync",
    tags = {"clan", "sotw", "botw", "discord", "events"}
)
public class ClanHubPlugin extends Plugin
{
    private static final Pattern BOSS_KC_PATTERN =
        Pattern.compile("^Your (.+?) (?:kill |chest |completion )?count is:\\s*([\\d,]+)\\.?$", Pattern.CASE_INSENSITIVE);

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private ChatMessageManager chatMessageManager;

    @Inject
    private ScheduledExecutorService executor;

    @Inject
    private ClanHubConfig config;

    @Inject
    private ClanHubPanel panel;

    @Inject
    private ClanApiClient apiClient;

    private NavigationButton navButton;
    private ScheduledFuture<?> pollTask;
    private ScheduledFuture<?> skillFlushTask;

    private volatile ClanHubResponse lastHub;
    private volatile long lastReportedSkillXp = -1;
    private volatile int lastReportedSkillChallengeId = -1;
    private volatile long lastBossKcMessageAtMs = 0L;

    @Provides
    ClanHubConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(ClanHubConfig.class);
    }

    @Override
    protected void startUp()
    {
        panel.setOnRefreshRequested(this::refreshHub);

        BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/clanhub/icon.png");
        navButton = NavigationButton.builder()
            .tooltip("Rent Free Clan Hub")
            .icon(icon)
            .priority(50)
            .panel(panel)
            .build();
        clientToolbar.addNavigation(navButton);

        schedulePolling();
        if (config.enableSync())
        {
            refreshHub();
        }
        else
        {
            panel.showStatus("Enable 'Sync with Clan Server' in plugin settings.", false);
        }
    }

    @Override
    protected void shutDown()
    {
        cancelTasks();
        if (navButton != null)
        {
            clientToolbar.removeNavigation(navButton);
            navButton = null;
        }
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (!ClanHubConfig.CONFIG_GROUP.equals(event.getGroup()))
        {
            return;
        }
        schedulePolling();
        if (config.enableSync())
        {
            refreshHub();
        }
        else
        {
            panel.showStatus("Sync disabled in plugin settings.", false);
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGGED_IN && config.enableSync())
        {
            lastReportedSkillXp = -1;
            executor.schedule(this::refreshHub, 2, TimeUnit.SECONDS);
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged event)
    {
        if (!config.enableSync())
        {
            return;
        }
        ClanHubResponse hub = lastHub;
        if (hub == null || hub.getSkillOfTheWeek() == null)
        {
            return;
        }
        ChallengeInfo sotw = hub.getSkillOfTheWeek();
        if (!event.getSkill().getName().equalsIgnoreCase(sotw.getTargetName()))
        {
            return;
        }

        String rsn = getLocalRsnOnClientThread();
        if (rsn == null)
        {
            return;
        }

        long xp = event.getXp();
        if (xp == lastReportedSkillXp && sotw.getId() == lastReportedSkillChallengeId)
        {
            return;
        }

        // Send initial baseline immediately, then debounce subsequent XP ticks by 8 seconds
        if (lastReportedSkillChallengeId != sotw.getId() || lastReportedSkillXp < 0)
        {
            sendSkillSnapshot(rsn, sotw, xp);
            return;
        }

        scheduleSkillFlush(rsn, sotw, xp);
    }

    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        if (!config.enableSync())
        {
            return;
        }
        ChatMessageType type = event.getType();
        if (type != ChatMessageType.GAMEMESSAGE && type != ChatMessageType.SPAM)
        {
            return;
        }
        ClanHubResponse hub = lastHub;
        if (hub == null || hub.getBossOfTheWeek() == null)
        {
            return;
        }
        String rsn = getLocalRsnOnClientThread();
        if (rsn == null)
        {
            return;
        }

        String clean = Text.removeTags(event.getMessage());
        Matcher matcher = BOSS_KC_PATTERN.matcher(clean != null ? clean.trim() : "");
        if (!matcher.find())
        {
            return;
        }

        String bossName = matcher.group(1).trim();
        ChallengeInfo botw = hub.getBossOfTheWeek();
        if (!bossMatches(bossName, botw.getTargetName()))
        {
            return;
        }

        try
        {
            int kc = Integer.parseInt(matcher.group(2).replace(",", ""));
            lastBossKcMessageAtMs = System.currentTimeMillis();
            apiClient.postBossProgress(
                new BossProgressPayload(rsn, bossName, kc, 1),
                res -> handleProgressResponse(res, botw.getTargetName()),
                err -> panel.showStatus(err, true)
            );
        }
        catch (NumberFormatException ignored)
        {
        }
    }

    @Subscribe
    public void onLootReceived(LootReceived event)
    {
        if (!config.enableSync())
        {
            return;
        }
        ClanHubResponse hub = lastHub;
        if (hub == null || hub.getBossOfTheWeek() == null)
        {
            return;
        }
        String source = event.getName();
        ChallengeInfo botw = hub.getBossOfTheWeek();
        if (source == null || !bossMatches(source, botw.getTargetName()))
        {
            return;
        }

        // Skip if OSRS already printed the boss KC chat message within the last 5 seconds
        if (System.currentTimeMillis() - lastBossKcMessageAtMs < 5000L)
        {
            return;
        }

        String rsn = getLocalRsnOnClientThread();
        if (rsn == null)
        {
            return;
        }
        apiClient.postBossProgress(
            new BossProgressPayload(rsn, source, null, 1),
            res -> handleProgressResponse(res, botw.getTargetName()),
            err -> panel.showStatus(err, true)
        );
    }

    private void schedulePolling()
    {
        if (pollTask != null)
        {
            pollTask.cancel(false);
            pollTask = null;
        }
        if (!config.enableSync())
        {
            return;
        }
        int interval = Math.max(15, config.pollIntervalSeconds());
        pollTask = executor.scheduleAtFixedRate(this::refreshHub, interval, interval, TimeUnit.SECONDS);
    }

    private void cancelTasks()
    {
        if (pollTask != null)
        {
            pollTask.cancel(false);
            pollTask = null;
        }
        if (skillFlushTask != null)
        {
            skillFlushTask.cancel(false);
            skillFlushTask = null;
        }
    }

    private void scheduleSkillFlush(String rsn, ChallengeInfo sotw, long xp)
    {
        if (skillFlushTask != null)
        {
            skillFlushTask.cancel(false);
        }
        skillFlushTask = executor.schedule(
            () -> sendSkillSnapshot(rsn, sotw, xp),
            8,
            TimeUnit.SECONDS
        );
    }

    private void sendSkillSnapshot(String rsn, ChallengeInfo sotw, long xp)
    {
        lastReportedSkillXp = xp;
        lastReportedSkillChallengeId = sotw.getId();
        apiClient.postSkillProgress(
            new SkillProgressPayload(rsn, sotw.getTargetName(), xp),
            res -> handleProgressResponse(res, sotw.getTargetName()),
            err -> panel.showStatus(err, true)
        );
    }

    private void refreshHub()
    {
        if (!config.enableSync())
        {
            panel.showStatus("Enable 'Sync with Clan Server' in plugin settings.", false);
            return;
        }

        clientThread.invokeLater(() ->
        {
            String rsn = getLocalRsnOnClientThread();
            apiClient.fetchHub(
                rsn,
                hub ->
                {
                    this.lastHub = hub;
                    panel.updateHub(hub);
                    syncInitialSkillBaselineIfNeeded(hub);
                },
                err -> panel.showStatus(err, true)
            );
        });
    }

    private void syncInitialSkillBaselineIfNeeded(ClanHubResponse hub)
    {
        if (hub == null || hub.getSkillOfTheWeek() == null)
        {
            return;
        }
        ChallengeInfo sotw = hub.getSkillOfTheWeek();
        if (lastReportedSkillChallengeId == sotw.getId() && lastReportedSkillXp >= 0)
        {
            return;
        }
        Skill skill = IconHelper.resolveSkill(sotw.getTargetName());
        if (skill == null)
        {
            return;
        }
        clientThread.invokeLater(() ->
        {
            String rsn = getLocalRsnOnClientThread();
            if (rsn == null)
            {
                return;
            }
            long xp = client.getSkillExperience(skill);
            if (xp >= 0)
            {
                sendSkillSnapshot(rsn, sotw, xp);
            }
        });
    }

    private void handleProgressResponse(ProgressUpdateResponse response, String targetName)
    {
        if (response == null)
        {
            return;
        }
        if (response.getHub() != null)
        {
            this.lastHub = response.getHub();
            panel.updateHub(response.getHub());
        }
        if (response.isTookFirstPlace() && config.announceInGameChat())
        {
            String msg = new ChatMessageBuilder()
                .append(ChatColorType.HIGHLIGHT)
                .append("[Clan Hub] You took 1st place in " + targetName + "!")
                .build();
            chatMessageManager.queue(
                QueuedMessage.builder()
                    .type(ChatMessageType.GAMEMESSAGE)
                    .runeLiteFormattedMessage(msg)
                    .build()
            );
        }
    }

    private static boolean bossMatches(String reported, String active)
    {
        String rep = normalizeBossName(reported);
        String act = normalizeBossName(active);
        if (rep.isEmpty() || act.isEmpty())
        {
            return false;
        }
        if (rep.equals(act))
        {
            return true;
        }
        if (act.contains("chambers of xeric") && act.contains("cm"))
        {
            return rep.contains("chambers of xeric") && (rep.contains("cm") || rep.contains("challenge"));
        }
        if (act.contains("barrows") && rep.contains("barrows"))
        {
            return true;
        }
        if (act.contains("gauntlet"))
        {
            return act.contains("corrupted")
                ? (rep.contains("corrupted") && rep.contains("gauntlet"))
                : (rep.contains("gauntlet") && !rep.contains("corrupted"));
        }
        return rep.contains(act) || act.contains(rep);
    }

    private static String normalizeBossName(String s)
    {
        if (s == null)
        {
            return "";
        }
        return s.toLowerCase()
            .replace("(", " ")
            .replace(")", " ")
            .replace(":", " ")
            .replace("-", " ")
            .replace("'", "")
            .trim();
    }

    private String getLocalRsnOnClientThread()
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return null;
        }
        Player local = client.getLocalPlayer();
        if (local == null || local.getName() == null || local.getName().isBlank())
        {
            return null;
        }
        return Text.sanitize(local.getName());
    }
}
