package Clases;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.io.IOException;

public class MenuPrincipal extends JFrame {
    private Image fondo;

    public MenuPrincipal() {
        setTitle("Supervivencia Z");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Intenta cargar la imagen de fondo desde el paquete
        try {
            InputStream is = getClass().getResourceAsStream("/FondoMenu/a38e6e648875550f68655dd929963376.jpg");
            if (is != null) {
                fondo = ImageIO.read(is);
            } else {
                System.err.println("Error: No se pudo cargar la imagen de fondo. Verifica la ruta.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        JPanel panelPrincipal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (fondo != null) {
                    // Dibuja la imagen para que ocupe todo el panel
                    g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Si la imagen no se cargó, usa el fondo degradado
                    Graphics2D g2d = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0, 0, new Color(50, 50, 150), 0, getHeight(), new Color(0, 0, 0));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        panelPrincipal.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Título del juego con un diseño más impactante
        JLabel tituloJuego = new JLabel("SUPERVIVENCIA Z");
        tituloJuego.setFont(new Font("Impact", Font.BOLD, 65)); // Fuente más robusta
        tituloJuego.setForeground(new Color(255, 255, 255)); // Blanco puro
        // Añadir una sombra para que resalte
        tituloJuego.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Espacio para la sombra
        tituloJuego.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 150)); // Color de la sombra
                g2d.drawString(tituloJuego.getText(), 4, 69); // Posición de la sombra
                super.paint(g, c);
                g2d.dispose();
            }
        });
        panelPrincipal.add(tituloJuego, gbc);

        // Botón "INICIAR" con un diseño mejorado
        JButton botonIniciar = new JButton("INICIAR");
        botonIniciar.setFont(new Font("Arial", Font.BOLD, 30));
        botonIniciar.setBackground(new Color(200, 50, 50)); // Rojo más oscuro
        botonIniciar.setForeground(Color.WHITE);
        botonIniciar.setFocusPainted(false);
        botonIniciar.setBorder(BorderFactory.createRaisedBevelBorder()); // Efecto de relieve
        botonIniciar.setPreferredSize(new Dimension(220, 70)); // Tamaño ligeramente más grande

        // Cambia el color al pasar el ratón por encima
        botonIniciar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botonIniciar.setBackground(new Color(255, 70, 70)); // Rojo más claro
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                botonIniciar.setBackground(new Color(200, 50, 50)); // Vuelve al color original
            }
        });

        // Acción al hacer clic en el botón
        botonIniciar.addActionListener(e -> {
            this.setVisible(false);
            this.dispose();

            SwingUtilities.invokeLater(() -> {
                JFrame ventanaJuego = new JFrame("Supervivencia Z");
                ventanaJuego.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                ventanaJuego.add(new Tablero());
                ventanaJuego.pack();
                ventanaJuego.setLocationRelativeTo(null);
                ventanaJuego.setResizable(false);
                ventanaJuego.setVisible(true);
            });
        });

        gbc.gridy = 1;
        panelPrincipal.add(botonIniciar, gbc);

        add(panelPrincipal);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuPrincipal());
    }
}