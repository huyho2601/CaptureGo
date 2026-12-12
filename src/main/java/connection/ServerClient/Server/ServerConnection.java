package Connection.ServerClient.Server;

import Connection.ServerClient.Protocol.Protocol;
import Connection.Networking.SocketConnection;

import java.io.IOException;
import java.net.Socket;

public class ServerConnection extends SocketConnection {
    private ClientHandler clientHandler;

    /**
     * Create a new SocketConnection. This is not meant to be used directly.
     * Instead, the SocketServer and SocketClient classes should be used.
     *
     * @param socket the socket for this connection
     * @throws IOException if there is an I/O exception while initializing the
     *                     Reader/Writer objects
     */
    protected ServerConnection(Socket socket) throws IOException {
        super(socket);
    }

    /**
     * Handles a message received from the connection.
     *
     * @param message the message received from the connection
     */
    @Override
    protected void handleMessage(String message) {
        String[] split = message.split(Protocol.SEPARATOR);
        if (split.length > 1) {
            String command = split[0];
            switch (command) {
                case Protocol.HELLO -> clientHandler.initiateHandshake();
                case Protocol.MOVE -> clientHandler.sendMove(split[1]);
                case Protocol.LOGIN -> clientHandler.receiveUsername(split[1]);
                case Protocol.ERROR -> {
                }
                case Protocol.QUEUE -> {
                    if (split[1] != null) {
                        clientHandler.joinQueue(split[1]);
                    }
                }
                default -> this.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "UNKNOWN COMMAND: " + split[0]);
            }

        } else if (split[0].equals(Protocol.LIST) || split[0].equals(Protocol.VIEWQUEUE)
                || split[0].equals(Protocol.QUEUE)) {
            switch (split[0]) {
                case Protocol.QUEUE -> clientHandler.joinQueue(null);
                case Protocol.VIEWQUEUE -> clientHandler.viewQueue();
                case Protocol.LIST -> clientHandler.listRequest();
            }
        } else {
            this.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + "INVALID COMMAND: " + message);
        }
    }

    /**
     * Handles a disconnect from the connection, i.e., when the connection is
     * closed.
     */
    @Override
    protected void handleDisconnect() {
        clientHandler.handelDisconnection();
    }

    /**
     * start the connection to server.
     */
    @Override
    protected void start() {
        super.start();
    }

    /**
     * Establish the connection to instance of class ClientHandler.
     *
     * @param clientHandler
     */
    public void clientHandlerConnection(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }

    /**
     * Parse the messages received and send them to the assigned recipient.
     *
     * @param message
     */
    public void sendChatMessage(String message) {
        this.sendMessage(message);
    }

    /**
     * Send the message
     *
     * @param message the message to send
     * @return true if message sent successfully or false otherwise
     */
    @Override
    protected boolean sendMessage(String message) {
        return super.sendMessage(message);
    }
}
