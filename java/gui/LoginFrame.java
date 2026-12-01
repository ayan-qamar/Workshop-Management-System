package gui;

import models.User;
import services.Services;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginFrame() {
        super("Workshop Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);

        JLabel title = Theme.label("WORKSHOP", Theme.FONT.deriveFont(Font.BOLD, 30f), Theme.RED);
        title.setIcon(Theme.logo());
        p.add(title, c);
        p.add(Theme.label("Management System", Theme.FONT.deriveFont(16f), Theme.MUTED), c);
        c.insets = new Insets(18, 0, 4, 0);
        p.add(Theme.label("Username", Theme.BOLD, Theme.TEXT), c);
        c.insets = new Insets(4, 0, 4, 0);
        p.add(username, c);
        p.add(Theme.label("Password", Theme.BOLD, Theme.TEXT), c);
        p.add(password, c);
        JButton login = Theme.button("Log in");
        c.insets = new Insets(16, 0, 4, 0);
        p.add(login, c);
        p.add(Theme.label("First run: admin / admin123", Theme.FONT.deriveFont(12f), Theme.MUTED), c);

        login.addActionListener(e -> login());
        getRootPane().setDefaultButton(login);
        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        UI.run(this, () -> {
            User u = Services.auth.login(username.getText(), new String(password.getPassword()));
            password.setText("");
            if (u.isMustChangePassword()) {
                UI.info(this, "Please set a new password first.");
                if (!MainFrame.changePassword(this)) {
                    Services.auth.logout();
                    return;
                }
            }
            new MainFrame().setVisible(true);
            dispose();
        });
    }
}
