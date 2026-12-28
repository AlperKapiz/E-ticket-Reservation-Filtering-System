package ticketsystem;

/**
 * Interface used for polymorphism that defines the refund behavior for ticket types.
 */
public interface Refundable {

	/**
	 * Calculates the refund amount for this ticket.
	 *
	 * @return refund amount, or 0.0 if not refundable
	 */
	public double calculateRefundAmount();

	/**
	 * Checks whether this ticket is eligible for a refund.
	 *
	 * @return true if refundable, false otherwise
	 */
	public boolean isRefundable();
}
