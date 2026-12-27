package ticketsystem;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Represents a system user who can purchase and hold {@link Ticket} instances.
 * Demonstrates a "has-a" (aggregation) relationship with the {@link Ticket}
 * inheritance hierarchy outside of {@link TicketSystem}.
 */
public class User {

    private final int id;
    private String username;
    private String password;
    private ArrayList<Ticket> purchasedTickets;

    /**
     * Constructs a new User.
     *
     * @param id       unique user identifier
     * @param username user's login name
     * @param password user's password
     */
    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.purchasedTickets = new ArrayList<>();
    }

    /**
     * Returns the unique user ID.
     *
     * @return user ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the password (used for persistence).
     *
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Adds a purchased ticket to this user's ticket list.
     *
     * @param ticket ticket to add
     */
    public void addTicket(Ticket ticket) {
        if (ticket != null && !purchasedTickets.contains(ticket)) {
            purchasedTickets.add(ticket);
        }
    }

    /**
     * Removes a ticket by ID from this user's purchased tickets.
     *
     * @param ticketId ID of the ticket to remove
     * @return true if removed, false if not found
     */
    public boolean removeTicket(int ticketId) {
        for (int i = 0; i < purchasedTickets.size(); i++) {
            if (purchasedTickets.get(i).getTicketId() == ticketId) {
                purchasedTickets.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Returns all tickets purchased by this user.
     *
     * @return list of purchased tickets
     */
    public ArrayList<Ticket> getPurchasedTickets() {
        return purchasedTickets;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof User)) {
            return false;
        }
        User other = (User) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User #" + id + " (" + username + ") | Tickets: " + purchasedTickets.size();
    }
}
