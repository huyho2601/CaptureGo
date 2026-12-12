package capturego.ai;

import capturego.model.*;

import java.util.ArrayList;
import java.util.List;

public class SmarterStrategy implements Strategy {

    private String name;

    public SmarterStrategy() {
        this.name = "Smarter AI player - Lucy & Huy";
    }
    //🤯

    /**
     * @return returns name
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * @param game,     the game being played at that moment
     * @param decision, the decision made
     * @return returns a move that is slightly smarter than smart
     */
    @Override
    public Move determineMove(Game game, int decision) {
        List<? extends Move> validMoves = game.getValidMoves();
        CaptureGoGame playingGame = (CaptureGoGame) game;
        Board boardCopy = playingGame.getBoard().deepCopy();
        int index = 0;
        ArrayList<Move> badMoves = new ArrayList<>();
        ArrayList<Move> goodMoves = new ArrayList<>();
        Move m;
        while (index < validMoves.size()) {
            m = validMoves.get(index);
            index++;
            //removes suicidal moves
            boardCopy.setField(index, Mark.BB);
            if (boardCopy.isCaptured(Mark.BB)) {
                badMoves.add(m);
            }
            boardCopy.setField(index, Mark.WW);
            if (boardCopy.isCaptured(Mark.WW)) {
                badMoves.add(m);
            }

            //finds winning moves
            boardCopy.setField(index, Mark.BB);
            if (boardCopy.isCaptured(Mark.WW)) {
                goodMoves.add(m);
            }
            boardCopy.setField(index, Mark.WW);
            if (boardCopy.isCaptured(Mark.BB)) {
                goodMoves.add(m);
            }

        }
        //picks the first goodmove
        m = goodMoves.getFirst();
        return m;
    }
}
