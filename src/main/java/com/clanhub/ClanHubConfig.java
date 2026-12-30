package com.clanhub;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(ClanHubConfig.CONFIG_GROUP)
public interface ClanHubConfig extends Config
{
    String CONFIG_GROUP = "clanhub";

    @ConfigItem(
        keyName = "enableSync",
        name = "Sync with Clan Server",
        description = "Enable syncing Clan announcements, Skill of the Week XP, and Boss of the Week KC.",
        warning = "Enabling this sends your IP address, RuneScape username, active Skill of the Week XP, and Boss of the Week KC to the configured Clan Server URL.",
        position = 1
    )
    default boolean enableSync()
    {
        return false;
    }

    @ConfigItem(
        keyName = "serverUrl",
        name = "Clan Server URL",
        description = "Base URL of your clan's API server (e.g. http://localhost:8080 or https://clan.example.com).",
        warning = "Only connect to a Clan Hub server operated by your clan or someone you trust. Connecting exposes your IP address to that server.",
        position = 2
    )
    default String serverUrl()
    {
        return "";
    }

    @ConfigItem(
        keyName = "clanApiKey",
        name = "Clan API Key",
        description = "Shared secret key configured on your clan's server (X-Clan-Key).",
        secret = true,
        position = 3
    )
    default String clanApiKey()
    {
        return "";
    }

    @ConfigItem(
        keyName = "announceInGameChat",
        name = "In-Game Rank #1 Alerts",
        description = "Show a chat message when you take 1st place in Skill or Boss of the Week.",
        position = 4
    )
    default boolean announceInGameChat()
    {
        return true;
    }

    @Range(min = 15, max = 300)
    @ConfigItem(
        keyName = "pollIntervalSeconds",
        name = "Refresh Interval (seconds)",
        description = "How often to refresh standings and announcements from the clan server.",
        position = 5
    )
    default int pollIntervalSeconds()
    {
        return 30;
    }
}
