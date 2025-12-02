import javax.swing.*;
import java.awt.*;

public class MeniuPrincipal {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MeniuPrincipal::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Meniu Principal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        JPanel cardsPanel = new JPanel(new CardLayout());

        JPanel menuPanel = new JPanel(new GridLayout(8, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        String[] formularNames = {
                "Carduri expirate", "Tip miscare card", "Carduri cu sold negativ",
                "Perechi cu acelas sold", "Carduri cu o anumita limita", "Carduri cu miscari pe aceeasi data",
                "Carduri valide separate pe gen", "Cheltuieli în primul trimestru 2024"
        };


        for (String name : formularNames) {
            JButton button = new JButton(name);
            button.setFocusPainted(true);
            button.setFocusable(true);

            button.addActionListener(e -> {
                CardLayout cl = (CardLayout) cardsPanel.getLayout();
                cl.show(cardsPanel, name);
                frame.setTitle("Meniu Principal - " + name);
            });

            menuPanel.add(button);
        }


        JPanel[] formularPanels = new JPanel[]{
                new Formular1(() -> showMenu(cardsPanel, frame)),
                new Formular2(() -> showMenu(cardsPanel, frame)),
                new Formular3(() -> showMenu(cardsPanel, frame)),
                new Formular4(() -> showMenu(cardsPanel, frame)),
                new Formular5(() -> showMenu(cardsPanel, frame)),
                new Formular6(() -> showMenu(cardsPanel, frame)),
                new Formular7(() -> showMenu(cardsPanel, frame)),
                new Formular8(() -> showMenu(cardsPanel, frame))
        };


        for (int i = 0; i < formularNames.length; i++) {
            cardsPanel.add(formularPanels[i], formularNames[i]);
        }

        cardsPanel.add(menuPanel, "MENU");

        CardLayout cl = (CardLayout) cardsPanel.getLayout();
        cl.show(cardsPanel, "MENU");
        frame.setTitle("Meniu Principal");

        frame.add(cardsPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);


        menuPanel.getComponent(0).requestFocusInWindow();
    }


    private static void showMenu(JPanel cardsPanel, JFrame frame) {
        CardLayout cl = (CardLayout) cardsPanel.getLayout();
        cl.show(cardsPanel, "MENU");
        frame.setTitle("Meniu Principal");
    }
}
