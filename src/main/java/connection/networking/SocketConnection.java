package Connection.Networking;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.Socket;

public abstract class SocketConnection {

  private final Socket socket;
  private final BufferedReader in;
  private final BufferedWriter out;
  private boolean started = false;

  /**
   * Create the socket connection
   * 
   * @param socket socket for connection
   * @throws IOException I/O exception while initializing the Reader/Writer
   *                     objects
   */
  protected SocketConnection(Socket socket) throws IOException {
    this.socket = socket;
    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
  }

  /**
   * Make a new TCP connection to the given host and port.
   * 
   * @param host the address of the server to connect to
   * @param port the port of the server to connect to
   * @throws IOException if the connection cannot be made or there was some other
   *                     I/O problem
   */
  protected SocketConnection(InetAddress host, int port) throws IOException {
    this(new Socket(host, port));
  }

  /**
   * Make a new TCP connection to the given host and port.
   * 
   * @param host the address of the server to connect to
   * @param port the port of the server to connect to
   * @throws IOException if the connection cannot be made or there was some other
   *                     I/O problem
   */
  protected SocketConnection(String host, int port) throws IOException {
    this(new Socket(host, port));
  }

  protected void start() {
    if (started) {
      throw new IllegalStateException("Cannot start a SocketConnection twice");
    }

    started = true;
    Thread thread = new Thread(this::receiveMessages);
    thread.start();
  }

  private void receiveMessages() {
    handleStart();
    try {
      String inputLine;
      while ((inputLine = in.readLine()) != null) {
        handleMessage(inputLine);
      }
    } catch (IOException e) {
      // ignore the exception, just close the connection
    } finally {
      close();
      handleDisconnect();
    }
  }

  protected boolean sendMessage(String message) {
    try {
      out.write(message);
      out.newLine();
      out.flush();
      return true;
    } catch (IOException e) {
      // if an error occurred while writing, close the connection and return false
      close();
      return false;
    }
  }

  /**
   * Close the network connection
   */
  protected void close() {
    try {
      socket.close();
    } catch (IOException ignored) {
      // // do nothing, the connection is already closed
    }
  }

  /**
   * Start receiving messages and call methods of the given handler to handle the
   * messages.
   */
  protected void handleStart() {
    // do nothing by default
  }

  /**
   * Handles a message received from the connection.
   * 
   * @param message the message received from the connection
   */
  protected abstract void handleMessage(String message);

  /**
   * Handles a disconnect from the connection, i.e., when the connection is
   * closed.
   */
  protected abstract void handleDisconnect();

}
