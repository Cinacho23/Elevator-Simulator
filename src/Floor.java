
import java.util.Arrays;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * The Floor class  is responsible for processing input requests and communicating with the RequestsBuffer for both reading and writing
 * operations. This class implements the Runnable interface, allowing it to be executed in a
 * separate thread.
 */
public class Floor implements Runnable{
    private String[] inputs;
    private RequestsBuffer readBuffer;
    private RequestsBuffer writeBuffer;

    /**
     * Constructs a Floor instance with specified read and write buffers.
     * @param readBuffer The buffer from which this floor reads requests.
     * @param writeBuffer The buffer to which this floor writes requests.
     */
    public Floor(RequestsBuffer readBuffer, RequestsBuffer writeBuffer)
    {
        this.readBuffer = readBuffer;
        this.writeBuffer = writeBuffer;
    }

    /**
     * Sets the inputs for the Floor instance.
     * @param inputs An array of strings representing the inputs.
     */
    public void setInputs(String[] inputs){
        this.inputs = inputs;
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
    /**
     * The run method executed by the thread, processing inputs and interacting with buffers.
     */
    @Override
    public void run()
    {
        //Check if inputs are not null
        if(inputs != null) {
            //Output number of inputs
            System.out.println(inputs.length);
            //Output inputs in readable format
            System.out.println("Received inputs: " + Arrays.toString(inputs));
            //Parse through inputs
            for (String input : inputs) {
                //Convert input to Request
                Request request = StrToReq(input);
                //Add request to RequestsBuffer
                writeBuffer.put(request); // places requests into floorOut Buffer for scheduler to receive
            }
            // enter blank request to signal end
            writeBuffer.put(new Request(LocalTime.MIN, 0, false, 0));
        } else {
            System.out.println("No inputs received");
        }
        //Continuously check for input that is sent from Scheduler
        while(true) {
            //Retrieve request from Scheduler from floorIn buffer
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

            try {
                //delay between iterations
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
        }
    }
}
