package com.clanhub.ui;

import com.clanhub.ClanModels.ChallengeInfo;
import com.clanhub.ClanModels.StandingEntry;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.FontManager;

public class CompetitionView extends JPanel
{
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    private final SkillIconManager skillIconManager;
    private final ItemManager itemManager;
    private final JPanel content = new JPanel();

    public CompetitionView(SkillIconManager skillIconManager, ItemManager itemManager)
    {
        this.skillIconManager = skillIconManager;
        this.itemManager = itemManager;

        setLayout(new BorderLayout());
        setBackground(ClanTheme.BG_DARK);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(ClanTheme.BG_DARK);
        content.setBorder(new EmptyBorder(4, 0, 12, 4));
        add(content, BorderLayout.NORTH);
    }

    public void render(String titleText, ChallengeInfo challenge, boolean isSkill)
    {
        content.removeAll();

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(FontManager.getRunescapeBoldFont().deriveFont(Font.BOLD, 17f));
        title.setForeground(ClanTheme.TITLE_ORANGE);
        content.add(fullWidthCentered(title));

        if (challenge == null)
        {
            addVerticalSpacer(12);
            JLabel none = new JLabel("No active " + titleText + ".", SwingConstants.CENTER);
            none.setFont(FontManager.getRunescapeSmallFont());
            none.setForeground(ClanTheme.TEXT_MUTED);
            content.add(fullWidthCentered(none));
            revalidate();
            repaint();
            return;
        }

        JLabel dateRange = new JLabel(challenge.getDateRangeLabel(), SwingConstants.CENTER);
        dateRange.putClientProperty("html.disable", Boolean.TRUE);
        dateRange.setFont(FontManager.getRunescapeSmallFont());
        dateRange.setForeground(ClanTheme.TEXT_MUTED);
        content.add(fullWidthCentered(dateRange));

        // Featured Challenge Card
        addVerticalSpacer(10);
        RoundedPanel heroCard = new RoundedPanel(new BorderLayout(0, 8));
        heroCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        heroCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroCard.setMinimumSize(new Dimension(0, 90));
        heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel centerHero = new JPanel(new BorderLayout(0, 4));
        centerHero.setOpaque(false);

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(38, 38));
        IconHelper.applyChallengeIcon(iconLabel, challenge, skillIconManager, itemManager, 34);
        centerHero.add(iconLabel, BorderLayout.CENTER);

        JLabel targetName = new JLabel(challenge.getTargetName(), SwingConstants.CENTER);
        targetName.putClientProperty("html.disable", Boolean.TRUE);
        targetName.setFont(FontManager.getRunescapeBoldFont().deriveFont(Font.BOLD, 15f));
        targetName.setForeground(isSkill ? ClanTheme.SKILL_GREEN : ClanTheme.HEADER_GOLD);
        targetName.setMinimumSize(new Dimension(0, 18));
        targetName.setToolTipText(challenge.getTargetName());
        centerHero.add(targetName, BorderLayout.SOUTH);

        heroCard.add(centerHero, BorderLayout.CENTER);

        JPanel progressBlock = new JPanel(new BorderLayout(0, 4));
        progressBlock.setOpaque(false);
        SegmentedProgressBar segBar = new SegmentedProgressBar();
        segBar.setProgressRatio(challenge.getProgressRatio());
        progressBlock.add(segBar, BorderLayout.NORTH);

        JPanel timeMeta = new JPanel(new BorderLayout(4, 0));
        timeMeta.setOpaque(false);
        JLabel endLbl = new JLabel(challenge.getEndLabel());
        endLbl.putClientProperty("html.disable", Boolean.TRUE);
        endLbl.setFont(FontManager.getRunescapeSmallFont().deriveFont(10f));
        endLbl.setForeground(ClanTheme.TEXT_MUTED);
        timeMeta.add(endLbl, BorderLayout.WEST);

        JLabel leftLbl = new JLabel(challenge.getTimeLeftLabel(), SwingConstants.RIGHT);
        leftLbl.putClientProperty("html.disable", Boolean.TRUE);
        leftLbl.setFont(FontManager.getRunescapeSmallFont().deriveFont(10f));
        leftLbl.setForeground(ClanTheme.TEXT_MUTED);
        timeMeta.add(leftLbl, BorderLayout.EAST);

        progressBlock.add(timeMeta, BorderLayout.SOUTH);
        heroCard.add(progressBlock, BorderLayout.SOUTH);
        content.add(heroCard);

        // "You" Highlight Card
        StandingEntry you = challenge.getYouEntry();
        if (you != null)
        {
            addVerticalSpacer(8);
            RoundedPanel youCard = new RoundedPanel(new BorderLayout(6, 0), 10, ClanTheme.CARD_BG, ClanTheme.CARD_BORDER);
            youCard.setBorder(new EmptyBorder(8, 8, 8, 8));
            youCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            youCard.setMinimumSize(new Dimension(0, 38));
            youCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

            JPanel leftTagRank = new JPanel(new BorderLayout(6, 0));
            leftTagRank.setOpaque(false);

            JLabel youTag = new JLabel("You");
            youTag.setFont(FontManager.getRunescapeSmallFont());
            youTag.setForeground(ClanTheme.TEXT_MUTED);
            leftTagRank.add(youTag, BorderLayout.WEST);

            JLabel youRank = new JLabel(you.getRankLabel());
            youRank.putClientProperty("html.disable", Boolean.TRUE);
            youRank.setFont(FontManager.getRunescapeSmallFont());
            youRank.setForeground(ClanTheme.TEXT_MUTED);
            leftTagRank.add(youRank, BorderLayout.EAST);
            youCard.add(leftTagRank, BorderLayout.WEST);

            JPanel youNameStack = new JPanel(new BorderLayout(0, 1));
            youNameStack.setOpaque(false);
            youNameStack.setMinimumSize(new Dimension(0, 18));

            JLabel rsnLbl = new JLabel(you.getRsn());
            rsnLbl.putClientProperty("html.disable", Boolean.TRUE);
            rsnLbl.setFont(FontManager.getRunescapeBoldFont());
            rsnLbl.setForeground(Color.WHITE);
            rsnLbl.setMinimumSize(new Dimension(0, 14));
            youNameStack.add(rsnLbl, BorderLayout.NORTH);

            if (you.getBehindText() != null && !you.getBehindText().isBlank())
            {
                JLabel behindLbl = new JLabel(you.getBehindText());
                behindLbl.putClientProperty("html.disable", Boolean.TRUE);
                behindLbl.setFont(FontManager.getRunescapeSmallFont().deriveFont(10f));
                behindLbl.setForeground(ClanTheme.TEXT_MUTED);
                behindLbl.setMinimumSize(new Dimension(0, 12));
                youNameStack.add(behindLbl, BorderLayout.SOUTH);
            }
            youCard.add(youNameStack, BorderLayout.CENTER);

            JLabel gainedLbl = new JLabel(NUM_FMT.format(you.getGained()) + " " + challenge.getUnitLabel(), SwingConstants.RIGHT);
            gainedLbl.putClientProperty("html.disable", Boolean.TRUE);
            gainedLbl.setFont(FontManager.getRunescapeBoldFont());
            gainedLbl.setForeground(ClanTheme.HEADER_GOLD);
            youCard.add(gainedLbl, BorderLayout.EAST);

            content.add(youCard);
        }

        // Standings Header
        addVerticalSpacer(12);
        JPanel standHeader = new JPanel(new BorderLayout(4, 0));
        standHeader.setOpaque(false);
        standHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        standHeader.setMinimumSize(new Dimension(0, 18));
        standHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel standTitle = new JLabel("Standings");
        standTitle.setFont(FontManager.getRunescapeBoldFont());
        standTitle.setForeground(ClanTheme.HEADER_GOLD);
        standHeader.add(standTitle, BorderLayout.WEST);

        JLabel unitHeader = new JLabel(isSkill ? "XP gained" : "KC gained", SwingConstants.RIGHT);
        unitHeader.setFont(FontManager.getRunescapeSmallFont());
        unitHeader.setForeground(ClanTheme.TEXT_MUTED);
        standHeader.add(unitHeader, BorderLayout.EAST);
        content.add(standHeader);
        addVerticalSpacer(6);

        // Leaderboard Rows
        List<StandingEntry> standings = challenge.getStandings();
        if (standings == null || standings.isEmpty())
        {
            RoundedPanel emptyCard = new RoundedPanel(new BorderLayout());
            emptyCard.setBorder(new EmptyBorder(10, 10, 10, 10));
            emptyCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyCard.setMinimumSize(new Dimension(0, 36));
            emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            JTextArea msg = new JTextArea(
                isSkill
                    ? "Gain XP in " + challenge.getTargetName() + " to appear here!"
                    : "Kill " + challenge.getTargetName() + " to appear here!"
            );
            msg.setFont(FontManager.getRunescapeSmallFont());
            msg.setForeground(ClanTheme.TEXT_MUTED);
            msg.setLineWrap(true);
            msg.setWrapStyleWord(true);
            msg.setEditable(false);
            msg.setOpaque(false);
            msg.setFocusable(false);
            msg.setBorder(null);
            emptyCard.add(msg, BorderLayout.CENTER);
            content.add(emptyCard);
        }
        else
        {
            for (StandingEntry entry : standings)
            {
                content.add(buildStandingRow(entry));
                addVerticalSpacer(3);
            }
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

    private JPanel buildStandingRow(StandingEntry entry)
    {
        Color bg = entry.isYou() ? ClanTheme.CARD_HIGHLIGHT_BG : ClanTheme.BG_DARK;
        Color border = entry.isYou() ? ClanTheme.CARD_HIGHLIGHT_BORDER : null;

        RoundedPanel row = new RoundedPanel(new BorderLayout(6, 0), 8, bg, border);
        row.setBorder(new EmptyBorder(4, 6, 4, 6));
        row.setMinimumSize(new Dimension(0, 26));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        RankBadge badge = new RankBadge(entry.getRank(), entry.getRankLabel());
        row.add(badge, BorderLayout.WEST);

        JLabel nameLbl = new JLabel(entry.getRsn());
        nameLbl.putClientProperty("html.disable", Boolean.TRUE);
        nameLbl.setFont(FontManager.getRunescapeSmallFont());
        nameLbl.setForeground(entry.isYou() ? Color.WHITE : ClanTheme.TEXT_PRIMARY);
        nameLbl.setMinimumSize(new Dimension(0, 16));
        row.add(nameLbl, BorderLayout.CENTER);

        JLabel valLbl = new JLabel("+" + NUM_FMT.format(entry.getGained()), SwingConstants.RIGHT);
        valLbl.setFont(FontManager.getRunescapeSmallFont());
        valLbl.setForeground(ClanTheme.HEADER_GOLD);
        row.add(valLbl, BorderLayout.EAST);

        return row;
    }
}
