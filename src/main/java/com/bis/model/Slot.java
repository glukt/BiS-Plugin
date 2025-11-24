package com.bis.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Slot {
    HEAD("Head"),
    CAPE("Cape"),
    AMULET("Neck"),
    AMMO("Ammo"),
    WEAPON("Weapon"),
    BODY("Body"),
    SHIELD("Shield"),
    LEGS("Legs"),
    GLOVES("Hands"),
    BOOTS("Feet"),
    RING("Ring"),
    TWO_HANDED("2h");

    private final String name;

    public static Slot fromName(String name) {
        for (Slot slot : values()) {
            if (slot.name.equalsIgnoreCase(name) || slot.name().equalsIgnoreCase(name)) {
                return slot;
            }
        }
        return null;
    }
}
