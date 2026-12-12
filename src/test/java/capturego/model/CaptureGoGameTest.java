package capturego.model;

import capturego.HumanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaptureGoGameTest {
    private Player player1;
    private Player player2;
    private CaptureGoGame game;

    @BeforeEach
    void setUp() {
        player1 = new HumanPlayer("Huy");
        player2 = new HumanPlayer("Lucy");
        game = new CaptureGoGame(player1, player2);
    }

    @Test
    void testGetValidMoves() {
        List<? extends Move> validMoves = game.getValidMoves();
        assertEquals(Board.DIM * Board.DIM, validMoves.size(), "Initial board should have all positions available");

        Move move = new CaptureGoMove(0, Mark.BB);
        game.doMove(move);
        validMoves = game.getValidMoves();

        assertEquals(Board.DIM * Board.DIM - 1, validMoves.size(), "One position should be occupied");
        assertFalse(validMoves.contains(move), "The occupied position should not be a valid move anymore");
    }

    @Test
    void testIsValidMove() {
        Move move1 = new CaptureGoMove(0, Mark.BB);
        assertTrue(game.isValidMove(move1), "First move should be valid");

        game.doMove(move1);
        assertFalse(game.isValidMove(move1), "Should not be able to play on an already occupied position");

        Move move2 = new CaptureGoMove(0, Mark.WW);
        assertFalse(game.isValidMove(move2), "White should not be able to move on a position occupied by Black");
    }

    @Test
    void testDoMove() {
        Move move1 = new CaptureGoMove(0, Mark.BB);
        game.doMove(move1);
        assertEquals(Mark.BB, game.getBoard().getField(0), "Move should be correctly placed on the board");

        Move move2 = new CaptureGoMove(1, Mark.WW);
        game.getTurn(); // Switch turn to player2
        game.doMove(move2);
        assertEquals(Mark.WW, game.getBoard().getField(1), "Second move should be correctly placed");
    }

    @Test
    void testGetWinner() {
        assertNull(game.getWinner(), "No winner at the start");

        game.getBoard().setField(1, Mark.WW);
        game.getBoard().setField(3, Mark.WW);
        game.getBoard().setField(0, Mark.BB);
        game.getBoard().setField(2, Mark.BB);
        System.out.println(game.getBoard().toString());
        assertNull(game.getWinner(), "No player has won yet");

        game.getBoard().setField(8, Mark.WW);
        game.getBoard().setField(14, Mark.WW);
        game.getBoard().setField(7, Mark.BB);
        assertEquals(player2, game.getWinner(), "Player2 should be the winner if Black is captured");
    }

    @Test
    void testGetTurn() {
        assertEquals(player1, game.getCurrentPlayer(), "Player 1 should start the game");
        game.doMove(new CaptureGoMove(0, Mark.BB));
        game.getTurn();
        assertEquals(player2, game.getCurrentPlayer(), "Turn should switch to Player 2 after Player 1 moves");
        game.doMove(new CaptureGoMove(1, Mark.WW));
        game.getTurn();
        assertEquals(player1, game.getCurrentPlayer(), "Turn should switch back to Player 1");
    }

    @Test
    void testIsGameOver() {
        assertFalse(game.isGameover(), "Game should not be over at the start");

        for (int i = 0; i < Board.DIM * Board.DIM; i++) {
            game.getBoard().setField(i, i % 2 == 0 ? Mark.BB : Mark.WW);
        }

        assertTrue(game.isGameover(), "Game should be over when the board is full");
    }
}
