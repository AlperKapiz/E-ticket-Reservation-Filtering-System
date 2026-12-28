package gui;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import ticketsystem.BusinessTicket;
import ticketsystem.EconomyTicket;
import ticketsystem.Flight;
import ticketsystem.InvalidTicketException;
import ticketsystem.Ticket;
import ticketsystem.TicketSystem;

/**
 * Secondary frame for adding EconomyTicket and BusinessTicket records through TicketSystem.
 */
public class AddTicketFrame extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JComboBox<String> cmbTicketType;
	private JComboBox<String> cmbUser;
	private JComboBox<String> cmbFlight;
	private JTextField txtTicketId;
	private JTextField txtBasePrice;
	private JTextField txtSeatNumber;
	private JCheckBox chkHasMeal;
	private JTextField txtExtraBaggage;
	private JTextField txtServiceFee;
	private JLabel lblStatus;

	public AddTicketFrame() {
		setTitle("Add New Ticket");
		setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
		setBounds(150, 150, 500, 465);
		setResizable(false);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		JLabel lblType = new JLabel("Ticket Type:");
		lblType.setBounds(20, 20, 160, 22);
		contentPane.add(lblType);

		cmbTicketType = new JComboBox<>(new String[] { "Economy", "Business" });
		cmbTicketType.setBounds(185, 18, 280, 28);
		cmbTicketType.addActionListener(e -> updateFieldState());
		contentPane.add(cmbTicketType);

		JLabel lblUser = new JLabel("Passenger (User):");
		lblUser.setBounds(20, 58, 160, 22);
		contentPane.add(lblUser);

		cmbUser = new JComboBox<>();
		cmbUser.setBounds(185, 56, 280, 28);
		contentPane.add(cmbUser);

		JLabel lblFlight = new JLabel("Flight:");
		lblFlight.setBounds(20, 96, 160, 22);
		contentPane.add(lblFlight);

		cmbFlight = new JComboBox<>();
		cmbFlight.setBounds(185, 94, 280, 28);
		contentPane.add(cmbFlight);

		JLabel lblTicketId = new JLabel("Ticket ID:");
		lblTicketId.setBounds(20, 134, 160, 22);
		contentPane.add(lblTicketId);

		txtTicketId = new JTextField();
		txtTicketId.setBounds(185, 132, 280, 26);
		contentPane.add(txtTicketId);

		JLabel lblBasePrice = new JLabel("Base Price:");
		lblBasePrice.setBounds(20, 170, 160, 22);
		contentPane.add(lblBasePrice);

		txtBasePrice = new JTextField();
		txtBasePrice.setBounds(185, 168, 280, 26);
		contentPane.add(txtBasePrice);

		JLabel lblSeat = new JLabel("Seat Number:");
		lblSeat.setBounds(20, 206, 160, 22);
		contentPane.add(lblSeat);

		txtSeatNumber = new JTextField();
		txtSeatNumber.setBounds(185, 204, 280, 26);
		contentPane.add(txtSeatNumber);

		JLabel lblMeal = new JLabel("Economy Meal:");
		lblMeal.setBounds(20, 242, 160, 22);
		contentPane.add(lblMeal);

		chkHasMeal = new JCheckBox("Include Meal (+" + EconomyTicket.MEAL_FEE + ")");
		chkHasMeal.setBounds(185, 240, 280, 26);
		contentPane.add(chkHasMeal);

		JLabel lblBaggage = new JLabel("Extra Baggage (kg):");
		lblBaggage.setBounds(20, 278, 160, 22);
		contentPane.add(lblBaggage);

		txtExtraBaggage = new JTextField("0");
		txtExtraBaggage.setBounds(185, 276, 280, 26);
		contentPane.add(txtExtraBaggage);

		JLabel lblFee = new JLabel("Service Fee:");
		lblFee.setBounds(20, 314, 160, 22);
		contentPane.add(lblFee);

		txtServiceFee = new JTextField("300");
		txtServiceFee.setBounds(185, 312, 280, 26);
		contentPane.add(txtServiceFee);

		JButton btnAdd = new JButton("Add Ticket");
		btnAdd.setBounds(105, 356, 130, 30);
		btnAdd.addActionListener(e -> handleAddTicket());
		contentPane.add(btnAdd);

		JButton btnClear = new JButton("Clear");
		btnClear.setBounds(245, 356, 105, 30);
		btnClear.addActionListener(e -> clearFields());
		contentPane.add(btnClear);

		JButton btnClose = new JButton("Close");
		btnClose.setBounds(360, 356, 105, 30);
		btnClose.addActionListener(e -> setVisible(false));
		contentPane.add(btnClose);

		lblStatus = new JLabel("Fill in the fields and click Add Ticket.");
		lblStatus.setBounds(20, 396, 445, 22);
		contentPane.add(lblStatus);

		refreshCombos();
		updateFieldState();
	}

	private void updateFieldState() {
		boolean isEconomy = "Economy".equals(cmbTicketType.getSelectedItem());
		chkHasMeal.setEnabled(isEconomy);
		txtExtraBaggage.setEnabled(!isEconomy);
		txtServiceFee.setEnabled(!isEconomy);
	}

	/**
	 * Reloads the user and flight combo boxes from TicketSystem.
	 */
	public void refreshCombos() {
		cmbUser.removeAllItems();
		for (String label : TicketSystem.getUserLabels()) {
			cmbUser.addItem(label);
		}
		cmbFlight.removeAllItems();
		for (String label : TicketSystem.getAllFlightLabels()) {
			cmbFlight.addItem(label);
		}
	}

	private void handleAddTicket() {
		if (cmbUser.getSelectedItem() == null || cmbFlight.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(this, "No users or flights available.",
					"Warning", JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			int userId = Integer.parseInt(cmbUser.getSelectedItem().toString().split(" - ")[0]);
			int flightId = Integer.parseInt(cmbFlight.getSelectedItem().toString().split(" - ")[0]);
			int ticketId = Integer.parseInt(txtTicketId.getText().trim());
			double basePrice = Double.parseDouble(txtBasePrice.getText().trim());
			String seat = txtSeatNumber.getText().trim();

			Flight flight = TicketSystem.findFlightById(flightId);
			Ticket ticket;
			if ("Economy".equals(cmbTicketType.getSelectedItem())) {
				ticket = new EconomyTicket(ticketId, flight, basePrice, seat, chkHasMeal.isSelected());
			} else {
				int extraKg = Integer.parseInt(txtExtraBaggage.getText().trim());
				double serviceFee = Double.parseDouble(txtServiceFee.getText().trim());
				ticket = new BusinessTicket(ticketId, flight, basePrice, seat, extraKg, serviceFee);
			}

			TicketSystem.addTicket(userId, ticket);
			lblStatus.setText("Ticket #" + ticketId + " added successfully!");
			JOptionPane.showMessageDialog(this,
					"Ticket added!\nTotal Price: " + String.format("%.2f", ticket.calculateTotalPrice()),
					"Success", JOptionPane.INFORMATION_MESSAGE);
			clearFields();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter valid numbers for ID, price, baggage, and fee.",
					"Invalid Input", JOptionPane.ERROR_MESSAGE);
		} catch (InvalidTicketException ex) {
			lblStatus.setText("Error: " + ex.getMessage());
			JOptionPane.showMessageDialog(this, ex.getMessage(),
					"Validation Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void clearFields() {
		txtTicketId.setText("");
		txtBasePrice.setText("");
		txtSeatNumber.setText("");
		chkHasMeal.setSelected(false);
		txtExtraBaggage.setText("0");
		txtServiceFee.setText("300");
	}
}
