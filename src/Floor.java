import java.rmi.RemoteException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Floor implements Runnable{
    private ArrayList<String> inputs;
    private int floorNum;
    private final SharedDataInterface<Request> readBuffer;
    private final SharedDataInterface<Request> writeBuffer;

    public Floor(SharedDataInterface<Request> readBuffer, SharedDataInterface<Request> writeBuffer, int floorNum){
        this.readBuffer = readBuffer;
        this.writeBuffer = writeBuffer;
        inputs = new ArrayList<>();
        this.floorNum = floorNum;
    }

    public synchronized void addInput(String input){
        this.inputs.add(input);
    }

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

    @Override
    public void run() {
        while(true){
            if(!this.inputs.isEmpty()){
                System.out.println("Floor " + getFloorNum() + " received a request.");
                try {
                    writeBuffer.put(strToReq(inputs.get(0)));
                    System.out.println("Floor " + getFloorNum() + " has sent the request to Scheduler");
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
                while(true){
                    Request response;
                    try{
                        response = readBuffer.get();
                    } catch (RemoteException e){
                        throw new RuntimeException(e);
                    }
                    System.out.println("Scheduler Request: " + response + " is complete!");
                    break;
                }
                try{
                    Thread.sleep(1000);
                } catch(InterruptedException e){}

            }
        }
    }
}
