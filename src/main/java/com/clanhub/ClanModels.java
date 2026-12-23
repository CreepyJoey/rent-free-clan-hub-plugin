package com.clanhub;

import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public final class ClanModels
{
    private ClanModels()
    {
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClanLinks
    {
        @SerializedName("discord_url")
        private String discordUrl;
        @SerializedName("overview_url")
        private String overviewUrl;
        @SerializedName("competitions_url")
        private String competitionsUrl;
        @SerializedName("achievements_url")
        private String achievementsUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClanProfile
    {
        @SerializedName("clan_name")
        private String clanName;
        private String tagline;
        @SerializedName("home_world")
        private int homeWorld;
        private String announcement;
        private ClanLinks links;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StandingEntry
    {
        private int rank;
        @SerializedName("rank_label")
        private String rankLabel;
        private String rsn;
        private long gained;
        @SerializedName("is_you")
        private boolean you;
        @SerializedName("behind_text")
        private String behindText;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChallengeInfo
    {
        private int id;
        private String kind;
        private String status;
        @SerializedName("target_name")
        private String targetName;
        @SerializedName("icon_item_id")
        private Integer iconItemId;
        @SerializedName("starts_at")
        private String startsAt;
        @SerializedName("ends_at")
        private String endsAt;
        @SerializedName("date_range_label")
        private String dateRangeLabel;
        @SerializedName("start_label")
        private String startLabel;
        @SerializedName("end_label")
        private String endLabel;
        @SerializedName("time_left_label")
        private String timeLeftLabel;
        @SerializedName("progress_ratio")
        private double progressRatio;
        @SerializedName("unit_label")
        private String unitLabel;
        @SerializedName("you_entry")
        private StandingEntry youEntry;
        private List<StandingEntry> standings = Collections.emptyList();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClanHubResponse
    {
        private ClanProfile clan;
        @SerializedName("player_rsn")
        private String playerRsn;
        @SerializedName("skill_of_the_week")
        private ChallengeInfo skillOfTheWeek;
        @SerializedName("boss_of_the_week")
        private ChallengeInfo bossOfTheWeek;
        @SerializedName("upcoming_skill")
        private ChallengeInfo upcomingSkill;
        @SerializedName("upcoming_boss")
        private ChallengeInfo upcomingBoss;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillProgressPayload
    {
        private String rsn;
        @SerializedName("skill_name")
        private String skillName;
        private long xp;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BossProgressPayload
    {
        private String rsn;
        @SerializedName("boss_name")
        private String bossName;
        private Integer kc;
        @SerializedName("delta_kc")
        private int deltaKc;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProgressUpdateResponse
    {
        private boolean accepted;
        private String message;
        @SerializedName("new_leader_rsn")
        private String newLeaderRsn;
        @SerializedName("took_first_place")
        private boolean tookFirstPlace;
        private ClanHubResponse hub;
    }
}
