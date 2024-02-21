import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

public class Elevator implements Runnable {
    private enum ElevatorState{
        IDLE,
        DOORS_OPEN,
        MOVING
    }
    private ElevatorState currentState;
    private static final long ELEVATOR_AVG_LOAD_CLOSE_TIME = 10900; // Base time in milliseconds (10.9 seconds)
    private static final long LOAD_VARIANCE = 353; // +/- 0.353
    private long loadCloseTime; // the avg load/close time +/- the variance
    private final RequestsBuffer readBuffer;
    private final RequestsBuffer writeBuffer;
    private int currentFloor;
    private Integer destinationFloor = null;
    private boolean running;

    public Elevator(RequestsBuffer read, RequestsBuffer write) {
        this.readBuffer = read;
        this.writeBuffer = write;
        this.currentFloor = 1; // Assuming 1 is main floor
        this.currentState = ElevatorState.IDLE;
        this.running = true;
    }
    @Override
    public void run() {
        while (running) {
            processRequests();
        }
    }
    private synchronized void processRequests() {
        Request request = null;
        while (destinationFloor == null) {
            try {
                request = readBuffer.get();
                System.out.println("Button is pressed");
                boolean isFloor = request.isFloor();
                if (!isFloor)
                {
                    destinationFloor = request.getButton(); // get destination floor from the request
                }
                else
                {
                    destinationFloor = request.getId(); // move to floor requesting an elevator
                }
                System.out.println("Received request for floor: " + destinationFloor);
            } catch(Exception e)
            {
                System.out.println("Error receiving request.");
                System.exit(1);}
        }

        long loadCloseVariance = ThreadLocalRandom.current().nextLong(-LOAD_VARIANCE, LOAD_VARIANCE + 1);
        loadCloseTime = ELEVATOR_AVG_LOAD_CLOSE_TIME + loadCloseVariance;
        try {
            System.out.println("Waiting for doors to load and close");
            Thread.sleep(loadCloseTime);
        } catch (Exception e) {
            System.out.println("Elevator loading was interrupted.");
            e.printStackTrace();
        }

        if (request != null) {
            sendAcknowledgment(request);
        }
        destinationFloor = null; // Reset destination for the next request
        notifyAll();
    }
    private void sendAcknowledgment(Request processedRequest) {
        long receivedTime = processedRequest.getTime().getTime();
        long incrementedTime = receivedTime + loadCloseTime;
        Date newTime = new Date(incrementedTime);
        Request acknowledgment = new Request(newTime, processedRequest.getId(), processedRequest.isFloor(), processedRequest.getButton());
        writeBuffer.put(acknowledgment);
        System.out.println("Processed request sent back");
    }

}
