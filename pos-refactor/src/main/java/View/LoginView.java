package View;

import Controller.AutentificacionController;
import Model.Usuario;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    private final JTextField txtUsuario;
    private final JPasswordField txtContrasenia;
    private final AutentificacionController authController;

    public LoginView() {
        this.authController = new AutentificacionController();

        setTitle("Punto de Venta - Tienda de Videojuegos");
        setSize(380, 230);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Usuario:"), gbc);

        txtUsuario = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Contraseña:"), gbc);

        txtContrasenia = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(txtContrasenia, gbc);

        JButton btnIngresar = new JButton("Ingresar");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnIngresar, gbc);

        btnIngresar.addActionListener(e -> iniciarSesion());
        getRootPane().setDefaultButton(btnIngresar);

        add(panel);
    }

    private void iniciarSesion() {
        try {
            String user = txtUsuario.getText();
            String pass = new String(txtContrasenia.getPassword());

            Usuario u = authController.login(user, pass);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                return;
            }

            dispose();
            if (u.isAdministrador()) {
                new AdminView(u).setVisible(true);
            } else {
                new POSView(u).setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}