package Connection.ServerClient.Server;

import Connection.ServerClient.Protocol.Protocol;
import capturego.model.AbstractPlayer;

public class ClientHandler {

    private String username;
    private MainServer mainServer;
    private ServerConnection serverConnection;
    private AbstractPlayer player;
    private GameModerator gameModerator;
    private boolean handshake = false;

    /**
     * Constructor of client handler.
     *
     * @param serverConnection instance of class ServerConnection
     */
    public ClientHandler(ServerConnection serverConnection) {
        this.serverConnection = serverConnection;
    }

    /**
     * Receive username from client and forward to server.
     * If handshake protocol hasn't been established yet, send a reminder message.
     *
     * @param username username of client
     */
    public void receiveUsername(String username) {
        if (handshake) {
            mainServer.handleLogin(this, username);
        } else {
            serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "HANDSHAKE MANDATE");
        }
    }

    /**
     * Receive registered username from client. If the username is new, accept it;
     * deny otherwise.
     *
     * @param username username sent by client
     * @param message  message sent to client in case of username denial
     * @param accepted boolean express username has been accepted.
     */
    public void processUsername(String username, String message, boolean accepted) {
        if (accepted) {
            this.username = username;
        } else {
            serverConnection.sendMessage(message);
        }
    }

    /**
     * Receive MOVE from a client and forward to the server.
     * If handshake protocol hasn't been established yet, send a reminder message.
     *
     * @param message message containing MOVE from client
     */
    public void sendMove(String message) {
        if (handshake) {
            if (username != null) {
                if (isInteger(message)) {
                    gameModerator.playMove(this, Integer.parseInt(message));
                } else {
                    serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "CAN'T READ YOUR MOVE");
                }
            } else {
                serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "PLEASE LOG IN TO SERVER FIRST");
            }
        } else {
            serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "HANDSHAKE MANDATE");
        }

    }

    /**
     * Make sure the move is of type integer
     *
     * @param move move played by player
     * @return true if it's integer; false otherwise
     */
    private boolean isInteger(String move) {
        char[] charArray = move.toCharArray();
        for (char everyChar : charArray) {
            if (!Character.isDigit(everyChar)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Acknowledge the handshake
     */
    public void initiateHandshake() {
        handshake = true;
        serverConnection.sendMessage(Protocol.HELLO + Protocol.SEPARATOR + "Welcome to CaptureGo game server"
                + Protocol.SEPARATOR + Protocol.NAMEDQUEUE);
    }

    /**
     * Notify server the corresponding client has left the server.
     */
    public void handelDisconnection() {
        if (gameModerator != null) {
            gameModerator.gameover(this);
        }
        mainServer.removeClient(this);
    }

    /**
     * Establish the connection with instance of ServerConnection
     *
     * @param mainServer instance of class ChatServer
     */
    public void chatServerConnection(MainServer mainServer) {
        this.mainServer = mainServer;
    }

    /**
     * send message to client
     *
     * @param message message sent by sender
     */
    public void sendChatMessage(String message) {
        // System.out.println("client: " + message);
        serverConnection.sendChatMessage(message);
    }

    /**
     * Send the request for list to server.
     */
    public void listRequest() {
        if (handshake) {
            if (username != null) {
                mainServer.handleListRequest(this);
            } else {
                serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "PLEASE LOG IN TO SERVER FIRST");
            }
        } else {
            serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "HANDSHAKE MANDATE");
        }
    }

    /**
     * Handle joining queue request of client.
     */
    public void joinQueue(String queue) {
        if (handshake) {
            if (username != null) {
                mainServer.addQueue(this, queue);
            } else {
                serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "PLEASE LOG IN TO SERVER FIRST");
            }
        } else {
            serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "HANDSHAKE MANDATE");
        }
    }

    public void viewQueue() {
        if (handshake) {
            if (username != null) {
                mainServer.viewQueue(this);
            } else {
                serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "PLEASE LOG IN TO SERVER FIRST");
            }
        } else {
            serverConnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "HANDSHAKE MANDATE");
        }
    }

    /**
     * Establish connection between client and game moderator.
     *
     * @param gameModerator instance of class GameModerator
     */
    public void putInGame(GameModerator gameModerator) {
        this.gameModerator = gameModerator;
    }

    /**
     * Establish connection between client and player representing that client in
     * game.
     *
     * @param player
     */
    public void setPlayer(AbstractPlayer player) {
        this.player = player;
    }

    /**
     * Return username of client.
     *
     * @return username registered by client
     */
    public String getUsername() {
        return username;
    }

    /**
     * Return associating player of this client.
     *
     * @return associating player of this client
     */
    public AbstractPlayer getPlayer() {
        return player;
    }

}
