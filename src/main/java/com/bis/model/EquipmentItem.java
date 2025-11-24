package com.bis.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class EquipmentItem {
    private int id;
    private String name;
    private Slot slot;
    private boolean isMembers;
    private boolean isTradeable;
    private int price;
    private String wikiUrl;
    private String imageUrl;

    // Stats
    private int attackStab;
    private int attackSlash;
    private int attackCrush;
    private int attackMagic;
    private int attackRanged;

    private int defenceStab;
    private int defenceSlash;
    private int defenceCrush;
    private int defenceMagic;
    private int defenceRanged;

    private int meleeStrength;
    private int rangedStrength;
    private int magicDamage;
    private int prayer;
    
    private int attackSpeed; // Ticks

    // Requirements (Skill Name -> Level)
    private Map<String, Integer> requirements;

    // Sources
    private List<ItemSource> sources;
}
