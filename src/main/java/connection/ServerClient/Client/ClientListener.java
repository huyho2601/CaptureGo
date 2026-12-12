package Connection.ServerClient.Client;

public interface ClientListener {

    /**
     * send the message to client who extend this class interface ClientListener
     *
     * @param message message to be sent to client
     */
    public void chatMessage(String message);

    /**
     * Called when the connection to the server is lost.
     */
    public void connectionLost();
}
