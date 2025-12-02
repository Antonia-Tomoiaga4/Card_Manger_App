import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular6 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular6(Runnable backAction) {

        textField = new JTextField(16);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");


        add(new JLabel("Introduceți numărul cardului:"));
        add(textField);
        add(searchButton);
        add(backButton);

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nrCard = textField.getText().trim();
                if (nrCard.length() == 8) {
                    cautaCarduriCuMiscarilePeAceeasiData(nrCard);
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți un număr valid de card (8 cifre).");
                }
            }
        });
        backButton.addActionListener(e -> backAction.run());
    }

    private void cautaCarduriCuMiscarilePeAceeasiData(String nrCard) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT DISTINCT m1.nrcard" +
                    "FROM Miscari m1" +
                    "WHERE DATE(m1.data_ora) IN (" +
                    "    SELECT DATE(m2.data_ora)" +
                    "    FROM Miscari m2" +
                    "    WHERE m2.nrcard = ? " +
                    ")" +
                    "AND m1.nrcard <> ? ";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nrCard);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n");
                result.append("Data de la: ").append(rs.getDate("data_de_la")).append("\n");
                result.append("Data la: ").append(rs.getDate("data_la")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există carduri cu mișcări pe aceeași dată.");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la căutarea cardurilor.");
        }
    }
}
