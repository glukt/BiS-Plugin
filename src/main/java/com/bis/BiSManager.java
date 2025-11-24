package com.bis;

import com.bis.model.CombatStyle;
import com.bis.model.EquipmentItem;
import com.bis.model.Slot;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Skill;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class BiSManager {

    private final Client client;

    @Inject
    public BiSManager(Client client) {
        this.client = client;
    }

    public List<EquipmentItem> getBiS(Slot slot, CombatStyle style) {
        return DataManager.getEquipment().values().stream()
                .filter(item -> item.getSlot() == slot)
                .filter(this::meetsRequirements)
                .sorted(getComparator(style))
                .limit(10) // Top 10
                .collect(Collectors.toList());
    }

    private boolean meetsRequirements(EquipmentItem item) {
        if (client == null)
            return true; // Fallback for testing or if client not ready

        Map<String, Integer> reqs = item.getRequirements();
        if (reqs == null || reqs.isEmpty())
            return true;

        for (Map.Entry<String, Integer> entry : reqs.entrySet()) {
            String skillName = entry.getKey();
            int level = entry.getValue();

            try {
                Skill skill = Skill.valueOf(skillName.toUpperCase());
                if (client.getRealSkillLevel(skill) < level) {
                    return false;
                }
            } catch (IllegalArgumentException e) {
                log.warn("Unknown skill requirement: " + skillName);
            }
        }
        return true;
    }

    private Comparator<EquipmentItem> getComparator(CombatStyle style) {
        return Comparator.comparingDouble((EquipmentItem item) -> DpsCalculator.calculateScore(item, style))
                .reversed();
    }
}
