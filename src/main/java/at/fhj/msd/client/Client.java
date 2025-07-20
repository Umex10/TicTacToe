package at.fhj.msd.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import at.fhj.msd.game.GameDetails;
import at.fhj.msd.model.Player;

/**
 * Client class to handle the connection and communication with the server.
 * It manages sending objects to the server and receiving responses like status
 * and player data.
 */
public class Client {

    private String host;
    private int pt;

    Socket socket;
    ObjectOutputStream oos;
    ObjectInputStream ois;

    /**
     * Constructs a new Client instance and establishes a connection to the server.
     *
     * @param host the hostname or IP address of the server (must not be null or
     *             empty)
     * @param pt   the pt number to connect to (must be between 1024 and 65535)
     * @throws IOException              if the connection to the server cannot be
     *                                  established
     * @throws IllegalArgumentException if the host is invalid or port is out of
     *                                  range
     */
    public Client(String host, int pt) throws IOException {
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("You must set a host!");
        }
        if (pt < 1024 || pt > 65535) {
            throw new IllegalArgumentException("Invalid value for pt");
        }

        this.host = host;
        this.pt = pt;

        this.socket = new Socket(this.host, this.pt);
        this.oos = new ObjectOutputStream(socket.getOutputStream());
        this.oos.flush();
        this.ois = new ObjectInputStream(socket.getInputStream());

    }

    /**
     * Sends an object (e.g., LoginObject or SignUpObject) to the server.
     *
     * @param obj the object to send to the server
     */
    public void ask(Object obj) {

        try {
            oos.reset();
            oos.writeObject(obj);
            oos.flush();

        } catch (IOException e) {
            System.out.println("Error while sending object from client to server");
            e.printStackTrace();
        }

    }

    public Object read() {

        try {
            Object object = ois.readObject();
            return object;

        } catch (IOException e) {
            System.out.println("Error while reading object recieved from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }

    }

    /**
     * Receives a Boolean status response from the server.
     * This typically indicates success or failure of a previous request.
     *
     * @return the status received from the server, or {@code null} if an error
     *         occurs
     */
    public Boolean getStatus() {
        try {

            Boolean status = (Boolean) ois.readObject();
            return status;

        } catch (IOException e) {
            System.out.println("Error while recieving status information (boolean) from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Receives a Player object from the server.
     * This is typically called after a successful login or signup operation.
     *
     * @return the Player object received from the server, or {@code null} if an
     *         error occurs
     */
    public Player getPlayer() {
        try {

            Player player = (Player) ois.readObject();
            return player;

        } catch (IOException e) {
            System.out.println("Error while recieving Player object from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Receives a {@link GameDetails} object from the server.
     * <p>
     * This method reads an object from the input stream and attempts to cast it
     * to a {@code GameDetails} instance. It is used to obtain the current
     * game state details sent by the server.
     * </p>
     *
     * @return the {@code GameDetails} received from the server, or {@code null} if
     *         an error occurs
     */
    public GameDetails getDetails() {
        try {

            GameDetails details = (GameDetails) ois.readObject();
            return details;

        } catch (IOException e) {
            System.out.println("Error while recieving GameDetails information from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Receives a {@link String} message from the server.
     * <p>
     * This method reads an object from the input stream and attempts to cast it
     * to a {@code String}. It is typically used to obtain textual messages or
     * commands sent by the server.
     * </p>
     *
     * @return the {@code String} message received from the server, or {@code null}
     *         if an error occurs
     */
    public String getString() {
        try {

            String message = (String) ois.readObject();
            return message;

        } catch (IOException e) {
            System.out.println("Error while recieving String message information from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Returns a string representation of this client, including host and port
     * information.
     *
     * @return a formatted string showing host and port
     */
    @Override
    public String toString() {
        return String.format("On host: %s and on pt: %d", this.host, this.pt);
    }

}
