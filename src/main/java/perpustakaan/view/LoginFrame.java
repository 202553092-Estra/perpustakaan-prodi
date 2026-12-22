package perpustakaan.view;

import perpustakaan.model.Petugas;
import perpustakaan.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private final AuthService auth = new AuthService();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JButton btnLogin = new JButton("Login");

    public LoginFrame() {
        super("Login - Perpustakaan Prodi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("Sistem Informasi Perpustakaan Prodi", JLabel.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Username"), c);
        c.gridx = 1;
        form.add(txtUsername, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Password"), c);
        c.gridx = 1;
        form.add(txtPassword, c);
        c.gridx = 1;
        c.gridy = 2;
        c.anchor = GridBagConstraints.EAST;
        form.add(btnLogin, c);

        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> Pesan.jalankan(this, this::login));

        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        Petugas petugas = auth.login(txtUsername.getText(), new String(txtPassword.getPassword()));
        new MenuUtamaFrame(petugas).setVisible(true);
        dispose();
    }
}
