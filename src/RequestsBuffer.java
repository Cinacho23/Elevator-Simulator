import java.util.ArrayList;

public class RequestsBuffer {
    private final ArrayList<Request> requests;

    public RequestsBuffer(){
         requests = new ArrayList<>();
    }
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
    public synchronized void put(Request request) {
        requests.add(request);
        notifyAll();
    }
}
