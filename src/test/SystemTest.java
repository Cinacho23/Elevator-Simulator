package test;

import org.junit.Test;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import static org.junit.Assert.*;

public class SystemTest {

    @Test
    public void testStrToReq() {
        /*
        Floor floor = new Floor(null, null);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.S");
        String input = "14:10:19.1 1 1 3";
        Request expected = new Request(LocalTime.parse("14:10:19.1", timeFormatter), 1, true, 3);
        Request actual = floor.StrToReq(input);
        assertEquals(expected, actual);
        */
    }

    @Test
    public void testRun(){
        /*
        RequestBuffer readBuffer = new RequestBuffer;
        RequestBuffer writeBuffer = new RequestBuffer;
        Floor floor = new Floor(readBuffer, writeBuffer);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.S");
        String[] inputs = {"14:10:19.1 1 1 3", "17:20:10.0 2 1 5"};
        floor.setInputs(inputs);
        Request expectedRequest1 = new Request(LocalTime.parse("14:10:19.1", timeFormatter), 1, true, 3);
        Request expectedRequest2 = new Request(LocalTime.parse("17:20:10.0", timeFormatter), 2, true, 5);
        floor.run();
        Request actualRequest1 = writeBuffer.get();
        Request actualRequest2 = writeBuffer.get();
        //Checking if Request have been added successfully
        assertRequestsEqual(expectedRequest1, actualRequest1);
        assertRequestsEqual(expectedRequest2, actualRequest2);

         */
    }
/*
    private void assertRequestsEqual(Request expected, Request actual) {
        assertEquals(expected.getTime(), actual.getTime());
        assertEquals(expected.getFloor(), actual.getFloor());
        assertEquals(expected.isFloorButton(), actual.isFloorButton());
        assertEquals(expected.getCarButton(), actual.getCarButton());
    }

    @Test
    public void testElevator(){
        RequestsBuffer eleIn = new RequestsBuffer();
        RequestsBuffer eleOut = new RequestsBuffer();
        NotificationBuffer notificationIn = new NotificationBuffer();
        NotificationBuffer notificationOut = new NotificationBuffer();
        Elevator elevator = new Elevator(readBuffer, writeBuffer, notifyRead, notifyWrite, 1);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.S");
        Request requestToFloor = new Request(LocalTime.parse("14:10:19.1", timeFormatter), 0, true, 5);
        elevator.put(requestToFloor);
        elevator.run();
        assertEquals(5, elevator.getCurrentFloor()); //elevator is on floor 5
        assertEquals(elevator.ElevatorState.DOORS_OPEN, elevator.getCurrentState()); //elevator doors are open
    }
*/
}

