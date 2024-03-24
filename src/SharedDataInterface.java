import java.rmi.Remote;
import java.rmi.RemoteException;
public interface SharedDataInterface<T> extends Remote{
    T get() throws RemoteException;
    void put(T message) throws RemoteException;
    boolean isEmpty() throws RemoteException;
    int size() throws RemoteException;
    boolean isEmpty() throws RemoteException;
}