import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Formular3 extends JPanel {
    private JTextField textField;
    private JButton searchButton;
    private JButton backButton;

    public Formular3(Runnable backAction) {
        textField = new JTextField(10);
        searchButton = new JButton("Căutare");
        backButton = new JButton("Revenire la Meniu Principal");


        add(new JLabel("Introduceți tipul cardului (MASTERCARD/VISA):"));
        add(textField);
        add(searchButton);
        add(backButton);



        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String tipCard = textField.getText().trim();
                if (!tipCard.isEmpty()) {
                    cautaCarduriCuSoldNegativ(tipCard);
                } else {
                    JOptionPane.showMessageDialog(null, "Introduceți o categorie de card valid(VISA sau MASTERCARD).");
                }
            }
        });
        backButton.addActionListener(e-> backAction.run());
    }

    private void cautaCarduriCuSoldNegativ(String tipCard) {
        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT p.nume, ca.nrcard " +
                    "FROM Persoane p " +
                    "JOIN Conturi c ON p.idpers = c.idpers " +
                    "JOIN Carduri ca ON c.nrcont = ca.nrcont " +
                    "WHERE ca.tip = ? AND c.sold < 0";
            PreparedStatement stmt = conn.prepareStatement(sql);


            stmt.setString(1, tipCard);

            ResultSet rs = stmt.executeQuery();
            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Nume: ").append(rs.getString("nume")).append("\n");
                result.append("Nr. Card: ").append(rs.getString("nrcard")).append("\n\n");
            }

            if (result.length() == 0) {
                result.append("Nu există carduri de tip ").append(tipCard).append(" cu sold negativ.");
            }


            JOptionPane.showMessageDialog(this, result.toString(), "Rezultate căutare", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, "Eroare la căutarea cardurilor: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

}
