package capturego.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Board {

  public static final int DIM = 7;
  public static final String GAP = "     ";
  private final ArrayList<String> NUMBERING = new ArrayList<>();
  static String PLAYLINE = "";
  static String BOARDLINE = "";
  private final Set<Integer> whites = new HashSet<>();
  private final Set<Integer> blacks = new HashSet<>();
  private final String RED = "\u001B[31m";
  private final String BLUE = "\u001B[34m";
  private final String RESET = "\u001B[0m";

  private Mark[] fields = new Mark[DIM * DIM];

  public Board() {

    for (int i = 0; i < DIM; i++) {

      PLAYLINE += "+";
      BOARDLINE += "|";
      if (i != DIM - 1) {
        PLAYLINE += "---";
        BOARDLINE += "   ";
      }

      int count = 0;
      StringBuilder s = new StringBuilder();
      for (int row = 0; row < DIM; row++) {
        boolean firstCol = true;
        for (int col = 0; col < DIM; col++) {
          if (firstCol) {
            s.append(count);
            firstCol = false;
          } else {
            if (count < 10) {
              s.append("---").append(count);
            } else {
              s.append("--").append(count);
            }
          }
          count++;
        }

        NUMBERING.add(String.valueOf(s));
        NUMBERING.add(BOARDLINE);
        s.setLength(0); // reset StringBuilder s
      }
    }

    for (int i = 0; i < fields.length; i++) {
      fields[i] = Mark.EMPTY;
    }
  }

  public Board deepCopy() {
    Board boardCopy = new Board();
    for (int i = 0; i < DIM * DIM; i++) {
      boardCopy.fields[i] = fields[i];
    }
    return boardCopy;
  }

  /**
   * Returns true if index is a valid index of a field on the board.
   *
   * @return true if 0 <= index < DIM*DIM
   */
  public boolean isField(int index) {
    return index >= 0 && index < DIM * DIM;
  }

  /**
   * Returns the content of the field i.
   *
   * @param i the number of the field
   * @return the mark on the field
   */
  public Mark getField(int i) {
    if (isField(i)) {
      return fields[i];
    }
    return null;
  }

  /**
   * Returns true if the field i is empty.
   *
   * @param i the index of the field
   * @return true if the field is empty
   */
  public boolean isEmptyField(int i) {
    if (isField(i)) {
      return this.fields[i] == Mark.EMPTY;
    }
    return false;
  }

  /**
   * Tests if the whole board is full.
   *
   * @return true if all fields are occupied
   */
  public boolean isFull() {
    for (int i = 0; i < DIM * DIM; i++) {
      if (this.fields[i].equals(Mark.EMPTY)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns true if the game is over. The game is over when there is a winner
   * or the whole board is full.
   *
   * @return true if the game is over
   */
  public boolean gameOver() {
    return this.isFull() || this.hasWinner();
  }

  /**
   * Checks if the mark m has been captured. A mark is captured mean it has lost
   * and the other mark has won
   *
   * @param m the mark of interest
   * @return true if the mark has been captured
   */
  public boolean isCaptured(Mark m) {
    Set<Integer> visited = new HashSet<>();
    for (int i = 0; i < DIM * DIM; i++) {
      if (fields[i] == m && !visited.contains(i)) {
        if (!groupHasLiberty(i, m, visited)) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean groupHasLiberty(int start, Mark m, Set<Integer> visited) {
    Deque<Integer> stack = new ArrayDeque<>();
    stack.push(start);
    visited.add(start);
    boolean hasLiberty = false;

    while (!stack.isEmpty()) {
      int index = stack.pop();
      for (int n : neighbors(index)) {
        if (fields[n] == Mark.EMPTY) {
          hasLiberty = true;
        } else if (fields[n] == m && visited.add(n)) {
          stack.push(n); // same colour, not seen yet → part of the group
        }
      }
    }
    return hasLiberty;
  }

  private List<Integer> neighbors(int index) {
    List<Integer> result = new ArrayList<>();

    int row = index / DIM;
    int col = index % DIM;

    if (row > 0) {
      result.add(index + DIM);
    }
    if (row < DIM - 1) {
      result.add(index - DIM);
    }
    if (col > 0) {
      result.add(index - 1);
    }
    if (col < DIM - 1) {
      result.add(index + 1);
    }
    return result;
  }

  /**
   * Returns true if the game has a winner. This is the case when one of the
   *
   * @return true if the game has a winner.
   */
  public boolean hasWinner() {
    return isCaptured(Mark.WW) || isCaptured(Mark.BB);
  }

  @Override
  public String toString() {
    StringBuilder s = new StringBuilder();

    for (int i = 0; i < DIM; i++) {
      StringBuilder row = new StringBuilder();
      for (int j = 0; j < DIM; j++) {
        int index = i * DIM + j;

        Mark mark = getField(index);
        String content;

        if (mark == Mark.BB) {
          content = RED + "B" + RESET;
        } else if (mark == Mark.WW) {
          content = BLUE + "W" + RESET;
        } else {
          content = "+";
        }

        if (j < DIM - 1) {
          row.append(content).append("---");
        } else {
          row.append(content);
        }
      }
      s.append(row).append(GAP).append(NUMBERING.get(i * 2));

      if (i < DIM - 1) {
        s.append("\n").append(BOARDLINE).append(GAP).append(BOARDLINE).append("\n");
      }
    }

    return s.toString();
  }

  /**
   * Empties all fields of this board (i.e., let them refer to the value
   * Mark.EMPTY).
   */
  public void reset() {
    for (int i = 0; i < DIM * DIM; i++) {
      this.fields[i] = Mark.EMPTY;
    }
    whites.clear();
    blacks.clear();
    NUMBERING.clear();
    PLAYLINE = "";
    BOARDLINE = "";
  }

  public void setField(int i, Mark m) {
    if (isField(i)) {
      fields[i] = m;
      if (m == Mark.BB) {
        blacks.add(i);
      } else {
        whites.add(i);
      }
    }
  }

  public static void main(String[] args) {
    Board board = new Board();
    board.setField(8, Mark.BB);
    board.setField(1, Mark.WW); 
    board.setField(7, Mark.WW); 
    board.setField(9, Mark.WW); 
    System.out.println(board.isCaptured(Mark.BB)); 
    board.setField(15, Mark.WW); 
    System.out.println(board.isCaptured(Mark.BB)); // true
    System.out.println(board);
  }

}
