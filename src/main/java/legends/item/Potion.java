package legends.item;

import java.util.Map;
import legends.hero.Hero;

/**
 * Potion that temporarily or permanently boosts hero attributes.
 */
public class Potion extends Item {

    private Map<String, Integer> attributeModifiers;

    public Potion() {
        super();
    }

    public Potion(String name, int price, int requiredLevel, String description,
                  Map<String, Integer> attributeModifiers) {
        super(name, price, requiredLevel, description);
        this.attributeModifiers = attributeModifiers;
    }

    // Apply potion effects to a hero.
    @Override
    public void applyTo(Hero hero) {
        if (hero == null || attributeModifiers == null) {
            return;
        }
        for (Map.Entry<String, Integer> entry : attributeModifiers.entrySet()) {
            String key = entry.getKey().toLowerCase();
            int value = entry.getValue();
            if (key.contains("health")) {
                hero.addHealth(value);
            } else if (key.contains("mana")) {
                hero.addMana(value);
            } else if (key.contains("strength")) {
                hero.addStrength(value);
            } else if (key.contains("dexterity")) {
                hero.addDexterity(value);
            } else if (key.contains("agility")) {
                hero.addAgility(value);
            }
        }
    }

    // Consume this potion and update hero stats.
    public void consume(Hero hero) {
        applyTo(hero);
    }

    public Map<String, Integer> getAttributeModifiers() {
        return attributeModifiers;
    }
}
