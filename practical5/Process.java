import java.io.*;
import java.net.*;

public class Process {

    public static void main(String[] args) throws Exception {

        int id = Integer.parseInt(args[0]);
        int myPort = Integer.parseInt(args[1]);
        int nextPort = Integer.parseInt(args[2]);

        ServerSocket serverSocket = new ServerSocket(myPort);
        System.out.println("Process " + id + " listening on port " + myPort);

        // Connect to next process
        Socket next = null;
        while (next == null) {
            try {
                next = new Socket("localhost", nextPort);
            } catch (Exception e) {
                Thread.sleep(1000);
            }
        }

        DataOutputStream out = new DataOutputStream(next.getOutputStream());

        // Accept connection from previous process
        Socket prev = serverSocket.accept();
        DataInputStream in = new DataInputStream(prev.getInputStream());

        // Start token from Process 1
        if (id == 1) {
            Thread.sleep(2000);
            System.out.println("\n🔵 Process 1 STARTS THE TOKEN\n");
            out.writeUTF("TOKEN");
        }

        int count = 0;   // ✅ limit execution cycles

        while (count < 5) {   // run only 5 rounds

            try {
                String msg = in.readUTF();

                if (msg.equals("TOKEN")) {

                    System.out.println("\n====================================");
                    System.out.println("🔷 Process " + id + " RECEIVED TOKEN");

                    Thread.sleep(1000);

                    System.out.println("➡ Process " + id + " ENTERING CRITICAL SECTION");
                    Thread.sleep(2000);

                    System.out.println("⬅ Process " + id + " EXITING CRITICAL SECTION");

                    Thread.sleep(2000);

                    System.out.println("Process " + id + " PASSING TOKEN");
                    System.out.println("====================================\n");

                    out.writeUTF("TOKEN");

                    count++;  // increase cycle count
                }

            } catch (Exception e) {
                System.out.println("Connection lost...");
                break;
            }
        }

        // ✅ Close resources
        in.close();
        out.close();
        prev.close();
        next.close();
        serverSocket.close();

        System.out.println("Process " + id + " terminated.");
    }
}
