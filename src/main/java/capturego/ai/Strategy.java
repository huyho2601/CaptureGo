package capturego.ai;

import capturego.model.Game;
import capturego.model.Move;

/**
 * Interface for defining strategy
 */
public interface Strategy {
    public String getName();

    /**
     * Receive the move and process if the move valid to play.
     *
     * @param game      the game being played at that moment
     * @param decision, the decision made
     * @return returns a move
     */
    public Move determineMove(Game game, int decision);
}
