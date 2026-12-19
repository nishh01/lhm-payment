package lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of Person, Client, Practitioner and Notification (BR01, BR02, BR37). */
class PersonAndNotificationTest {

    private Client newClient() {
        return new Client("CL-9", "Test Client", "test@example.com", "07000 000000", LocalDate.of(2025, 1, 1), List.of());
    }

    @Test
    @DisplayName("BR01 rejects a blank person ID")
    void blankIdRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Client(" ", "Name", "a@b.com", "1", LocalDate.now(), List.of()));
        assertEquals("BR01", e.getRuleId());
    }

    @Test
    @DisplayName("BR02 rejects an email address without @")
    void badEmailRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Practitioner("P1", "Name", "not-an-email", "1", "GP"));
        assertEquals("BR02", e.getRuleId());
    }

    @Test
    @DisplayName("Contact details combine name, email and phone")
    void contactDetails() {
        assertEquals("Test Client <test@example.com>, 07000 000000", newClient().getContactDetails());
    }

    @Test
    @DisplayName("Sending a notification delivers it to the recipient and records the sent time")
    void sendDeliversToRecipient() {
        Client client = newClient();
        Notification n = new Notification("N1", "Hello", client);
        assertFalse(n.isSent());
        n.send();
        assertTrue(n.isSent());
        assertNotNull(n.getSentDate());
        assertEquals(1, client.getNotifications().size());
    }

    @Test
    @DisplayName("BR37 rejects a notification without a recipient")
    void notificationNeedsRecipient() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Notification("N2", "No one", null));
        assertEquals("BR37", e.getRuleId());
    }
}
