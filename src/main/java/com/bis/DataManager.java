
package com.bis;

import com.bis.model.EquipmentItem;
import com.bis.model.Slot;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.Data;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DataManager {

    private static Map<Integer, EquipmentItem> equipmentMap;
    // Monsters are loaded but not fully utilized yet in the new model structure
    // private static List<Monster> monsters; 

    public static void loadData() {
        Gson gson = new Gson();
        Type equipmentListType = new TypeToken<List<JsonEquipment>>() {}.getType();

        try (Reader reader = new InputStreamReader(DataManager.class.getResourceAsStream("/equipment.json"))) {
            List<JsonEquipment> jsonList = gson.fromJson(reader, equipmentListType);
            equipmentMap = new HashMap<>();
            
            for (JsonEquipment json : jsonList) {
                EquipmentItem item = mapToEquipmentItem(json);
                equipmentMap.put(item.getId(), item);
            }
        } catch (Exception e) {
            e.printStackTrace();
            equipmentMap = new HashMap<>(); // Prevent null pointer if load fails
        }
    }

    private static EquipmentItem mapToEquipmentItem(JsonEquipment json) {
        EquipmentItem item = new EquipmentItem();
        item.setId(json.id);
        item.setName(json.name);
        item.setSlot(Slot.fromName(json.slot));
        item.setImageUrl(json.image);
        item.setAttackSpeed(json.speed);
        
        // Map Stats
        if (json.offensive != null) {
            item.setAttackStab(json.offensive.stab);
            item.setAttackSlash(json.offensive.slash);
            item.setAttackCrush(json.offensive.crush);
            item.setAttackMagic(json.offensive.magic);
            item.setAttackRanged(json.offensive.ranged);
        }
        
        if (json.defensive != null) {
            item.setDefenceStab(json.defensive.stab);
            item.setDefenceSlash(json.defensive.slash);
            item.setDefenceCrush(json.defensive.crush);
            item.setDefenceMagic(json.defensive.magic);
            item.setDefenceRanged(json.defensive.ranged);
        }
        
        if (json.bonuses != null) {
            item.setMeleeStrength(json.bonuses.str);
            item.setRangedStrength(json.bonuses.ranged_str);
            item.setMagicDamage(json.bonuses.magic_str);
            item.setPrayer(json.bonuses.prayer);
        }

        // Initialize empty lists/maps
        item.setRequirements(new HashMap<>());
        item.setSources(new ArrayList<>());
        
        return item;
    }

    public static Map<Integer, EquipmentItem> getEquipment() {
        if (equipmentMap == null) {
            loadData();
        }
        return equipmentMap;
    }

    public static EquipmentItem getItem(int id) {
        if (equipmentMap == null) {
            loadData();
        }
        return equipmentMap.get(id);
    }

    // Intermediate DTO for JSON loading
    @Data
    private static class JsonEquipment {
        String name;
        int id;
        String slot;
        String image;
        int speed;
        Bonuses bonuses;
        Stats offensive;
        Stats defensive;
        
        @Data
        static class Bonuses {
            int str;
            int ranged_str;
            int magic_str;
            int prayer;
        }
        
        @Data
        static class Stats {
            int stab;
            int slash;
            int crush;
            int magic;
            int ranged;
        }
    }
}
