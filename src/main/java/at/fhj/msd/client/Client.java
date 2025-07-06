package at.fhj.msd.client;

import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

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
            System.out.println("Error occured on Client site!");
            e.printStackTrace();
        }

    }

    @Override
    public String toString() {
        return String.format("On host: %s and on pt: %d", this.host, this.pt);
    }

}
