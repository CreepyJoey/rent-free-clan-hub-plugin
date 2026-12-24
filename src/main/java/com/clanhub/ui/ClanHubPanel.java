package com.clanhub.ui;

import com.clanhub.ClanModels.ClanHubResponse;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

@Singleton
public class ClanHubPanel extends PluginPanel
{
    public static final String PAGE_HOME = "Home";
    public static final String PAGE_SOTW = "Skill of the Week";
    public static final String PAGE_BOTW = "Boss of the Week";

    private final JComboBox<String> pageSelector = new JComboBox<>(
        new String[]{PAGE_HOME, PAGE_SOTW, PAGE_BOTW}
    );
    private final RoundedPanel homeBtn;
    private final JButton refreshBtn;
    private final JTextArea statusBanner = new JTextArea();

    private final CardLayout cardLayout = new CardLayout();
    private final ScrollableCardsPanel cardsPanel = new ScrollableCardsPanel(cardLayout);

    private final HomeView homeView;
    private final CompetitionView sotwView;
    private final CompetitionView botwView;

    private Runnable onRefreshRequested;
    private boolean updatingSelector = false;

    @Inject
    public ClanHubPanel(SkillIconManager skillIconManager, ItemManager itemManager)
    {
        super(false);
        setLayout(new BorderLayout(0, 8));
        setBackground(ClanTheme.BG_DARK);
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH, 0));

        // Top Navigation Bar: [ Home Icon ] [ Page Dropdown ] [ Refresh ]
        JPanel navBar = new JPanel(new BorderLayout(6, 0));
        navBar.setOpaque(false);

        homeBtn = new RoundedPanel(new BorderLayout(), 6, ColorScheme.DARKER_GRAY_COLOR, ClanTheme.CARD_HIGHLIGHT_BORDER);
        homeBtn.setPreferredSize(new Dimension(28, 28));
        JLabel homeIcon = new JLabel(new ImageIcon(createHomeIconImage()), SwingConstants.CENTER);
        homeBtn.add(homeIcon, BorderLayout.CENTER);
        homeBtn.setToolTipText("Go to Clan Home");
        homeBtn.setOnClick(() -> selectPage(PAGE_HOME));
        navBar.add(homeBtn, BorderLayout.WEST);

        stylePageSelector(pageSelector);
        pageSelector.addActionListener(e ->
        {
            if (!updatingSelector && pageSelector.getSelectedItem() != null)
            {
                switchCard(pageSelector.getSelectedItem().toString());
            }
        });
        navBar.add(pageSelector, BorderLayout.CENTER);

        refreshBtn = new JButton(new ImageIcon(createRefreshIconImage()));
        refreshBtn.setPreferredSize(new Dimension(28, 28));
        refreshBtn.setMargin(new Insets(0, 0, 0, 0));
        refreshBtn.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        refreshBtn.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        refreshBtn.setBorder(BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setContentAreaFilled(true);
        refreshBtn.setOpaque(true);
        refreshBtn.setToolTipText("Refresh clan data");
        refreshBtn.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                refreshBtn.setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                refreshBtn.setBackground(ColorScheme.DARKER_GRAY_COLOR);
            }
        });
        refreshBtn.addActionListener(e ->
        {
            if (onRefreshRequested != null)
            {
                onRefreshRequested.run();
            }
        });
        navBar.add(refreshBtn, BorderLayout.EAST);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 6));
        topWrapper.setOpaque(false);
        topWrapper.add(navBar, BorderLayout.NORTH);

        statusBanner.setFont(FontManager.getRunescapeSmallFont());
        statusBanner.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        statusBanner.setLineWrap(true);
        statusBanner.setWrapStyleWord(true);
        statusBanner.setEditable(false);
        statusBanner.setOpaque(false);
        statusBanner.setFocusable(false);
        statusBanner.setBorder(new EmptyBorder(2, 2, 2, 2));
        statusBanner.setVisible(false);
        topWrapper.add(statusBanner, BorderLayout.SOUTH);

        add(topWrapper, BorderLayout.NORTH);

        homeView = new HomeView(
            skillIconManager,
            itemManager,
            () -> selectPage(PAGE_SOTW),
            () -> selectPage(PAGE_BOTW)
        );
        sotwView = new CompetitionView(skillIconManager, itemManager);
        botwView = new CompetitionView(skillIconManager, itemManager);

        cardsPanel.setOpaque(false);
        cardsPanel.add(homeView, PAGE_HOME);
        cardsPanel.add(sotwView, PAGE_SOTW);
        cardsPanel.add(botwView, PAGE_BOTW);

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.setBackground(ClanTheme.BG_DARK);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(ClanTheme.BG_DARK);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JScrollBar vBar = scroll.getVerticalScrollBar();
        vBar.setPreferredSize(new Dimension(6, 0));
        vBar.setUnitIncrement(16);
        vBar.setOpaque(true);
        vBar.setBackground(ClanTheme.BG_DARK);
        vBar.setBorder(BorderFactory.createEmptyBorder());
        vBar.setUI(new DarkScrollBarUI());

        add(scroll, BorderLayout.CENTER);
    }

    public void setOnRefreshRequested(Runnable onRefreshRequested)
    {
        this.onRefreshRequested = onRefreshRequested;
    }

    public void selectPage(String page)
    {
        SwingUtilities.invokeLater(() ->
        {
            updatingSelector = true;
            pageSelector.setSelectedItem(page);
            updatingSelector = false;
            switchCard(page);
        });
    }

    private void switchCard(String page)
    {
        cardLayout.show(cardsPanel, page);
        boolean isHome = PAGE_HOME.equals(page);
        homeBtn.setColors(
            ColorScheme.DARKER_GRAY_COLOR,
            isHome ? ClanTheme.CARD_HIGHLIGHT_BORDER : ColorScheme.MEDIUM_GRAY_COLOR
        );
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    public void showStatus(String message, boolean isError)
    {
        SwingUtilities.invokeLater(() ->
        {
            if (message == null || message.isBlank())
            {
                statusBanner.setVisible(false);
            }
            else
            {
                statusBanner.setText(message);
                statusBanner.setForeground(isError ? ClanTheme.TITLE_ORANGE : ColorScheme.LIGHT_GRAY_COLOR);
                statusBanner.setVisible(true);
            }
            revalidate();
            repaint();
        });
    }

    public void updateHub(ClanHubResponse hub)
    {
        SwingUtilities.invokeLater(() ->
        {
            statusBanner.setVisible(false);
            homeView.render(hub);
            sotwView.render(
                "Skill of the Week",
                hub != null ? hub.getSkillOfTheWeek() : null,
                true
            );
            botwView.render(
                "Boss of the Week",
                hub != null ? hub.getBossOfTheWeek() : null,
                false
            );
            cardsPanel.revalidate();
            cardsPanel.repaint();
        });
    }

    private static void stylePageSelector(JComboBox<String> combo)
    {
        combo.setFont(FontManager.getRunescapeSmallFont());
        combo.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        combo.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        combo.setOpaque(true);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR));
        combo.setUI(new DarkComboBoxUI());
        combo.setRenderer(new DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
            )
            {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(FontManager.getRunescapeSmallFont());
                setBorder(new EmptyBorder(4, 8, 4, 8));
                if (isSelected)
                {
                    setBackground(ColorScheme.MEDIUM_GRAY_COLOR);
                    setForeground(Color.WHITE);
                }
                else
                {
                    setBackground(ColorScheme.DARKER_GRAY_COLOR);
                    setForeground(ColorScheme.LIGHT_GRAY_COLOR);
                }
                return this;
            }
        });
    }

    private static class DarkComboBoxUI extends BasicComboBoxUI
    {
        @Override
        protected JButton createArrowButton()
        {
            JButton arrow = new JButton()
            {
                @Override
                protected void paintComponent(Graphics g)
                {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.setColor(ColorScheme.LIGHT_GRAY_COLOR);
                    int[] xs = {cx - 4, cx + 4, cx};
                    int[] ys = {cy - 2, cy - 2, cy + 3};
                    g2.fillPolygon(xs, ys, 3);
                    g2.dispose();
                }
            };
            arrow.setBackground(ColorScheme.DARKER_GRAY_COLOR);
            arrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            arrow.setFocusPainted(false);
            arrow.setContentAreaFilled(true);
            arrow.setOpaque(true);
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus)
        {
            g.setColor(ColorScheme.DARKER_GRAY_COLOR);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    private static BufferedImage createHomeIconImage()
    {
        BufferedImage img = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ClanTheme.HEADER_GOLD);
        g2.setStroke(new BasicStroke(1.4f));
        // Roof
        g2.drawLine(2, 7, 7, 2);
        g2.drawLine(7, 2, 12, 7);
        // Walls & base
        g2.drawRect(4, 7, 6, 5);
        g2.dispose();
        return img;
    }

    private static BufferedImage createRefreshIconImage()
    {
        BufferedImage img = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ColorScheme.LIGHT_GRAY_COLOR);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawArc(2, 2, 10, 10, 45, 280);
        // Arrowhead
        int[] xs = {10, 13, 12};
        int[] ys = {2, 2, 5};
        g2.fillPolygon(xs, ys, 3);
        g2.dispose();
        return img;
    }

    private static class DarkScrollBarUI extends BasicScrollBarUI
    {
        @Override
        protected JButton createDecreaseButton(int orientation)
        {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation)
        {
            return createZeroButton();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds)
        {
            g.setColor(ClanTheme.BG_DARK);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds)
        {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled())
            {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover()
                ? ColorScheme.LIGHT_GRAY_COLOR
                : ColorScheme.MEDIUM_GRAY_COLOR);
            int w = Math.max(2, thumbBounds.width - 2);
            int h = Math.max(6, thumbBounds.height - 2);
            g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 1, w, h, 4, 4);
            g2.dispose();
        }

        private static JButton createZeroButton()
        {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }
    }

    private static class ScrollableCardsPanel extends JPanel implements Scrollable
    {
        ScrollableCardsPanel(CardLayout layout)
        {
            super(layout);
        }

        @Override
        public Dimension getPreferredSize()
        {
            for (Component comp : getComponents())
            {
                if (comp.isVisible())
                {
                    Dimension d = comp.getPreferredSize();
                    Insets insets = getInsets();
                    return new Dimension(
                        d.width + insets.left + insets.right,
                        d.height + insets.top + insets.bottom
                    );
                }
            }
            return super.getPreferredSize();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize()
        {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
        {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
        {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth()
        {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight()
        {
            return false;
        }
    }
}
