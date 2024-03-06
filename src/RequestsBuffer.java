package src;

import java.util.ArrayList;

/**
 * The RequestsBuffer class is designed for thread communication between all the different classes in the elevator system.
 */
public class RequestsBuffer {
    private final ArrayList<Request> requests;

    /**
     * Constructor initializes the buffer.
     */
    public RequestsBuffer(){
         requests = new ArrayList<>();
    }
    /**
     * Retrieves and removes the oldest request from the buffer, waiting if no requests are available.
     * @return The oldest request in the buffer.
     */
    public synchronized Request get() {
        while (requests.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {}
        }
        Request returnedRequest = requests.remove(0);
        notifyAll();
        return returnedRequest;
    }
    /**
     * Adds a new request to the buffer and notifies waiting threads.
     * @param request The request to be added to the buffer.
     */
    public synchronized void put(Request request) {
        requests.add(request);
        notifyAll();
    }
}
