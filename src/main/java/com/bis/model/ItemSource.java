package com.bis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class ItemSource {
    private String type; // "DROP", "SHOP", "CRAFTING", "OTHER"

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MonsterDrop extends ItemSource {
        private String monsterName;
        private int combatLevel;
        private String rarity; // e.g. "1/128"
        private double rarityValue; // e.g. 0.0078
        private String quantity;
        private String wikiUrl;

        {
            setType("DROP");
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ShopSource extends ItemSource {
        private String shopName;
        private String location;
        private int price;
        private int stock;
        private String wikiUrl;

        {
            setType("SHOP");
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CraftingSource extends ItemSource {
        private String skill;
        private int level;
        private String materials;
        private String wikiUrl;

        {
            setType("CRAFTING");
        }
    }
}
