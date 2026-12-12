package Connection.ServerClient.Server;

import Connection.ServerClient.Protocol.Protocol;
import Connection.Networking.SocketServer;

import java.io.IOException;
import java.net.Socket;
import java.util.*;

public class MainServer extends SocketServer {
  private final Set<ClientHandler> clientSet = new HashSet<>();
  private final Set<String> usernameRecord = new HashSet<>();
  private final Map<String, LinkedList<ClientHandler>> namedQueue = new HashMap<>();
  private final String DEFAULT = "default";

  /**
   * Constructs a new MainServer
   *
   * @param port the port to listen on
   * @throws IOException if the server socket cannot be created, for example,
   *                     because the port is already bound.
   */
  public MainServer(int port) throws IOException {
    super(port);
    namedQueue.putIfAbsent(DEFAULT, new LinkedList<>());
  }

  /**
   * Returns the port on which this server is listening for connections.
   *
   * @return the port on which this server is listening for connections
   */
  @Override
  public int getPort() {
    return super.getPort();
  }

  /**
   * Accepts connections and starts a new thread for each connection.
   * This method will block until the server socket is closed, for example by
   * invoking closeServerSocket.
   *
   * @throws IOException if an I/O error occurs when waiting for a connection
   */
  @Override
  public void acceptConnections() throws IOException {
    super.acceptConnections();
  }

  /**
   * Closes the server socket. This will cause the server to stop accepting new
   * connections.
   * If called from a different thread than the one running acceptConnections,
   * then that thread will return from
   * acceptConnections.
   */
  @Override
  public synchronized void close() {
    super.close();
  }

  /**
   * Creates a new connection handler for the given socket.
   *
   * @param socket the socket for the connection
   * @return the connection handler
   */
  @Override
  protected synchronized void handleConnection(Socket socket) {
    try {
      ServerConnection serverConnection = new ServerConnection(socket);
      ClientHandler clientHandler = new ClientHandler(serverConnection);
      serverConnection.clientHandlerConnection(clientHandler);
      clientHandler.chatServerConnection(this);
      addClient(clientHandler);
      serverConnection.start();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Acknowledge a client by adding them to the list of clients.
   *
   * @param clientHandler client handler of a client
   */
  public void addClient(ClientHandler clientHandler) {
    clientSet.add(clientHandler);
    System.out.println("New client has joined the server!");
  }

  /**
   * Received newly registered username from client. If this username has been
   * registered, deny this username;
   * otherwise, save this username to system.
   *
   * @param client   client who sends username.
   * @param username username sent by client.
   */
  public synchronized void handleLogin(ClientHandler client, String username) {
    if (!usernameRecord.contains(username)) {
      usernameRecord.add(username);
      client.processUsername(username, null, true);
      client.sendChatMessage(Protocol.LOGIN);
      System.out.println("Client " + client + " logged in with username: " + username);
    } else {
      client.processUsername(username, Protocol.ALREADYLOGGEDIN, false);
    }
  }

  /**
   * Remove the client from the list.
   *
   * @param clientHandler client handler of a client
   */
  public synchronized void removeClient(ClientHandler clientHandler) {
    for (Map.Entry<String, LinkedList<ClientHandler>> entry : namedQueue.entrySet()) {
      entry.getValue().remove(clientHandler);
    }
    // queue.remove(clientHandler);
    usernameRecord.remove(clientHandler.getUsername());
    clientSet.remove(clientHandler);
    System.out.println("Client " + clientHandler.getUsername() + " has left server");
    System.out.println("remove " + clientHandler);
  }

  /**
   * Repond to LIST request of client by sending current logged in clients in
   * system.
   *
   * @param clientHandler client who sends a list request
   */
  public synchronized void handleListRequest(ClientHandler clientHandler) {
    StringBuilder stringName = new StringBuilder();
    stringName.append(Protocol.LIST);
    for (ClientHandler client : clientSet) {
      if (client.getUsername() != null) {
        stringName.append(Protocol.SEPARATOR);
        stringName.append(client.getUsername());
      }
    }
    System.out.println(stringName);
    clientHandler.sendChatMessage(String.valueOf(stringName));
    // clientHandler.sendListClients(String.valueOf(stringName));
  }

  /**
   * Add client to queue for game, every two clients at top of the queue will be
   * removed and then put in game.
   * If receive the queue request for the second time, remove that client from the
   * queue.
   *
   * @param clientHandler client who wants to join queue for game
   */
  public synchronized void addQueue(ClientHandler clientHandler, String name) {

    String queue;
    if (name != null) {
      // if the receiving name is of type string with value of null
      queue = (name.equals("null")) ? DEFAULT : name;
    } else {
      // if the receiving name is of type null
      queue = (name == null) ? DEFAULT : name;
    }

    // Search for this client is different queue and then remove him from that queue
    for (Map.Entry<String, LinkedList<ClientHandler>> queueEntry : namedQueue.entrySet()) {
      if (!queueEntry.getKey().equals(queue) && queueEntry.getValue().contains(clientHandler)) {
        queueEntry.getValue().remove(clientHandler);
        System.out.println("Client " + clientHandler.getUsername() + " has left queue " + queueEntry.getKey());
      }
    }

    // If the queue does not exist, create it with given name
    namedQueue.putIfAbsent(queue, new LinkedList<>());

    LinkedList<ClientHandler> chosenQueue = namedQueue.get(queue);

    // Ensure client can't join the same queue twice
    if (!chosenQueue.contains(clientHandler)) {
      chosenQueue.add(clientHandler);
      System.out.println("Client " + clientHandler.getUsername() + " has joined queue " + queue + " for game");

      if (chosenQueue.size() >= 2) {
        ClientHandler playerOne = chosenQueue.poll();
        ClientHandler playerTwo = chosenQueue.poll();
        GameModerator game = new GameModerator(playerOne, playerTwo);
        playerOne.putInGame(game);
        playerTwo.putInGame(game);
        System.out.println("New game starts with " + playerOne.getUsername() + " (player 1)" +
            " vs " + playerTwo.getUsername() + " (player 2)");
        playerOne.sendChatMessage(Protocol.NEWGAME + Protocol.SEPARATOR + playerOne.getUsername() + Protocol.SEPARATOR
            + playerTwo.getUsername());
        playerTwo.sendChatMessage(Protocol.NEWGAME + Protocol.SEPARATOR + playerOne.getUsername() + Protocol.SEPARATOR
            + playerTwo.getUsername());
      }
    } else {
      // Client wish to leave queue
      System.out.println("Client " + clientHandler.getUsername() + " has left queue " + queue);
      chosenQueue.remove(clientHandler);
    }

  }

  /**
   * Send list of current queues to client who requested it.
   *
   * @param clientHandler client who request view queue
   */
  public synchronized void viewQueue(ClientHandler clientHandler) {
    Set<String> allQueues = namedQueue.keySet();
    String queues = "Queue: ";
    for (String queue : allQueues) {
      queues += queue + " ";
      System.out.println(queue);
    }
    clientHandler.sendChatMessage(Protocol.VIEWQUEUE + Protocol.SEPARATOR + queues);
  }

}
