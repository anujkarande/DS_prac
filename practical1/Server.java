import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class Server {
    public static void main(String[] args) {
        try {
            // ✅ FIX: Start registry inside program
            LocateRegistry.createRegistry(1099);

            RemoteInterface obj = new RemoteImpl();

            Naming.rebind("rmi://localhost:1099/MyServer", obj);

            System.out.println("Server is running...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
