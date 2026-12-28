package ticketsystem;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Represents a user who can buy and hold tickets (has-a / aggregation relationship).
 */
public class User {

	private final int id;
	private String username;
	private String password;
	private ArrayList<Ticket> purchasedTickets;

	public User(int id, String username, String password) {
		this.id = id;
		this.username = username;
		this.password = password;
		this.purchasedTickets = new ArrayList<>();
	}

	public int getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	/**
	 * Adds a purchased ticket to this user if it is not already present.
	 *
	 * @param ticket ticket to add
	 */
	public void addTicket(Ticket ticket) {
		if (ticket != null && !purchasedTickets.contains(ticket)) {
			purchasedTickets.add(ticket);
		}
	}

	/**
	 * Removes a ticket with the given ID from this user.
	 *
	 * @param ticketId ticket ID to remove
	 * @return true if removed, false otherwise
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

	public ArrayList<Ticket> getPurchasedTickets() {
		return purchasedTickets;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || !(obj instanceof User))
			return false;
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
