package com.bis;

import com.bis.model.EquipmentItem;
import com.bis.model.ItemSource;
import com.bis.model.ItemSource.MonsterDrop;
import com.bis.model.ItemSource.ShopSource;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.AsyncBufferedImage;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.List;

@Slf4j
public class BiSBox extends JPanel {

    private final JPanel contentPanel;

    public BiSBox(EquipmentItem item, BiSConfig config, ItemManager itemManager) {
        super(new BorderLayout());
        setBackground(ColorScheme.DARKER_GRAY_COLOR);
        setBorder(new EmptyBorder(5, 0, 0, 0));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        headerPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel imageLabel = new JLabel();
        imageLabel.setBorder(new EmptyBorder(0, 0, 0, 10));
        imageLabel.setPreferredSize(new Dimension(36, 32));

        // Use ItemManager to get the image directly from the game client cache
        // This is much faster and more reliable than scraping URLs
        if (item.getId() > 0) {
            AsyncBufferedImage itemImage = itemManager.getImage(item.getId());
            itemImage.addTo(imageLabel);
            // imageLabel.setText("Img");
        } else {
            imageLabel.setText("?");
        }

        headerPanel.add(imageLabel, BorderLayout.WEST);

        JPanel nameContainer = new JPanel(new GridLayout(2, 1));
        nameContainer.setBackground(ColorScheme.DARKER_GRAY_COLOR);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(FontManager.getRunescapeBoldFont());
        nameContainer.add(nameLabel);

        // Subtitle with key stat
        JLabel statLabel = new JLabel("Str: " + item.getMeleeStrength() + " | Ranged: " + item.getRangedStrength()
                + " | Magic: " + item.getMagicDamage() + "%");
        statLabel.setFont(FontManager.getRunescapeSmallFont());
        statLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        nameContainer.add(statLabel);

        headerPanel.add(nameContainer, BorderLayout.CENTER);

        // Add wiki link arrow
        JLabel linkLabel = new JLabel("Wiki");
        linkLabel.setFont(FontManager.getRunescapeSmallFont());
        linkLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        linkLabel.setToolTipText("Open wiki page");
        linkLabel.setBorder(new EmptyBorder(0, 5, 0, 5));
        linkLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    // Fallback to constructing URL if wikiUrl is null
                    String url = item.getWikiUrl();
                    if (url == null) {
                        url = "https://oldschool.runescape.wiki/w/" + item.getName().replace(" ", "_");
                    }
                    Desktop.getDesktop().browse(new URI(url));
                } catch (Exception ex) {
                    log.error("Could not open wiki link", ex);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                linkLabel.setForeground(Color.CYAN);
                linkLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                linkLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
                linkLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        headerPanel.add(linkLabel, BorderLayout.EAST);

        // Content Panel
        contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        // Detailed Stats
        addStat(contentPanel, c, "Attack Speed:", String.valueOf(item.getAttackSpeed()));
        addStat(contentPanel, c, "Slash Atk:", String.valueOf(item.getAttackSlash()));
        addStat(contentPanel, c, "Crush Atk:", String.valueOf(item.getAttackCrush()));
        addStat(contentPanel, c, "Stab Atk:", String.valueOf(item.getAttackStab()));
        addStat(contentPanel, c, "Magic Atk:", String.valueOf(item.getAttackMagic()));
        addStat(contentPanel, c, "Ranged Atk:", String.valueOf(item.getAttackRanged()));

        // Add source information panels
        List<ItemSource> sources = item.getSources();
        if (sources != null && !sources.isEmpty()) {
            c.gridy++;
            c.gridwidth = 2; // Span across both columns
            c.gridx = 0;
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)), c);
            c.gridy++;

            JLabel sourceHeader = new JLabel("Sources:");
            sourceHeader.setFont(FontManager.getRunescapeSmallFont());
            sourceHeader.setForeground(Color.WHITE);
            contentPanel.add(sourceHeader, c);
            c.gridy++;

            for (ItemSource source : sources) {
                JPanel sourceInfoPanel = new JPanel(new GridBagLayout());
                sourceInfoPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
                sourceInfoPanel.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, ColorScheme.BRAND_ORANGE));

                GridBagConstraints sourceC = new GridBagConstraints();
                sourceC.fill = GridBagConstraints.HORIZONTAL;
                sourceC.weightx = 1.0;
                sourceC.gridx = 0;
                sourceC.gridy = 0;
                sourceC.anchor = GridBagConstraints.WEST;
                sourceC.insets = new Insets(2, 5, 2, 0);

                if (source instanceof MonsterDrop) {
                    MonsterDrop drop = (MonsterDrop) source;
                    addCompactSource(sourceInfoPanel, sourceC, "Drop: " + drop.getMonsterName(), drop.getRarity());
                } else if (source instanceof ShopSource) {
                    ShopSource shop = (ShopSource) source;
                    addCompactSource(sourceInfoPanel, sourceC, "Shop: " + shop.getShopName(), shop.getPrice() + " gp");
                }
                contentPanel.add(sourceInfoPanel, c);
                c.gridy++;
            }
        }

        contentPanel.setVisible(false); // Collapsed by default

        // Toggle visibility on header click
        headerPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!(e.getSource() instanceof JLabel)) {
                    contentPanel.setVisible(!contentPanel.isVisible());
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                headerPanel.setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
                nameContainer.setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                headerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
                nameContainer.setBackground(ColorScheme.DARKER_GRAY_COLOR);
            }
        });

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void addStat(JPanel panel, GridBagConstraints c, String name, String value) {
        c.gridx = 0;
        c.weightx = 0.6;
        c.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        panel.add(nameLabel, c);

        c.gridx = 1;
        c.weightx = 0.4;
        c.anchor = GridBagConstraints.EAST;
        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(Color.WHITE);
        panel.add(valueLabel, c);

        c.gridy++;
    }

    private void addCompactSource(JPanel panel, GridBagConstraints c, String name, String detail) {
        c.gridx = 0;
        c.weightx = 0.7;
        c.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        panel.add(nameLabel, c);

        c.gridx = 1;
        c.weightx = 0.3;
        c.anchor = GridBagConstraints.EAST;
        JLabel detailLabel = new JLabel(detail);
        detailLabel.setForeground(Color.WHITE);
        panel.add(detailLabel, c);

        c.gridy++;
    }

    private JLabel createPriceComponent(ShopSource shop, BiSConfig config, ItemManager itemManager) {
        JLabel priceLabel = new JLabel(String.valueOf(shop.getPrice()));
        priceLabel.setForeground(config.priceColor());
        return priceLabel;
    }
}