import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular4 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular4(Runnable backAction) {
        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");

        add(new JLabel("Introduceți soldul:"));
        add(textField);
        add(searchButton);
        add(backButton);




        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String soldStr = textField.getText().trim();
                if (!soldStr.isEmpty()) {
                    try {
                        double sold = Double.parseDouble(soldStr);
                        cautaPerechiPersoaneCuSold(sold);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Introduceți un sold valid.");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți un sold valid.");
                }
            }
        });
        backButton.addActionListener(e -> backAction.run());
    }

    private void cautaPerechiPersoaneCuSold(double sold) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT p1.idpers AS idpers1, p2.idpers AS idpers2, c1.sold " +
                    "FROM Conturi c1 " +
                    "JOIN Conturi c2 ON c1.sold = c2.sold AND c1.idpers < c2.idpers " +
                    "JOIN Persoane p1 ON c1.idpers = p1.idpers " +
                    "JOIN Persoane p2 ON c2.idpers = p2.idpers " +
                    "WHERE c1.sold = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, sold);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Id Persoana 1: ").append(rs.getInt("idpers1")).append("\n");
                result.append("Id Persoana 2: ").append(rs.getInt("idpers2")).append("\n");
                result.append("Sold: ").append(rs.getDouble("sold")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există perechi de persoane cu acest sold.");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la căutarea perechilor de persoane.");
        }
    }
}
