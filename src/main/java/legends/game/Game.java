package legends.game;

import java.util.List;
import java.util.Random;
import legends.battle.BattleManager;
import legends.GameDataLoader;
import legends.hero.Hero;
import legends.market.Market;
import legends.monster.Monster;
import legends.state.GameState;
import legends.world.World;
import legends.world.TileType;

/**
 * Core game state container tying together heroes, world, markets, and battles.
 */
public class Game {

    private World world;
    private BattleManager battleManager;
    private Market worldMarket;
    private List<Hero> heroes;
    private List<Monster> monsters;
    private boolean running;
    private transient java.util.Scanner scanner;
    private GameDataLoader dataLoader;
    private List<Monster> monsterTemplates;
    private Random random;
    private GameState state = GameState.EXPLORE;

    public Game(World world, Market worldMarket, List<Hero> heroes) {
        this.worldMarket = worldMarket;
        this.world = world != null ? world : new World(new legends.world.GameMap(10, 10), worldMarket);
        this.heroes = heroes != null ? heroes : new java.util.ArrayList<Hero>();
        this.monsters = new java.util.ArrayList<>();
        this.battleManager = new BattleManager(this.world);
        this.running = false;
        this.world.initialize(this.heroes);
        this.dataLoader = new GameDataLoader();
        this.monsterTemplates = new java.util.ArrayList<>();
        this.random = new Random();
        loadMonsterTemplates();
    }

    // Start the game loop and initialize subsystems.
    public void start() {
        this.running = true;
        this.state = GameState.EXPLORE;
        renderMap();
    }

    // Enter the shared market for buying and selling.
    public boolean enterMarket(java.util.Scanner scanner) {
        this.state = GameState.MARKET;
        if (world == null || world.getHeroTile() == null || world.getHeroTile().getType() != TileType.MARKET) {
            System.out.println("You must be on a market tile to enter the market.");
            this.state = GameState.EXPLORE;
            return false;
        }
        if (worldMarket == null) {
            System.out.println("No market is available.");
            this.state = GameState.EXPLORE;
            return false;
        }
        if (heroes == null || heroes.isEmpty()) {
            System.out.println("No heroes available to shop.");
            this.state = GameState.EXPLORE;
            return false;
        }
        System.out.println("Choose a hero to enter the market:");
        for (int i = 0; i < heroes.size(); i++) {
            Hero h = heroes.get(i);
            System.out.println((i + 1) + ") " + h.getName() + " (Gold: " + h.getGold() + ", Level: " + h.getLevel() + ")");
        }
        System.out.print("Enter number (or 0 to cancel): ");
        String input = scanner.nextLine().trim();
        int idx;
        try {
            idx = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return false;
        }
        if (idx <= 0 || idx > heroes.size()) {
            this.state = GameState.EXPLORE;
            return false;
        }
        Hero selected = heroes.get(idx - 1);
        worldMarket.openForHero(selected, scanner);
        this.state = GameState.EXPLORE;
        return true;
    }

    // Shut down the game and persist state if needed.
    public void endGame() {
        this.running = false;
    }

    // Move the party according to input (W/A/S/D).
    public boolean moveParty(char command) {
        if (world == null) {
            return false;
        }
        int deltaRow = 0;
        int deltaColumn = 0;
        switch (Character.toUpperCase(command)) {
            case 'W':
                deltaRow = -1;
                break;
            case 'S':
                deltaRow = 1;
                break;
            case 'A':
                deltaColumn = -1;
                break;
            case 'D':
                deltaColumn = 1;
                break;
            default:
                return false;
        }
        world.moveHeroes(deltaRow, deltaColumn);
        renderMap();
        TileType newTileType = world.getHeroTile() != null ? world.getHeroTile().getType() : null;
        if (newTileType == TileType.MARKET) {
            System.out.println("You have arrived at a market. Press 'M' to enter the market menu.");
        }
        maybeTriggerBattle();
        return true;
    }

    // Print the current world map to the console.
    public void renderMap() {
        if (world != null) {
            world.printMap();
        }
    }

    // Trigger a potential battle when on a common tile.
    public void maybeTriggerBattle() {
        if (world == null) {
            return;
        }
        TileType type = world.getHeroTile() != null ? world.getHeroTile().getType() : null;
        if (type == TileType.COMMON && !world.isStartingTile(world.getPartyRow(), world.getPartyColumn())) {
            double chance = Math.random();
            if (chance < 0.2) { // 20% encounter rate
                List<Monster> spawned = spawnMonstersForHeroes();
                if (!spawned.isEmpty()) {
                    battleManager.setScanner(scanner);
                    battleManager.setGame(this);
                    battleManager.initiateBattle(heroes, spawned);
                    if (allHeroesFainted()) {
                        System.out.println("All heroes have fallen. Game Over.");
                        endGame();
                    }
                }
            }
        }
    }

    private List<Monster> spawnMonstersForHeroes() {
        List<Monster> spawned = new java.util.ArrayList<>();
        if (heroes == null || heroes.isEmpty()) {
            return spawned;
        }
        int highestLevel = heroes.stream().mapToInt(Hero::getLevel).max().orElse(1);
        for (int i = 0; i < heroes.size(); i++) {
            spawned.add(createMonster(highestLevel, i));
        }
        return spawned;
    }

    private Monster createMonster(int level, int index) {
        if (monsterTemplates.isEmpty()) {
            loadMonsterTemplates();
        }
        Monster template = monsterTemplates.get(random.nextInt(monsterTemplates.size()));
        return instantiateMonsterFromTemplate(template, level);
    }

    private void loadMonsterTemplates() {
        monsterTemplates.clear();
        if (dataLoader != null) {
            monsterTemplates.addAll(dataLoader.loadDragons());
            monsterTemplates.addAll(dataLoader.loadExoskeletons());
            monsterTemplates.addAll(dataLoader.loadSpirits());
        }
        if (monsterTemplates.isEmpty()) {
            // Fallback if data files failed to load.
            monsterTemplates.add(new legends.monster.Dragon("DefaultDragon", 1, 20, 5, 10));
            monsterTemplates.add(new legends.monster.Exoskeleton("DefaultExo", 1, 18, 7, 10));
            monsterTemplates.add(new legends.monster.Spirit("DefaultSpirit", 1, 16, 4, 10));
        }
    }

    private Monster instantiateMonsterFromTemplate(Monster template, int level) {
        Monster monster;
        if (template instanceof legends.monster.Dragon) {
            monster = new legends.monster.Dragon(template.getName(), template.getLevel(), template.getBaseDamage(), template.getDefense(), template.getDodgeChance());
        } else if (template instanceof legends.monster.Exoskeleton) {
            monster = new legends.monster.Exoskeleton(template.getName(), template.getLevel(), template.getBaseDamage(), template.getDefense(), template.getDodgeChance());
        } else if (template instanceof legends.monster.Spirit) {
            monster = new legends.monster.Spirit(template.getName(), template.getLevel(), template.getBaseDamage(), template.getDefense(), template.getDodgeChance());
        } else {
            monster = template;
        }
        monster.scaleToLevel(level);
        return monster;
    }

    public World getWorld() {
        return world;
    }

    public BattleManager getBattleManager() {
        return battleManager;
    }

    public Market getWorldMarket() {
        return worldMarket;
    }

    public List<Hero> getHeroes() {
        return heroes;
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    public boolean isRunning() {
        return running;
    }

    public void setScanner(java.util.Scanner scanner) {
        this.scanner = scanner;
        if (battleManager != null) {
            battleManager.setScanner(scanner);
        }
    }

    // Change equipment outside of battle/market.
    public void changeEquipment(java.util.Scanner sc) {
        if (isBattleActive()) {
            System.out.println("Cannot change equipment during battle.");
            return;
        }
        Hero hero = chooseHero(sc);
        if (hero == null) {
            return;
        }
        System.out.println("[W] Weapons  [A] Armors  [X] Cancel");
        String input = sc.nextLine().trim().toUpperCase();
        if (input.startsWith("W")) {
            List<legends.item.Weapon> weapons = hero.getInventory().getWeapons();
            if (weapons.isEmpty()) {
                System.out.println("No weapons available.");
                return;
            }
            for (int i = 0; i < weapons.size(); i++) {
                legends.item.Weapon w = weapons.get(i);
                System.out.println((i + 1) + ") " + w.getName() + " DMG " + w.getDamage() + " Hands " + w.getHandsRequired());
            }
            System.out.print("Choose weapon (or 0 to cancel): ");
            int idx = parseChoice(sc.nextLine(), weapons.size());
            if (idx >= 0) {
                legends.item.Weapon weapon = weapons.get(idx);
                hero.equipWeapon(weapon);
                System.out.println(hero.getName() + " equips " + weapon.getName() + ".");
            }
        } else if (input.startsWith("A")) {
            List<legends.item.Armor> armors = hero.getInventory().getArmors();
            if (armors.isEmpty()) {
                System.out.println("No armors available.");
                return;
            }
            for (int i = 0; i < armors.size(); i++) {
                legends.item.Armor a = armors.get(i);
                System.out.println((i + 1) + ") " + a.getName() + " Reduction " + a.getDamageReduction());
            }
            System.out.print("Choose armor (or 0 to cancel): ");
            int idx = parseChoice(sc.nextLine(), armors.size());
            if (idx >= 0) {
                legends.item.Armor armor = armors.get(idx);
                hero.equipArmor(armor);
                System.out.println(hero.getName() + " equips " + armor.getName() + ".");
            }
        }
    }

    // Use a potion outside of battle/market.
    public void usePotion(java.util.Scanner sc) {
        if (isBattleActive()) {
            System.out.println("Cannot use potions during battle via this command.");
            return;
        }
        Hero hero = chooseHero(sc);
        if (hero == null) {
            return;
        }
        List<legends.item.Potion> potions = hero.getInventory().getPotions();
        if (potions.isEmpty()) {
            System.out.println("No potions available.");
            return;
        }
        for (int i = 0; i < potions.size(); i++) {
            legends.item.Potion p = potions.get(i);
            System.out.println((i + 1) + ") " + p.getName() + " " + p.getAttributeModifiers());
        }
        System.out.print("Choose potion (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), potions.size());
        if (idx >= 0) {
            legends.item.Potion potion = potions.get(idx);
            hero.usePotion(potion);
            hero.getInventory().removeItem(potion);
            System.out.println(hero.getName() + " uses " + potion.getName() + ".");
            if (world != null && world.getSharedMarket() != null) {
                world.getSharedMarket().restockPotion(potion);
            }
        }
    }

    private Hero chooseHero(java.util.Scanner sc) {
        if (heroes == null || heroes.isEmpty()) {
            System.out.println("No heroes available.");
            return null;
        }
        for (int i = 0; i < heroes.size(); i++) {
            Hero h = heroes.get(i);
            System.out.println((i + 1) + ") " + h.getName() + " HP " + h.getHealth() + "/" + h.getMaxHealth() + " MP " + h.getMana() + "/" + h.getMaxMana());
        }
        System.out.print("Choose hero (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), heroes.size());
        if (idx < 0) {
            return null;
        }
        return heroes.get(idx);
    }

    private int parseChoice(String input, int size) {
        try {
            int choice = Integer.parseInt(input.trim());
            if (choice == 0) {
                return -1;
            }
            choice -= 1;
            if (choice < 0 || choice >= size) {
                System.out.println("Invalid selection.");
                return -1;
            }
            return choice;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return -1;
        }
    }

    public boolean isBattleActive() {
        return battleManager != null && battleManager.getCurrentBattle() != null && battleManager.getCurrentBattle().isActive();
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    private boolean allHeroesFainted() {
        return heroes == null || heroes.stream().noneMatch(h -> h != null && !h.isFainted());
    }

    // Show brief hero info.
    public void showHeroInfo() {
        if (heroes == null || heroes.isEmpty()) {
            System.out.println("No heroes selected.");
            return;
        }
        for (Hero h : heroes) {
            System.out.println(h.getName() + " | Lv " + h.getLevel() + " | HP " + h.getHealth() + "/" + h.getMaxHealth()
                    + " | MP " + h.getMana() + "/" + h.getMaxMana()
                    + " | STR " + h.getStrength() + " | DEX " + h.getDexterity() + " | AGI " + h.getAgility()
                    + " | Gold " + h.getGold());
        }
    }

    // Show hero inventories.
    public void showInventory() {
        if (heroes == null || heroes.isEmpty()) {
            System.out.println("No heroes selected.");
            return;
        }
        for (Hero h : heroes) {
            System.out.println("\nInventory for " + h.getName() + ":");
            System.out.println(" Weapons: " + h.getInventory().getWeapons().size());
            System.out.println(" Armors: " + h.getInventory().getArmors().size());
            System.out.println(" Potions: " + h.getInventory().getPotions().size());
            System.out.println(" Spells: " + h.getInventory().getSpells().size());
        }
    }

    // Show current battle info if any.
    public void showBattleInfo() {
        if (battleManager == null || battleManager.getCurrentBattle() == null) {
            System.out.println("No active battle.");
            return;
        }
        System.out.println("Current battle status:");
        battleManager.getCurrentBattle().getHeroes().forEach(h -> {
            System.out.println(" Hero " + h.getName() + " HP " + h.getHealth() + "/" + h.getMaxHealth() + " MP " + h.getMana() + "/" + h.getMaxMana());
        });
        battleManager.getCurrentBattle().getMonsters().forEach(m -> {
            System.out.println(" Monster " + m.getName() + " HP " + m.getHealth() + "/" + m.getMaxHealth());
        });
    }

    public void showHelp() {
        System.out.println("Commands:");
        System.out.println(" W/A/S/D - move");
        System.out.println(" M - enter market (only on market tile)");
        System.out.println(" I - hero info");
        System.out.println(" B - battle info (if in battle)");
        System.out.println(" V - inventory overview");
        System.out.println(" E - change equipment (out of battle)");
        System.out.println(" U - use potion (out of battle)");
        System.out.println(" P - print map");
        System.out.println(" H - help");
        System.out.println(" Q - quit");
    }
}
