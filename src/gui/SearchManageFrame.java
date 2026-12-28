package gui;

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import ticketsystem.Refundable;
import ticketsystem.SearchResult;
import ticketsystem.Ticket;
import ticketsystem.TicketSystem;

/**
 * Secondary frame for searching and deleting tickets through TicketSystem.
 */
public class SearchManageFrame extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JTextField txtTicketId;
	private JTextField txtMaxPrice;
	private JTextArea resultArea;

	public SearchManageFrame() {
		setTitle("Search & Delete Tickets");
		setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
		setBounds(150, 150, 680, 480);
		setResizable(false);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		// Panel 1: Search or Delete by Ticket ID
		JPanel panelId = new JPanel();
		panelId.setBorder(new TitledBorder(null, "By Ticket ID",
				TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panelId.setBounds(15, 10, 635, 64);
		panelId.setLayout(null);
		contentPane.add(panelId);

		JLabel lblTicketId = new JLabel("Ticket ID:");
		lblTicketId.setBounds(15, 25, 80, 22);
		panelId.add(lblTicketId);

		txtTicketId = new JTextField();
		txtTicketId.setBounds(100, 23, 130, 26);
		panelId.add(txtTicketId);

		JButton btnSearchId = new JButton("Search by ID");
		btnSearchId.setBounds(250, 21, 175, 30);
		btnSearchId.addActionListener(e -> handleSearchById());
		panelId.add(btnSearchId);

		JButton btnDeleteId = new JButton("Delete Ticket");
		btnDeleteId.setBounds(440, 21, 175, 30);
		btnDeleteId.addActionListener(e -> handleDeleteTicket());
		panelId.add(btnDeleteId);

		// Panel 2: Search by Max Price
		JPanel panelPrice = new JPanel();
		panelPrice.setBorder(new TitledBorder(null, "By Maximum Total Price",
				TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panelPrice.setBounds(15, 82, 635, 64);
		panelPrice.setLayout(null);
		contentPane.add(panelPrice);

		JLabel lblMaxPrice = new JLabel("Max Price:");
		lblMaxPrice.setBounds(15, 25, 80, 22);
		panelPrice.add(lblMaxPrice);

		txtMaxPrice = new JTextField();
		txtMaxPrice.setBounds(100, 23, 130, 26);
		panelPrice.add(txtMaxPrice);

		JButton btnSearchPrice = new JButton("Search <= Max Price");
		btnSearchPrice.setBounds(250, 21, 220, 30);
		btnSearchPrice.addActionListener(e -> handleSearchByPrice());
		panelPrice.add(btnSearchPrice);

		JLabel lblResults = new JLabel("Results:");
		lblResults.setBounds(15, 156, 120, 20);
		contentPane.add(lblResults);

		JScrollPane scrollResults = new JScrollPane();
		scrollResults.setBounds(15, 179, 635, 210);
		contentPane.add(scrollResults);

		resultArea = new JTextArea();
		resultArea.setEditable(false);
		resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		scrollResults.setViewportView(resultArea);

		JButton btnClose = new JButton("Close");
		btnClose.setBounds(540, 398, 110, 30);
		btnClose.addActionListener(e -> setVisible(false));
		contentPane.add(btnClose);
	}

	private void handleSearchById() {
		try {
			int id = Integer.parseInt(txtTicketId.getText().trim());
			Ticket found = TicketSystem.searchTicketById(id);
			if (found == null) {
				resultArea.setText("No ticket found with ID: " + id);
				return;
			}
			Refundable refundable = found;
			resultArea.setText("Found Ticket:\n" + found + "\n"
					+ "Refundable    : " + refundable.isRefundable() + "\n"
					+ "Refund Amount : " + String.format("%.2f", refundable.calculateRefundAmount()));
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter a valid integer Ticket ID.",
					"Invalid Input", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleDeleteTicket() {
		try {
			int id = Integer.parseInt(txtTicketId.getText().trim());
			if (TicketSystem.searchTicketById(id) == null) {
				resultArea.setText("Ticket #" + id + " was not found.");
				return;
			}
			int confirm = JOptionPane.showConfirmDialog(this,
					"Are you sure you want to delete Ticket #" + id + "?",
					"Confirm Delete", JOptionPane.YES_NO_OPTION);
			if (confirm != JOptionPane.YES_OPTION) {
				return;
			}
			if (TicketSystem.deleteTicket(id)) {
				resultArea.setText("Ticket #" + id + " deleted successfully.");
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter a valid integer Ticket ID.",
					"Invalid Input", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleSearchByPrice() {
		try {
			double maxPrice = Double.parseDouble(txtMaxPrice.getText().trim());
			if (maxPrice <= 0) {
				JOptionPane.showMessageDialog(this, "Max price must be greater than zero.",
						"Invalid Input", JOptionPane.WARNING_MESSAGE);
				return;
			}
			SearchResult<Ticket> sr = TicketSystem.searchTicketsByPrice(maxPrice);
			resultArea.setText("Tickets with total price <= " + String.format("%.2f", maxPrice)
					+ "\n" + sr.results());
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter a valid numeric Max Price.",
					"Invalid Input", JOptionPane.ERROR_MESSAGE);
		}
	}
}
