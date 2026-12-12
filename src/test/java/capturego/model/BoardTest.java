package capturego.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void testIsFull() {
        assertFalse(board.isFull());
        for (int i = 0; i < Board.DIM * Board.DIM; i++) {
            board.setField(i, i % 2 == 0 ? Mark.BB : Mark.WW);
        }
        assertTrue(board.isFull());
    }

    @Test
    void testIsField() {
        assertTrue(board.isField(0)); // First index
        assertTrue(board.isField(Board.DIM * Board.DIM - 1)); // Last index
        assertTrue(board.isField(Board.DIM * Board.DIM / 2)); // Middle index
        assertFalse(board.isField(-1)); // Negative index
        assertFalse(board.isField(Board.DIM * Board.DIM)); // Out-of-bounds index
        assertFalse(board.isField(Board.DIM * Board.DIM + 10)); // Far out-of-bounds
    }

    @Test
    void testGetField() {
        assertEquals(Mark.EMPTY, board.getField(0));
        assertNull(board.getField(-1)); // Invalid index should return null
        assertNull(board.getField(Board.DIM * Board.DIM)); // Out of range
    }

    @Test
    void testSetField() {
        board.setField(0, Mark.BB);
        assertEquals(Mark.BB, board.getField(0));

        board.setField(1, Mark.WW);
        assertEquals(Mark.WW, board.getField(1));

    }

    @Test
    void testGameOver() {
        assertFalse(board.gameOver());

        for (int i = 0; i < Board.DIM * Board.DIM; i++) {
            board.setField(i, i % 2 == 0 ? Mark.BB : Mark.WW);
        }
        assertTrue(board.gameOver());

        board.reset();
        board.setField(0, Mark.BB);
        board.setField(1, Mark.BB);
        board.setField(2, Mark.BB);
        assertFalse(board.gameOver());
    }

    @Test
    void testReset() {
        board.setField(0, Mark.BB);
        board.setField(1, Mark.WW);
        assertEquals(Mark.BB, board.getField(0));
        assertEquals(Mark.WW, board.getField(1));

        board.reset();
        for (int i = 0; i < Board.DIM * Board.DIM; i++) {
            assertEquals(Mark.EMPTY, board.getField(i));
        }
    }


    @Test
    void testSetFieldInvalidIndices() {
        board.setField(-1, Mark.BB);
        board.setField(Board.DIM * Board.DIM, Mark.WW);
        assertFalse(board.isField(-1));
        assertFalse(board.isField(Board.DIM * Board.DIM));
    }

    @Test
    void testIsCaptured() {
        board.setField(10, Mark.WW);
        board.setField(17, Mark.WW);
        board.setField(16, Mark.BB);
        board.setField(18, Mark.BB);
        board.setField(9, Mark.BB);
        board.setField(11, Mark.BB);
        board.setField(3, Mark.WW);
        board.setField(4, Mark.BB);
        board.setField(2, Mark.BB);
        board.setField(24, Mark.BB);

        assertTrue(board.isCaptured(Mark.WW));
        assertFalse(board.isCaptured(Mark.BB));
    }

    @Test
    void testMultipleCaptures() {
        board.setField(4, Mark.WW);
        board.setField(3, Mark.BB);
        board.setField(5, Mark.BB);
        board.setField(10, Mark.BB);
        board.setField(12, Mark.BB);
        board.setField(11, Mark.WW);
        board.setField(17, Mark.WW);
        board.setField(16, Mark.BB);
        board.setField(18, Mark.BB);

        assertTrue(board.isCaptured(Mark.WW));
    }

    @Test
    void testDeepCopy() {
        board.setField(0, Mark.BB);
        board.setField(43, Mark.WW);
        Board copy = board.deepCopy();
        assertEquals(Mark.BB, copy.getField(0));
        assertEquals(Mark.WW, copy.getField(43));
        copy.setField(5, Mark.WW);
        assertEquals(Mark.EMPTY, board.getField(5)); // Original should not be affected
    }

}
