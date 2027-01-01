package com.clanhub.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.FontManager;

public class RankBadge extends JLabel
{
    private final int rank;

    public RankBadge(int rank, String rankLabel)
    {
        super(rankLabel, SwingConstants.CENTER);
        this.rank = rank;
        putClientProperty("html.disable", Boolean.TRUE);
        setOpaque(false);
        setPreferredSize(new Dimension(32, 18));
        setMinimumSize(new Dimension(32, 18));
        setMaximumSize(new Dimension(32, 18));

        Font base = FontManager.getRunescapeSmallFont();
        if (rank <= 3)
        {
            setFont(base.deriveFont(Font.BOLD));
            setForeground(ClanTheme.RANK_TEXT_DARK);
        }
        else
        {
            setFont(base);
            setForeground(ClanTheme.TEXT_MUTED);
        }
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        if (rank >= 1 && rank <= 3)
        {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = rank == 1
                ? ClanTheme.RANK_1_BG
                : (rank == 2 ? ClanTheme.RANK_2_BG : ClanTheme.RANK_3_BG);
            g2.setColor(bg);
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 10, 10);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
