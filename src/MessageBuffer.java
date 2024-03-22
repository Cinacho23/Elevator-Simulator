import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.LinkedList;

public class MessageBuffer<T> extends UnicastRemoteObject implements SharedDataInterface<T> {
    private final LinkedList<T> messages; // implement as a queue

    /**
     * Constructor initializes the buffer.
     */
    public MessageBuffer() throws RemoteException {
        messages = new LinkedList<>();
    }
    /**
     * Retrieves and removes the oldest request from the buffer, waiting if no requests are available.
     * @return The oldest request in the buffer.
     */
    @Override
    public synchronized T get() throws RemoteException {
        while (messages.isEmpty())
        {
            try
            {
                wait();
            }catch (Exception e){return null;}
        }

        notifyAll();
        return messages.remove();
    }

    /**
     * Adds a new request to the buffer and notifies waiting threads.
     * @param message The request to be added to the buffer.
     */
    @Override
    public synchronized void put(T message) throws RemoteException{
        messages.add(message);
        notifyAll();
    }

    public boolean isEmpty()
    {
        return messages.isEmpty();
    }

    @Override
    public int size(){
        return messages.size();
    }
}
