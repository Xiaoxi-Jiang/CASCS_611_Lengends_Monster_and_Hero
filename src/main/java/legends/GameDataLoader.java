package legends;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import legends.hero.Hero;
import legends.hero.Paladin;
import legends.hero.Sorcerer;
import legends.hero.Warrior;
import legends.item.Armor;
import legends.item.Potion;
import legends.item.Spell;
import legends.item.SpellType;
import legends.item.Weapon;
import legends.monster.Dragon;
import legends.monster.Exoskeleton;
import legends.monster.Monster;
import legends.monster.Spirit;

/**
 * Loads heroes, monsters, and items from text files under data/.
 * Each file uses whitespace-delimited columns and one entity per line.
 */
public class GameDataLoader {

    private static final String DATA_DIR = "data/";

    /**
     * Warriors: Name mana strength agility dexterity starting_money starting_experience
     */
    public List<Hero> loadWarriors() {
        return loadHeroes("Warriors.txt", Warrior::new);
    }

    /**
     * Sorcerers: Name mana strength agility dexterity starting_money starting_experience
     */
    public List<Hero> loadSorcerers() {
        return loadHeroes("Sorcerers.txt", Sorcerer::new);
    }

    /**
     * Paladins: Name mana strength agility dexterity starting_money starting_experience
     */
    public List<Hero> loadPaladins() {
        return loadHeroes("Paladins.txt", Paladin::new);
    }

    /**
     * Dragons: Name level damage defense dodgeChance
     */
    public List<Monster> loadDragons() {
        return loadMonsters("Dragons.txt", Dragon::new);
    }

    /**
     * Exoskeletons: Name level damage defense dodgeChance
     */
    public List<Monster> loadExoskeletons() {
        return loadMonsters("Exoskeletons.txt", Exoskeleton::new);
    }

    /**
     * Spirits: Name level damage defense dodgeChance
     */
    public List<Monster> loadSpirits() {
        return loadMonsters("Spirits.txt", Spirit::new);
    }

    /**
     * Weapons: Name cost requiredLevel damage handsRequired
     */
    public List<Weapon> loadWeapons() {
        return loadWeaponsInternal(resolveFile("Weapons.txt", "Weaponry.txt"));
    }

    /**
     * Armors: Name cost requiredLevel damageReduction
     */
    public List<Armor> loadArmors() {
        return loadArmorsInternal(resolveFile("Armors.txt", "Armory.txt"));
    }

    /**
     * Potions: Name cost requiredLevel attributeIncrease attributesAffected (Health/Mana/Strength/Agility/etc)
     */
    public List<Potion> loadPotions() {
        return loadPotionsInternal(new File(DATA_DIR + "Potions.txt"));
    }

    /**
     * Spells: Name cost requiredLevel damage manaCost (loaded from Spells.txt or split Fire/Ice/Lightning files)
     */
    public List<Spell> loadSpells() {
        List<Spell> spells = new ArrayList<>();
        File merged = resolveFile("Spells.txt");
        if (merged != null && merged.exists()) {
            spells.addAll(loadSpellsInternal(merged, SpellType.FIRE)); // default when type unknown
        } else {
            spells.addAll(loadSpellsInternal(new File(DATA_DIR + "FireSpells.txt"), SpellType.FIRE));
            spells.addAll(loadSpellsInternal(new File(DATA_DIR + "IceSpells.txt"), SpellType.ICE));
            spells.addAll(loadSpellsInternal(new File(DATA_DIR + "LightningSpells.txt"), SpellType.LIGHTNING));
        }
        return spells;
    }

    private List<Hero> loadHeroes(String fileName, HeroFactory factory) {
        List<Hero> heroes = new ArrayList<>();
        File file = new File(DATA_DIR + fileName);
        if (!file.exists()) {
            System.err.println("Missing hero file: " + file.getPath());
            return heroes;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 7) {
                    warn(fileName, lineNumber, "Expected 7 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int mana = Integer.parseInt(parts[1]);
                    int strength = Integer.parseInt(parts[2]);
                    int agility = Integer.parseInt(parts[3]);
                    int dexterity = Integer.parseInt(parts[4]);
                    int gold = Integer.parseInt(parts[5]);
                    int experience = Integer.parseInt(parts[6]);
                    heroes.add(factory.create(name, mana, strength, agility, dexterity, gold, experience));
                } catch (NumberFormatException nfe) {
                    warn(fileName, lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + fileName + ": " + ioe.getMessage());
        }
        return heroes;
    }

    private List<Monster> loadMonsters(String fileName, MonsterFactory factory) {
        List<Monster> monsters = new ArrayList<>();
        File file = new File(DATA_DIR + fileName);
        if (!file.exists()) {
            System.err.println("Missing monster file: " + file.getPath());
            return monsters;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 5) {
                    warn(fileName, lineNumber, "Expected 5 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int level = Integer.parseInt(parts[1]);
                    int damage = Integer.parseInt(parts[2]);
                    int defense = Integer.parseInt(parts[3]);
                    double dodge = Double.parseDouble(parts[4]);
                    monsters.add(factory.create(name, level, damage, defense, dodge));
                } catch (NumberFormatException nfe) {
                    warn(fileName, lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + fileName + ": " + ioe.getMessage());
        }
        return monsters;
    }

    private List<Weapon> loadWeaponsInternal(File file) {
        List<Weapon> weapons = new ArrayList<>();
        if (file == null || !file.exists()) {
            System.err.println("Missing weapon file.");
            return weapons;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 5) {
                    warn(file.getName(), lineNumber, "Expected 5 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int cost = Integer.parseInt(parts[1]);
                    int level = Integer.parseInt(parts[2]);
                    int damage = Integer.parseInt(parts[3]);
                    int hands = Integer.parseInt(parts[4]);
                    weapons.add(new Weapon(name, cost, level, "Loaded from data", damage, hands));
                } catch (NumberFormatException nfe) {
                    warn(file.getName(), lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + file.getName() + ": " + ioe.getMessage());
        }
        return weapons;
    }

    private List<Armor> loadArmorsInternal(File file) {
        List<Armor> armors = new ArrayList<>();
        if (file == null || !file.exists()) {
            System.err.println("Missing armor file.");
            return armors;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 4) {
                    warn(file.getName(), lineNumber, "Expected 4 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int cost = Integer.parseInt(parts[1]);
                    int level = Integer.parseInt(parts[2]);
                    int reduction = Integer.parseInt(parts[3]);
                    armors.add(new Armor(name, cost, level, "Loaded from data", reduction));
                } catch (NumberFormatException nfe) {
                    warn(file.getName(), lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + file.getName() + ": " + ioe.getMessage());
        }
        return armors;
    }

    private List<Potion> loadPotionsInternal(File file) {
        List<Potion> potions = new ArrayList<>();
        if (file == null || !file.exists()) {
            System.err.println("Missing potion file.");
            return potions;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 5) {
                    warn(file.getName(), lineNumber, "Expected 5 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int cost = Integer.parseInt(parts[1]);
                    int level = Integer.parseInt(parts[2]);
                    int increase = Integer.parseInt(parts[3]);
                    String attributes = parts[4];
                    Map<String, Integer> mods = parseAttributes(attributes, increase);
                    potions.add(new Potion(name, cost, level, "Loaded from data", mods));
                } catch (NumberFormatException nfe) {
                    warn(file.getName(), lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + file.getName() + ": " + ioe.getMessage());
        }
        return potions;
    }

    private List<Spell> loadSpellsInternal(File file, SpellType spellType) {
        List<Spell> spells = new ArrayList<>();
        if (file == null || !file.exists()) {
            return spells;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (shouldSkip(line)) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 5) {
                    warn(file.getName(), lineNumber, "Expected 5 columns but got " + parts.length);
                    continue;
                }
                try {
                    String name = parts[0];
                    int cost = Integer.parseInt(parts[1]);
                    int level = Integer.parseInt(parts[2]);
                    int damage = Integer.parseInt(parts[3]);
                    int manaCost = Integer.parseInt(parts[4]);
                    spells.add(new Spell(name, cost, level, "Loaded from data", spellType, damage, manaCost, 0, null));
                } catch (NumberFormatException nfe) {
                    warn(file.getName(), lineNumber, "Number format issue: " + nfe.getMessage());
                }
            }
        } catch (IOException ioe) {
            System.err.println("Failed to read " + file.getName() + ": " + ioe.getMessage());
        }
        return spells;
    }

    private File resolveFile(String primary, String... fallbacks) {
        File primaryFile = new File(DATA_DIR + primary);
        if (primaryFile.exists()) {
            return primaryFile;
        }
        for (String alt : fallbacks) {
            File candidate = new File(DATA_DIR + alt);
            if (candidate.exists()) {
                return candidate;
            }
        }
        return primaryFile;
    }

    private boolean shouldSkip(String line) {
        return line.isEmpty() || line.startsWith("//") || line.toLowerCase().contains("name/");
    }

    private void warn(String fileName, int lineNumber, String message) {
        System.err.println("Skipping " + fileName + " line " + lineNumber + ": " + message);
    }

    private Map<String, Integer> parseAttributes(String attributes, int increase) {
        Map<String, Integer> modifiers = new HashMap<>();
        String[] attrs = attributes.split("/");
        for (String attr : attrs) {
            String key = attr.trim();
            if (!key.isEmpty()) {
                modifiers.put(key, increase);
            }
        }
        return modifiers;
    }

    @FunctionalInterface
    private interface HeroFactory {
        Hero create(String name, int mana, int strength, int agility, int dexterity, int gold, int experience);
    }

    @FunctionalInterface
    private interface MonsterFactory {
        Monster create(String name, int level, int damage, int defense, double dodgeChance);
    }
}
