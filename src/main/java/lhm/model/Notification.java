package lhm.model;

import java.time.LocalDateTime;
import lhm.ocl.Ocl;

/** A message sent to a person about a treatment or a payment. */
public class Notification {
    private final String notificationId;
    private final String message;
    private final Person recipient;
    private LocalDateTime sentDate;

    public Notification(String notificationId, String message, Person recipient) {
        this.notificationId = notificationId;
        this.message = message;
        this.recipient = recipient;
        Ocl.inv(recipient != null, "BR37");
    }

    /** Delivers the notification to its recipient. */
    public void send() {
        this.sentDate = LocalDateTime.now();
        recipient.receive(this);
    }

    public String getNotificationId() { return notificationId; }
    public String getMessage() { return message; }
    public Person getRecipient() { return recipient; }
    public LocalDateTime getSentDate() { return sentDate; }
    public boolean isSent() { return sentDate != null; }
}
