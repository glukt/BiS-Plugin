package com.bis;

import com.bis.model.CombatStyle;
import com.bis.model.EquipmentItem;
import com.bis.model.Slot;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

import net.runelite.client.game.ItemManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class BiSPanel extends PluginPanel {

    private final BiSConfig config;
    private final ItemManager itemManager;
    private final JPanel resultsPanel;
    private final JScrollPane scrollPane;
    private final JComboBox<CombatStyle> styleSelector;
    private final ButtonGroup slotGroup;

    // Callback to trigger search in Plugin
    private BiConsumer<Slot, CombatStyle> onSearchRequest;

    public BiSPanel(BiSConfig config, ItemManager itemManager) {
        super(false);
        this.config = config;
        this.itemManager = itemManager;
        setLayout(new BorderLayout());
        setBackground(ColorScheme.DARK_GRAY_COLOR);

        // Top Panel: Style Selector + Slot Grid
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

        // Style Selector
        styleSelector = new JComboBox<>(CombatStyle.values());
        // styleSelector.setRenderer(new ComboBoxListRenderer<>()); // Removed to fix
        // build error
        styleSelector.setSelectedItem(CombatStyle.MELEE);
        styleSelector.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                triggerSearch();
            }
        });
        topPanel.add(styleSelector);
        topPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Slot Grid
        JPanel slotGrid = new JPanel(new GridLayout(4, 3, 5, 5));
        slotGrid.setBackground(ColorScheme.DARK_GRAY_COLOR);
        slotGroup = new ButtonGroup();

        addSlotButton(slotGrid, Slot.HEAD, "Head");
        addSlotButton(slotGrid, Slot.CAPE, "Cape");
        addSlotButton(slotGrid, Slot.AMULET, "Neck");
        addSlotButton(slotGrid, Slot.AMMO, "Ammo");
        addSlotButton(slotGrid, Slot.WEAPON, "Weapon");
        addSlotButton(slotGrid, Slot.BODY, "Body");
        addSlotButton(slotGrid, Slot.SHIELD, "Shield");
        addSlotButton(slotGrid, Slot.LEGS, "Legs");
        addSlotButton(slotGrid, Slot.GLOVES, "Hands");
        addSlotButton(slotGrid, Slot.BOOTS, "Feet");
        addSlotButton(slotGrid, Slot.RING, "Ring");
        addSlotButton(slotGrid, Slot.TWO_HANDED, "2H");

        topPanel.add(slotGrid);
        add(topPanel, BorderLayout.NORTH);

        // Results Panel
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ColorScheme.DARK_GRAY_COLOR);
        wrapper.add(resultsPanel, BorderLayout.NORTH);

        scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));

        add(scrollPane, BorderLayout.CENTER);
    }

    public void setOnSearchRequest(BiConsumer<Slot, CombatStyle> onSearchRequest) {
        this.onSearchRequest = onSearchRequest;
    }

    private void addSlotButton(JPanel panel, Slot slot, String label) {
        JToggleButton button = new JToggleButton(label);
        button.setFont(button.getFont().deriveFont(10f));
        button.setFocusPainted(false);
        button.addActionListener(e -> triggerSearch());
        button.putClientProperty("slot", slot);

        slotGroup.add(button);
        panel.add(button);

        if (slot == Slot.WEAPON) {
            button.setSelected(true);
        }
    }

    private void triggerSearch() {
        if (onSearchRequest == null)
            return;

        Slot selectedSlot = null;
        for (AbstractButton btn : java.util.Collections.list(slotGroup.getElements())) {
            if (btn.isSelected()) {
                selectedSlot = (Slot) btn.getClientProperty("slot");
                break;
            }
        }

        CombatStyle selectedStyle = (CombatStyle) styleSelector.getSelectedItem();

        if (selectedSlot != null && selectedStyle != null) {
            onSearchRequest.accept(selectedSlot, selectedStyle);
        }
    }

    public void showLoading() {
        SwingUtilities.invokeLater(() -> {
            resultsPanel.removeAll();
            resultsPanel.add(createCenteredLabel("Searching for upgrades..."));
            resultsPanel.revalidate();
            resultsPanel.repaint();
        });
    }

    public void displayUpgrades(String itemName, List<EquipmentItem> upgrades) {
        SwingUtilities.invokeLater(() -> {
            resultsPanel.removeAll();

            if (upgrades.isEmpty()) {
                resultsPanel.add(createCenteredLabel("No upgrades found."));
            } else {
                // resultsPanel.add(createHeaderLabel("Top Upgrades"));
                for (EquipmentItem upgrade : upgrades) {
                    resultsPanel.add(new BiSBox(upgrade, config, itemManager));
                    resultsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                }
            }
            resultsPanel.revalidate();
            resultsPanel.repaint();
        });
    }

    private JLabel createCenteredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        return label;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        return label;
    }
}
