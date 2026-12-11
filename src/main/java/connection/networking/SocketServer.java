package Connection.networking;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public abstract class SocketServer {

  private final ServerSocket serverSocket;

  /**
   * Creates a new Server that listens for connections on the given port
   * 
   * @param port the port on which this server listens for connections
   * @throws IOException if an I/O error occurs when opening the socket
   */
  protected SocketServer(int port) throws IOException {
    serverSocket = new ServerSocket(port);
  }

  /**
   * Returns the port on which this server is listening for connections
   * 
   * @return port on which this server is listening for connections
   */
  protected int getPort() {
    return serverSocket.getLocalPort();
  }

  /**
   * Accepts connections and starts a new thread for each connection.
   * 
   * @throws IOException if an I/O error occurs when waiting for a connection
   */
  protected void acceptConnections() throws IOException {
    while (!serverSocket.isClosed()) {
      try {
        Socket socket = serverSocket.accept();
        handleConnection(socket);
      } catch (SocketException ignored) {
        // TODO: handle exception
      }

    }
  }

  /**
   * Closes the server socket. This will cause the server to stop accepting new
   * connections.
   */
  protected synchronized void close() {
    try {
      if (!serverSocket.isClosed())
        serverSocket.close();
    } catch (IOException ignored) {
      // ignore, we are closing the server socket anyway
    }
  }

  /**
   * Creates a new connection handler for the given socket.
   * 
   * @param socket the socket for the connection
   */
  protected abstract void handleConnection(Socket socket);

}
