package capturego.ai;

import capturego.model.Game;
import capturego.model.Move;

import java.util.List;

public class NaiveStrategy implements Strategy {
    private String name;

    public NaiveStrategy() {
        this.name = "Easy AI player - Lucy & Huy";
    }

    /**
     * @return ai type name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * @param game,     the game being played at that moment
     * @param decision, the decision made
     * @return a valid move m, that is entirely random, yet still valid.
     */
    @Override
    public Move determineMove(Game game, int decision) {
        List<? extends Move> validMoves = game.getValidMoves();
        Move m = validMoves.get((int) (Math.random() * validMoves.size()));
        return m;
    }
}
