package legends.hero;

import legends.inventory.Inventory;
import legends.item.Armor;
import legends.item.Potion;
import legends.item.Spell;
import legends.item.Weapon;
import legends.monster.Monster;

/**
 * Base hero type defining shared stats, equipment, and combat actions.
 * Methods are stubs so subclasses can supply class-specific behavior.
 */
public abstract class Hero {

    protected String name;
    protected int level;
    protected int experience;
    protected int gold;
    protected int health;
    protected int maxHealth;
    protected int mana;
    protected int maxMana;
    protected int strength;
    protected int dexterity;
    protected int agility;
    protected Inventory inventory;
    protected Weapon equippedWeapon;
    protected Armor equippedArmor;

    protected Hero() {
        this.inventory = new Inventory();
    }

    protected Hero(String name, int level, int gold, int health, int mana,
                   int strength, int dexterity, int agility) {
        this.name = name;
        this.level = level;
        this.gold = gold;
        this.health = health;
        this.maxHealth = health;
        this.mana = mana;
        this.maxMana = mana;
        this.strength = strength;
        this.dexterity = dexterity;
        this.agility = agility;
        this.experience = 0;
        this.inventory = new Inventory();
    }

    protected Hero(String name, int level, int experience, int gold, int health, int mana,
                   int strength, int dexterity, int agility) {
        this.name = name;
        this.level = level;
        this.experience = experience;
        this.gold = gold;
        this.health = health;
        this.maxHealth = health;
        this.mana = mana;
        this.maxMana = mana;
        this.strength = strength;
        this.dexterity = dexterity;
        this.agility = agility;
        this.inventory = new Inventory();
    }

    // Execute a basic attack against a monster using current weapon.
    public void attack(Monster target) {
        if (target == null || isFainted()) {
            return;
        }
        int damage = strength;
        if (equippedWeapon != null) {
            damage += equippedWeapon.getDamage();
        }
        target.takeDamage(damage);
    }

    // Cast a spell on the target monster, consuming mana as needed.
    public void castSpell(Spell spell, Monster target) {
        if (spell == null || target == null || isFainted()) {
            return;
        }
        if (mana < spell.getManaCost()) {
            return;
        }
        mana -= spell.getManaCost();
        int damage = spell.getDamage() + dexterity;
        target.takeDamage(damage);
        if (spell.getDebuffAttribute() != null && spell.getDebuffAmount() > 0) {
            target.applyDebuff(spell.getDebuffAttribute(), spell.getDebuffAmount());
        }
    }

    // Consume a potion and apply its attribute changes.
    public void usePotion(Potion potion) {
        if (potion == null || isFainted()) {
            return;
        }
        potion.applyTo(this);
    }

    // Equip a weapon if the hero meets the requirements.
    public void equipWeapon(Weapon weapon) {
        if (weapon == null) {
            return;
        }
        if (level >= weapon.getRequiredLevel()) {
            this.equippedWeapon = weapon;
        }
    }

    // Equip armor if the hero meets the requirements.
    public void equipArmor(Armor armor) {
        if (armor == null) {
            return;
        }
        if (level >= armor.getRequiredLevel()) {
            this.equippedArmor = armor;
        }
    }

    // Apply experience gain and check for level ups.
    public void gainExperience(int gainedExperience) {
        experience += gainedExperience;
        while (experience >= level * 10) {
            experience -= level * 10;
            levelUp();
        }
    }

    // Add gold to the hero's purse.
    public void receiveGold(int amount) {
        gold += amount;
    }

    // Spend gold on purchases or fees.
    public void spendGold(int amount) {
        gold = Math.max(0, gold - amount);
    }

    // Reduce health after receiving damage (armor only counts if not broken).
    public void takeDamage(int amount) {
        int reduction = 0;
        if (equippedArmor != null && !equippedArmor.isBroken()) {
            reduction = equippedArmor.getDamageReduction();
        }
        int finalDamage = Math.max(0, amount - reduction);
        health = Math.max(0, health - finalDamage);
    }

    // Increase hero attributes when leveling up.
    public void levelUp() {
        level += 1;
        maxHealth = (int) Math.round(maxHealth * 1.1);
        maxMana = (int) Math.round(maxMana * 1.1);
        strength = (int) Math.round(strength * 1.1);
        dexterity = (int) Math.round(dexterity * 1.1);
        agility = (int) Math.round(agility * 1.1);
        health = maxHealth;
        mana = maxMana;
    }

    public boolean isFainted() {
        return health <= 0;
    }

    // Restore short-term stats before a new encounter.
    public void resetForNewBattle() {
        this.health = maxHealth;
        this.mana = maxMana;
        if (equippedArmor != null) {
            equippedArmor = equippedArmor;
        }
        if (equippedWeapon != null) {
            equippedWeapon = equippedWeapon;
        }
    }

    public void regenerate() {
        if (!isFainted()) {
            health = Math.min(maxHealth, health + (int) Math.ceil(maxHealth * 0.1));
            mana = Math.min(maxMana, mana + (int) Math.ceil(maxMana * 0.1));
        }
    }

    public void addHealth(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public void addMana(int amount) {
        mana = Math.min(maxMana, mana + amount);
    }

    public void addStrength(int amount) {
        strength += amount;
    }

    public void addDexterity(int amount) {
        dexterity += amount;
    }

    public void addAgility(int amount) {
        agility += amount;
    }

    public void reviveAtHalf() {
        health = maxHealth / 2;
        mana = maxMana / 2;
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

    public int getMana() {
        return mana;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getStrength() {
        return strength;
    }

    public int getDexterity() {
        return dexterity;
    }

    public int getAgility() {
        return agility;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    public Armor getEquippedArmor() {
        return equippedArmor;
    }

    public int getGold() {
        return gold;
    }
}
