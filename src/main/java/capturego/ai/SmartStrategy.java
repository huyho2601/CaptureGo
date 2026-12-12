package capturego.ai;

import capturego.model.*;

import java.util.ArrayList;
import java.util.List;

public class SmartStrategy implements Strategy{

    private String name;
    public SmartStrategy(){
        this.name = "Smart AI player - Lucy & Huy";
    }
    //🤩
    /**
     * @return returns name
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * @param game, the game being played at that moment
     * @param decision, the decision made
     * @return returns a move that is slightly smarter than naive
     */
    @Override
    public Move determineMove(Game game, int decision) {
        List<? extends Move> validMoves = game.getValidMoves();
        CaptureGoGame playingGame = (CaptureGoGame) game;
        Board boardCopy = playingGame.getBoard().deepCopy();
        int index = 0;
        Move m;
        ArrayList<Move> goodMoves = new ArrayList<>();
        while (index < validMoves.size()) {
            m = validMoves.get(index);
            index++;
            boardCopy.setField(index, Mark.BB);
            if (boardCopy.isCaptured(Mark.WW)) {
                goodMoves.add(m);
            }
            boardCopy.setField(index, Mark.WW);
            if (boardCopy.isCaptured(Mark.BB)) {
                goodMoves.add(m);
            }
        }
        m = goodMoves.getFirst();
        return m;
    }
}
