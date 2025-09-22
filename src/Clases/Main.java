package Clases;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main extends JFrame {
    public Main() {
        setTitle("Mini Mario Bros");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new Tablero());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
