package capturego.model;

public interface Player {

  public String getName();

  Move playMove(Game game, int decision);
}
