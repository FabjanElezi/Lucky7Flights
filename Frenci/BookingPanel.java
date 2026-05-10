import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// BookingPanel - perdor BorderLayout + GridLayout per formularin e inputit
// e njejta strukture si week8 Week8.java: GridLayout me dy kolona (label | field)
// ActionListener pattern nga week10 Calculator: implements interface, getActionCommand()
public class BookingPanel extends JPanel implements ActionListener {

    JTextField nameField  = new JTextField();
    JTextField emailField = new JTextField();
    JComboBox<Customer> customerCombo = new JComboBox<>();
    JComboBox<Flight>   flightCombo   = new JComboBox<>();
    JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);

    // nderton gjithe panelin: header (NORTH), formular (CENTER), footer me status+back (SOUTH)
    public BookingPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        // header i njejte si ne FlightsPanel te Daniele - konsistente look
        JLabel header = new JLabel("  Book a Flight");
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setForeground(new Color(212, 175, 55));
        header.setBackground(new Color(12, 28, 65));
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 60));
        add(header, BorderLayout.NORTH);

        // GridLayout 9x2: kolona e majte = labels, kolona e djathte = fields
        // e njejta strukture si week8 Week8.java (GridLayout 5x2 me JLabel + JTextField)
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(8, 20, 48));
        GridLayout gl = new GridLayout(9, 2, 10, 8);
        formPanel.setLayout(gl);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        // seksioni ADD CUSTOMER
        JLabel addCustTitle = new JLabel("ADD CUSTOMER", SwingConstants.CENTER);
        addCustTitle.setFont(new Font("Arial", Font.BOLD, 14));
        addCustTitle.setForeground(Color.WHITE);
        formPanel.add(addCustTitle);
        formPanel.add(new JLabel(""));

        JLabel nameL = new JLabel("Full Name:");
        nameL.setFont(new Font("Arial", Font.PLAIN, 13));
        nameL.setForeground(new Color(180, 200, 230));
        formPanel.add(nameL);
        formPanel.add(nameField);

        JLabel emailL = new JLabel("Email Address:");
        emailL.setFont(new Font("Arial", Font.PLAIN, 13));
        emailL.setForeground(new Color(180, 200, 230));
        formPanel.add(emailL);
        formPanel.add(emailField);

        JButton saveBtn = new JButton("Save Customer");
        saveBtn.setBackground(new Color(28, 128, 72));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(this);
        formPanel.add(saveBtn);
        formPanel.add(new JLabel(""));

        // spacer mes dy seksioneve
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        // seksioni MAKE RESERVATION
        JLabel reserveTitle = new JLabel("MAKE RESERVATION", SwingConstants.CENTER);
        reserveTitle.setFont(new Font("Arial", Font.BOLD, 14));
        reserveTitle.setForeground(Color.WHITE);
        formPanel.add(reserveTitle);
        formPanel.add(new JLabel(""));

        JLabel custL = new JLabel("Select Customer:");
        custL.setFont(new Font("Arial", Font.PLAIN, 13));
        custL.setForeground(new Color(180, 200, 230));
        formPanel.add(custL);
        formPanel.add(customerCombo);

        JLabel flightL = new JLabel("Select Flight:");
        flightL.setFont(new Font("Arial", Font.PLAIN, 13));
        flightL.setForeground(new Color(180, 200, 230));
        formPanel.add(flightL);
        formPanel.add(flightCombo);

        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setBackground(new Color(112, 58, 158));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        confirmBtn.addActionListener(this);
        formPanel.add(confirmBtn);
        formPanel.add(new JLabel(""));

        add(formPanel, BorderLayout.CENTER);

        // footer me status label dhe back button
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(8, 20, 48));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        statusLabel.setPreferredSize(new Dimension(400, 25));
        footerPanel.add(statusLabel);
        JButton back = new JButton("Back to Menu");
        back.addActionListener(this);
        footerPanel.add(back);
        add(footerPanel, BorderLayout.SOUTH);

        // ngarko listen e customers dhe flights ne dropdown-et para se te shfaqet
        refreshCombos();
    }

    // nje actionPerformed per te gjitha butonat - kontrollohet me getActionCommand()
    // e njejta strukture si Calculator.java: if/else if per cdo komande
    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("Save Customer")) {
            saveCustomer();
        } else if (ae.getActionCommand().equals("Confirm Booking")) {
            makeReservation();
        } else if (ae.getActionCommand().equals("Back to Menu")) {
            Main.show(new MenuPanel());
        }
    }

    // merr textin nga fushat, validon, dhe e ruan ne Main.customers te Fabio
    private void saveCustomer() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || !email.contains("@")) {
            showStatus("Please enter a valid name and email address.", false);
            return;
        }

        Customer c = Main.addCustomer(name, email);
        showStatus("Customer #" + c.id + " saved!", true);
        nameField.setText("");
        emailField.setText("");
        refreshCombos();
    }

    // ben rezervimin pasi kontrollon qe gjithcka eshte ne rregull
    private void makeReservation() {
        Customer c = (Customer) customerCombo.getSelectedItem();
        Flight   f = (Flight)   flightCombo.getSelectedItem();

        if (c == null) { showStatus("No customers yet — add one first.", false); return; }
        if (f == null) { showStatus("Please select a flight.", false); return; }
        if (f.seats <= 0) { showStatus("This flight is fully booked.", false); return; }

        Reservation r = Main.addReservation(c, f);
        showStatus("Booking confirmed!  Reservation #" + r.id, true);
        refreshCombos();
    }

    // rifreshon te dyja dropdown-et me te dhena te reja nga Main
    private void refreshCombos() {
        customerCombo.removeAllItems();
        for (Customer c : Main.customers) customerCombo.addItem(c);

        flightCombo.removeAllItems();
        for (Flight f : Main.flights) flightCombo.addItem(f);
    }

    // gjelber = sukses, kuq = error
    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? new Color(72, 199, 116) : new Color(220, 72, 72));
        statusLabel.setText(msg);
    }
}
