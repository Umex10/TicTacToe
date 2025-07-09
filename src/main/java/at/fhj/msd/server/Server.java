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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IllegalFormatFlagsException;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import at.fhj.msd.LoginObject;
import at.fhj.msd.SignUpObject;
import at.fhj.msd.controller.SignUp;

public class Server {

    private int pt;
    private int count;
    List<SignUpObject> signUpObjects;

    public Server(int pt) {
        if (pt < 1024 || pt > 65535) {
            throw new IllegalArgumentException("Invalid value for pt");
        }

        this.pt = pt;
        this.count = 0;
        this.signUpObjects = new ArrayList<>();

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
                return;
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

        System.out.println("Adding new account to list");
        this.signUpObjects.add(signUpObject);

        String json = returnJsonString(this.signUpObjects);

        write(json);

        System.out.println("Haloooooooooooooooo");
        writeToClient(oos, false);

    }

    public void write(String content) {

        try {
            System.out.println("writing new account to file");
            Files.writeString(Paths.get("data/data.json"), content);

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

    public String returnJsonString(List<SignUpObject> signUpObject) {
        Gson gs = new Gson();
        String json = gs.toJson(this.signUpObjects);
        return json;
    }

}
