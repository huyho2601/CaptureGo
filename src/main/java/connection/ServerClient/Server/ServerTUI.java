package Connection.ServerClient.Server;

import Connection.InvalidPortException;

import java.io.IOException;
import java.util.Objects;
import java.util.Scanner;

public class ServerTUI {

    /**
     * Checks if a given string is a valid port number.
     *
     * @param port the input string
     * @return true if the port is valid
     * @throws InvalidPortException if the port is invalid
     */
    private static boolean isValidPort(String port) {
        int portNumber;
        try {
            portNumber = Integer.parseInt(port);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port: Port must be a number.");
            return false;
        }

        if (portNumber < 0 || portNumber > 65535) {
            System.out.println("Invalid port: " + port + ". port number must be from 0 to 65535");
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        boolean validPort = false;
        String portNumber = "";

        while (!validPort) {
            System.out.print("Enter your port number(leave blank for 7777): ");
            portNumber = input.nextLine();
            if (Objects.equals(portNumber, "")) {
                portNumber = "7777";
            }
            if (isValidPort(portNumber)) {
                validPort = true;
            }
            if (validPort) {
                try {
                    int port = Integer.parseInt(portNumber);
                    MainServer mainServer = new MainServer(port);
                    System.out.println("Server is starting on port " + mainServer.getPort() + "...");
                    mainServer.acceptConnections();
                } catch (IOException e) {
                    validPort = false;
                    System.out.println("This port is already in use! Please provide a different port number.");
                }
            }
        }
    }
}
