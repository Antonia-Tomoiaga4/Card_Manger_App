import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular5 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular5(Runnable backAction) {
        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");


        add(new JLabel("Introduceți limita cardului:"));
        add(textField);
        add(searchButton);
        add(backButton);




        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String limitaStr = textField.getText().trim();
                if (!limitaStr.isEmpty()) {
                    try {
                        double limita = Double.parseDouble(limitaStr);
                        cautaCarduriCuLimita(limita);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Introduceți o limită validă.");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți o limită validă.");
                }
            }
        });
        backButton.addActionListener(e -> backAction.run());
    }

    private void cautaCarduriCuLimita(double limita) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT p.nume, p.idpers, c.nrcard, c.limita " +
                    "FROM Carduri c " +
                    "JOIN Persoane p ON c.nrcont = p.idpers " +
                    "WHERE c.limita = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, limita);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nume: ").append(rs.getString("nume")).append("\n");
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n");
                result.append("Limita: ").append(rs.getDouble("limita")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există carduri cu această limită.");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la căutarea cardurilor.");
        }
    }
}
