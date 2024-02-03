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
        Request request = null;
        while (destinationFloor == null) {
            try {
                request = readBuffer.get(); 
                System.out.println("Button is pressed");
                destinationFloor = request.getId(); // get destination floor from the request
                System.out.println("Received request for floor: " + destinationFloor);
            } catch(Exception e)
            {
                System.out.println("Error receiving request.");
                System.exit(1);}
        }
        sendAcknowledgment(request);
        destinationFloor = null; // Reset destination for the next request
        notifyAll();
    }
    private void sendAcknowledgment(Request processedRequest) {
        writeBuffer.put(processedRequest);
        System.out.println("Processed request sent back");
    }

}
