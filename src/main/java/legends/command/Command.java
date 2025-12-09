package legends.command;

import java.util.Scanner;
import legends.game.GameController;

/**
 * Simple command interface for user actions.
 */
public interface Command {
    void execute(GameController controller, Scanner scanner, char rawInput);
}
