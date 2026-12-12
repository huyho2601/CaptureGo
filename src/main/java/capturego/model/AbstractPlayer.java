package capturego.model;

/**
 * A player of a game.
 */
public abstract class AbstractPlayer implements Player {
    private final String name;

   
    public AbstractPlayer(String name) {
        this.name = name;
    }

    public abstract Move playMove(Game game, int decision);

    @Override
    public String toString() {
        return name;
    }
}
