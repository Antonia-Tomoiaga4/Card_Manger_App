import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular7 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular7(Runnable backAction) {
        textField = new JTextField(1);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");


        add(new JLabel("Introduceți genul (M/F):"));
        add(textField);
        add(searchButton);
        add(backButton);



        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String gen = textField.getText().trim().toUpperCase();
                if (gen.equals("M") || gen.equals("F")) {
                    cautaCarduriPentruGen(gen);
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți un gen valid (M/F).");
                }
            }
        });
        backButton.addActionListener( e-> backAction.run());
    }

    private void cautaCarduriPentruGen(String gen) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT p.nume, p.idpers, c.nrcard, c.data_de_la, c.data_la " +
                    "FROM Carduri c " +
                    "JOIN Persoane p ON c.nrcont = p.idpers " +
                    "WHERE p.gen = ? AND c.data_la >= SYSDATE()";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, gen);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nume: ").append(rs.getString("nume")).append("\n");
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n");
                result.append("Data de la: ").append(rs.getDate("data_de_la")).append("\n");
                result.append("Data la: ").append(rs.getDate("data_la")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există carduri valide pentru genul ").append(gen).append(".");
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la căutarea cardurilor: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

}
