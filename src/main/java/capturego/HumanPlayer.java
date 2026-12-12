package capturego;

import capturego.model.*;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * class and provides the implementation for determining a move made by the human player.
 */
public class HumanPlayer extends AbstractPlayer {

    /**
     * Creates a new HumanPlayer with the given name.
     *
     * @param name the name of the player
     */
    public HumanPlayer(String name) {
        super(name);
    }

    /**
     * Determines the move made by the player.
     *
     * @param game     the current game
     * @param decision the decision made by the player
     * @return the move made by the player, or null if the move is invalid
     */
    @Override
    public Move playMove(Game game, int decision) {
        Scanner input = new Scanner(System.in);
        CaptureGoGame currentGame = (CaptureGoGame) game;
        try {
            CaptureGoMove move = new CaptureGoMove(decision, currentGame.getM());
            if (currentGame.isValidMove(move)) {
                return move;
            } else {
                throw new InvalidMoveException(move.getIndex());
            }
        } catch (InvalidMoveException e) {
            System.out.println(e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
            input.nextLine();
        }
        return null;
    }

    @Override
    public String getName() {
      // TODO Auto-generated method stub
      throw new UnsupportedOperationException("Unimplemented method 'getName'");
    }
}
