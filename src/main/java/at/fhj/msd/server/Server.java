package at.fhj.msd.server;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.lang.reflect.Type;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;

import java.nio.file.Paths;
import java.security.SecureRandom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import at.fhj.msd.controller.Leaderboard;
import at.fhj.msd.game.dto.GameDetails;
import at.fhj.msd.game.dto.Information;
import at.fhj.msd.game.dto.LeaderboardManager;
import at.fhj.msd.game.dto.Move;
import at.fhj.msd.game.dto.MoveMessage;
import at.fhj.msd.game.engine.Game;
import at.fhj.msd.game.engine.GamePlayer;
import at.fhj.msd.game.engine.GameSession;
import at.fhj.msd.game.strategy.EasyMove;
import at.fhj.msd.game.strategy.HardMove;
import at.fhj.msd.game.strategy.MediumMove;
import at.fhj.msd.game.strategy.MoveStrategy;
import at.fhj.msd.model.LeaderboardObject;
import at.fhj.msd.model.LoginObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;

/**
 * The {@code Server} class handles incoming client connections and processes
 * login, signup, and game requests for a TicTacToe application.
 * <p>
 * It listens for connections over a TCP socket and uses object streams for
 * communication. The server manages player accounts, leaderboard data, and
 * game sessions, persisting data to local JSON files.
 * <p>
 * Supported features:
 * <ul>
 * <li>Player login and signup</li>
 * <li>Game session management (singleplayer and multiplayer)</li>
 * <li>Leaderboard tracking and updates</li>
 * <li>Game logic and move processing for TicTacToe</li>
 * </ul>
 */
public class Server {

    private int pt;
    private int count;

    private List<SignUpObject> signUpObjects;
    private List<Player> players;
    private List<LeaderboardObject> leaderboard;

    Map<String, GameSession> games = new ConcurrentHashMap<>();

    // ? <<<--->>> Server Initialization & Startup <<<--->>>

    /**
     * Constructs a new server instance on the specified port.
     *
     * @param pt the pt to listen on; must be in the range [1024, 65535]
     * @throws IllegalArgumentException if the port is out of the valid range
     */
    public Server(int pt) {
        if (pt < 1024 || pt > 65535) {
            throw new IllegalArgumentException("Invalid value for pt");
        }

        this.pt = pt;
        this.count = 0;
        this.signUpObjects = new ArrayList<>();
        this.players = new ArrayList<>();
        this.leaderboard = new ArrayList<>();
    }

    /**
     * Starts the server and begins listening for new client connections.
     * Each new client is handled in a separate thread.
     */
    public void listen() {
        try (ServerSocket server = new ServerSocket(this.pt);) {

            System.out.println("Started to listen() for new connections...");

            while (true) {

                Socket socket = server.accept();
                System.out.printf("client #%d connected...\n", ++this.count);

                new Thread(() -> handleClient(socket)).start();

            }

        } catch (IOException e) {
            System.err.println("[ERROR] [listen()] Failed to accept client connection or bind ServerSocket.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ? <<<--->>> Client Handling & Management <<<--->>>

    /**
     * Handles communication with a single client through the given socket.
     * <p>
     * Processes login and signup requests, then enters the game menu loop
     * for further client-server communication (game, leaderboard, etc.).
     * Streams are managed with try-with-resources.
     *
     * @param socket the socket connected to the client
     */
    public void handleClient(Socket socket) {

        try (ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());) {

            while (true) {
                Object obj = ois.readObject();

                if (obj instanceof LoginObject) {
                    LoginObject loginObject = (LoginObject) obj;
                    boolean loginStatus = handleLogin(oos, ois, loginObject);
                    if (loginStatus) {

                        gameMenu(oos, ois);

                    }
                }
                if (obj instanceof SignUpObject) {
                    SignUpObject signUpObject = (SignUpObject) obj;
                    boolean signUpStatus = handleSignUp(oos, ois, signUpObject);
                    if (signUpStatus) {

                        gameMenu(oos, ois);

                    }

                }
            }

        } catch (EOFException e) {
            System.out.println("[INFO] [handleClient()] Client closed the connection (EOF reached).");
        } catch (IOException e) {
            System.err.println("[ERROR] [handleClient()] I/O error while communicating with the client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [handleClient()] Received unknown object type from client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
            System.out.println();
        }

    }

    // ? <<<--->>> Authentication & Account Management <<<--->>>

    /**
     * Processes a login attempt by verifying the provided credentials.
     * <p>
     * Checks if an account exists for the given email and verifies the key.
     * If successful, sends a confirmation and the {@link Player} data back to the
     * client.
     * If unsuccessful, sends a failure response.
     *
     * @param oos         the output stream to the client
     * @param ois         the input stream from the client (currently unused in this
     *                    method)
     * @param loginObject the login data provided by the client, containing email
     *                    and key
     * @return {@code true} if login was successful and player data was sent;
     *         {@code false} otherwise
     */
    public boolean handleLogin(ObjectOutputStream oos, ObjectInputStream ois, LoginObject loginObject) {

        System.out.println("handling login...");

        String email = loginObject.getEmail();
        if (checkForSignUpAccount(email)) {
            if (checkKey(loginObject)) {
                System.out.println("Successfully logged in");
                writeToClient(oos, true);
                Player player = getPlayer(email);
                sendPlayer(oos, player);
                return true;

            } else {
                System.out.println("The given key is wrong!");
            }

        }

        System.out.println("The login account was not found unfortunately \n");
        writeToClient(oos, false);
        return false;
    }

    /**
     * Processes a signup request by validating and saving new user data.
     * <p>
     * Checks if the email already exists. If so, sends a response indicating the
     * account exists and returns {@code false}.
     * Otherwise, assigns a unique ID, saves the new signup data,
     * updates persistent storage, sends a confirmation and the new {@link Player}
     * data,
     * and returns {@code true}.
     *
     * @param oos          the output stream to the client
     * @param ois          the input stream from the client (currently unused in
     *                     this method)
     * @param signUpObject the signup data provided by the client, containing email
     *                     and name
     * @return {@code true} if signup was successful and player data was sent;
     *         {@code false} if the email already exists
     */
    public boolean handleSignUp(ObjectOutputStream oos, ObjectInputStream ois, SignUpObject signUpObject) {

        System.out.println("handling SignUp...");

        String email = signUpObject.getEmail();
        if (checkForSignUpAccount(email)) {
            System.out.println("You already have an account! \n");
            writeToClient(oos, true);
            return false;
        }

        signUpObject.setId(uniqueID(6));
        System.out.println("Adding new account to the signUpObject list\n");
        this.signUpObjects.add(signUpObject);

        String json = jsonSignUp(this.signUpObjects);

        writeToFile("data/data.json", json);

        writeToClient(oos, false);

        Player player = new Player(signUpObject.getId(), signUpObject.getName());
        writePlayerListToFile(player);
        sendPlayer(oos, player);
        return true;

    }

    /**
     * Checks if an account with the given email exists in the signup list.
     *
     * @param email the email address to check
     * @return {@code true} if an account with the email exists, {@code false}
     *         otherwise
     */
    public boolean checkForSignUpAccount(String email) {

        getCurrentSignUpList();

        System.out.println("Checking if new list is empty inside checkForSignUpAccount...\n");

        if (this.signUpObjects.isEmpty()) {
            System.out.println("new list is empty");
            return false;
        }

        for (SignUpObject item : this.signUpObjects) {
            if (item.getEmail().equals(email)) {
                return true;
            }

        }
        return false;

    }

    /**
     * Checks if the provided key exists in any signup object.
     *
     * @param key the key to verify
     * @return {@code true} if the key is valid, {@code false} otherwise
     */
    public boolean checkKey(LoginObject loginObject) {

        for (SignUpObject item : this.signUpObjects) {
            if (item.getEmail().equals(loginObject.getEmail())) {
                if (item.getKey().equals(loginObject.getKey())) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Generates a unique 6-character alphanumeric ID.
     * The ID is checked against existing IDs to avoid duplicates.
     *
     * @return a unique ID string
     */
    public String uniqueID(int length) {

        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        int idLength = length;
        SecureRandom secRnd = new SecureRandom();

        StringBuilder sb = new StringBuilder(idLength);

        for (int i = 0; i < idLength; i++) {

            int index = secRnd.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }
        String id = sb.toString();

        if (checkId(id)) {
            uniqueID(length);
        } else {
            return id;
        }

        return null;

    }

    /**
     * Checks whether the given ID already exists in the signup list.
     *
     * @param id the ID to check
     * @return {@code true} if the ID already exists, {@code false} otherwise
     */
    public boolean checkId(String id) {

        boolean status = false;

        for (SignUpObject item : this.signUpObjects) {
            if (item.getId().equals(id)) {
                status = true;
                return status;
            }

        }

        return status;
    }

    /**
     * Reads the signup data JSON file and initializes the signup list.
     * If the file is empty or not readable, the list remains unchanged.
     */
    public void getCurrentSignUpList() {

        try {
            Gson gs = new Gson();
            File file2 = new File("data/data.json");
            System.out.println(file2.getAbsolutePath());
            String content = Files.readString(Paths.get("data/data.json"));

            if (content.equals("")) {
                System.out.println("content is " + content);
                return;
            }

            Type foundListType = new TypeToken<ArrayList<SignUpObject>>() {
            }.getType();

            List<SignUpObject> newList = gs.fromJson(content, foundListType);
            this.signUpObjects = newList;

        } catch (IOException e) {
            System.err.println("[ERROR] [getCurrentSignUpList()] Failed to read or parse 'data/data.json'.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Adds a new player to the persistent player list and writes it to file.
     *
     * @param player the player to add
     */
    public void writePlayerListToFile(Player player) {
        getCurrentPlayers();
        this.players.add(player);
        String jsonPlayer = jsonPlayer(this.players);
        writeToFile("data/player.json", jsonPlayer);
    }

    /**
     * Reads the player data JSON file and initializes the player list.
     * If the file is empty or not readable, the list remains unchanged.
     */
    public void getCurrentPlayers() {

        try {
            Gson gs = new Gson();
            String content = Files.readString(Paths.get("data/player.json"));

            if (content.equals("")) {
                System.out.println("content is " + content);
                return;
            }

            Type foundListType = new TypeToken<ArrayList<Player>>() {
            }.getType();

            List<Player> newList = gs.fromJson(content, foundListType);
            this.players = newList;

        } catch (IOException e) {
            System.err.println("[ERROR] [getCurrentPlayers()] Failed to read or parse 'data/player.json'.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the {@link Player} object associated with the given email.
     * Loads the current players and signup objects before searching.
     *
     * @param email the email address of the player to retrieve
     * @return the Player object if found, {@code null} otherwise
     */
    public Player getPlayer(String email) {

        getCurrentPlayers();

        for (SignUpObject item : this.signUpObjects) {
            if (item.getEmail().equals(email)) {
                String id = item.getId();

                for (Player player : this.players) {
                    if (player.getId().equals(id)) {
                        return player;
                    }
                }

            }

        }

        System.out.println("player id was not found! inside getPlayer...");
        return null;
    }

    /**
     * Converts the current signup objects list to a JSON string.
     *
     * @param signUpObject the list of signup objects to convert (currently unused
     *                     parameter)
     * @return the JSON string representation of signup objects
     */
    public String jsonSignUp(List<SignUpObject> signUpObject) {
        Gson gs = new Gson();
        String json = gs.toJson(this.signUpObjects);
        return json;
    }

    /**
     * Converts the current players list to a JSON string.
     *
     * @param players the list of players to convert (currently unused parameter)
     * @return the JSON string representation of players
     */
    public String jsonPlayer(List<Player> players) {
        Gson gs = new Gson();
        String json = gs.toJson(this.players);
        return json;
    }

    // ? <<<--->>> Leaderboard Management <<<--->>>

    /**
     * Handles leaderboard requests from the client, sending the current leaderboard
     * and waiting for a termination signal.
     *
     * @param oos the output stream to the client
     * @param ois the input stream from the client
     */
    public void handleLeaderboard(ObjectOutputStream oos, ObjectInputStream ois) {

        clearAndWrite(oos, LeaderboardManager.getLeaderboardList());

        while (true) {
            try {
                Object object = ois.readObject();
                String leaveScene = (String) object;
                if (leaveScene.equals("LEAVE_SCENE")) {
                    break;
                }

            } catch (ClassNotFoundException e) {
                System.err.println("[ERROR] [handleLeaderboard()] Failed to cast incoming object from client.");
                System.err.println("Cause: " + e.getMessage());
                e.printStackTrace();
            } catch (IOException e) {
                System.err.println("[ERROR] [handleLeaderboard()] I/O error while reading from client.");
                System.err.println("Cause: " + e.getMessage());
                e.printStackTrace();
            }
        }

    }

    /**
     * Adds a new leaderboard entry for a player if not already present.
     *
     * @param leaderboardObject the leaderboard entry to add
     */
    public void handleLeaderboardObject(LeaderboardObject leaderboardObject) {

        String playerID = leaderboardObject.getPlayerID();

        if (checkForLeaderboardObject(playerID)) {
            System.out.println("I have found you! \n");
            return;
        }

        this.leaderboard.add(leaderboardObject);
        System.out.println(this.leaderboard);

        String json = jsonLeaderboard(this.leaderboard);
        writeToFile("data/leaderboard.json", json);
    }

    /**
     * Creates a leaderboard entry for a GamePlayer (real or robot).
     *
     * @param gameplayer the GamePlayer to create an entry for
     * @param isRobot    true if the player is the robot, false otherwise
     */
    public void createLeaderboardObject(GamePlayer gameplayer, boolean isRobot) {

        LeaderboardObject leaderboardObject;

        if (!isRobot) {
            String playerID = gameplayer.getPlayer().getId();
            String name = gameplayer.getPlayer().getName();
            leaderboardObject = new LeaderboardObject(playerID, name);

        } else {
            leaderboardObject = new LeaderboardObject("#ROBOT", "ROBOT");
        }

        handleLeaderboardObject(leaderboardObject);

    }

    public void sortLeaderboardObjects() {

        Comparator<LeaderboardObject> multiComparator = Comparator
                .comparingInt(LeaderboardObject::getWins).reversed()
                .thenComparingInt(LeaderboardObject::getLosses)
                .thenComparing(Comparator.comparingInt(LeaderboardObject::getLongestStreak).reversed());

        Collections.sort(this.leaderboard, multiComparator);

        int place = 0;
        for (LeaderboardObject leaderboardObject : this.leaderboard) {
            leaderboardObject.setPlace(++place);
        }

    }

    /**
     * Checks if a leaderboard entry exists for the given player ID.
     *
     * @param playerID the player ID to check
     * @return {@code true} if an entry exists, {@code false} otherwise
     */
    public boolean checkForLeaderboardObject(String playerID) {

        if (this.leaderboard.isEmpty()) {
            System.out.println("Leaderboard list is empty!\n");
            return false;
        }

        for (LeaderboardObject item : this.leaderboard) {
            if (item.getPlayerID().equals(playerID)) {
                return true;
            }

        }
        return false;

    }

    /**
     * Retrieves the leaderboard entry for the given player ID.
     *
     * @param playerID the player ID to search for
     * @return the {@link LeaderboardObject} if found, {@code null} otherwise
     */
    public LeaderboardObject getLeaderboardObject(String playerID) {

        for (LeaderboardObject item : this.leaderboard) {

            if (item.getPlayerID().equals(playerID)) {
                return item;
            }

        }

        return null;
    }

    /**
     * Writes the current leaderboard list to the leaderboard file.
     */
    public void writeNewLeaderboardToFile() {
        String json = jsonLeaderboard(this.leaderboard);
        writeToFile("data/leaderboard.json", json);
    }

    /**
     * Reads the leaderboard data JSON file and initializes the leaderboard list.
     * If the file is empty or not readable, the list remains unchanged.
     */
    public void getCurrentLeaderboard() {

        try {
            Gson gs = new Gson();
            String content = Files.readString(Paths.get("data/leaderboard.json"));

            if (content.isEmpty()) {
                return;
            }

            System.out.println("TypefoundlistType");
            Type foundListType = new TypeToken<ArrayList<LeaderboardObject>>() {
            }.getType();

            List<LeaderboardObject> newList = gs.fromJson(content, foundListType);

            this.leaderboard = newList;

        } catch (IOException e) {
            System.err.println("[ERROR] [getCurrentLeaderboard()] I/O error while reading leaderboard.json.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Converts the current leaderboard list to a JSON string.
     *
     * @param leaderboard the list of leaderboard entries to convert
     * @return the JSON string representation of leaderboard entries
     */
    public String jsonLeaderboard(List<LeaderboardObject> leaderboard) {
        Gson gs = new Gson();
        String json = gs.toJson(leaderboard);
        return json;
    }

    // ? <<<--->>> Game Session Management <<<--->>>

    /**
     * Main menu loop for game mode selection and leaderboard access.
     * <p>
     * Handles requests for singleplayer, multiplayer, leaderboard, and leaderboard
     * updates.
     *
     * @param oos the output stream to the client
     * @param ois the input stream from the client
     */
    public void gameMenu(ObjectOutputStream oos, ObjectInputStream ois) {

        getCurrentLeaderboard();
        LeaderboardManager.setLeaderboardList(this.leaderboard);
        // List<LeaderboardObject> newLeaderboard =
        // LeaderboardManager.getLeaderboardList();

        try {
            while (true) {

                Object object = ois.readObject();
                String gamemode = (String) object;

                System.out.println("Selecting Game mode...");

                if (gamemode.equals("Mode1")) {
                    System.out.println("Accessing Mode1... \n");
                    updateMode1(oos, ois);
                } else if (gamemode.equals("Mode2")) {
                    System.out.println("Accessing Mode2... \n");
                    updateMode2(oos, ois);
                } else if (gamemode.equals("Leaderboard")) {
                    System.out.println("Accessing Leaderboard... \n");
                    handleLeaderboard(oos, ois);
                } else if (gamemode.equals("UPDATE_LIST")) {
                    System.out.println("Inside Update list request");
                    sortLeaderboardObjects();
                    LeaderboardManager.setLeaderboardList(this.leaderboard);
                    writeNewLeaderboardToFile();
                }
            }

        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [gameMenu()] Received object could not be cast to expected class.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        } catch (EOFException e) {
            System.out.println("[INFO] [gameMenu()] Client closed the connection cleanly.");
        } catch (IOException e) {
            System.err.println("[ERROR] [gameMenu()] I/O error while receiving game mode selection from client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Initializes and manages a new singleplayer game session with the connected
     * client.
     * <p>
     * Reads {@link GameDetails} from the client, assigns a unique game ID,
     * creates the game and players, sets up the difficulty and move strategies,
     * and starts the game loop by calling
     * {@link #gameMessages(ObjectOutputStream, ObjectInputStream, GameSession)}.
     *
     * @param oos the output stream to the client
     * @param ois the input stream from the client
     */
    public void updateMode1(ObjectOutputStream oos, ObjectInputStream ois) {
        try {
            Object object = ois.readObject();
            System.out.println("Creating new GameDetails object inside updateMode1...");
            GameDetails details = (GameDetails) object;
            String id = uniqueID(8);
            details.gameID = id;
            clearAndWrite(oos, details);

            Game game = new Game(details.boardstate);
            game.setSession(details.session);

            String difficulty = details.difficulty;
            Player realPlayer = details.player;
            MoveStrategy moveStrategy;

            if (difficulty.equals("Easy")) {
                moveStrategy = new EasyMove();
            } else if (difficulty.equals("Medium")) {
                moveStrategy = new MediumMove();
            } else {
                moveStrategy = new HardMove();
            }

            GamePlayer realGamePlayer = new GamePlayer(realPlayer, "X", null, true);
            System.out.println(realPlayer.getId());

            Player robotPlayer = new Player("#ROBOT", "Robot");
            getCurrentPlayers();
            boolean robotIsPlayer = false;
            for (Player p : this.players) {
                if (p.getId().equals(robotPlayer.getId())) {
                    robotIsPlayer = true;
                }
            }
            if (!robotIsPlayer) {
                writePlayerListToFile(robotPlayer);
            }

            GamePlayer robotGamePlayer = new GamePlayer(robotPlayer, "O", moveStrategy, false);
            Information whoStarts;

            if (game.start() == 0) {

                // not chaging turns... staying the same

                game.setGamePlayer(realGamePlayer, robotGamePlayer);
                game.currentPlayer = realGamePlayer;

                whoStarts = new Information(id, "X_STARTS");
                clearAndWrite(oos, whoStarts);

            } else {

                // changing turns

                realGamePlayer.setMyTurn(false);
                robotGamePlayer.setMyTurn(true);

                game.setGamePlayer(realGamePlayer, robotGamePlayer);
                game.currentPlayer = robotGamePlayer;

                whoStarts = new Information(id, "O_STARTS");
                clearAndWrite(oos, whoStarts);
            }

            boolean hasAccount1 = checkForLeaderboardObject(realGamePlayer.getPlayer().getId());

            boolean hasAccount2 = checkForLeaderboardObject(robotGamePlayer.getPlayer().getId());

            if (!hasAccount1) {
                createLeaderboardObject(realGamePlayer, false);

            }
            if (!hasAccount2) {

                createLeaderboardObject(robotGamePlayer, true);
            }

            GameSession gameSession = new GameSession(id, game, moveStrategy);
            games.put(id, gameSession);

            gameMessages(oos, ois, gameSession);

        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [updateMode1()] Received object could not be cast to expected class.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println(
                    "[ERROR] [updateMode1()] I/O error while reading GameDetails or communicating with client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    public void updateMode2(ObjectOutputStream oos, ObjectInputStream ois) {

        try {

            Object object = ois.readObject();
            String localPlayerName = (String) object;
            System.out.println(localPlayerName);

            Object object2 = ois.readObject();
            GameDetails details = (GameDetails) object2;
            String id = uniqueID(8);
            details.gameID = id;
            clearAndWrite(oos, details);

            Game game = new Game(details.boardstate);
            game.setSession(details.session);

            Player realPlayer = details.player;
            Player localPlayer = new Player("#LOCAL", localPlayerName);

            GamePlayer realGamePlayer = new GamePlayer(realPlayer, "X", null, true);
            System.out.println(realPlayer.getId());

            GamePlayer localGamePlayer = new GamePlayer(localPlayer, "O", null, false);

            Information whoStarts;

            if (game.start() == 0) {

                // not chaging turns... staying the same

                game.setGamePlayer(realGamePlayer, localGamePlayer);
                game.currentPlayer = realGamePlayer;

                whoStarts = new Information(id, "X_STARTS");
                clearAndWrite(oos, whoStarts);

            } else {

                // changing turns

                realGamePlayer.setMyTurn(false);
                localGamePlayer.setMyTurn(true);

                game.setGamePlayer(realGamePlayer, localGamePlayer);
                game.currentPlayer = localGamePlayer;

                whoStarts = new Information(id, "O_STARTS");
                clearAndWrite(oos, whoStarts);
            }

            boolean hasAccount = checkForLeaderboardObject(realGamePlayer.getPlayer().getId());

            if (!hasAccount) {
                createLeaderboardObject(realGamePlayer, false);
            }

            GameSession gameSession = new GameSession(id, game, null);
            games.put(id, gameSession);

            gameMessages(oos, ois, gameSession);

        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [updateMode2()] Received object could not be cast to expected class.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println(
                    "[ERROR] [updateMode2()] I/O error while reading GameDetails or communicating with client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Manages the main game message loop between server and client.
     * <p>
     * Processes incoming messages related to moves, game state updates, and control
     * commands.
     * Replys accordingly by updating game state, sending acknowledgments, or
     * terminating the session.
     *
     * @param oos         the output stream to the client
     * @param ois         the input stream from the client
     * @param gameSession the current game session associated with the client
     */
    public void gameMessages(ObjectOutputStream oos, ObjectInputStream ois, GameSession gameSession) {
        try {
            boolean status = true;
            while (status) {
                Object object = ois.readObject();
                if (object instanceof MoveMessage) {
                    MoveMessage moveMessage = (MoveMessage) object;
                    String gameID = moveMessage.gameID;
                    GameSession gameSession2 = games.get(gameID);

                    if (!gameSession2.equals(gameSession)) {
                        return;
                    }

                    String action = moveMessage.action;
                    Game game = gameSession2.game;

                    if (action.equals("MOVE_ROBOT")) {
                        Move move = gameSession.moveStrategy.makeMove(game.field);
                        game.field[move.r][move.c] = game.currentPlayer.getSymbol();
                        clearAndWrite(oos, move);

                    } else if (action.equals("MOVE_PLAYER")) {

                        if (game.field[moveMessage.row][moveMessage.col].isEmpty()) {
                            game.field[moveMessage.row][moveMessage.col] = game.currentPlayer.getSymbol();

                            Information info = new Information(gameID, "MOVE_OK");

                            clearAndWrite(oos, info);

                        } else {

                            Information info = new Information(gameID, "MOVE_NOT_OK");
                            clearAndWrite(oos, info);

                            continue;
                        }
                    }

                } else if (object instanceof Information) {
                    Information info = (Information) object;
                    String gameID = info.gameID;
                    GameSession gameSession2 = games.get(gameID);

                    if (!gameSession2.equals(gameSession)) {

                        return;
                    }

                    String action = info.action;
                    Game game = gameSession2.game;
                    if (action.equals("GET_CURRENT_GAMEPLAYER")) {

                        clearAndWrite(oos, game.currentPlayer);

                    } else if (action.equals("GET_WIN_TIE_STATUS")) {

                        clearAndWrite(oos, game.isWin);
                        clearAndWrite(oos, game.isTie);

                    } else if (action.equals("UPDATE_GAME")) {

                        game.updateGame();
                    } else if (action.equals("GET_CURRENT_ARRAY")) {

                        clearAndWrite(oos, game.field);

                    } else if (action.equals("GET_WINNER")) {

                        String winner = game.getWinner().getSymbol();
                        clearAndWrite(oos, winner);

                    } else if (action.equals("UPDATE_LEADERBOARD_WIN")) {

                        GamePlayer winner = game.getWinner();
                        GamePlayer looser = game.getLooser();

                        updateWinLoss(winner, looser);

                    } else if (action.equals("UPDATE_LEADERBOARD_TIE")) {

                        GamePlayer realPlayer = game.getGamePlayer1();
                        GamePlayer variablePlayer = game.getGamePlayer2(); // Could be robot or local player...

                        updateTie(realPlayer, variablePlayer);

                    } else if (action.equals("RESTART_GAME")) {

                        status = false;
                        break;
                    }

                }

            }
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [gameMessages()] Received object could not be cast to expected class.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("[ERROR] [gameMessages()] I/O error while communicating with client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ? <<<--->>> Game Statistics & Updates <<<--->>>

    /**
     * Updates win/loss statistics for the winner and loser in the leaderboard.
     *
     * @param winner the winning GamePlayer
     * @param looser the losing GamePlayer
     */
    public void updateWinLoss(GamePlayer winner, GamePlayer looser) {

        // Cases:
        // 1. real player vs. robot
        // 2. robot vs. real player
        // 3. real player vs. local player
        // 4. local player vs. real player

        LeaderboardObject realPlayer;
        LeaderboardObject robot = getLeaderboardObject("#ROBOT");

        if (!winner.getPlayer().getId().equals("#ROBOT") && looser.getPlayer().getId().equals("#ROBOT")) {

            realPlayer = getLeaderboardObject(winner.getPlayer().getId());

            realPlayer.updateStats("WIN");
            robot.updateStats("LOSS");

        } else if (winner.getPlayer().getId().equals("#ROBOT") && !looser.getPlayer().getId().equals("#ROBOT")) {
            realPlayer = getLeaderboardObject(looser.getPlayer().getId());

            realPlayer.updateStats("LOSS");
            robot.updateStats("WIN");
        } else if (!winner.getPlayer().getId().equals("#LOCAL") && looser.getPlayer().getId().equals("#LOCAL")) {
            realPlayer = getLeaderboardObject(winner.getPlayer().getId());
            realPlayer.updateStats("WIN");
        } else {
            realPlayer = getLeaderboardObject(looser.getPlayer().getId());
            realPlayer.updateStats("LOSS");
        }

    }

    /**
     * Updates tie statistics for both players in the leaderboard.
     *
     * @param gamePlayer1 the first GamePlayer
     * @param gamePlayer2 the second GamePlayer
     */
    public void updateTie(GamePlayer gamePlayer1, GamePlayer gamePlayer2) {

        // ? Cases:
        // 1. real player vs. robot
        // 2. robot vs. real player
        // 3. real player vs. local player
        // 4. local player vs. real player

        LeaderboardObject realPlayer;
        LeaderboardObject robot = getLeaderboardObject("#ROBOT");

        if (!gamePlayer1.getPlayer().getId().equals("#ROBOT") && gamePlayer2.getPlayer().getId().equals("#ROBOT")) {
            realPlayer = getLeaderboardObject(gamePlayer1.getPlayer().getId());

            realPlayer.updateStats("TIE");
            robot.updateStats("TIE");

        } else if (gamePlayer1.getPlayer().getId().equals("#ROBOT")
                && gamePlayer2.getPlayer().getId().equals("#ROBOT")) {
            realPlayer = getLeaderboardObject(gamePlayer2.getPlayer().getId());

            realPlayer.updateStats("TIE");
            robot.updateStats("TIE");
        } else if (!gamePlayer1.getPlayer().getId().equals("#LOCAL")
                && gamePlayer2.getPlayer().getId().equals("#LOCAL")) {
            realPlayer = getLeaderboardObject(gamePlayer1.getPlayer().getId());
            realPlayer.updateStats("TIE");
        } else {
            realPlayer = getLeaderboardObject(gamePlayer2.getPlayer().getId());
            realPlayer.updateStats("TIE");
        }

    }

    // ? <<<--->>> Communication & File Utilities <<<--->>>

    /**
     * Writes an object to the client, resetting the stream before sending.
     *
     * @param oos    the output stream to the client
     * @param object the object to send
     */
    public void clearAndWrite(ObjectOutputStream oos, Object object) {
        try {
            oos.reset();
            oos.writeObject(object);
            oos.flush();

        } catch (IOException e) {
            System.err.println("[ERROR] [clearAndWrite] I/O error while writing object to client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Writes the given content to the specified file path.
     *
     * @param filePath the path to the file
     * @param content  the string content to write
     */
    public void writeToFile(String filePath, String content) {

        try {
            System.out.println("writing new account to file inside writeToFile... \n");
            Files.writeString(Paths.get(filePath), content);

        } catch (IOException e) {
            System.err.println("[ERROR] [writeToFile] I/O error while writing content to file.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Sends a boolean value to the client, typically to indicate success or
     * failure.
     *
     * @param oos    the output stream to the client
     * @param status the boolean value to send
     */
    public void writeToClient(ObjectOutputStream oos, boolean status) {
        try {
            System.out.println("Sending boolean inside writeToClient...\n");
            oos.writeObject(status);
            oos.flush();

        } catch (IOException e) {
            System.err.println("[ERROR] [writeToClient] I/O error while sending boolean to client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Sends a {@link Player} object to the client.
     *
     * @param oos    the output stream to the client
     * @param player the player object to send
     */
    public void sendPlayer(ObjectOutputStream oos, Player player) {
        try {
            System.out.println("Sending player inside sendPlayer...\n");
            oos.writeObject(player);
            oos.flush();

        } catch (IOException e) {
            System.err.println("[ERROR] [sendPlayer] I/O error while sending Player object to client.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
