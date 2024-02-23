
import java.util.Arrays;
import java.util.Date;

public class Floor implements Runnable{
    private String[] inputs;
    private RequestsBuffer readBuffer;
    private RequestsBuffer writeBuffer;
  
    public Floor(RequestsBuffer readBuffer, RequestsBuffer writeBuffer)
    {
        this.readBuffer = readBuffer;
        this.writeBuffer = writeBuffer;
    }

    //Set inputs
    public void setInputs(String[] inputs){
        this.inputs = inputs;
    }

    // This function converts a string input into a new Request object
    private Request StrToReq(String in)
    {
        // turn the string into separate values
        String[] data = in.split(" ");

        try
        {
            Date time = new Date(Integer.parseInt(data[0]));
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
            writeBuffer.put(new Request(new Date(0), 0, false, 0));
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
