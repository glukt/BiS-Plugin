package com.bis;

import com.bis.model.CombatStyle;
import com.bis.model.EquipmentItem;
import com.bis.model.Slot;
import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Text;

import javax.inject.Inject;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import net.runelite.client.game.ItemManager;

@Slf4j
@PluginDescriptor(name = "Best in Slot", description = "A plugin to find the best in slot gear upgrades.", tags = {
        "bis", "upgrade", "finder", "gear", "best in slot" })
public class BiSPlugin extends Plugin {
    private static final String BIS_ACTION = "Find BiS";

    @Inject
    private Client client;

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private BiSConfig config;

    @Inject
    private ItemManager itemManager;

    @Inject
    private BiSManager bisManager;

    private BiSPanel panel;
    private NavigationButton navButton;
    private WikiScraper scraper;

    @Override
    protected void startUp() throws Exception {
        this.panel = new BiSPanel(config, itemManager);
        this.scraper = new WikiScraper();

        // Register callback for panel interactions
        panel.setOnSearchRequest(this::performSearch);

        new Thread(DataManager::loadData).start();

        BufferedImage icon = null;
        try {
            icon = ImageUtil.loadImageResource(getClass(), "/upgrade_icon.png");
        } catch (IllegalArgumentException e) {
            log.warn("BiS icon not found, plugin will load without it.");
        }

        if (icon != null) {
            navButton = NavigationButton.builder()
                    .tooltip("Best in Slot Finder")
                    .icon(icon)
                    .priority(5)
                    .panel(panel)
                    .build();
        } else {
            navButton = NavigationButton.builder()
                    .tooltip("Best in Slot Finder")
                    .priority(5)
                    .panel(panel)
                    .build();
        }

        clientToolbar.addNavigation(navButton);
    }

    @Override
    protected void shutDown() throws Exception {
        clientToolbar.removeNavigation(navButton);
    }

    @Subscribe
    public void onMenuEntryAdded(MenuEntryAdded event) {
        if (config.enablePlugin()) {
            if (event.getOption().equals("Wield") || event.getOption().equals("Wear")
                    || event.getOption().equals("Remove")) {
                client.createMenuEntry(-1)
                        .setOption(BIS_ACTION)
                        .setTarget(event.getTarget())
                        .setType(MenuAction.RUNELITE)
                        .setIdentifier(event.getIdentifier());
            }
        }
    }

    @Subscribe
    public void onMenuOptionClicked(MenuOptionClicked event) {
        if (event.getMenuOption().equals(BIS_ACTION)) {
            String itemName = event.getMenuTarget().replaceAll("<[^>]*>", "");

            // Find item to get slot
            EquipmentItem currentItem = DataManager.getEquipment().values().stream()
                    .filter(i -> i.getName().equalsIgnoreCase(itemName))
                    .findFirst()
                    .orElse(null);

            if (currentItem != null) {
                SwingUtilities.invokeLater(() -> {
                    clientToolbar.openPanel(navButton);
                    // TODO: Pre-select slot in panel if possible, for now just default search
                    performSearch(currentItem.getSlot(), CombatStyle.MELEE);
                });
            }
        }
    }

    private void performSearch(Slot slot, CombatStyle style) {
        SwingUtilities.invokeLater(() -> panel.showLoading());

        new Thread(() -> {
            List<EquipmentItem> upgrades = bisManager.getBiS(slot, style);

            // Fetch sources for upgrades
            for (EquipmentItem item : upgrades) {
                try {
                    // Only fetch if not already present (simple cache check)
                    if (item.getSources() == null || item.getSources().isEmpty()) {
                        item.setSources(scraper.scrapeSources(item.getName()).get());
                    }
                } catch (Exception e) {
                    log.error("Failed to scrape sources for " + item.getName(), e);
                }
            }

            panel.displayUpgrades(null, upgrades);
        }).start();
    }

    @Provides
    BiSConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(BiSConfig.class);
    }
}
