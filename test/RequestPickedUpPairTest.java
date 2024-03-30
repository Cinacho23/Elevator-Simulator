import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RequestPickedUpPairTest {
    @Test
    void testRequestPickedUpPair_false() {
        Request request = new Request(10, 3, Request.Direction.UP, 5, 0);

        RequestPickedUpPair requestPickedUpPair = new RequestPickedUpPair(request, false);
        assertEquals(request, requestPickedUpPair.getRequest());
        assertFalse(requestPickedUpPair.isPickedUp());
    }

    @Test
    void testRequestPickedUpPair_true() {
        Request request = new Request(10, 3, Request.Direction.UP, 5, 0);

        RequestPickedUpPair requestPickedUpPair = new RequestPickedUpPair(request, true);
        assertEquals(request, requestPickedUpPair.getRequest());
        assertTrue(requestPickedUpPair.isPickedUp());
    }

    @Test
    void testRequestPickedUpPair_set() {
        Request request = new Request(10, 3, Request.Direction.UP, 5, 0);

        RequestPickedUpPair requestPickedUpPair = new RequestPickedUpPair(request, true);
        assertEquals(request, requestPickedUpPair.getRequest());
        assertTrue(requestPickedUpPair.isPickedUp());
        requestPickedUpPair.setPickedUp(false);
        assertFalse(requestPickedUpPair.isPickedUp());
    }
}