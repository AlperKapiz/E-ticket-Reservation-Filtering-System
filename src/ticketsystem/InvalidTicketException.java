package ticketsystem;

/**
 * Custom checked exception thrown when invalid parameters or data are given for a ticket.
 */
public class InvalidTicketException extends Exception {

	private static final long serialVersionUID = 1L;

	public InvalidTicketException(String message) {
		super(message);
	}
}
