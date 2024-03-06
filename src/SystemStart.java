import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;


/**
 * The entry point of the elevator system. This class initializes the system, sets up the communication
 * buffers, reads input from a file, and starts the threads for the floor, scheduler, and elevator.
 */
public class SystemStart {
    /**
     * The main method that drives the setup and execution of the elevator simulation.
     */
    public static void main(String[] args)
    {

        String[] arrInput = inputs.toArray(new String[0]);
        RequestsBuffer floorIn = new RequestsBuffer();
        RequestsBuffer floorOut = new RequestsBuffer();
        RequestsBuffer eleIn = new RequestsBuffer();
        RequestsBuffer eleOut = new RequestsBuffer();
        NotificationBuffer notificationIn = new NotificationBuffer();
        NotificationBuffer notificationOut = new NotificationBuffer();

        Floor floor = new Floor (floorIn, floorOut);
        floor.setInputs(arrInput);
        Scheduler scheduler = new Scheduler(floorIn, floorOut, eleIn, eleOut, notificationIn, notificationOut);
        Elevator elevator = new Elevator(eleIn, eleOut, notificationIn, notificationOut, 1);

        Thread ft = new Thread(floor, "floor");
        Thread et = new Thread(elevator, "elevator");
        Thread st = new Thread(scheduler, "scheduler");
        ft.start();
        et.start();
        st.start();
    }
}
