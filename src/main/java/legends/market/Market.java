package legends.market;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import legends.hero.Hero;
import legends.item.Armor;
import legends.item.Item;
import legends.item.Potion;
import legends.item.Spell;
import legends.item.Weapon;

/**
 * Trading post where heroes can buy and sell items.
 * Includes simple stock counts (potions stocked per hero, others 1) and restock hooks.
 */
public class Market {

    private List<Item> stock;
    private Map<String, Integer> stockCounts = new HashMap<>();
    private Map<String, Integer> maxStock = new HashMap<>();
    private int heroCount;

    public Market(List<Item> initialStock) {
        this(initialStock, 1);
    }

    public Market(List<Item> initialStock, int heroCount) {
        this.stock = initialStock != null ? initialStock : new ArrayList<Item>();
        this.heroCount = Math.max(1, heroCount);
        initializeStockCounts();
    }

    public List<Item> getStock() {
        return stock;
    }

    // Process purchase of an item by a hero.
    public void buy(Hero hero, Item item) {
        if (hero == null || item == null || !stock.contains(item)) {
            return;
        }
        String key = item.getName();
        if (stockCounts.getOrDefault(key, 0) <= 0) {
            System.out.println("Item is out of stock.");
            return;
        }
        if (hero.getLevel() < item.getRequiredLevel()) {
            System.out.println("Level too low for this item.");
            return;
        }
        if (hero.getGold() < item.getPrice()) {
            System.out.println("Not enough gold.");
            return;
        }
        hero.spendGold(item.getPrice());
        hero.getInventory().addItem(item);
        stockCounts.put(key, stockCounts.get(key) - 1);
        System.out.println(hero.getName() + " bought " + item.getName());
    }

    // Process selling an item back to the market.
    public void sell(Hero hero, Item item) {
        if (hero == null || item == null) {
            return;
        }
        if (!hero.getInventory().hasItem(item)) {
            System.out.println("Item not in inventory.");
            return;
        }
        int payout = item.getPrice() / 2;
        hero.receiveGold(payout);
        hero.getInventory().removeItem(item);
        String key = item.getName();
        int max = maxStock.getOrDefault(key, 1);
        int current = stockCounts.getOrDefault(key, 0);
        stockCounts.put(key, Math.min(max, current + 1));
        System.out.println(hero.getName() + " sold " + item.getName() + " for " + payout + " gold.");
    }

    // Add new item to the market's stock list.
    public void restock(Item item) {
        if (item != null) {
            String key = item.getName();
            int max = maxStock.getOrDefault(key, 1);
            int current = stockCounts.getOrDefault(key, 0);
            stockCounts.put(key, Math.min(max, current + 1));
        }
    }

    public boolean hasItem(Item item) {
        return stock != null && stock.contains(item) && stockCounts.getOrDefault(item.getName(), 0) > 0;
    }

    // Interactive menu for a single hero to buy/sell.
    public void openForHero(Hero hero, Scanner scanner) {
        if (hero == null || scanner == null) {
            return;
        }
        boolean inMarket = true;
        while (inMarket) {
            System.out.println("\n--- Market ---");
            System.out.println("Hero: " + hero.getName() + " | Gold: " + hero.getGold() + " | Level: " + hero.getLevel());
            System.out.println("1) Buy");
            System.out.println("2) Sell");
            System.out.println("3) Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleBuy(hero, scanner);
                    break;
                case "2":
                    handleSell(hero, scanner);
                    break;
                case "3":
                default:
                    inMarket = false;
                    break;
            }
        }
    }

    private void handleBuy(Hero hero, Scanner scanner) {
        if (stock.isEmpty()) {
            System.out.println("Market is out of stock.");
            return;
        }
        List<Item> weapons = new ArrayList<>();
        List<Item> armors = new ArrayList<>();
        List<Item> potions = new ArrayList<>();
        List<Item> spells = new ArrayList<>();
        for (Item i : stock) {
            if (i instanceof Weapon) {
                weapons.add(i);
            } else if (i instanceof Armor) {
                armors.add(i);
            } else if (i instanceof Potion) {
                potions.add(i);
            } else if (i instanceof Spell) {
                spells.add(i);
            }
        }
        while (true) {
            System.out.println("Select category to buy: 1) Weapons 2) Armors 3) Potions 4) Spells 0) Cancel");
            String cat = scanner.nextLine().trim();
            List<Item> pool = null;
            switch (cat) {
                case "1":
                    pool = weapons;
                    System.out.println("Weapons (asc by level):");
                    break;
                case "2":
                    pool = armors;
                    System.out.println("Armors (asc by level):");
                    break;
                case "3":
                    pool = potions;
                    System.out.println("Potions (asc by level):");
                    break;
                case "4":
                    pool = spells;
                    System.out.println("Spells (asc by level):");
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid category.");
                    continue;
            }
            if (pool == null || pool.isEmpty()) {
                System.out.println("No items in this category.");
                continue;
            }
            pool.sort(Comparator.comparingInt(Item::getRequiredLevel).thenComparing(Item::getName));
            for (int i = 0; i < pool.size(); i++) {
                Item item = pool.get(i);
                int available = stockCounts.getOrDefault(item.getName(), 0);
                System.out.println((i + 1) + ") " + describeItem(item) + " [Stock: " + available + "]");
            }
            System.out.print("Enter item number to buy (or 0 to cancel): ");
            String input = scanner.nextLine().trim();
            int idx = parseIndex(input, pool.size());
            if (idx < 0) {
                continue;
            }
            Item chosen = pool.get(idx);
            buy(hero, chosen);
            break;
        }
    }

    private void handleSell(Hero hero, Scanner scanner) {
        List<Item> inventoryItems = new ArrayList<>();
        inventoryItems.addAll(hero.getInventory().getWeapons());
        inventoryItems.addAll(hero.getInventory().getArmors());
        inventoryItems.addAll(hero.getInventory().getPotions());
        inventoryItems.addAll(hero.getInventory().getSpells());
        inventoryItems.addAll(hero.getInventory().getMiscItems());
        if (inventoryItems.isEmpty()) {
            System.out.println("No items to sell.");
            return;
        }
        System.out.println("Your items:");
        for (int i = 0; i < inventoryItems.size(); i++) {
            Item item = inventoryItems.get(i);
            System.out.println((i + 1) + ") " + describeItem(item) + " (sell for " + item.getPrice() / 2 + ")");
        }
        System.out.print("Enter item number to sell (or 0 to cancel): ");
        String input = scanner.nextLine().trim();
        int idx = parseIndex(input, inventoryItems.size());
        if (idx < 0) {
            return;
        }
        Item chosen = inventoryItems.get(idx);
        sell(hero, chosen);
    }

    private int parseIndex(String input, int size) {
        try {
            int val = Integer.parseInt(input);
            if (val == 0) {
                return -1;
            }
            val -= 1;
            if (val < 0 || val >= size) {
                System.out.println("Invalid selection.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return -1;
        }
    }

    private String describeItem(Item item) {
        if (item == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(item.getName()).append(" (Lvl ").append(item.getRequiredLevel()).append(", Cost ").append(item.getPrice()).append(")");
        if (item instanceof Weapon) {
            Weapon w = (Weapon) item;
            sb.append(" DMG ").append(w.getDamage()).append(" Hands ").append(w.getHandsRequired());
        } else if (item instanceof Armor) {
            Armor a = (Armor) item;
            sb.append(" Reduces ").append(a.getDamageReduction());
        } else if (item instanceof Potion) {
            sb.append(" Potion");
        } else if (item instanceof Spell) {
            Spell s = (Spell) item;
            sb.append(" Spell DMG ").append(s.getDamage()).append(" Mana ").append(s.getManaCost()).append(" Type ").append(s.getSpellType());
        }
        return sb.toString();
    }

    private void initializeStockCounts() {
        for (Item item : stock) {
            String key = item.getName();
            int max = 1;
            if (item instanceof Potion) {
                max = heroCount;
            }
            if (item instanceof Spell) {
                max = 1;
            }
            stockCounts.put(key, max);
            maxStock.put(key, max);
        }
    }

    public void restockPotion(Potion potion) {
        restock(potion);
    }

    public void restockSpell(Spell spell) {
        restock(spell);
    }
}
