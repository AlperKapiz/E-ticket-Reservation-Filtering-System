package ticketsystem;

/**
 * Interface used for polymorphism that defines the refund behavior for ticket types. 
 */

public interface Refundable {
	
	/**
	 * Used to calculate refundable amount. 
	 * 
	 * @return refundable amount. 
	 */
	public double calculateRefundAmount();
	
	/**
	 * Checks if the ticket is refundable. 
	 * 
	 * @return true if the ticket is refundable. 
	 */
	public boolean isRefundable();
}
