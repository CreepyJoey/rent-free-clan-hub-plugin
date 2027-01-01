package com.clanhub.ui;

import com.clanhub.ClanModels.ChallengeInfo;
import com.clanhub.ClanModels.ClanHubResponse;
import com.clanhub.ClanModels.ClanLinks;
import com.clanhub.ClanModels.ClanProfile;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.LinkBrowser;

public class HomeView extends JPanel
{
    private final SkillIconManager skillIconManager;
    private final ItemManager itemManager;
    private final Runnable onOpenSotw;
    private final Runnable onOpenBotw;

    private final JPanel content = new JPanel();

    public HomeView(
        SkillIconManager skillIconManager,
        ItemManager itemManager,
        Runnable onOpenSotw,
        Runnable onOpenBotw
    )
    {
        this.skillIconManager = skillIconManager;
        this.itemManager = itemManager;
        this.onOpenSotw = onOpenSotw;
        this.onOpenBotw = onOpenBotw;

        setLayout(new BorderLayout());
        setBackground(ClanTheme.BG_DARK);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(ClanTheme.BG_DARK);
        content.setBorder(new EmptyBorder(4, 0, 12, 4));
        add(content, BorderLayout.NORTH);
    }

    public void render(ClanHubResponse hub)
    {
        content.removeAll();
        if (hub == null || hub.getClan() == null)
        {
            JLabel empty = new JLabel("Connecting to clan server...", SwingConstants.CENTER);
            empty.setFont(FontManager.getRunescapeSmallFont());
            empty.setForeground(ClanTheme.TEXT_MUTED);
            addVerticalSpacer(24);
            content.add(fullWidthCentered(empty));
            revalidate();
            repaint();
            return;
        }

        ClanProfile clan = hub.getClan();

        // 1. Clan Header (Name + Tagline + World Pill) wrapped in full-width LEFT_ALIGNMENT containers
        JLabel nameLabel = new JLabel(clan.getClanName(), SwingConstants.CENTER);
        nameLabel.putClientProperty("html.disable", Boolean.TRUE);
        nameLabel.setFont(FontManager.getRunescapeBoldFont().deriveFont(Font.BOLD, 20f));
        nameLabel.setForeground(ClanTheme.TITLE_ORANGE);
        content.add(fullWidthCentered(nameLabel));

        if (clan.getTagline() != null && !clan.getTagline().isBlank())
        {
            addVerticalSpacer(2);
            JLabel tagLabel = new JLabel(clan.getTagline(), SwingConstants.CENTER);
            tagLabel.putClientProperty("html.disable", Boolean.TRUE);
            tagLabel.setFont(FontManager.getRunescapeSmallFont());
            tagLabel.setForeground(ClanTheme.TEXT_MUTED);
            content.add(fullWidthCentered(tagLabel));
        }

        addVerticalSpacer(6);
        RoundedPanel worldPill = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 8, 3), 16, ClanTheme.CARD_BG, ClanTheme.CARD_BORDER);
        JLabel worldLbl = new JLabel("World " + clan.getHomeWorld());
        worldLbl.putClientProperty("html.disable", Boolean.TRUE);
        worldLbl.setFont(FontManager.getRunescapeSmallFont());
        worldLbl.setForeground(ClanTheme.TEXT_PRIMARY);
        worldPill.add(worldLbl);
        content.add(fullWidthFlowCentered(worldPill));

        // 2. Announcement Section
        addVerticalSpacer(12);
        content.add(sectionHeader("Announcement", null));
        addVerticalSpacer(4);
        RoundedPanel announceCard = fullWidthCard(new BorderLayout());
        announceCard.setBorder(new EmptyBorder(8, 10, 8, 10));
        String annText = clan.getAnnouncement() != null && !clan.getAnnouncement().isBlank()
            ? clan.getAnnouncement()
            : "No clan announcement set.";
        JTextArea annArea = createWrappingTextArea(annText, FontManager.getRunescapeSmallFont(), ClanTheme.TEXT_PRIMARY);
        announceCard.add(annArea, BorderLayout.CENTER);
        content.add(announceCard);

        // 3. Challenges Section (Current SotW & BotW)
        ChallengeInfo sotw = hub.getSkillOfTheWeek();
        ChallengeInfo botw = hub.getBossOfTheWeek();
        if (sotw != null || botw != null)
        {
            addVerticalSpacer(12);
            String timeLeft = sotw != null ? sotw.getTimeLeftLabel() : botw.getTimeLeftLabel();
            content.add(sectionHeader("Challenges", timeLeft));
            addVerticalSpacer(4);

            RoundedPanel challengesCard = fullWidthCard(new GridLayout(1, 2, 0, 0));
            challengesCard.setBorder(new EmptyBorder(8, 4, 8, 4));

            challengesCard.add(buildChallengeColumn(
                "Skill",
                sotw,
                ClanTheme.SKILL_GREEN,
                true,
                onOpenSotw
            ));
            challengesCard.add(buildChallengeColumn(
                "Boss",
                botw,
                ClanTheme.HEADER_GOLD,
                false,
                onOpenBotw
            ));
            content.add(challengesCard);
        }

        // 4. Coming Up Section (Upcoming SotW & BotW)
        ChallengeInfo upSkill = hub.getUpcomingSkill();
        ChallengeInfo upBoss = hub.getUpcomingBoss();
        if (upSkill != null || upBoss != null)
        {
            addVerticalSpacer(12);
            String startTime = upSkill != null ? upSkill.getStartLabel() : upBoss.getStartLabel();
            content.add(sectionHeader("Coming Up", startTime));
            addVerticalSpacer(4);

            RoundedPanel upcomingCard = fullWidthCard(new BorderLayout());
            upcomingCard.setBorder(new EmptyBorder(8, 10, 8, 10));

            JPanel rows = new JPanel();
            rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
            rows.setOpaque(false);

            if (upSkill != null)
            {
                rows.add(buildUpcomingRow(upSkill, "Skill of the Week", ClanTheme.SKILL_GREEN));
            }
            if (upSkill != null && upBoss != null)
            {
                Component gap1 = Box.createVerticalStrut(6);
                if (gap1 instanceof javax.swing.JComponent)
                {
                    ((javax.swing.JComponent) gap1).setAlignmentX(Component.LEFT_ALIGNMENT);
                }
                rows.add(gap1);
                JSeparator sep = new JSeparator();
                sep.setAlignmentX(Component.LEFT_ALIGNMENT);
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
                sep.setForeground(ClanTheme.DIVIDER);
                sep.setBackground(ClanTheme.DIVIDER);
                rows.add(sep);
                Component gap2 = Box.createVerticalStrut(6);
                if (gap2 instanceof javax.swing.JComponent)
                {
                    ((javax.swing.JComponent) gap2).setAlignmentX(Component.LEFT_ALIGNMENT);
                }
                rows.add(gap2);
            }
            if (upBoss != null)
            {
                rows.add(buildUpcomingRow(upBoss, "Boss of the Week", ClanTheme.HEADER_GOLD));
            }
            upcomingCard.add(rows, BorderLayout.CENTER);
            content.add(upcomingCard);
        }

        // 5. Links Section (2x2 Grid)
        ClanLinks links = clan.getLinks();
        if (links != null)
        {
            addVerticalSpacer(12);
            content.add(sectionHeader("Links", null));
            addVerticalSpacer(4);

            JPanel linkGrid = new JPanel(new GridLayout(2, 2, 6, 6));
            linkGrid.setOpaque(false);
            linkGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
            linkGrid.setMinimumSize(new Dimension(0, 76));
            linkGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

            linkGrid.add(buildLinkButton("Discord", links.getDiscordUrl()));
            linkGrid.add(buildLinkButton("Overview", links.getOverviewUrl()));
            linkGrid.add(buildLinkButton("Competitions", links.getCompetitionsUrl()));
            linkGrid.add(buildLinkButton("Achievements", links.getAchievementsUrl()));
            content.add(linkGrid);
        }

        revalidate();
        repaint();
    }

    private void addVerticalSpacer(int height)
    {
        Component spacer = Box.createVerticalStrut(height);
        if (spacer instanceof javax.swing.JComponent)
        {
            ((javax.swing.JComponent) spacer).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        content.add(spacer);
    }

    private static JPanel fullWidthCentered(Component comp)
    {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height + 2));
        wrapper.add(comp, BorderLayout.CENTER);
        return wrapper;
    }

    private static JPanel fullWidthFlowCentered(Component comp)
    {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height + 2));
        wrapper.add(comp);
        return wrapper;
    }

    private static RoundedPanel fullWidthCard(java.awt.LayoutManager layout)
    {
        RoundedPanel card = new RoundedPanel(layout);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMinimumSize(new Dimension(0, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    private static JTextArea createWrappingTextArea(String text, Font font, Color color)
    {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFocusable(false);
        area.setBorder(null);
        area.setMinimumSize(new Dimension(0, 16));
        return area;
    }

    private JPanel sectionHeader(String leftTitle, String rightMeta)
    {
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMinimumSize(new Dimension(0, 18));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel title = new JLabel(leftTitle);
        title.setFont(FontManager.getRunescapeBoldFont());
        title.setForeground(ClanTheme.HEADER_GOLD);
        row.add(title, BorderLayout.WEST);

        if (rightMeta != null && !rightMeta.isBlank())
        {
            JLabel meta = new JLabel(rightMeta, SwingConstants.RIGHT);
            meta.putClientProperty("html.disable", Boolean.TRUE);
            meta.setFont(FontManager.getRunescapeSmallFont());
            meta.setForeground(ClanTheme.TEXT_MUTED);
            row.add(meta, BorderLayout.EAST);
        }
        return row;
    }

    private JPanel buildChallengeColumn(
        String label,
        ChallengeInfo info,
        Color nameColor,
        boolean leftColumn,
        Runnable onClick
    )
    {
        RoundedPanel col = new RoundedPanel(new BorderLayout(0, 4), 8, new Color(0, 0, 0, 0), null);
        col.setBorder(new EmptyBorder(2, 3, 2, 3));
        col.setMinimumSize(new Dimension(0, 64));
        if (info != null && onClick != null)
        {
            col.setOnClick(onClick);
            col.setToolTipText("Open " + label + " of the Week");
        }

        JLabel top = new JLabel(label, SwingConstants.CENTER);
        top.setFont(FontManager.getRunescapeSmallFont());
        top.setForeground(ClanTheme.TEXT_MUTED);
        col.add(top, BorderLayout.NORTH);

        JLabel icon = new JLabel("", SwingConstants.CENTER);
        icon.setPreferredSize(new Dimension(32, 32));
        IconHelper.applyChallengeIcon(icon, info, skillIconManager, itemManager, 26);
        col.add(icon, BorderLayout.CENTER);

        String targetText = info != null ? info.getTargetName() : "—";
        JLabel target = new JLabel(targetText, SwingConstants.CENTER);
        target.putClientProperty("html.disable", Boolean.TRUE);
        target.setFont(FontManager.getRunescapeSmallFont());
        target.setForeground(info != null ? nameColor : ClanTheme.TEXT_MUTED);
        target.setMinimumSize(new Dimension(0, 16));
        target.setToolTipText(targetText);
        col.add(target, BorderLayout.SOUTH);

        if (!leftColumn)
        {
            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setOpaque(false);
            wrapper.setMinimumSize(new Dimension(0, 64));
            JSeparator vSep = new JSeparator(SwingConstants.VERTICAL);
            vSep.setForeground(ClanTheme.DIVIDER);
            vSep.setBackground(ClanTheme.DIVIDER);
            wrapper.add(vSep, BorderLayout.WEST);
            wrapper.add(col, BorderLayout.CENTER);
            return wrapper;
        }
        return col;
    }

    private JPanel buildUpcomingRow(ChallengeInfo info, String subtitle, Color titleColor)
    {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMinimumSize(new Dimension(0, 28));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel icon = new JLabel();
        icon.setPreferredSize(new Dimension(24, 24));
        IconHelper.applyChallengeIcon(icon, info, skillIconManager, itemManager, 22);
        row.add(icon, BorderLayout.WEST);

        JPanel text = new JPanel(new BorderLayout(0, 1));
        text.setOpaque(false);
        text.setMinimumSize(new Dimension(0, 24));

        JLabel title = new JLabel(info.getTargetName());
        title.putClientProperty("html.disable", Boolean.TRUE);
        title.setFont(FontManager.getRunescapeSmallFont());
        title.setForeground(titleColor);
        title.setMinimumSize(new Dimension(0, 14));
        title.setToolTipText(info.getTargetName());
        text.add(title, BorderLayout.NORTH);

        JLabel sub = new JLabel(subtitle);
        sub.setFont(FontManager.getRunescapeSmallFont().deriveFont(10f));
        sub.setForeground(ClanTheme.TEXT_MUTED);
        sub.setMinimumSize(new Dimension(0, 12));
        text.add(sub, BorderLayout.SOUTH);

        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildLinkButton(String label, String url)
    {
        boolean hasUrl = url != null && !url.isBlank();
        RoundedPanel btn = new RoundedPanel(new BorderLayout(), 10, ClanTheme.CARD_BG, ClanTheme.CARD_BORDER);
        btn.setBorder(new EmptyBorder(8, 4, 8, 4));
        btn.setMinimumSize(new Dimension(0, 32));
        if (hasUrl)
        {
            btn.setOnClick(() -> LinkBrowser.browse(url));
            btn.putClientProperty("html.disable", Boolean.TRUE);
            btn.setToolTipText(url);
        }

        JLabel text = new JLabel(label, SwingConstants.CENTER);
        text.setFont(FontManager.getRunescapeSmallFont());
        text.setForeground(hasUrl ? ClanTheme.HEADER_GOLD : ClanTheme.TEXT_MUTED);
        text.setMinimumSize(new Dimension(0, 16));
        btn.add(text, BorderLayout.CENTER);
        return btn;
    }
}
