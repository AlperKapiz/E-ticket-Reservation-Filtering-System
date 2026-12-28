package ticketsystem;

/**
 * Immutable event object fired by TicketSystem when tickets are added, deleted, or loaded.
 */
public final class TicketEvent {

	private final String eventType;
	private final Ticket ticket;
	private final String message;

	public TicketEvent(String eventType, Ticket ticket, String message) {
		this.eventType = eventType;
		this.ticket = ticket;
		this.message = message;
	}

	public String getEventType() {
		return eventType;
	}

	public Ticket getTicket() {
		return ticket;
	}

	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		return "[" + eventType + "] " + message;
	}
}
