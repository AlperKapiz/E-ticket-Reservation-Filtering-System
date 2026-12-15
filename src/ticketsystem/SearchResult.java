package ticketsystem;

import java.util.ArrayList;

/**
 * Stores the results of a search operation and displays them. 
 * Used in the TicketSystem.searchTicketsByPrice(). 
 * 
 * Because this class is generic, it can hold search results of any type
 * together with the search criteria used to find them.
 * 
 *
 * @param <T> the type of objects stored in the search result
 */

public class SearchResult<T> {
	
	private ArrayList<T> items;
	
	public SearchResult(ArrayList<T> items) {
		this.items = items;
	}
	
	public ArrayList<T> getItems() {
		return items;
	}

	public int getCount() {
		return items.size();
	}
	
	public boolean isEmpty() {
		return items.isEmpty();
	}
	
	public String results() {
		if (items.isEmpty()) {
			return "No results found";
		}
		
		String result = items.size() + " results found:\n";
		for (T i : items) {
			result += "- " + i + "\n";	// calls toString() 
		}
		return result;
	}
}

