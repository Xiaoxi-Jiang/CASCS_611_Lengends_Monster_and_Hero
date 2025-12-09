package legends.game;

/**
 * Entry point for the Legends: Monsters and Heroes game.
 * This class only starts the GameController and delegates all logic to it.
 */
public class Main {

    public static void main(String[] args) {
        GameController controller = new GameController(null);
        controller.run();
    }
}
