
package com.bis.model;

import lombok.Data;
import java.util.List;

@Data
public class Monster {
    private int id;
    private String name;
    private String version;
    private String image;
    private int level;
    private int speed;
    private List<String> style;
    private int size;
    private String max_hit;
    private Skills skills;
    private Offensive offensive;
    private Defensive defensive;
    private List<String> attributes;
    private Immunities immunities;
    private Weakness weakness;

    @Data
    public static class Skills {
        private int atk;
        private int def;
        private int hp;
        private int magic;
        private int ranged;
        private int str;
    }

    @Data
    public static class Offensive {
        private int atk;
        private int magic;
        private int magic_str;
        private int ranged;
        private int ranged_str;
        private int str;
    }

    @Data
    public static class Defensive {
        private int flat_armour;
        private int crush;
        private int magic;
        private int heavy;
        private int standard;
        private int light;
        private int slash;
        private int stab;
    }

    @Data
    public static class Immunities {
        private String burn;
    }

    @Data
    public static class Weakness {
        private String element;
        private int severity;
    }
}
