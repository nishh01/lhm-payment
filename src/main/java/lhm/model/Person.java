package lhm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lhm.ocl.Ocl;

/** Abstract base class for everyone in the system. */
public abstract class Person {
    private final String personId;
    private final String name;
    private final String email;
    private final String phone;
    private final List<Notification> notifications = new ArrayList<>();

    protected Person(String personId, String name, String email, String phone) {
        this.personId = personId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        Ocl.inv(personId != null && !personId.isBlank() && name != null && !name.isBlank(), "BR01");
        Ocl.inv(email != null && email.indexOf('@') > 0, "BR02");
    }

    public String getContactDetails() {
        return name + " <" + email + ">, " + phone;
    }

    public void receive(Notification notification) { notifications.add(notification); }

    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }
    public String getPersonId() { return personId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
