import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class RemoteImpl extends UnicastRemoteObject implements RemoteInterface {

    protected RemoteImpl() throws RemoteException {
        super();
    }

    public String sendMessage(String msg) throws RemoteException {
        String threadName = Thread.currentThread().getName();
        System.out.println("Received: " + msg + " | Thread: " + threadName);
        return "Server Response: " + msg;
    }
}
