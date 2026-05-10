import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

// Daniele e beri kete panel - shfaq te gjitha fluturimet ne nje tabele
// perdor BorderLayout si ne week8: NORTH=header, CENTER=tabela, SOUTH=back button
// ActionListener pattern nga week10 Calculator: implements interface, getActionCommand()
public class FlightsPanel extends JPanel implements ActionListener {

    public FlightsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        // header-i ne krye (NORTH) - titull me ngjyre gold, background me e errte
        JLabel title = new JLabel("  Available Flights");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(212, 175, 55));
        title.setBackground(new Color(12, 28, 65));
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(0, 60));
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        add(title, BorderLayout.NORTH);

        // konverto listen e fluturimeve ne nje array 2D per JTable
        // JTable kerkon Object[][] - cdo rresht eshte nje fluturim, cdo kolone nje detail
        String[] columns = { "#", "Destination", "Departure Time", "Price", "Seats Left" };
        Object[][] rows = new Object[Main.flights.size()][5];
        for (int i = 0; i < Main.flights.size(); i++) {
            Flight f = Main.flights.get(i);
            rows[i] = new Object[]{ f.id, f.destination, f.departureTime, f.price, f.seats };
        }

        // DefaultTableModel mban data-n e tabeles - override isCellEditable per tabelen read-only
        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        // stilizo JTable me ngjyra te errta
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setBackground(new Color(14, 30, 62));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(32, 62, 115));
        table.setSelectionBackground(new Color(28, 88, 178));

        // header i tabeles me ngjyre gold per te dalluar nga rreshtat
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(18, 48, 100));
        header.setForeground(new Color(212, 175, 55));

        // JScrollPane e mbron tabelen nese ka shume fluturime
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 20));
        scroll.getViewport().setBackground(new Color(14, 30, 62));
        add(scroll, BorderLayout.CENTER);

        // footer (SOUTH) me button per tu kthyer ne menu - therret Main.show()
        JPanel footer = new JPanel();
        footer.setBackground(new Color(8, 20, 48));
        JButton back = new JButton("Back to Menu");
        back.addActionListener(this);
        footer.add(back);
        add(footer, BorderLayout.SOUTH);
    }

    // nje actionPerformed per te gjithe butonat - e njejta strukture si Calculator.java
    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("Back to Menu")) {
            Main.show(new MenuPanel());
        }
    }
}
