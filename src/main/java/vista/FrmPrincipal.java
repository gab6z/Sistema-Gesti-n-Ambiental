/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 * Descripción: Ventana principal de la aplicación.
 * Gestiona el contenedor principal usando un CardLayout para alternar 
 * dinámicamente entre los distintos paneles o submódulos del sistema 
 * a través de un menú lateral de navegación.
 * Proyecto: Sistema de Gestión Ambiental (EcoVida)
 * 
 * @author Gabriela Solange Gonzalez Roman
 * @version 1.0
 * @since 2026-05-05
 */

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrmPrincipal extends JFrame {

    private final Color COLOR_LATERAL = new Color(23, 93, 62);     
    private final Color COLOR_HOVER = new Color(34, 115, 78);      
    private final Color COLOR_FONDO = new Color(245, 247, 250);    
    private final Color COLOR_CATEGORIA = new Color(130, 180, 150); 

    // Panel contenedor dinámico y su gestor de cartas
    private JPanel pnlContenido;
    private CardLayout cardLayout;

    public FrmPrincipal() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Sistema de Gestión Ambiental - EcoVida");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel pnlMenuLateral = new JPanel();
        pnlMenuLateral.setBackground(COLOR_LATERAL);
        pnlMenuLateral.setPreferredSize(new Dimension(260, 0));
        pnlMenuLateral.setLayout(new BorderLayout());

        JPanel pnlLogo = new JPanel();
        pnlLogo.setLayout(new BoxLayout(pnlLogo, BoxLayout.Y_AXIS));
        pnlLogo.setBackground(COLOR_LATERAL);
        pnlLogo.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblLogoTitulo = new JLabel("EcoVida");
        lblLogoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogoTitulo.setForeground(Color.WHITE);
        
        JLabel lblLogoSubtitulo = new JLabel("Gestión Ambiental");
        lblLogoSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblLogoSubtitulo.setForeground(new Color(200, 230, 210));

        pnlLogo.add(lblLogoTitulo);
        pnlLogo.add(lblLogoSubtitulo);
        pnlMenuLateral.add(pnlLogo, BorderLayout.NORTH);

        JPanel pnlBotones = new JPanel();
        pnlBotones.setLayout(new BoxLayout(pnlBotones, BoxLayout.Y_AXIS));
        pnlBotones.setBackground(COLOR_LATERAL);
        pnlBotones.setBorder(new EmptyBorder(0, 10, 0, 10));

        pnlBotones.add(crearEtiquetaCategoria("PRINCIPAL"));
        pnlBotones.add(crearBotonMenu("Dashboard", "DASHBOARD"));
        pnlBotones.add(Box.createVerticalStrut(15)); // Espaciador

        pnlBotones.add(crearEtiquetaCategoria("ADMINISTRACIÓN"));
        pnlBotones.add(crearBotonMenu("Voluntarios", "VOLUNTARIOS"));
        pnlBotones.add(crearBotonMenu("Sectores", "SECTORES"));
        pnlBotones.add(crearBotonMenu("Tareas", "TAREAS"));
        pnlBotones.add(crearBotonMenu("Gestión Ambiental", "GESTION"));
        pnlBotones.add(crearBotonMenu("Iniciativas", "INICIATIVAS"));
        pnlBotones.add(Box.createVerticalStrut(15));

        pnlBotones.add(crearEtiquetaCategoria("SISTEMA"));
        pnlBotones.add(crearBotonMenu("Configuración", "CONFIGURACION"));

        pnlMenuLateral.add(pnlBotones, BorderLayout.CENTER);
        add(pnlMenuLateral, BorderLayout.WEST);

        cardLayout = new CardLayout();
        pnlContenido = new JPanel(cardLayout);
        pnlContenido.setBackground(COLOR_FONDO);

        JPanel pnlBienvenida = crearPanelBienvenida();
        //Aqui se instancia cada modulo
        SectoresPnl pnlSectores = new SectoresPnl();
        
        controlador.SectorControlador controlSectores = new controlador.SectorControlador(pnlSectores);
        
        //Aqui se agrega cada modulo
        pnlContenido.add(pnlBienvenida, "BIENVENIDA");
        pnlContenido.add(pnlSectores, "SECTORES");

        add(pnlContenido, BorderLayout.CENTER);

        cardLayout.show(pnlContenido, "BIENVENIDA");
    }

   
    private JLabel crearEtiquetaCategoria(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(COLOR_CATEGORIA);
        lbl.setBorder(new EmptyBorder(10, 15, 5, 0)); 
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }


    private JButton crearBotonMenu(String texto, String nombreCarta) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_LATERAL); 
        btn.setBorderPainted(false);    
        btn.setFocusPainted(false);      
        btn.setContentAreaFilled(false);  
        btn.setOpaque(true);              
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 15, 12, 15));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); 
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(COLOR_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(COLOR_LATERAL);
            }
        });

        btn.addActionListener(e -> {
    
            try {
                cardLayout.show(pnlContenido, nombreCarta);
            } catch (Exception ex) {
                System.out.println("Pantalla no programada aún: " + nombreCarta);
            }
        });

        return btn;
    }


    private JPanel crearPanelBienvenida() {
        JPanel pnl = new JPanel(new GridBagLayout()); // Centra el contenido automáticamente
        pnl.setBackground(COLOR_FONDO);

        JLabel lblBienvenida = new JLabel("Bienvenido al sistema");
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblBienvenida.setForeground(new Color(150, 160, 170)); // Gris suave elegante

        pnl.add(lblBienvenida);
        return pnl;
    }

    //Este metodo debe hacerse en una clase Main y se inicia la aplicacion directamente desde el login
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FrmPrincipal().setVisible(true);
        });
    }
}
