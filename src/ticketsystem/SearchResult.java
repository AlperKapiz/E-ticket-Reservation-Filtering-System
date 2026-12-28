package ticketsystem;

import java.util.ArrayList;

/**
 * Generic class that stores and formats the results of a search operation.
 *
 * @param <T> type of objects stored in the search result
 */
public class SearchResult<T> {

	private ArrayList<T> items;

	public SearchResult(ArrayList<T> items) {
		if (items == null) {
			this.items = new ArrayList<>();
		} else {
			this.items = items;
		}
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

	/**
	 * Formats all stored search results as a readable string.
	 *
	 * @return formatted search results
	 */
	public String results() {
		if (items.isEmpty()) {
			return "No results found.";
		}
		String result = items.size() + " result(s) found:\n";
		for (T i : items) {
			result += "- " + i + "\n";
		}
		return result;
	}
}
