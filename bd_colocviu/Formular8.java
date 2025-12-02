import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular8 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular8(Runnable backAction) {

        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");


        add(new JLabel("Introduceți tipul cardului (debit/credit):"));
        add(textField);
        add(searchButton);
        add(backButton);




        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String tipCard = textField.getText().trim().toLowerCase();
                if (tipCard.equals("debit") || tipCard.equals("credit")) {
                    cautaCheltuieliTrimestru(tipCard);
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți un tip valid de card (debit/credit).");
                }
            }
        });
        backButton.addActionListener(e-> backAction.run());
    }

    private void cautaCheltuieliTrimestru(String tipCard) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT " +
                    "MIN(m.valoare) AS min_cheltuiala, " +
                    "AVG(m.valoare) AS medie_cheltuiala, " +
                    "MAX(m.valoare) AS max_cheltuiala " +
                    "FROM Carduri c " +
                    "JOIN Miscari m ON c.nrcard = m.nrcard " +
                    "WHERE c.categorie = ? " +
                    "AND m.data_ora >= '2024-01-01' " +
                    "AND m.data_ora < '2024-04-01';";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, tipCard);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                StringBuilder result = new StringBuilder();
                result.append("Cheltuiala minimă: ").append(rs.getDouble("min_cheltuiala")).append("\n");
                result.append("Cheltuiala medie: ").append(rs.getDouble("medie_cheltuiala")).append("\n");
                result.append("Cheltuiala maximă: ").append(rs.getDouble("max_cheltuiala")).append("\n");
                JOptionPane.showMessageDialog(this, result.toString(), "Rezultate cheltuieli", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Nu există cheltuieli pentru acest tip de card.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la calcularea cheltuielilor.");
        }
    }
}
