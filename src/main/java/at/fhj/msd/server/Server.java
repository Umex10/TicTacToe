package at.fhj.msd.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import at.fhj.msd.LoginObject;
import at.fhj.msd.SignUpObject;
import at.fhj.msd.controller.SignUp;

public class Server {

    private int pt;
    private int count;

    public Server(int pt) {
        if (pt < 1024 || pt > 65535) {
            throw new IllegalArgumentException("Invalid value for pt");
        }

        this.pt = pt;
        this.count = 0;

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
                    handleLogin(socket, loginObject);
                }
                if (obj instanceof SignUpObject) {
                    SignUpObject signUpObject = (SignUpObject) obj;
                    handleSignUp(socket, signUpObject);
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

    public void handleLogin(Socket socket, LoginObject loginObject) {
        System.out.println("Recieved Login Data!");
    }

    public void handleSignUp(Socket socket, SignUpObject signUpObject) {
        System.out.println("Recieved SignUp-object");
    }

}
