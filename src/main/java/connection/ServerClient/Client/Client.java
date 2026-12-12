package Connection.ServerClient.Client;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class Client {

    private ClientConnection clientConnection;
    private Set<ClientListener> listenerSet = new HashSet<>();

    /**
     * Constructor of class Client
     *
     * @param host address of server
     * @param port port to listen on
     */
    public Client(String host, int port) {
        try {
            clientConnection = new ClientConnection(host, port);
            clientConnection.establishConnection(this);
        } catch (IOException e) {
            System.out.println("Fail to establish connection with ClientConnection");
        }
    }

    /**
     * add a new client to listener set in order to receive message from server
     *
     * @param clientListener instance of class ClientListener
     */
    public void addListener(ClientListener clientListener) {
        listenerSet.add(clientListener);
    }

    /**
     * remove client when disconnecting to server.
     *
     * @param clientListener instance of class ClientListener
     */
    public void removeListener(ClientListener clientListener) {
        System.out.println("Client removed");
        listenerSet.remove(clientListener);
    }

    /**
     * Send message from client to class ClientConnection
     *
     * @param message the message to send
     */
    public void sendChatMessage(String message) {
        clientConnection.sendChatMessage(message);
    }

    /**
     * forward message to ClientTUI
     *
     * @param message message sent from server
     */
    public void receiveChatMessage(String message) {
        for (ClientListener listener : listenerSet) {
            listener.chatMessage(message);
        }
    }

    /**
     * Receive disconnection signal from server and forward it to client.
     */
    public void handleDisconnect() {
        for (ClientListener listener : listenerSet) {
            listener.connectionLost();
        }
    }

    /**
     * Announce the server the client left the server.
     */
    public void close() {
        clientConnection.close();
    }

    /**
     * Start to connect.
     */
    public void start() {
        clientConnection.start();
    }
}
