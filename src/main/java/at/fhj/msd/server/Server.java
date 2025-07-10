package at.fhj.msd.server;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Type;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IllegalFormatFlagsException;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import at.fhj.msd.controller.SignUp;
import at.fhj.msd.model.LoginObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;


public class Server {

    private int pt;
    private int count;
    private List<SignUpObject> signUpObjects;
    private List<Player> players;

    public Server(int pt) {
        if (pt < 1024 || pt > 65535) {
            throw new IllegalArgumentException("Invalid value for pt");
        }

        this.pt = pt;
        this.count = 0;
        this.signUpObjects = new ArrayList<>();
        this.players = new ArrayList<>();

    }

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

    public void writeToFile(String filePath, String content) {

        try {
            System.out.println("writing new account to file");
            Files.writeString(Paths.get(filePath), content);

        } catch (IOException e) {
            System.out.println("Error while writing into file");
            e.printStackTrace();
        }

    }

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

    public String jsonSignUp(List<SignUpObject> signUpObject) {
        Gson gs = new Gson();
        String json = gs.toJson(this.signUpObjects);
        return json;
    }

    public String jsonPlayer(List<Player> players) {
        Gson gs = new Gson();
        String json = gs.toJson(this.players);
        return json;
    }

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
