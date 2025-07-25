package at.fhj.msd.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Client class to handle the connection and communication with the server.
 * It manages sending objects to the server and receiving responses like status
 * and player data.
 */
public class Client {

    private String host;
    private int pt;

    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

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
            System.err.println("[ERROR] [ask] I/O error while sending object from client to server.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Reads an object sent by the server.
     * <p>
     * This method waits for an object to be received from the server via the
     * {@link ObjectInputStream}.
     * It handles potential exceptions during the reading process, such as
     * {@link IOException} or
     * {@link ClassNotFoundException}, and returns the received object.
     * </p>
     * <p>
     * If an error occurs during the reading process:
     * <ul>
     * <li>An error message is printed to the console.</li>
     * <li>{@code null} is returned to indicate that the object could not be
     * read.</li>
     * </ul>
     * </p>
     *
     * @return the object received from the server, or {@code null} if an error
     *         occurs
     */
    public Object read() {
        try {
            Object object = ois.readObject();
            return object;
        } catch (IOException e) {
            System.out.println("Error while reading object received from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] [read] ClassNotFoundException while casting received object from server.");
            System.err.println("Cause: " + e.getMessage());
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

    public void closeResources() {
        try {
            if (oos != null)
                oos.close();
            if (ois != null)
                ois.close();
            if ((socket != null) && !socket.isClosed())
                socket.close();
            System.out.println("Closed client successfully");
        } catch (IOException e) {
            System.err.println("[ERROR] [closeResources] I/O error while closing client resources.");
            System.err.println("Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
