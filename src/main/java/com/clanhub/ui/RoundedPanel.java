package com.clanhub.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

public class RoundedPanel extends JPanel
{
    private final int arc;
    private Color fillColor;
    private Color borderColor;
    private boolean hovered = false;
    private boolean hoverable = false;

    public RoundedPanel(LayoutManager layout, int arc, Color fillColor, Color borderColor)
    {
        super(layout);
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout)
    {
        this(layout, 12, ClanTheme.CARD_BG, ClanTheme.CARD_BORDER);
    }

    public void setColors(Color fillColor, Color borderColor)
    {
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        repaint();
    }

    public void setOnClick(Runnable onClick)
    {
        this.hoverable = onClick != null;
        setCursor(hoverable ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                if (hoverable)
                {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                if (hoverable)
                {
                    hovered = false;
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (onClick != null)
                {
                    onClick.run();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(hovered ? ClanTheme.CARD_BG_HOVER : fillColor);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

        if (borderColor != null)
        {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
