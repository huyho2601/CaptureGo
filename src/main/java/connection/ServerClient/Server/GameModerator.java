package Connection.ServerClient.Server;

import Connection.ServerClient.Protocol.Protocol;
import capturego.HumanPlayer;
import capturego.model.AbstractPlayer;
import capturego.model.CaptureGoGame;
import capturego.model.CaptureGoMove;

public class GameModerator {

    private ClientHandler client1;
    private ClientHandler client2;
    private AbstractPlayer player1;
    private AbstractPlayer player2;
    private CaptureGoGame game;

    /**
     * Constructor of class GameModerator.
     *
     * @param client1 first client joining the game
     * @param client2 second client joining the game
     */
    public GameModerator(ClientHandler client1, ClientHandler client2) {
        this.client1 = client1;
        this.client2 = client2;

        this.player1 = new HumanPlayer(client1.getUsername());
        client1.setPlayer(player1);

        this.player2 = new HumanPlayer(client2.getUsername());
        client2.setPlayer(player2);

        game = new CaptureGoGame(player1, player2);
    }

    /**
     * Handle the moves sent by both clients.Ensure no valid moves should be played
     * as well as players can only play their moves in their turns.
     *
     * @param clientHandler client who sends the move
     * @param playerMove    move as integer sent by client
     */
    public synchronized void playMove(ClientHandler clientHandler, int playerMove) {

        AbstractPlayer currentPlayer = (game.getCurrentPlayer() == player1) ? player1 : player2;
        CaptureGoMove move;

        if (game.isGameover()) {
            gameover(null);
        } else if ((move = (CaptureGoMove) currentPlayer.playMove(game, playerMove)) != null) {

            if (game.getCurrentPlayer() == clientHandler.getPlayer()) {

                if (game.isValidMove(move)) {
                    game.doMove(move);

                    client1.sendChatMessage(Protocol.MOVE + Protocol.SEPARATOR + playerMove + Protocol.SEPARATOR
                            + game.getCurrentPlayer());
                    client2.sendChatMessage(Protocol.MOVE + Protocol.SEPARATOR + playerMove + Protocol.SEPARATOR
                            + game.getCurrentPlayer());

                    game.getTurn();

                    if (game.isGameover()) {
                        gameover(null);
                    }
                }

            } else {
                clientHandler.sendChatMessage(Protocol.ERROR + Protocol.SEPARATOR + "Not your move");
            }
        } else {
            clientHandler.sendChatMessage(Protocol.ERROR + Protocol.SEPARATOR + "Unable to play this move");
        }
    }

    /**
     * Determine the final result of the game and notify all participating players.
     *
     * @param clientHandler instance of class ClientHandler, used to detect if any
     *                      client disconnects to server in the middle of the game
     */
    public void gameover(ClientHandler clientHandler) {
        if (clientHandler != null) { // handle the case when one play disconnects to server
            client1.sendChatMessage(Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.DISCONNECT + Protocol.SEPARATOR
                    + clientHandler.getUsername());
            client2.sendChatMessage(Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.DISCONNECT + Protocol.SEPARATOR
                    + clientHandler.getUsername());
        } else if (game.getWinner() == player1) {
            client1.sendChatMessage(
                    Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.VICTORY + Protocol.SEPARATOR + player1);
            client2.sendChatMessage(
                    Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.VICTORY + Protocol.SEPARATOR + player1);
        } else if (game.getWinner() == player2) {
            client1.sendChatMessage(
                    Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.VICTORY + Protocol.SEPARATOR + player2);
            client2.sendChatMessage(
                    Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.VICTORY + Protocol.SEPARATOR + player2);
        } else {
            client1.sendChatMessage(Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.DRAW);
            client2.sendChatMessage(Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.DRAW);
        }

        // Terminate the game
        client1.putInGame(null);
        client2.putInGame(null);
    }

}
