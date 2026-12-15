package ticketsystem;

/**
 * Interface used for polymorphism that defines the refund behavior for ticket types. 
 */

public interface Refundable {
	
	public double calculateRefundAmount();
	public boolean isRefundable();
}
