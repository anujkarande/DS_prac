import java.io.*;
import java.net.*;

public class BullyProcess {

    int id;
    int port;
    int[] ports;
    boolean receivedOK = false;

    public BullyProcess(int id, int port, int[] ports) {
        this.id = id;
        this.port = port;
        this.ports = ports;
    }

    public void start() throws Exception {

        ServerSocket server = new ServerSocket(port);
        System.out.println("Process " + id + " started on port " + port);

        // Listener Thread
        new Thread(() -> {
            while (true) {
                try {
                    Socket s = server.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    String msg = in.readLine();

                    if (msg.equals("ELECTION")) {
                        System.out.println("Process " + id + " received ELECTION");

                        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                        out.println("OK");

                        startElection();
                    }

                    else if (msg.equals("OK")) {
                        receivedOK = true;
                    }

                    else if (msg.startsWith("COORDINATOR")) {
                        int leader = Integer.parseInt(msg.split(":")[1]);
                        System.out.println("Process " + id + " accepts leader: " + leader);
                    }

                    s.close();

                } catch (Exception e) {
                    break;
                }
            }
        }).start();
    }

    public void startElection() {
        try {
            System.out.println("Process " + id + " starts election");

            receivedOK = false;

            for (int i = id + 1; i < ports.length; i++) {
                try {
                    sendMessage(ports[i], "ELECTION");
                } catch (Exception ignored) {}
            }

            Thread.sleep(2000);

            if (!receivedOK) {
                becomeLeader();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void becomeLeader() {
        System.out.println("Process " + id + " becomes LEADER");

        for (int i = 0; i < ports.length; i++) {
            if (i != id) {
                try {
                    sendMessage(ports[i], "COORDINATOR:" + id);
                } catch (Exception ignored) {}
            }
        }
    }

    public void sendMessage(int port, String msg) throws Exception {
        Socket s = new Socket("localhost", port);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        out.println(msg);
        s.close();
    }

    public static void main(String[] args) throws Exception {

        int id = Integer.parseInt(args[0]);

        int[] ports = {5001, 5002, 5003, 5004, 5005};

        BullyProcess p = new BullyProcess(id, ports[id], ports);
        p.start();

        Thread.sleep(3000);
        p.startElection();
    }
}
