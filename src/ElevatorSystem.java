import java.util.Date;
public class ElevatorSystem implements Runnable {
    private final RequestsBuffer readBuffer;
    private final RequestsBuffer writeBuffer;

    private int currentFloor;
    private Integer destinationFloor = null;
    private boolean running;


    public ElevatorSystem(RequestsBuffer read, RequestsBuffer write) {
        this.readBuffer = read;
        this.writeBuffer = write;
        this.currentFloor = 1; // Assuming 1 is main floor
        this.running = true;
    }

    @Override
    public void run() {
        while (running) {
            processRequests();
        }
    }

    private synchronized void processRequests() {
        while (destinationFloor == null) {
            try {
                Request request = readBuffer.get(); // wait for button to be pressed
                System.out.println("Button is pressed");
                destinationFloor = request.getId(); // get destination floor from the request
                System.out.println("Received request for floor: " + destinationFloor);
            } catch(Exception e)
            {
                System.out.println("Error receiving request.");
                System.exit(1);
            }

        }


        sendAcknowledgment();
        destinationFloor = null; // Reset destination for the next request
        notifyAll();
    }

    private void sendAcknowledgment() {

        Request acknowledgment = new Request(new Date(), currentFloor, false, 0); // Simplified example
        writeBuffer.put(acknowledgment); // Put the acknowledgment into the writeBuffer for the Scheduler to read.
        System.out.println("Acknowledgment sent for reaching floor: " + currentFloor);}


}

