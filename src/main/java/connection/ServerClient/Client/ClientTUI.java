package Connection.ServerClient.Client;

import Connection.ServerClient.Protocol.Protocol;
import capturego.HumanPlayer;
import capturego.ai.ComputerPlayer;
import capturego.ai.NaiveStrategy;
import capturego.ai.SmartStrategy;
import capturego.ai.SmarterStrategy;
import capturego.model.Board;
import capturego.model.CaptureGoGame;
import capturego.model.CaptureGoMove;
import capturego.model.Mark;

import java.util.Objects;
import java.util.Scanner;

public class ClientTUI implements ClientListener {

    private final String QUIT = "0";
    private final String HELP = "help";
    private boolean inGameMode = false;
    private boolean loggedin = false;
    private boolean serverResponse = false;
    private boolean isMyTurn = false;
    private boolean isAI = true;
    private boolean AIInQueue = false;
    private String myName = "";
    private Mark myMark;
    private String myOpponent = "";
    private Mark opponentMark;
    private Board board;
    private Client client;
    private CaptureGoGame myGame;
    private ComputerPlayer myPlayer;
    private final String EASY = "easy";
    private final String SMART = "smart";
    private final String SMARTER = "smarter";
    private final String QUEUE = "1";
    private final String LIST = "3";
    private final String VIEWQUEUE = "2";

    public static void main(String[] args) {
        ClientTUI clientTUI = new ClientTUI();
        clientTUI.runTUI();
    }

    /**
     * Ensure entered move is integer
     *
     * @param move move played by player
     * @return true if move is integer, false otherwise
     */
    private static boolean isInteger(String move) {
        char[] charArray = move.toCharArray();
        for (char character : charArray) {
            if (!Character.isDigit(character)) {
                return false;
            }
        }
        return true;
    }

    /**
     * run ClientTUI
     */
    private void runTUI() {

        boolean waitingForGame = false;
        boolean notQuit = true;
        Scanner input = new Scanner(System.in);

        // pre-step 1: Choose player mode
        playerMode(input);

        // Step 1: Handle connection to the server
        while (!serverResponse) {
            System.out.print("Enter the server address(leave blank for localhost): ");
            String serverAddress = input.nextLine();
            if (Objects.equals(serverAddress, "")) {
                serverAddress = "localhost";
            }
            System.out.print("Enter the port number(leave blank for 7777): ");
            String port = input.nextLine();
            if (Objects.equals(port, "")) {
                port = "7777";
            }
            try {
                System.out.println("Attempt to connect to server...");

                this.client = new Client(serverAddress, Integer.parseInt(port));
                client.start();
                client.addListener(this);
                serverResponse = true;
                System.out.println("Connection successful");
            } catch (Exception e) {
                System.out.println("Connect to server failed... Please try again");
            }
        }
        serverResponse = false;

        // Allow time for server handshake messages
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Step 2: Send initial HELLO message to the server
        sendHello();

        // Wait for HELLO response from the server
        while (!serverResponse) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for server response.");
                return; // Exit if interrupted
            }
        }

        // Step 3: Prompt user to log in to the server.
        serverResponse = false;
        while (!loggedin) {
            System.out.print("Enter your username to log in to the server: ");

            if (!isAI) {
                myName = input.nextLine();
            } else {
                myName = myPlayer.getStrategy().getName();
                System.out.println(myName);
            }
            String loginMessage = Protocol.LOGIN + Protocol.SEPARATOR + myName;
            client.sendChatMessage(loginMessage);

            System.out.println("Waiting for server response...");
            // Wait until the server confirms login
            while (!serverResponse) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Interrupted while waiting for server response.");
                    return; // Exit if interrupted
                }
            }
            serverResponse = false;
        }

        // Step 4: Display help menu
        help();

        // Step 5: Handle user commands
        String command = null;
        if (isAI) { // AI player

            while (notQuit) {
                while (!AIInQueue) {
                    client.sendChatMessage(Protocol.QUEUE);
                    System.out.println("AI player has joined the queue");
                    AIInQueue = true;
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("Interrupting thread operation...");
                    ;
                }

                if (inGameMode && isMyTurn) {
                    CaptureGoMove AIMove;
                    AIMove = (CaptureGoMove) myPlayer.playMove(myGame, 0);
                    String move = String.valueOf(AIMove.getIndex());
                    String moveToBePlayed = Protocol.MOVE + Protocol.SEPARATOR + move;
                    client.sendChatMessage(moveToBePlayed);
                }

            }
        } else { // Human player
            while (notQuit) {

                command = input.nextLine();

                if (inGameMode) {

                    String move = null;
                    if (command.equalsIgnoreCase(HELP)) {
                        help();
                    } else {
                        while (!isInteger(command)) {
                            System.out.println("Invalid move");
                            command = input.nextLine();
                        }
                    }
                    move = command;

                    String moveToBePlayed = Protocol.MOVE + Protocol.SEPARATOR + move;
                    client.sendChatMessage(moveToBePlayed);

                } else {
                    String[] splitCommand = command.split(Protocol.SEPARATOR);
                    switch (splitCommand[0]) {
                        case QUEUE -> {
                            if (splitCommand.length > 1) {
                                client.sendChatMessage(Protocol.QUEUE + Protocol.SEPARATOR + splitCommand[1]);
                            } else {
                                client.sendChatMessage(Protocol.QUEUE);
                            }
                            waitingForGame = !waitingForGame;
                            if (waitingForGame) {
                                System.out.println("waiting to play game...");
                            } else {
                                System.out.println("left queue");
                            }
                        }
                        case VIEWQUEUE -> client.sendChatMessage(Protocol.VIEWQUEUE);
                        case LIST -> client.sendChatMessage(Protocol.LIST);
                        case QUIT -> {
                            notQuit = false;
                            client.removeListener(this);
                            client.close();
                        }
                        default -> System.out.println("Option is not valid");
                    }
                    if (inGameMode) {
                        continue;
                    }
                }
            }
        }
    }

    /**
     * Send HELLO message to server.
     */
    private void sendHello() {
        String helloMessage = Protocol.HELLO + Protocol.SEPARATOR + "I want to connect";
        System.out.println(helloMessage);
        client.sendChatMessage(helloMessage);
    }

    /**
     * Prompt client to choose desired player
     *
     * @param input instance of Scanner
     */
    private void playerMode(Scanner input) {
        System.out.println("""
                Choose your player mode (leave blank for human):
                - human
                - easy
                - smart
                - smarter""");
        // reference server does not like emojis :'( 😎🤓🤩🤯
        boolean determined = false;
        while (!determined) {
            String mode = input.nextLine();
            switch (mode) {
                case EASY -> {
                    this.myPlayer = new ComputerPlayer(myMark, new NaiveStrategy());
                    determined = true;
                }
                case SMART -> {
                    this.myPlayer = new ComputerPlayer(myMark, new SmartStrategy());
                    determined = true;
                }
                case SMARTER -> {
                    this.myPlayer = new ComputerPlayer(myMark, new SmarterStrategy());
                    determined = true;
                }
                case "" -> {
                    determined = true;
                    isAI = false;
                }
                default -> System.out.println("Invalid player mode");
            }
        }
    }

    /**
     * Print help menu to console
     */
    private void help() {
        System.out.println(
                """
                        CaptureGo options:
                        - 1: queue in for game
                        * Enter 1~<queue identity> to join available queues or create a new one. Otherwise, you will get assigned to default queue.
                        * Repeat the same command to quit queue
                        - 2: see all available queues for game
                        - 3: see list of logged in players.
                        - 0: exit
                        - help: open game instruction during the game""");
    }

    /**
     * Displays game-specific instructions to the console.
     */
    private void gameInstruction() {
        System.out.println("*******************************************");
        System.out.println(
                """
                        CaptureGo guideline:
                        - First player will get assigned to black stone, represented as B, second player has white stone, represented as W.\s
                        - During the game mode, player can only enter valid move from 0 to 48, invalid moves shall be discarded
                        - First one to capture opponent will win""");
        System.out.println("*******************************************");
    }

    /**
     * Handles server messages and executes appropriate actions.
     *
     * @param message the message received from the server
     */
    @Override
    public void chatMessage(String message) {
        // System.out.println(message);
        if (message.startsWith(Protocol.ERROR) || message.startsWith(Protocol.HELLO)) {
            System.out.println(message);
            if (message.startsWith(Protocol.HELLO)) {
                serverResponse = true;
            }
        }
        if (message.startsWith(Protocol.VIEWQUEUE)) {
            String queue = message.replaceFirst("^" + Protocol.VIEWQUEUE + Protocol.SEPARATOR, "");
            System.out.println(queue);
        }
        if (message.startsWith(Protocol.LIST)) {
            String[] split = message.split(Protocol.SEPARATOR);
            String list = "Clients: " + split[1];
            for (int i = 2; i < split.length; i++) {
                list += ", " + split[i];
            }
            System.out.println(list);
        }
        if (message.startsWith(Protocol.LOGIN) || message.startsWith(Protocol.ALREADYLOGGEDIN)) {
            handleLogin(message);
        }
        if (message.startsWith(Protocol.MOVE)) {
            myBoard(message);
        }
        if (message.startsWith(Protocol.NEWGAME)) {
            handleNewGame(message);
        }
        if (message.startsWith(Protocol.GAMEOVER)) {
            handleGameOver(message);
        }
    }

    /**
     * Handles login-related messages from the server.
     *
     * @param message the login-related message received from the server
     */
    private void handleLogin(String message) {
        if (message.startsWith(Protocol.LOGIN)) {
            loggedin = true;
            serverResponse = true;
            System.out.println("Login successful!");
        } else if (message.equals("ALREADYLOGGEDIN")) {
            serverResponse = true;
            System.out.println("This username is already logged in. Please try again with a different username.");
        } else {
            System.out.println("Login failed. Please try again.");
        }
    }

    /**
     * Handles the start of a new game and initializes the game board.
     *
     * @param message the NEWGAME message received from the server
     */
    private void handleNewGame(String message) {
        inGameMode = true;
        board = new Board();

        gameInstruction();

        System.out.println("game mode is on");

        String[] splitName = message.split(Protocol.SEPARATOR); // NEWGAME~Player 1~Player 2

        myOpponent = (myName.equals(splitName[1])) ? splitName[2] : splitName[1];
        System.out.println("My player: " + myName);
        System.out.println("My opponent: " + myOpponent);

        // Simulate game for AI
        if (isAI) {
            if (myPlayer.getStrategy().getName().equals(splitName[1])) {
                // my AI is the first player
                this.myGame = new CaptureGoGame(myPlayer, new HumanPlayer(splitName[2]));
            } else {
                // my client is the second player
                this.myGame = new CaptureGoGame(new HumanPlayer(splitName[1]), myPlayer);
            }
        }

        myMark = (myName.equals(splitName[1])) ? Mark.BB : Mark.WW;
        opponentMark = (myMark == Mark.BB) ? Mark.WW : Mark.BB;

        isMyTurn = myName.equals(splitName[1]);

        System.out.println("Current Player: " + splitName[1]);
        System.out.println(board.toString());
    }

    /**
     * Handles the end of the game and resets the game state.
     *
     * @param message the GAMEOVER message received from the server
     */
    private void handleGameOver(String message) {

        String[] splitMessage = message.split(Protocol.SEPARATOR);
        if (splitMessage[1].equals(Protocol.VICTORY)) {
            System.out.println("Winner: " + splitMessage[2]);
        } else if (splitMessage[1].equals(Protocol.DISCONNECT)) {
            System.out.println("Player " + splitMessage[2] + " disconnects to server");
        } else if (splitMessage[1].equals(Protocol.DRAW)) {
            System.out.println("It's a draw");
        }

        if (isAI) {
            myGame = null;
            AIInQueue = false;
        }
        inGameMode = false;
        System.out.println("game mode is off");
        myOpponent = "";
        myMark = null;
        opponentMark = null;
        board = null;
    }

    /**
     * Updates the game board based on a move message from the server.
     *
     * @param move the MOVE message received from the server
     */
    private void myBoard(String move) {
        String[] split = move.split(Protocol.SEPARATOR); // MOVE~move~owner's move
        int index = Integer.parseInt(split[1]);
        CaptureGoMove moveInGame;

        if (isAI) { // If AI player mode
            if (isMyTurn) {
                moveInGame = new CaptureGoMove(index, myMark);
                myGame.doMove(moveInGame);
                board.setField(index, myMark); // Play my move on the board
                System.out.println("My move played at: " + index);
            } else {
                moveInGame = new CaptureGoMove(index, opponentMark);
                myGame.doMove(moveInGame);
                board.setField(index, opponentMark); // Play opponent's move on the board
                System.out.println("Opponent's move played at: " + index);
            }
        } else { // If human player mode
            if (isMyTurn) {
                board.setField(index, myMark); // Play my move on the board
                System.out.println("My move played at: " + index);
            } else {
                board.setField(index, opponentMark); // Play opponent's move on the board
                System.out.println("Opponent's move played at: " + index);
            }
        }

        System.out.println(board.toString());
        isMyTurn = !isMyTurn; // Toggle turn

        // Notify whose turn it is
        if (!board.gameOver()) {
            System.out.println("Current Player: " + (isMyTurn ? myName : myOpponent));
        }
    }

    /**
     * Notify about the disconnection to server
     */
    @Override
    public void connectionLost() {
        System.out.println("Server disconnected :(");
    }
}