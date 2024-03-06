import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.net.*;

/**
 * The Floor class  is responsible for processing input requests and communicating with the RequestsBuffer for both reading and writing
 * operations. This class implements the Runnable interface, allowing it to be executed in a
 * separate thread.
 */
public class Floor implements Runnable{
    private ArrayList<String> inputs;
    private int floorNum;
    DatagramSocket socket; // will send/receive to scheduler

    /**
     * Constructs a Floor instance
     */
    public Floor(int floorNum)
    {
        inputs = new ArrayList<>();
        this.floorNum = floorNum;
        try
        {
            // create a socket directly connected to the scheduler's receive port
            socket = new DatagramSocket();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.exit(1);
        }
    }

    // send a null packet to the scheduler
    // used to indicate all floors have been connected
    public void sendNullPacket()
    {
        try
        {
            DatagramPacket emptyPacket = new DatagramPacket(new byte[0],0, InetAddress.getLocalHost(), Scheduler.RECEIVE_PORT);
            socket.send(emptyPacket);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("Error sending null packet");
        }
    }


    /**
     * Sets the inputs for the Floor instance.
     * @param input An array of strings representing the inputs.
     */
    public void addInput(String input){
        this.inputs.add(input);
    }

    /**
     * Converts a string input into a new Request object.
     * @param in The string input to be converted.
     * @return A new Request object based on the input string.
     */
    private Request StrToReq(String in)
    {
        // turn the string into separate values
        String[] data = in.split(" ");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.S");

        try
        {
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
            System.exit(1);
        }

        // Should not reach this point, including for compiler
        System.out.println("Strange input found");
        return null;
    }

    public int getFloorNum(){
        return this.floorNum;
    }

    /*
     * The run method executed by the thread, processing inputs and interacting with buffers.
     */
    @Override
    public void run()
    {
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
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("Initial connection failed to establish in thread " + Thread.currentThread().getName());
            System.exit(1);
        }


        // TODO: UPDATE TO GET INPUT FOR EACH FLOOR

        //Check if inputs are not null
        if(inputs != null) {
            //Output number of inputs
            System.out.println(inputs.size());
            //Output inputs in readable format
            System.out.println("Received inputs: " + inputs.toString());
            //Parse through inputs
            for (String input : inputs) {
                //Convert input to Request
                Request request = StrToReq(input);
                //Add request to RequestsBuffer
//                writeBuffer.put(request); // places requests into floorOut Buffer for scheduler to receive
            }
            // enter blank request to signal end
//            writeBuffer.put(new Request(LocalTime.MIN, 0, false, 0));
        } else {
            System.out.println("No inputs received");
        }


        //Continuously check for input that is sent from Scheduler
        while(true) {
            //Retrieve request from Scheduler from floorIn buffer
            /*
            Request response = readBuffer.get();
            //Only testing for communication between threads
            //Show that the program can pass the data back and forth
            if(response != null){
                if (response.getFloor() == 0){
                    System.out.println("End reached");
                }
                else {
                    System.out.println("Scheduler Request: " + response);
                }
            }
*/
            try {
                //delay between iterations
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
        }
    }
}
