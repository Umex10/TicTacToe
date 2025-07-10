package at.fhj.msd.client;

import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;

public class Client {

    private String host;
    private int pt;

    Socket socket;
    ObjectOutputStream oos;
    ObjectInputStream ois;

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

    public void ask(Object obj) {

        try {
            oos.writeObject(obj);
            oos.flush();

        } catch (IOException e) {
            System.out.println("Error while sending object to server");
            e.printStackTrace();
        }

    }

    public Boolean getStatus() {
        try {

            Boolean status = (Boolean) ois.readObject();
            return status;

        } catch (IOException e) {
            System.out.println("Error while recieving status information from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    public Player getPlayer() {
        try {

            Player player = (Player) ois.readObject();
            return player;

        } catch (IOException e) {
            System.out.println("Error while recieving status information from server");
            e.printStackTrace();
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("The class was not found while casting the sended object from the server");
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("On host: %s and on pt: %d", this.host, this.pt);
    }

}
