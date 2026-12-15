package ticketsystem;

/**
 * Custom exception throwed when the invalid parameters are given to the ticket.   
 */

public class InvalidTicketException extends Exception {
	
	public InvalidTicketException(String message) {
		super(message);
	}
}
