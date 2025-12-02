import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular2 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular2(Runnable backAction) {
        setLayout(new FlowLayout());

        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");

        add(new JLabel("Introduceți tipul de mișcare (alimentare, transfer, retragere):"));
        add(textField);
        add(searchButton);
        add(backButton);




        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String tipMiscare = textField.getText().trim();
                if (!tipMiscare.isEmpty()) {
                    cautaCarduriDupaTipMiscare(tipMiscare);
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți un tip de mișcare valid.");
                }
            }
        });
        backButton.addActionListener(e -> backAction.run());
    }

    private void cautaCarduriDupaTipMiscare(String tipMiscare) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT cd.nrcard, m.data_ora, m.valoare, m.scop " +
                    "FROM Miscari m " +
                    "JOIN Carduri cd ON m.nrcard = cd.nrcard " +
                    "WHERE m.scop = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, tipMiscare);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n");
                result.append("Data mișcare: ").append(rs.getTimestamp("data_ora")).append("\n");
                result.append("Valoare: ").append(rs.getDouble("valoare")).append("\n");
                result.append("Scop: ").append(rs.getString("scop")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există mișcări de tipul ").append(tipMiscare).append(".");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la căutarea mișcărilor.");
        }
    }
}
