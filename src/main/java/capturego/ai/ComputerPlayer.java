package capturego.ai;

import capturego.model.AbstractPlayer;
import capturego.model.Game;
import capturego.model.Mark;
import capturego.model.Move;

public class ComputerPlayer extends AbstractPlayer {

    private final Strategy strategy;
    private final Mark mark;

    /**
     * Constructor for the ComputerPlayer.
     *
     * @param mark     the mark (X or O) associated with this player
     * @param strategy the strategy the computer player will use
     */
    public ComputerPlayer(Mark mark, Strategy strategy) {
        super(strategy.getName() + "-" + mark);
        this.mark = mark;
        this.strategy = strategy;
    }

    /**
     * Determines the next move for the computer player based on the strategy.
     *
     * @param game the current game
     * @return the move selected by the strategy
     */
    @Override
    public Move playMove(Game game, int decision) {
        return strategy.determineMove(game, decision);
    }


    /**
     * return the instance of corresponding class Strategy.
     *
     * @return instance of class Strategy
     */
    public Strategy getStrategy() {
        return strategy;
    }
}
