package Connection.ServerClient.Client;

import Connection.ServerClient.Protocol.Protocol;
import Connection.Networking.SocketConnection;

import java.io.IOException;

public class ClientConnection extends SocketConnection {

    private Client client;

    /**
     * Make a new TCP connection to the given host and port.
     * The receiving thread is not started yet. Call start on the returned
     * SocketConnection to start receiving messages.
     *
     * @param host the address of the server to connect to
     * @param port the port of the server to connect to
     * @throws IOException if the connection cannot be made or there was some other
     *                     I/O problem
     */
    protected ClientConnection(String host, int port) throws IOException {
        super(host, port);
    }

    /**
     * Establish connection to ChatClient class.
     *
     * @param client instance of ChatClient
     */
    public void establishConnection(Client client) {
        this.client = client;
    }

    /**
     * Handles a message received from the connection.
     *
     * @param message the message received from the connection
     */
    @Override
    protected void handleMessage(String message) {
        client.receiveChatMessage(message);
    }

    /**
     * Handles a disconnect from the connection, i.e., when the connection is
     * closed.
     */
    @Override
    protected void handleDisconnect() {
        client.handleDisconnect();
    }

    /**
     * start the connection.
     */
    @Override
    protected void start() {
        super.start();
    }

    /**
     * Send message from client to server.
     *
     * @param message the message to send
     * @return superclass
     */
    @Override
    protected boolean sendMessage(String message) {
        return super.sendMessage(message);
    }

    /**
     * Parse the message in required protocol and send it to server
     *
     * @param message the message to send
     */
    public void sendChatMessage(String message) {
        this.sendMessage(message);
    }

    /**
     * End the connection to server
     */
    @Override
    protected void close() {
        super.close();
    }
}
