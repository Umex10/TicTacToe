package at.fhj.msd.server;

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

import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import at.fhj.msd.model.LoginObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;

/**
 * The {@code Server} class handles incoming client connections and processes
 * login
 * and signup requests.
 * <p>
 * It listens for connections over a TCP socket and uses object streams for
 * communication.
 * Client data is persisted to local JSON files.
 */
public class Server {

    private int pt;
    private int count;
    private List<SignUpObject> signUpObjects;
    private List<Player> players;

    /**
     * Constructs a new server instance on the specified port.
     *
     * @param pt the port to listen on; must be in the range [1024, 65535]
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
            System.out.println("Error occured on Server site while listening for new connections!");
            e.printStackTrace();

        }
    }

    /**
     * Handles communication with a single client.
     * Processes login or signup requests via object input/output streams.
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
                    handleLogin(oos, ois, loginObject);
                }
                if (obj instanceof SignUpObject) {
                    SignUpObject signUpObject = (SignUpObject) obj;
                    handleSignUp(oos, ois, signUpObject);
                }

            }

        } catch (IOException e) {
            System.out.println("Error occured on Server site while handling the client");
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.out.println("The recieved object could not be matched with a class");
            e.printStackTrace();
        }

    }

    /**
     * Processes a login attempt by verifying credentials and sending back the
     * player data.
     *
     * @param oos         the output stream to the client
     * @param ois         the input stream from the client
     * @param loginObject the login data provided by the client
     */
    public void handleLogin(ObjectOutputStream oos, ObjectInputStream ois, LoginObject loginObject) {

        System.out.println("handling login...");

        String email = loginObject.getEmail();
        if (checkForAccount(email)) {
            if (checkKey(loginObject.getKey())) {
                System.out.println("Successfully logged in");
                writeToClient(oos, true);
                Player player = getPlayer(email);
                sendPlayer(oos, player);

            } else {
                System.out.println("The given key is wrong!");
            }

        }

        System.out.println("The login account was not found unfortunately");
        writeToClient(oos, false);

    }

    /**
     * Processes a signup request, saves the new user data,
     * and responds with a new {@link Player} object.
     *
     * @param oos          the output stream to the client
     * @param ois          the input stream from the client
     * @param signUpObject the signup data provided by the client
     */
    public void handleSignUp(ObjectOutputStream oos, ObjectInputStream ois, SignUpObject signUpObject) {

        System.out.println("handling handleSignUP...");

        String email = signUpObject.getEmail();
        if (checkForAccount(email)) {
            System.out.println("You already have an account!");
            writeToClient(oos, true);
            return;
        }

        signUpObject.setId(uniqueID());
        System.out.println("Adding new account to list");
        this.signUpObjects.add(signUpObject);

        String json = jsonSignUp(this.signUpObjects);

        writeToFile("data/data.json", json);

        System.out.println("Haloooooooooooooooo");
        writeToClient(oos, false);

        Player player = new Player(signUpObject.getId(), signUpObject.getName());
        getCurrentPlayers();
        this.players.add(player);
        sendPlayer(oos, player);

        String jsonPlayer = jsonPlayer(this.players);

        writeToFile("data/player.json", jsonPlayer);

    }

    /**
     * Writes the given content to the specified file path.
     *
     * @param filePath the path to the file
     * @param content  the string content to write
     */
    public void writeToFile(String filePath, String content) {

        try {
            System.out.println("writing new account to file");
            Files.writeString(Paths.get(filePath), content);

        } catch (IOException e) {
            System.out.println("Error while writing into file");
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
            System.out.println("Sending boolean");
            oos.writeObject(status);
            oos.flush();

        } catch (IOException e) {
            System.out.println("Error while sending data to client");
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
            System.out.println("Sending player");
            oos.writeObject(player);
            oos.flush();

        } catch (IOException e) {
            System.out.println("Error while sending data to client");
            e.printStackTrace();
        }
    }

    /**
     * Checks if an account with the given email exists in the signup list.
     *
     * @param email the email address to check
     * @return {@code true} if an account with the email exists, {@code false}
     *         otherwise
     */
    public boolean checkForAccount(String email) {

        boolean status = false;

        getCurentList();

        System.out.println("Checking if new list is empty");

        if (this.signUpObjects.isEmpty()) {
            System.out.println("new list is empty");
            return status;
        }

        for (SignUpObject item : this.signUpObjects) {
            System.out.println("checking if current item is equal to new created object");
            if (item.getEmail().equals(email)) {
                status = true;
                System.out.println("status" + status);
                return status;
            }

        }
        return status;

    }

    /**
     * Checks if the provided key exists in any signup object.
     *
     * @param key the key to verify
     * @return {@code true} if the key is valid, {@code false} otherwise
     */
    public boolean checkKey(String key) {

        boolean status = false;

        for (SignUpObject item : this.signUpObjects) {
            System.out.println("Checking if key is equal to login");
            if (item.getKey().equals(key)) {
                status = true;
                System.out.println("status" + status);
                return status;
            }

        }

        return status;
    }

    /**
     * Generates a unique 6-character alphanumeric ID.
     * The ID is checked against existing IDs to avoid duplicates.
     *
     * @return a unique ID string
     */
    public String uniqueID() {

        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        int idLength = 6;
        SecureRandom secRnd = new SecureRandom();

        StringBuilder sb = new StringBuilder(idLength);

        for (int i = 0; i < idLength; i++) {

            int index = secRnd.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }
        String id = sb.toString();

        if (checkId(id)) {
            uniqueID();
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
            System.out.println("Checking if key is equal to login");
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
    public void getCurentList() {
        Gson gs = new Gson();

        try {
            File file2 = new File("data/data.json");
            System.out.println(file2.getAbsolutePath());
            String content = Files.readString(Paths.get("data/data.json"));

            System.out.println("Checkig if content is ''");
            if (content.equals("")) {
                System.out.println("content is " + content);
                return;
            }

            System.out.println("content is not zero. handling Typesafety");

            Type foundListType = new TypeToken<ArrayList<SignUpObject>>() {
            }.getType();

            List<SignUpObject> newList = gs.fromJson(content, foundListType);
            this.signUpObjects = newList;

            System.out.println("Initialized new list: " + this.signUpObjects);

        } catch (IOException e) {

            System.out.println("Error while reading file");
            e.printStackTrace();

        }
    }

    /**
     * Reads the player data JSON file and initializes the player list.
     * If the file is empty or not readable, the list remains unchanged.
     */
    public void getCurrentPlayers() {
        Gson gs = new Gson();

        try {

            String content = Files.readString(Paths.get("data/player.json"));

            System.out.println("Checkig if content is ''");
            if (content.equals("")) {
                System.out.println("content is " + content);
                return;
            }

            System.out.println("content is not zero. handling Typesafety");

            Type foundListType = new TypeToken<ArrayList<Player>>() {
            }.getType();

            List<Player> newList = gs.fromJson(content, foundListType);
            this.players = newList;

            System.out.println("Initialized new list: " + this.players);

        } catch (IOException e) {

            System.out.println("Error while reading file");
            e.printStackTrace();

        }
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
            System.out.println("checking if current item is equal to new created object");
            if (item.getEmail().equals(email)) {
                String id = item.getId();
                System.out.println("The id: " + id);

                System.out.println(players);

                for (Player player : this.players) {
                    System.out.println("getting player object");
                    if (player.getId().equals(id)) {
                        return player;
                    }
                }

            }

        }

        System.out.println("player id was not found!");
        return null;
    }

}
