package legends.game;

import java.util.List;
import java.util.Scanner;

import legends.GameDataLoader;
import legends.battle.BattleManager;
import legends.hero.Hero;
import legends.item.Item;
import legends.market.Market;
import legends.world.GameMap;
import legends.world.World;

/**
 * Coordinates user interactions, game loop progression, and state transitions.
 */
public class GameController {

    private Game game;

    public GameController(Game game) {
        this.game = game;
    }

    // Initialize controller with core world references.
    public void init(World world, Market market, BattleManager battleManager) {
        if (this.game == null) {
            this.game = new Game(world, market, new java.util.ArrayList<legends.hero.Hero>());
        }
    }

    // Main loop handling input and state updates.
    public void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            printWelcomeAndRules();
            setupGame(scanner);
            game.setScanner(scanner);
            game.start();
            java.util.Map<Character, legends.command.Command> commands = buildCommands();
            boolean running = true;
            while (running && game.isRunning()) {
                System.out.print("Command (H for help): ");
                String line = scanner.nextLine();
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                char cmd = Character.toUpperCase(line.trim().charAt(0));
                legends.command.Command command = commands.get(cmd);
                if (command != null) {
                    command.execute(this, scanner, cmd);
                    if (cmd == 'Q') {
                        running = false;
                    }
                } else {
                    System.out.println("Unknown command.");
                }
            }
        }
    }

    private void printWelcomeAndRules() {
        System.out.println("==========================================");
        System.out.println(" Welcome to Legends: Monsters and Heroes!");
        System.out.println("==========================================");
        System.out.println("Rules / Commands:");
        System.out.println(" - Start: choose 1–3 heroes (class then specific hero, no duplicates).");
        System.out.println(" - Map: W/A/S/D move. COMMON may trigger battles (start tile safe), MARKET to shop, INACCESSIBLE blocked.");
        System.out.println(" - Market: on MARKET press M to buy/sell (potions stock = party size, others = 1).");
        System.out.println(" - Info: I hero info, V inventory summary, B battle info, P map, H help, Q quit.");
        System.out.println(" - Outside battle: E change weapon/armor, U use potion.");
        System.out.println(" - Battles: turn-based. After each hero acts, a random monster acts; living heroes regen 10% HP/MP at round end.");
        System.out.println(" - Attacks: modes fists/single/heavy(1H)/dual(2×1H); weapons/armor/spells have durability.");
        System.out.println(" - Crits: hero basic attacks have 10% critical (insta-kill) highlighted.");
        System.out.println();
    }

    private void setupGame(Scanner scanner) {
        GameDataLoader loader = new GameDataLoader();
        List<Hero> heroes = selectHeroes(loader, scanner);
        Market market = buildMarket(loader, heroes.size());
        World world = new World(new GameMap(10, 10), market);
        this.game = new Game(world, market, heroes);
    }

    private Market buildMarket(GameDataLoader loader, int heroCount) {
        List<Item> stock = new java.util.ArrayList<>();
        stock.addAll(loader.loadWeapons());
        stock.addAll(loader.loadArmors());
        stock.addAll(loader.loadPotions());
        stock.addAll(loader.loadSpells());
        return new Market(stock, heroCount);
    }

    private List<Hero> selectHeroes(GameDataLoader loader, Scanner scanner) {
        List<Hero> chosen = new java.util.ArrayList<>();
        List<Hero> warriors = loader.loadWarriors();
        List<Hero> sorcerers = loader.loadSorcerers();
        List<Hero> paladins = loader.loadPaladins();
        java.util.Set<String> picked = new java.util.HashSet<>();
        while (chosen.size() < 3) {
            System.out.println("\nSelect hero class (1 Warrior, 2 Sorcerer, 3 Paladin, 0 finish). Chosen: " + chosen.size());
            String cls = scanner.nextLine().trim();
            if (cls.equals("0")) {
                if (!chosen.isEmpty()) {
                    break;
                }
                System.out.println("You must choose at least one hero.");
                continue;
            }
            List<Hero> pool = null;
            switch (cls) {
                case "1":
                    pool = warriors;
                    System.out.println("Warriors:");
                    break;
                case "2":
                    pool = sorcerers;
                    System.out.println("Sorcerers:");
                    break;
                case "3":
                    pool = paladins;
                    System.out.println("Paladins:");
                    break;
                default:
                    System.out.println("Invalid class selection.");
                    continue;
            }
            printHeroesTable(pool);
            System.out.print("Choose a hero number (or 0 to cancel): ");
            String input = scanner.nextLine().trim();
            int idx;
            try {
                idx = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
                continue;
            }
            if (idx == 0) {
                continue;
            }
            if (idx < 1 || idx > pool.size()) {
                System.out.println("Invalid hero number.");
                continue;
            }
            Hero pickedHero = pool.get(idx - 1);
            if (picked.contains(pickedHero.getName())) {
                System.out.println("Hero already selected, choose another.");
                continue;
            }
            picked.add(pickedHero.getName());
            chosen.add(pickedHero);
        }
        return chosen;
    }

    private void printHeroesTable(List<Hero> heroes) {
        System.out.printf("%-3s %-18s %-5s %-5s %-5s %-5s %-6s %-6s%n", "#", "Name", "Lv", "Mana", "Str", "Dex", "Agi", "Gold");
        for (int i = 0; i < heroes.size(); i++) {
            Hero h = heroes.get(i);
            System.out.printf("%-3d %-18s %-5d %-5d %-5d %-5d %-6d %-6d%n",
                    (i + 1), h.getName(), h.getLevel(), h.getMana(), h.getStrength(), h.getDexterity(), h.getAgility(), h.getGold());
        }
    }

    // Command registry using a simple Command pattern.
    private java.util.Map<Character, legends.command.Command> buildCommands() {
        java.util.Map<Character, legends.command.Command> map = new java.util.HashMap<>();
        map.put('W', (c, s, ch) -> game.moveParty('W'));
        map.put('A', (c, s, ch) -> game.moveParty('A'));
        map.put('S', (c, s, ch) -> game.moveParty('S'));
        map.put('D', (c, s, ch) -> game.moveParty('D'));
        map.put('M', (c, s, ch) -> game.enterMarket(s));
        map.put('E', (c, s, ch) -> game.changeEquipment(s));
        map.put('U', (c, s, ch) -> game.usePotion(s));
        map.put('I', (c, s, ch) -> game.showHeroInfo());
        map.put('V', (c, s, ch) -> game.showInventory());
        map.put('B', (c, s, ch) -> game.showBattleInfo());
        map.put('P', (c, s, ch) -> game.renderMap());
        map.put('H', (c, s, ch) -> game.showHelp());
        map.put('Q', (c, s, ch) -> game.endGame());
        return map;
    }
}
