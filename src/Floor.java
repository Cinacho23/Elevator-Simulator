import java.io.IOException;
import java.rmi.RemoteException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.net.*;
import java.util.Date;

/**
 * The Floor class  is responsible for processing input requests and communicating with the RequestsBuffer for both reading and writing
 * operations. This class implements the Runnable interface, allowing it to be executed in a
 * separate thread.
 */
public class Floor implements Runnable{
    private ArrayList<String> inputs;
    private int floorNum;

    //maybe these buffers are not needed but I'll include them here anyway just in case
    private final SharedDataInterface<Request> readBuffer;
    private final SharedDataInterface<Request> writeBuffer;
    private LocalTime clock;

    /**
     * Constructs a Floor instance
     */
    public Floor(SharedDataInterface<Request> readBuffer, SharedDataInterface<Request> writeBuffer, int floorNum, LocalTime startTime, ArrayList<String> inputs) // add startTime parameter AND inputs
    {
        this.readBuffer = readBuffer;
        this.writeBuffer = writeBuffer;
        this.inputs = inputs;
        this.floorNum = floorNum;
        this.clock = startTime;
       
    }

    /**
     * Sets the inputs for the Floor instance.
     * @param input An array of strings representing the inputs.
     */
    public synchronized void addInput(String input){
        this.inputs.add(input);
        System.out.println("Add input reached");
    }

    /**
     * Converts a string input into a new Request object.
     * @param in The string input to be converted.
     * @return A new Request object based on the input string.
     */
    private Request strToReq(String in)
    {
        try
        {
            // turn the string into separate values
            String[] data = in.split(" ");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.S");
            LocalTime time = LocalTime.parse(data[0], timeFormatter);
            int id = Integer.parseInt(data[1]);
            boolean isFloor = Integer.parseInt(data[2]) == 1; // 0 if elevator, 1 if floor. Bounds checking in later iteration
            int button = Integer.parseInt(data[3]); // when isFloor, 0 is down, 1 is up

            // create and return a request using the parsed values
            return new Request(time, id, isFloor, button);
        }
        catch(Exception e)
        {
            System.out.println("Input Error, check input file");
            e.printStackTrace();
        }

        // Should not reach this point, including for compiler
        System.out.println("Strange input found");
        return null;
    }

    public int getFloorNum(){
        return this.floorNum;
    }

    private void updateClock(){
        clock = clock.plusSeconds(1);
        try{
            Thread.sleep(1000);
        } catch(Exception e){}
    }

    /*
     * The run method executed by the thread, processing inputs and interacting with buffers.
     */
    @Override
    public void run()
    {
        while(true) {
            for (String input : inputs) {
                LocalTime requestTime = LocalTime.parse(input.substring(0, 10));
                if (clock.equals(requestTime)) {
                    System.out.println("Floor " + getFloorNum() + " received a request.");
                    try {
                        writeBuffer.put(strToReq(inputs.get(0)));
                        System.out.println("Floor " + getFloorNum() + " has sent the request to Scheduler");
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }

                    while (true) {
                        Request response;
                        try {
                            response = readBuffer.get();
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                        System.out.println("Scheduler Request: " + response + " is complete!");
                        break;
                    }
                }
            }
        }

    }
}

/* old code
 try
        {
            // create a socket directly connected to the scheduler's receive port
            socket = new DatagramSocket();
        }
        catch (Exception e)
        {
            e.printStackTrace();
         //   System.exit(1);
        }

    // On launch, attempt to establish a connection with the scheduler
        try
        {
            String name = Thread.currentThread().getName();// + (char)0; // need to add null char to message
            byte[] nameBytes = name.getBytes();

            System.out.println("Thread name: " + new String(nameBytes) + " connecting to scheduler");
            DatagramPacket connectPacket = new DatagramPacket(nameBytes, nameBytes.length, InetAddress.getLocalHost(), Scheduler.RECEIVE_PORT);
            socket.send(connectPacket);

            // block until response is received
            DatagramPacket confirmationPacket = new DatagramPacket(new byte[100], 100);
            socket.receive(confirmationPacket);

            System.out.println(name + ": Confirmation packet received, connection established\n");

            // This will block until every floor is connected to scheduler and confirmed by scheduler.
            DatagramPacket allFloorsConfirmed = new DatagramPacket(new byte[100], 100);
            socket.receive(allFloorsConfirmed);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("Initial connection failed to establish in thread " + Thread.currentThread().getName());
         //   System.exit(1);
        }

        for(String input:inputs){
            try{
                writeBuffer.put(strToReq(input));
            } catch (Exception e){e.printStackTrace();}
        }

*/
