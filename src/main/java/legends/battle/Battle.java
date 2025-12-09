package legends.battle;

import java.util.List;
import legends.hero.Hero;
import legends.monster.Monster;

/**
 * Represents a single encounter between a party of heroes and monsters.
 */
public class Battle {

    private List<Hero> heroes;
    private List<Monster> monsters;
    private boolean active;
    private java.util.Scanner scanner;
    private java.util.Random random = new java.util.Random();
    private java.util.Map<Hero, Integer> heroGoldGain = new java.util.HashMap<>();
    private java.util.Map<Hero, Integer> heroExpGain = new java.util.HashMap<>();
    private legends.market.Market market;
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String BLUE = "\u001B[34m";
    private static final String YELLOW_BG_RED = "\u001B[43m\u001B[31m";
    private static final String RESET = "\u001B[0m";

    public Battle(List<Hero> heroes, List<Monster> monsters) {
        this.heroes = heroes != null ? heroes : new java.util.ArrayList<Hero>();
        this.monsters = monsters != null ? monsters : new java.util.ArrayList<Monster>();
        this.active = false;
        this.heroGoldGain = new java.util.HashMap<>();
        this.heroExpGain = new java.util.HashMap<>();
    }

    public void setScanner(java.util.Scanner scanner) {
        this.scanner = scanner;
    }

    public void setMarket(legends.market.Market market) {
        this.market = market;
    }

    // Begin the encounter and set initial state.
    public void start() {
        this.active = true;
        System.out.println("\n=== Battle Start ===");
        printMonstersInfo();
        int round = 1;
        while (active && !isOver()) {
            System.out.println("\n--- Round " + round + " ---");
            executeTurn();
            if (!isOver()) {
                System.out.println("End of round: heroes regenerate 10% HP and MP.");
            }
            round++;
        }
        distributeRewards();
        this.active = false;
    }

    // Execute one full round of actions with alternating hero/monster turns.
    public void executeTurn() {
        int initialAlive = getAliveHeroes().size();
        java.util.Set<Hero> acted = new java.util.HashSet<>();
        while (!monstersDefeated() && !heroesDefeated() && acted.size() < initialAlive) {
            Hero hero = chooseHeroForTurn(acted);
            if (hero == null) {
                break;
            }
            acted.add(hero);
            processHeroAction(hero);
            if (monstersDefeated() || heroesDefeated()) {
                break;
            }
            Monster m = getRandomAliveMonster();
            Hero target = getRandomAliveHero();
            if (m != null && target != null) {
                processMonsterAction(m, target);
            }
        }
        // Regenerate heroes after each round.
        for (Hero hero : heroes) {
            if (hero != null) {
                hero.regenerate();
            }
        }
    }

    public boolean isOver() {
        return heroesDefeated() || monstersDefeated();
    }

    // Grant rewards to heroes after victory.
    public void distributeRewards() {
        if (monstersDefeated()) {
            System.out.println("Heroes are victorious!");
            for (Hero hero : heroes) {
                if (hero == null) {
                    continue;
                }
                int goldReward = heroGoldGain.getOrDefault(hero, 0);
                int expReward = heroExpGain.getOrDefault(hero, 0);
                if (hero.isFainted()) {
                    System.out.println(" " + hero.getName() + " fainted and gains no rewards. Reviving at half HP/MP.");
                    hero.reviveAtHalf();
                    continue;
                }
                if (goldReward <= 0 && expReward <= 0) {
                    System.out.println(" " + hero.getName() + " gains no rewards.");
                } else {
                    hero.receiveGold(goldReward);
                    hero.gainExperience(expReward);
                    System.out.println(" " + hero.getName() + " gains " + goldReward + " gold and " + expReward + " exp.");
                }
            }
        } else if (heroesDefeated()) {
            System.out.println("All heroes have fallen. Game Over.");
        }
    }

    private Hero findFirstLivingHero() {
        for (Hero hero : heroes) {
            if (hero != null && !hero.isFainted()) {
                return hero;
            }
        }
        return null;
    }

    private boolean heroesDefeated() {
        return heroes.stream().noneMatch(h -> h != null && !h.isFainted());
    }

    private boolean monstersDefeated() {
        return monsters.stream().noneMatch(m -> m != null && !m.isDefeated());
    }

    public List<Hero> getHeroes() {
        return heroes;
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    public boolean isActive() {
        return active;
    }

    private List<Hero> getAliveHeroes() {
        List<Hero> list = new java.util.ArrayList<>();
        for (Hero h : heroes) {
            if (h != null && !h.isFainted()) {
                list.add(h);
            }
        }
        return list;
    }

    private Monster getRandomAliveMonster() {
        List<Monster> alive = getAliveMonsters();
        if (alive.isEmpty()) {
            return null;
        }
        return alive.get(random.nextInt(alive.size()));
    }

    private Hero getRandomAliveHero() {
        List<Hero> alive = getAliveHeroes();
        if (alive.isEmpty()) {
            return null;
        }
        return alive.get(random.nextInt(alive.size()));
    }

    private void recordKill(Hero hero, Monster monster) {
        if (hero == null || monster == null) {
            return;
        }
        heroGoldGain.merge(hero, 100, Integer::sum);
        heroExpGain.merge(hero, 2 * monster.getLevel(), Integer::sum);
    }

    private void processHeroAction(Hero hero) {
        java.util.Scanner sc = getScanner();
        boolean turnTaken = false;
        while (!turnTaken) {
            printHeroStatus(hero);
            System.out.println("[A] Attack (fists/weapon/heavy/dual)  [S] Cast Spell  [P] Use Potion  [E] Change Equipment  [I] Info");
            System.out.print("Choose action for " + hero.getName() + ": ");
            String input = sc.nextLine().trim().toUpperCase();
            switch (input.isEmpty() ? " " : input.substring(0, 1)) {
                case "A":
                    turnTaken = handleHeroAttack(hero, sc);
                    break;
                case "S":
                    turnTaken = handleHeroSpell(hero, sc);
                    break;
                case "P":
                    turnTaken = handleHeroPotion(hero, sc);
                    break;
                case "E":
                    turnTaken = handleHeroEquip(hero, sc);
                    break;
                case "I":
                    printFullStatus();
                    // info does not consume turn
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private boolean handleHeroAttack(Hero hero, java.util.Scanner sc) {
        List<Monster> targets = getAliveMonsters();
        if (targets.isEmpty()) {
            return true;
        }
        Monster target = chooseMonsterTarget(sc, targets);
        if (target == null) {
            return false;
        }
        AttackMode mode = chooseAttackMode(hero, sc);
        if (mode == null) {
            return false;
        }
        boolean critical = Math.random() < 0.1;
        AttackOutcome outcome = new AttackModeStrategy(mode, critical).execute(hero, target);
        if (outcome == null) {
            return false;
        }
        if (outcome.dodged) {
            System.out.println(RED + target.getName() + " dodges " + hero.getName() + "'s attack!" + RESET);
            return true;
        }
        if (critical) {
            System.out.println(YELLOW_BG_RED + outcome.message + RESET);
        } else {
            System.out.println(BLUE + outcome.message + RESET);
        }
        if (outcome.killed) {
            System.out.println(GREEN + target.getName() + " is defeated!" + RESET);
            recordKill(hero, target);
        }
        return true;
    }

    private boolean handleHeroSpell(Hero hero, java.util.Scanner sc) {
        List<legends.item.Spell> spells = hero.getInventory().getSpells();
        if (spells.isEmpty()) {
            System.out.println("No spells available.");
            return false;
        }
        System.out.println("Spells:");
        for (int i = 0; i < spells.size(); i++) {
            legends.item.Spell spell = spells.get(i);
            System.out.println((i + 1) + ") " + spell.getName() + " (DMG " + spell.getDamage() + " Mana " + spell.getManaCost() + " Type " + spell.getSpellType() + ")");
        }
        System.out.print("Choose spell (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), spells.size());
        if (idx < 0) {
            return false;
        }
        legends.item.Spell spell = spells.get(idx);
        if (spell.isDepleted()) {
            System.out.println("Spell has no durability left.");
            return false;
        }
        if (hero.getMana() < spell.getManaCost()) {
            System.out.println("Not enough mana.");
            return false;
        }
        Monster target = chooseMonsterTarget(sc, getAliveMonsters());
        if (target == null) {
            return false;
        }
        hero.castSpell(spell, target);
        int before = spell.getDurability();
        spell.reduceDurability(1);
        System.out.println(BLUE + "Spell " + spell.getName() + " durability: " + spell.getDurability() + "/" + spell.getMaxDurability()
                + " (-" + (before - spell.getDurability()) + ")" + RESET);
        int baseDamage = spell.getDamage() + hero.getDexterity();
        int finalDamage = Math.max(0, baseDamage - target.getDefense());
        System.out.println(hero.getName() + " casts " + spell.getName() + " on " + target.getName() + " for " + finalDamage + " damage. ");
        if (spell.getDebuffAttribute() != null && spell.getDebuffAmount() > 0) {
            System.out.println("Debuff applied: " + spell.getDebuffAttribute());
        }
        if (target.isDefeated()) {
            System.out.println(target.getName() + " is defeated!");
            recordKill(hero, target);
        }
        return true;
    }

    private boolean handleHeroPotion(Hero hero, java.util.Scanner sc) {
        List<legends.item.Potion> potions = hero.getInventory().getPotions();
        if (potions.isEmpty()) {
            System.out.println("No potions available.");
            return false;
        }
        System.out.println("Potions:");
        for (int i = 0; i < potions.size(); i++) {
            legends.item.Potion p = potions.get(i);
            System.out.println((i + 1) + ") " + p.getName() + " (+" + p.getAttributeModifiers() + ")");
        }
        System.out.print("Choose potion (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), potions.size());
        if (idx < 0) {
            return false;
        }
        legends.item.Potion potion = potions.get(idx);
        hero.usePotion(potion);
        hero.getInventory().removeItem(potion);
        System.out.println(hero.getName() + " uses " + potion.getName() + ".");
        if (market != null) {
            market.restockPotion(potion);
        }
        return true;
    }

    private boolean handleHeroEquip(Hero hero, java.util.Scanner sc) {
        System.out.println("[W] Weapons  [A] Armors  [X] Cancel");
        String input = sc.nextLine().trim().toUpperCase();
        if (input.startsWith("X")) {
            return false;
        }
        if (input.startsWith("W")) {
            List<legends.item.Weapon> weapons = hero.getInventory().getWeapons();
            if (weapons.isEmpty()) {
                System.out.println("No weapons available.");
                return false;
            }
            for (int i = 0; i < weapons.size(); i++) {
                legends.item.Weapon w = weapons.get(i);
                System.out.println((i + 1) + ") " + w.getName() + " DMG " + w.getDamage() + " Hands " + w.getHandsRequired());
            }
            System.out.print("Choose weapon (or 0 to cancel): ");
            int idx = parseChoice(sc.nextLine(), weapons.size());
            if (idx < 0) {
                return false;
            }
            legends.item.Weapon weapon = weapons.get(idx);
            hero.equipWeapon(weapon);
            System.out.println(hero.getName() + " equips " + weapon.getName() + ".");
            return true;
        } else if (input.startsWith("A")) {
            List<legends.item.Armor> armors = hero.getInventory().getArmors();
            if (armors.isEmpty()) {
                System.out.println("No armors available.");
                return false;
            }
            for (int i = 0; i < armors.size(); i++) {
                legends.item.Armor a = armors.get(i);
                System.out.println((i + 1) + ") " + a.getName() + " Reduction " + a.getDamageReduction());
            }
            System.out.print("Choose armor (or 0 to cancel): ");
            int idx = parseChoice(sc.nextLine(), armors.size());
            if (idx < 0) {
                return false;
            }
            legends.item.Armor armor = armors.get(idx);
            hero.equipArmor(armor);
            System.out.println(hero.getName() + " equips " + armor.getName() + ".");
            return true;
        }
        return false;
    }

    private void processMonsterAction(Monster monster, Hero target) {
        if (monster == null || target == null) {
            return;
        }
        double heroDodge = Math.min(0.5, target.getAgility() * 0.002);
        if (Math.random() < heroDodge) {
            System.out.println(BLUE + target.getName() + " dodges " + monster.getName() + "'s attack!" + RESET);
            return;
        }
        int rawDamage = monster.getBaseDamage();
        int blocked = target.getEquippedArmor() != null && !target.getEquippedArmor().isBroken() ? target.getEquippedArmor().getDamageReduction() : 0;
        int finalDamage = Math.max(0, rawDamage - blocked);
        target.takeDamage(finalDamage);
        System.out.println(RED + monster.getName() + " attacks " + target.getName() + ": " + rawDamage + " raw, blocked " + blocked + ", " + finalDamage + " applied." + RESET);
        if (blocked > 0 && target.getEquippedArmor() != null) {
            int before = target.getEquippedArmor().getDurability();
            target.getEquippedArmor().reduceDurability(1);
            System.out.println(BLUE + "Armor " + target.getEquippedArmor().getName() + " durability: " + target.getEquippedArmor().getDurability() + "/" + target.getEquippedArmor().getMaxDurability()
                    + " (-" + (before - target.getEquippedArmor().getDurability()) + ")" + RESET);
        }
        if (target.isFainted()) {
            System.out.println(RED + "Hero " + target.getName() + " has fainted!" + RESET);
        }
    }

    private void printHeroStatus(Hero hero) {
        System.out.println(hero.getName() + " (Lv " + hero.getLevel() + ") HP " + hero.getHealth() + "/" + hero.getMaxHealth()
                + " MP " + hero.getMana() + "/" + hero.getMaxMana());
    }

    private void printFullStatus() {
        System.out.println("Heroes:");
        for (Hero h : heroes) {
            if (h == null) {
                continue;
            }
            System.out.println(" " + h.getName() + " HP " + h.getHealth() + "/" + h.getMaxHealth() + " MP " + h.getMana() + "/" + h.getMaxMana());
        }
        System.out.println("Monsters:");
        for (Monster m : monsters) {
            if (m == null) {
                continue;
            }
            System.out.println(" " + m.getName() + " (Lv " + m.getLevel() + ") HP " + m.getHealth() + "/" + m.getMaxHealth()
                    + " DMG " + m.getBaseDamage() + " DEF " + m.getDefense() + " Dodge " + m.getDodgeChance());
        }
    }

    private void printMonstersInfo() {
        System.out.println("Monsters encountered:");
        for (Monster m : monsters) {
            if (m == null) {
                continue;
            }
            System.out.println(" - " + m.getName() + " (Lv " + m.getLevel() + ") HP " + m.getHealth() + "/" + m.getMaxHealth()
                    + " DMG " + m.getBaseDamage() + " DEF " + m.getDefense() + " Dodge " + m.getDodgeChance());
        }
    }

    private Hero chooseHeroForTurn(java.util.Set<Hero> acted) {
        java.util.List<Hero> alive = getAliveHeroes();
        if (alive.isEmpty()) {
            return null;
        }
        java.util.List<Hero> available = new java.util.ArrayList<>();
        for (Hero h : alive) {
            if (!acted.contains(h)) {
                available.add(h);
            }
        }
        if (available.isEmpty()) {
            return null;
        }
        System.out.println("Choose a hero to act:");
        for (int i = 0; i < available.size(); i++) {
            Hero h = available.get(i);
            System.out.println((i + 1) + ") " + h.getName() + " HP " + h.getHealth() + "/" + h.getMaxHealth() + " MP " + h.getMana() + "/" + h.getMaxMana());
        }
        java.util.Scanner sc = getScanner();
        while (true) {
            System.out.print("Enter number: ");
            String line = sc.nextLine();
            int idx = parseChoice(line, available.size());
            if (idx >= 0) {
                return available.get(idx);
            }
        }
    }

    private Monster chooseMonsterTarget(java.util.Scanner sc, List<Monster> targets) {
        if (targets == null || targets.isEmpty()) {
            return null;
        }
        System.out.println("Targets:");
        for (int i = 0; i < targets.size(); i++) {
            Monster m = targets.get(i);
            System.out.println((i + 1) + ") " + m.getName() + " HP " + m.getHealth() + "/" + m.getMaxHealth());
        }
        System.out.print("Choose target (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), targets.size());
        if (idx < 0) {
            return null;
        }
        return targets.get(idx);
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

    private AttackMode chooseAttackMode(Hero hero, java.util.Scanner sc) {
        List<legends.item.Weapon> oneHands = new java.util.ArrayList<>();
        for (legends.item.Weapon w : hero.getInventory().getWeapons()) {
            if (w.getHandsRequired() == 1 && !w.isBroken()) {
                oneHands.add(w);
            }
        }
        System.out.println("Choose attack mode: \nF) Fists, \nS) Single Weapon, \nH) Heavy Grip (1H, +50% dmg, -2 durability on hit), \nD) Dual Wield (two 1H, each -20% dmg, -1 durability on hit)");
        String mode = sc.nextLine().trim().toUpperCase();
        switch (mode.isEmpty() ? "F" : mode.substring(0, 1)) {
            case "S":
                legends.item.Weapon single = selectWeapon(sc, hero.getInventory().getWeapons());
                if (single == null || single.isBroken()) {
                    System.out.println("No usable weapon selected.");
                    return null;
                }
                return new AttackMode(single, null, false, false);
            case "H":
                legends.item.Weapon hw = selectWeapon(sc, oneHands);
                if (hw == null || hw.isBroken()) {
                    System.out.println("No usable 1H weapon selected.");
                    return null;
                }
                return new AttackMode(hw, null, true, false);
            case "D":
                if (oneHands.size() < 2) {
                    System.out.println("Not enough 1H weapons to dual wield.");
                    return null;
                }
                System.out.println("Select first weapon:");
                legends.item.Weapon w1 = selectWeapon(sc, oneHands);
                if (w1 == null) {
                    return null;
                }
                List<legends.item.Weapon> remaining = new java.util.ArrayList<>(oneHands);
                remaining.remove(w1);
                System.out.println("Select second weapon:");
                legends.item.Weapon w2 = selectWeapon(sc, remaining);
                if (w2 == null) {
                    return null;
                }
                return new AttackMode(w1, w2, false, true);
            case "F":
            default:
                return new AttackMode(null, null, false, false);
        }
    }

    private legends.item.Weapon selectWeapon(java.util.Scanner sc, List<legends.item.Weapon> weapons) {
        if (weapons == null || weapons.isEmpty()) {
            System.out.println("No weapons available.");
            return null;
        }
        for (int i = 0; i < weapons.size(); i++) {
            legends.item.Weapon w = weapons.get(i);
            System.out.println((i + 1) + ") " + w.getName() + " DMG " + w.getDamage() + " Hands " + w.getHandsRequired() + " Durability " + w.getDurability() + "/" + w.getMaxDurability());
        }
        System.out.print("Choose weapon (or 0 to cancel): ");
        int idx = parseChoice(sc.nextLine(), weapons.size());
        if (idx < 0) {
            return null;
        }
        return weapons.get(idx);
    }

    private int calculateDamage(Hero hero, AttackMode mode) {
        int base = hero.getStrength();
        if (mode.dualWield && mode.primary != null && mode.secondary != null) {
            return base + (int) Math.round(mode.primary.getDamage() * 0.8) + (int) Math.round(mode.secondary.getDamage() * 0.8);
        }
        if (mode.heavyGrip && mode.primary != null) {
            return base + (int) Math.round(mode.primary.getDamage() * 1.5);
        }
        if (mode.primary != null) {
            return base + mode.primary.getDamage();
        }
        return base;
    }

    private void applyWeaponDurability(Hero hero, AttackMode mode, Monster target) {
        if (mode.primary == null && mode.secondary == null) {
            return;
        }
        if (mode.dualWield && mode.primary != null && mode.secondary != null) {
            int before1 = mode.primary.getDurability();
            int before2 = mode.secondary.getDurability();
            mode.primary.reduceDurability(1);
            mode.secondary.reduceDurability(1);
            System.out.println(BLUE + "Durability: " + mode.primary.getName() + " " + mode.primary.getDurability() + "/" + mode.primary.getMaxDurability()
                    + " (-" + (before1 - mode.primary.getDurability()) + "), "
                    + mode.secondary.getName() + " " + mode.secondary.getDurability() + "/" + mode.secondary.getMaxDurability()
                    + " (-" + (before2 - mode.secondary.getDurability()) + ")" + RESET);
            return;
        }
        if (mode.heavyGrip && mode.primary != null) {
            int before = mode.primary.getDurability();
            mode.primary.reduceDurability(2);
            System.out.println(BLUE + "Durability: " + mode.primary.getName() + " " + mode.primary.getDurability() + "/" + mode.primary.getMaxDurability()
                    + " (-" + (before - mode.primary.getDurability()) + ")" + RESET);
            return;
        }
        if (mode.primary != null) {
            int before = mode.primary.getDurability();
            mode.primary.reduceDurability(1);
            System.out.println(BLUE + "Durability: " + mode.primary.getName() + " " + mode.primary.getDurability() + "/" + mode.primary.getMaxDurability()
                    + " (-" + (before - mode.primary.getDurability()) + ")" + RESET);
        }
    }

    private String formatAttackMessage(Hero hero, Monster target, int finalDamage, int blocked, AttackMode mode, boolean critical) {
        String weaponText = "fists";
        if (mode.dualWield && mode.primary != null && mode.secondary != null) {
            weaponText = mode.primary.getName() + " and " + mode.secondary.getName();
        } else if (mode.heavyGrip && mode.primary != null) {
            weaponText = mode.primary.getName() + " heavily";
        } else if (mode.primary != null) {
            weaponText = mode.primary.getName();
        }
        String msg = hero.getName() + " attacks " + target.getName() + " for " + finalDamage + " damage (blocked " + blocked + ") with " + weaponText + ".";
        if (critical) {
            msg = msg + " CRITICAL HIT!";
        }
        return msg;
    }

    private class AttackModeStrategy implements AttackStrategy {
        private AttackMode mode;
        private boolean critical;

        AttackModeStrategy(AttackMode mode, boolean critical) {
            this.mode = mode;
            this.critical = critical;
        }

        @Override
        public AttackOutcome execute(Hero hero, Monster target) {
            int damage = calculateDamage(hero, mode);
            if (critical) {
                damage = target.getHealth() + target.getDefense();
            }
            double dodgeChance = target.getDodgeChance() / 100.0;
            if (Math.random() < dodgeChance) {
                return new AttackOutcome(true, false, 0, 0, formatAttackMessage(hero, target, 0, target.getDefense(), mode, critical));
            }
            int blocked = target.getDefense();
            int finalDamage = Math.max(0, damage - blocked);
            target.takeDamage(damage);
            applyWeaponDurability(hero, mode, target);
            boolean killed = target.isDefeated();
            String msg = formatAttackMessage(hero, target, finalDamage, blocked, mode, critical);
            return new AttackOutcome(false, killed, finalDamage, blocked, msg);
        }
    }

    private interface AttackStrategy {
        AttackOutcome execute(Hero hero, Monster target);
    }

    private static class AttackOutcome {
        boolean dodged;
        boolean killed;
        int finalDamage;
        int blocked;
        String message;

        AttackOutcome(boolean dodged, boolean killed, int finalDamage, int blocked, String message) {
            this.dodged = dodged;
            this.killed = killed;
            this.finalDamage = finalDamage;
            this.blocked = blocked;
            this.message = message;
        }
    }

    private static class AttackMode {
        legends.item.Weapon primary;
        legends.item.Weapon secondary;
        boolean heavyGrip;
        boolean dualWield;

        AttackMode(legends.item.Weapon primary, legends.item.Weapon secondary, boolean heavyGrip, boolean dualWield) {
            this.primary = primary;
            this.secondary = secondary;
            this.heavyGrip = heavyGrip;
            this.dualWield = dualWield;
        }
    }

    private List<Monster> getAliveMonsters() {
        List<Monster> list = new java.util.ArrayList<>();
        for (Monster m : monsters) {
            if (m != null && !m.isDefeated()) {
                list.add(m);
            }
        }
        return list;
    }

    private java.util.Scanner getScanner() {
        if (scanner == null) {
            scanner = new java.util.Scanner(System.in);
        }
        return scanner;
    }
}
