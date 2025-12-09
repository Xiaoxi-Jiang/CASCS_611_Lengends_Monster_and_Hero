package legends.monster;

import legends.hero.Hero;

/**
 * Base monster type that can attack heroes and be scaled by level.
 */
public abstract class Monster {

    protected String name;
    protected int level;
    protected int health;
    protected int maxHealth;
    protected int baseDamage;
    protected int defense;
    protected double dodgeChance;
    // Baseline values from data file for proportional scaling.
    protected int templateLevel;
    protected int templateHealth;
    protected int templateBaseDamage;
    protected int templateDefense;

    protected Monster() {
    }

    protected Monster(String name, int level, int health, int baseDamage, int defense, double dodgeChance) {
        this.name = name;
        this.level = level;
        this.health = health;
        this.maxHealth = health;
        this.baseDamage = baseDamage;
        this.defense = defense;
        this.dodgeChance = dodgeChance;
        this.templateLevel = level;
        this.templateHealth = health;
        this.templateBaseDamage = baseDamage;
        this.templateDefense = defense;
    }

    // Execute a basic attack against a hero target.
    public void attack(Hero target) {
        if (target == null || isDefeated()) {
            return;
        }
        // Hero dodge based on agility.
        double heroDodge = Math.min(0.5, target.getAgility() * 0.002);
        if (Math.random() < heroDodge) {
            return;
        }
        int armorReduction = target.getEquippedArmor() != null ? target.getEquippedArmor().getDamageReduction() : 0;
        int damage = Math.max(0, baseDamage - armorReduction);
        target.takeDamage(damage);
    }

    // Reduce monster health by the provided damage.
    public void takeDamage(int amount) {
        int reduced = Math.max(0, amount - defense);
        health = Math.max(0, health - reduced);
    }

    public boolean isDefeated() {
        return health <= 0;
    }

    // Scale monster attributes to match hero party level.
    public void scaleToLevel(int heroLevel) {
        if (templateLevel <= 0) {
            templateLevel = level > 0 ? level : 1;
        }
        double factor = (double) heroLevel / (double) templateLevel;
        this.maxHealth = (int) Math.round(templateHealth * factor);
        this.health = this.maxHealth;
        this.baseDamage = (int) Math.round(templateBaseDamage * factor);
        this.defense = (int) Math.round(templateDefense * factor);
        // Scale dodge linearly with level factor, capped to a sensible range [0, 100].
        this.dodgeChance = Math.max(0, Math.min(100, dodgeChance * factor));
        this.level = heroLevel;
    }

    public void applyDebuff(String attribute, int amount) {
        if (attribute == null) {
            return;
        }
        String attr = attribute.toLowerCase();
        if (attr.contains("defense")) {
            defense = Math.max(0, defense - amount);
        } else if (attr.contains("damage")) {
            baseDamage = Math.max(0, baseDamage - amount);
        } else if (attr.contains("dodge")) {
            dodgeChance = Math.max(0, dodgeChance - amount);
        }
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    public int getDefense() {
        return defense;
    }

    public double getDodgeChance() {
        return dodgeChance;
    }
}
