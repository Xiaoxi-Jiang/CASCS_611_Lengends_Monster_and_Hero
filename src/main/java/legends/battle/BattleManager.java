package legends.battle;

import java.util.List;
import legends.hero.Hero;
import legends.monster.Monster;
import legends.world.World;

/**
 * Coordinates battle flow, turn order, and outcomes.
 */
public class BattleManager {

    private World world;
    private Battle currentBattle;
    private java.util.Scanner scanner;
    private legends.game.Game game;

    public BattleManager(World world) {
        this.world = world;
    }

    // Create and register a new battle for the provided parties.
    public Battle initiateBattle(List<Hero> heroes, List<Monster> monsters) {
        currentBattle = new Battle(heroes, monsters);
        currentBattle.setScanner(scanner);
        if (world != null) {
            currentBattle.setMarket(world.getSharedMarket());
        }
        if (game != null) {
            game.setState(legends.state.GameState.BATTLE);
        }
        currentBattle.start();
        if (game != null) {
            game.setState(legends.state.GameState.EXPLORE);
        }
        return currentBattle;
    }

    // Handle the logic for a hero's actions during their turn.
    public void processHeroTurn(Hero hero) {
        if (hero == null || hero.isFainted()) {
            return;
        }
        Monster target = getFirstMonster();
        if (target != null) {
            hero.attack(target);
        }
    }

    // Handle the logic for a monster's actions during its turn.
    public void processMonsterTurn(Monster monster) {
        if (monster == null || monster.isDefeated()) {
            return;
        }
        Hero target = getFirstHero();
        if (target != null) {
            monster.attack(target);
        }
    }

    // Advance the battle by resolving both hero and monster turns.
    public void resolveRound() {
        if (currentBattle != null) {
            currentBattle.executeTurn();
        }
    }

    // Clean up state after a battle ends.
    public void endBattle() {
        currentBattle = null;
    }

    public Battle getCurrentBattle() {
        return currentBattle;
    }

    public void setScanner(java.util.Scanner scanner) {
        this.scanner = scanner;
    }

    public void setGame(legends.game.Game game) {
        this.game = game;
    }

    private Monster getFirstMonster() {
        if (currentBattle == null) {
            return null;
        }
        for (Monster m : currentBattle.getMonsters()) {
            if (m != null && !m.isDefeated()) {
                return m;
            }
        }
        return null;
    }

    private Hero getFirstHero() {
        if (currentBattle == null) {
            return null;
        }
        for (Hero h : currentBattle.getHeroes()) {
            if (h != null && !h.isFainted()) {
                return h;
            }
        }
        return null;
    }
}
