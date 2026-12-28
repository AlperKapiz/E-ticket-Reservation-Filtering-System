package ticketsystem;

/**
 * Listener interface for custom event notifications fired by TicketSystem.
 */
public interface TicketSystemListener {

	/**
	 * Called whenever a ticket is added, deleted, or loaded in TicketSystem.
	 *
	 * @param event details of the ticket event
	 */
	public void onTicketChanged(TicketEvent event);
}
