package capturego;

public class InvalidMoveException extends Throwable {
    private final int index;

    /**
     * Constructor of class InvalidMoveException
     *
     * @param index index as move played
     */
    public InvalidMoveException(int index) {
        this.index = index;
    }

    /**
     * Generate the error message
     *
     * @return the error message to notify of invalid move
     */
    @Override
    public String getMessage() {
        return "Move at " + index + " is invalid. Please try with a different index.";
    }
}
