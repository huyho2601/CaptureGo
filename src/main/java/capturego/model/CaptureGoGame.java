package capturego.model;


import java.util.ArrayList;
import java.util.List;

/**
 * Operation of CaptureGO game.
 */
public class CaptureGoGame implements Game {
    private static final int DIM = 7;
    private Board board = new Board();
    private Mark m;
    private Player player1;
    private Player player2;
    private Player currentPlayer;

 
    public CaptureGoGame(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        currentPlayer = player1;
        m = Mark.BB;
    }

  
    @Override
    public boolean isGameover() {
        return board.gameOver() || board.hasWinner() || board.isFull();
    }

    @Override
    public Player getTurn() {
        if (currentPlayer == player1) {
            currentPlayer = player2;
            m = m.other();
        } else {
            currentPlayer = player1;
            m = m.other();
        }
        return currentPlayer;
    }

   
    @Override
    public Player getWinner() {
        if (board.isCaptured(Mark.BB)) {
            return player2;
        } else if (board.isCaptured(Mark.WW)) {
            return player1;
        } else {
            return null;
        }
    }


    
    @Override
    public List<? extends Move> getValidMoves() {
        List<CaptureGoMove> validMoves = new ArrayList<>();
        for (int i = 0; i < DIM * DIM; i++) {
            CaptureGoMove move;
            if (currentPlayer == player1) {
                move = new CaptureGoMove(i, Mark.BB);
            } else {
                move = new CaptureGoMove(i, Mark.WW);
            }
            if (isValidMove(move)) {
                validMoves.add(move);
            }
        }
        return validMoves;
    }

    
    @Override
    public boolean isValidMove(Move move) {
        CaptureGoMove checkMove = (CaptureGoMove) move;
        if (!isGameover() && board.isEmptyField(checkMove.getIndex())) {
            if (currentPlayer == player1 && m.equals(Mark.BB)) {
                return true;
            } else if (currentPlayer == player2 && m.equals(Mark.WW)) {
                return true;
            }
        }
        return false;
    }

    
    @Override
    public void doMove(Move move) {
        CaptureGoMove setMove = (CaptureGoMove) move;
        if (isValidMove(setMove)) {
            board.setField(setMove.getIndex(), setMove.getMark());
        }
    }

    
    @Override
    public String toString() {
        return "Current player: " + currentPlayer + "\n" +
                board.toString();
    }

   
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    
    public Board getBoard() {
        return board;
    }

   
    public Mark getM() {
        return m;
    }

}

