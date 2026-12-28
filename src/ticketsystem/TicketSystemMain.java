package ticketsystem;

import java.awt.EventQueue;
import gui.MainFrame;

/**
 * Application entry point that loads initial data and launches the main GUI window.
 */
public class TicketSystemMain {

	/**
	 * Initializes data in TicketSystem and opens MainFrame on the Swing EDT.
	 *
	 * @param args command-line arguments
	 */
	public static void main(String[] args) {
		TicketSystem.initializeData();

		EventQueue.invokeLater(() -> {
			MainFrame mainFrame = new MainFrame();
			mainFrame.setVisible(true);
		});
	}
}
