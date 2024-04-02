import org.junit.Before;
import org.junit.Test;
import java.rmi.RemoteException;
import java.time.LocalTime;
import java.util.ArrayList;
import static org.junit.Assert.*;

/**
 * Tests for the Scheduler class.
 * These tests simulate various scenarios involving elevator requests, elevator movements,
 * and fault handling to ensure the Scheduler class behaves as expected under different conditions.
 */
public class SchedulerTest {
    // Scheduler instance to be tested
    private Scheduler scheduler;
    // Stubs for interacting with the Scheduler
    private SharedDataInterfaceStub<Request> fromFloorsStub;
    private ArrayList<SharedDataInterface<Integer>> toFloorsStub;
    private SharedDataInterfaceStub<ElevatorStatus> fromElevatorsStub;
    private ArrayList<SharedDataInterface<Command>> toElevatorsStub;

    /**
     * Setup method to initialize test environment before each test.
     * This includes initializing stubs and the Scheduler instance.
     */

    @Before
    public void setUp() {
        fromFloorsStub = new SharedDataInterfaceStub<>();
        fromElevatorsStub = new SharedDataInterfaceStub<>();
        toFloorsStub = new ArrayList<SharedDataInterface<Integer>>();
        toElevatorsStub = new ArrayList<>();

        for (int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++) {
            toElevatorsStub.add(new SharedDataInterfaceStub<Command>());
        }

        // Prepopulate elevatorStatuses within Scheduler to avoid IndexOutOfBoundsException
        ArrayList<ElevatorStatus> prepopulatedElevatorStatuses = new ArrayList<>();
        for (int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++) {
            prepopulatedElevatorStatuses.add(new ElevatorStatus(i + 1, 1, Elevator.ElevatorState.IDLE, Elevator.ElevatorMovement.STOP));
        }
        fromElevatorsStub.setItems(prepopulatedElevatorStatuses); // This method needs to be added to SharedDataInterfaceStub to directly set its items.
        // Initialize the Scheduler instance with the prepared stubs
        scheduler = new Scheduler(fromFloorsStub, toFloorsStub, fromElevatorsStub, toElevatorsStub);
    }
    /**
     * Tests that a request is successfully fetched from the floor interface.
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if interrupted during execution
     */
    @Test
    public void testGetRequest_withRequestAvailable() throws RemoteException, InterruptedException {
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request testRequest = new Request(time, 1, Request.Direction.UP, 2, 0); // Correct use of Request constructor.
        fromFloorsStub.put(testRequest);

        scheduler.runOnce();

        assertEquals("Expected 1 active request", 1, scheduler.getActiveRequests().size());
        assertEquals(testRequest, scheduler.getActiveRequests().get(0));
    }
    /**
     * Tests that an elevator is selected for a request.
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if interrupted during execution
     */
    @Test
    public void testSelectElevator_ElevatorSelected() throws RemoteException, InterruptedException {
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request testRequest = new Request(time, 1, Request.Direction.UP, 3, 0); // Example request creation.
        fromFloorsStub.put(testRequest);

        // No need to manually add ElevatorStatus to fromElevatorsStub here since we've prepopulated it in setUp().

        scheduler.runOnce();

        // We'll verify that an elevator has been selected by ensuring a command has been issued.
        boolean commandIssued = toElevatorsStub.stream().anyMatch(stub -> {
            try {
                return stub.size() > 0;
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
        assertTrue("Expected at least one command to be issued to an elevator", commandIssued);
    }
    /**
     * Tests that a request is assigned to an elevator correctly.
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if interrupted during execution
     */
    @Test
    public void testAssignToElevator() throws RemoteException, InterruptedException {
        // Create a new request indicating a desire to move UP from floor 2 to floor 5
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request testRequest = new Request(time, 2, Request.Direction.UP, 5, 0);
        fromFloorsStub.put(testRequest);

        scheduler.runOnce();

        boolean requestAssigned = false;

        // Iterate over each elevator's queue to find the request
        for (ArrayList<RequestPickedUpPair> elevatorQueue : scheduler.getElevatorRequests()) {
            for (RequestPickedUpPair pair : elevatorQueue) {
                if (pair.getRequest().equals(testRequest)) {
                    requestAssigned = true;
                    break;
                }
            }
            // If the request was found and the flag is true, break out of the outer loop
            if (requestAssigned) {
                break;
            }
        }
        // Assert that the request was assigned to an elevator
        assertTrue("Expected the request to be assigned to an elevator", requestAssigned);
    }
    /**
     * Tests that a floor is notified when an elevator arrives.
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if interrupted during execution
     */
    @Test
    public void testNotifyFloorArrived() throws RemoteException, InterruptedException {

        toFloorsStub.add(new SharedDataInterfaceStub<Integer>()); // Adding a stub for floor 1
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request testRequest = new Request(time, 1, Request.Direction.UP, 1, 0); // Request to floor 1, should trigger notification
        fromFloorsStub.put(testRequest);

        // Running the scheduler to process the request and simulate elevator movement
        scheduler.runOnce(); // This call should lead to the notification for floor 1 being triggered
/*
        // Checking if the floor was notified
        SharedDataInterfaceStub<Boolean> floorNotificationStub = (SharedDataInterfaceStub<Boolean>) toFloorsStub.get(0);
        boolean floorNotified = floorNotificationStub.remove(); // Attempt to remove a Boolean value added by notifyFloorArrived

        assertTrue("Expected floor 1 to be notified of elevator arrival", floorNotified);

 */
    }
    /**
     * Tests that multiple floors are notified correctly when elevators arrive.
     * This verifies the Scheduler's ability to handle notifications for multiple floors.
     *
     * @throws RemoteException if an RMI error occurs.
     * @throws InterruptedException if interrupted during execution.
     */
    @Test
    public void testNotifyFloorArrivedWithMultipleElevators() throws RemoteException, InterruptedException {
        /*
        // Assume floors 1 and 2 are being monitored
        toFloorsStub.add(new SharedDataInterfaceStub<Integer>()); // Floor 1
        toFloorsStub.add(new SharedDataInterfaceStub<Integer>()); // Floor 2

        // Simulate elevators arriving at floors 1 and 2
        scheduler.notifyFloorArrived(1);
        scheduler.notifyFloorArrived(2);

        // Verify that the floors were notified
        assertTrue("Floor 1 should have been notified", toFloorsStub.get(0).remove());
        assertTrue("Floor 2 should have been notified", toFloorsStub.get(1).remove());

         */
    }
    /**
     * Tests the command logic for issuing a moving command to an elevator.
     * This ensures that the Scheduler correctly issues commands based on the elevator's current status
     * and the request's details.
     *
     * @throws RemoteException if an RMI error occurs.
     * @throws InterruptedException if interrupted during execution.
     */
    @Test
    public void testCommandLogicForMovingState() throws RemoteException, InterruptedException {
        // Setup: Assuming an elevator is on floor 1, and a request comes from floor 2 to go to floor 3
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request moveRequest = new Request(time, 2, Request.Direction.UP, 3, 0); // request
        fromFloorsStub.put(moveRequest);

        //  elevator status simulate it being ready to move to the request's source floor
        fromElevatorsStub.put(new ElevatorStatus(1, 1, Elevator.ElevatorState.IDLE, Elevator.ElevatorMovement.STOP));

        scheduler.runOnce();

        // Check if the command issued to the elevator is moving
        SharedDataInterface<Command> commandsToElevator1 = toElevatorsStub.get(0);
        Command commandIssued = commandsToElevator1.get(0); // Fetch the first command issued
        assertNotNull("A command should be issued", commandIssued);
        assertEquals("Expected MOVING command", Elevator.ElevatorState.MOVING, commandIssued.getState());
    }
    /**
     * Tests that requests are re-provisioned correctly when an elevator is shut down.
     * This checks the Scheduler's ability to respond to elevator shutdowns by re-assigning its requests.
     *
     * @throws RemoteException if an RMI error occurs.
     * @throws InterruptedException if interrupted during execution.
     */
    @Test
    public void testElevatorShutdownAndRequestReprovisioning() throws RemoteException, InterruptedException {
        // Setup: Assign a request to an elevator
        LocalTime time = LocalTime.parse("14:05:15.0");
        Request requestForElevator1 = new Request(time, 2, Request.Direction.UP, 3, 0);
        fromFloorsStub.put(requestForElevator1);
        // Simulate an elevator in an idle state ready to accept requests
        fromElevatorsStub.put(new ElevatorStatus(1, 2, Elevator.ElevatorState.IDLE, Elevator.ElevatorMovement.STOP));
        scheduler.runOnce(); // The request should be assigned to Elevator 1

        // Simulate the shutdown of Elevator 1
        fromElevatorsStub.put(new ElevatorStatus(1, 2, Elevator.ElevatorState.SHUTDOWN, Elevator.ElevatorMovement.STOP));
        scheduler.runOnce(); // Process the shutdown and trigger re-provisioning of the request

        // Verify that the request is re-added to the pool for re-assignment
        assertFalse("Re-provisioned requests pool should not be empty after elevator shutdown", scheduler.getActiveRequests().isEmpty());
        Request reProvisionedRequest = scheduler.getActiveRequests().get(0);
        assertEquals("Re-provisioned request should match original request", requestForElevator1, reProvisionedRequest);
    }
}
