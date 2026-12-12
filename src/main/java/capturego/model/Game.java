package capturego.model;

import java.util.List;

public interface Game {

    boolean isGameover();
    Player getTurn();
    Player getWinner();  
    List<? extends Move> getValidMoves();
    boolean isValidMove(Move move); 
    void doMove(Move move);
}

