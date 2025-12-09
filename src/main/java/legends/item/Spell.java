package legends.item;

import legends.hero.Hero;
import legends.monster.Monster;

/**
 * Spell consumable used in battle to inflict damage and secondary debuffs.
 */
public class Spell extends Item {

    private SpellType spellType;
    private int damage;
    private int manaCost;
    private int debuffAmount;
    private String debuffAttribute;
    private int durability;
    private int maxDurability = 5;

    public Spell() {
        super();
        this.durability = maxDurability;
    }

    public Spell(String name, int price, int requiredLevel, String description,
                 SpellType spellType, int damage, int manaCost, int debuffAmount, String debuffAttribute) {
        super(name, price, requiredLevel, description);
        this.spellType = spellType;
        this.damage = damage;
        this.manaCost = manaCost;
        this.debuffAmount = debuffAmount;
        this.debuffAttribute = debuffAttribute;
        this.durability = maxDurability;
    }

    // Register the spell to a hero's spellbook or inventory.
    @Override
    public void applyTo(Hero hero) {
        if (hero != null) {
            hero.getInventory().addItem(this);
        }
    }

    // Cast the spell on a monster target.
    public void cast(Hero caster, Monster target) {
        if (caster != null) {
            caster.castSpell(this, target);
        }
    }

    public SpellType getSpellType() {
        return spellType;
    }

    public int getDamage() {
        return damage;
    }

    public int getManaCost() {
        return manaCost;
    }

    public int getDebuffAmount() {
        return debuffAmount;
    }

    public String getDebuffAttribute() {
        return debuffAttribute;
    }

    public int getDurability() {
        return durability;
    }

    public int getMaxDurability() {
        return maxDurability;
    }

    public void reduceDurability(int amount) {
        durability = Math.max(0, durability - amount);
    }

    public boolean isDepleted() {
        return durability <= 0;
    }

    public void resetDurability() {
        durability = maxDurability;
    }
}
