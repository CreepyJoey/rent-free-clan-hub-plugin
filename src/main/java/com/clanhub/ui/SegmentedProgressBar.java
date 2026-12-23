package com.clanhub.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

public class SegmentedProgressBar extends JComponent
{
    private static final int SEGMENTS = 10;
    private double progressRatio = 0.0;

    public SegmentedProgressBar()
    {
        setPreferredSize(new Dimension(180, 8));
        setMinimumSize(new Dimension(80, 8));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        setOpaque(false);
    }

    public void setProgressRatio(double progressRatio)
    {
        this.progressRatio = Math.max(0.0, Math.min(1.0, progressRatio));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int gap = 3;
        int totalGap = gap * (SEGMENTS - 1);
        int segWidth = Math.max(4, (getWidth() - totalGap) / SEGMENTS);
        int h = 5;
        int y = (getHeight() - h) / 2;
        int filled = (int) Math.round(progressRatio * SEGMENTS);

        for (int i = 0; i < SEGMENTS; i++)
        {
            int x = i * (segWidth + gap);
            g2.setColor(i < filled ? ClanTheme.HEADER_GOLD : ClanTheme.SEGMENT_EMPTY);
            g2.fillRoundRect(x, y, segWidth, h, 4, 4);
        }

        g2.dispose();
    }
}
