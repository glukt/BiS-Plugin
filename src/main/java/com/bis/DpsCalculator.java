package com.bis;

import com.bis.model.CombatStyle;
import com.bis.model.EquipmentItem;

public class DpsCalculator {

    /**
     * Calculates a score for an item based on the combat style.
     * This is a simplified DPS score, focusing on Strength/Damage bonuses as they are most impactful.
     */
    public static double calculateScore(EquipmentItem item, CombatStyle style) {
        switch (style) {
            case MELEE:
                // Melee Strength is heavily weighted (approx 4x more than attack bonus in DPS terms)
                return item.getMeleeStrength() * 4.0 + 
                       item.getAttackSlash() + 
                       item.getAttackCrush() + 
                       item.getAttackStab();
            case RANGED:
                // Ranged Strength is king
                return item.getRangedStrength() * 4.0 + item.getAttackRanged();
            case MAGIC:
                // Magic Damage % is king, but often low numbers (e.g. 2-10). 
                // Magic Attack is less important but still relevant.
                // Assuming Magic Damage is stored as integer % (e.g. 10 for 10%)
                return item.getMagicDamage() * 10.0 + item.getAttackMagic();
            default:
                return 0;
        }
    }
}
