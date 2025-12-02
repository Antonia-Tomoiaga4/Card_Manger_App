import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular1 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular1(Runnable backAction) {
        setLayout(new FlowLayout());

        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire  la Meniu Principal");

        add(new JLabel("Introduceti luna (MM.YYYY):"));
        add(textField);
        add(searchButton);
        add(backButton);


        searchButton.addActionListener(e -> {
            String date = textField.getText().trim();
            if (!date.isEmpty()) {
                cautaCarduriExpirate(date);
            } else {
                JOptionPane.showMessageDialog(this, "Introduceți o dată validă.");
            }
        });


        backButton.addActionListener(e -> backAction.run());
    }

    private void cautaCarduriExpirate(String date) {
        String[] parts = date.split("\\.");
        if (parts.length != 2) {
            JOptionPane.showMessageDialog(this, "Data nu este validă.");
            return;
        }

        int luna = Integer.parseInt(parts[0]);
        int an = Integer.parseInt(parts[1]);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "{CALL GetCardsExpiringInMonth(?, ?)}";
            CallableStatement stmt = conn.prepareCall(sql);
            stmt.setInt(1, luna);
            stmt.setInt(2, an);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n");
                result.append("Data Expirare: ").append(rs.getDate("data_la")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există carduri care expiră în această lună.");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la apelarea procedurii stocate: " + ex.getMessage());
        }
    }
}
