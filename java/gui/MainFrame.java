package gui;

import dsa.LinkedList;
import gui.panels.CarsPanel;
import gui.panels.DashboardPanel;
import gui.panels.MechanicsPanel;
import gui.panels.OwnersPanel;
import gui.panels.PartsPanel;
import gui.panels.Refreshable;
import gui.panels.RemindersPanel;
import gui.panels.ServicesPanel;
import models.User;
import services.Services;
import utils.Session;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

// header + sidebar + one page at a time
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final LinkedList<JButton> navButtons = new LinkedList<>();

    public MainFrame() {
        super("Workshop Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1400, 860);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        User user = Session.user();
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE),
                BorderFactory.createEmptyBorder(30, 0, 20, 0)));
        JLabel nav = Theme.label("NAVIGATE", Theme.BOLD.deriveFont(12f), new Color(0x555555));
        nav.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 0));
        sidebar.add(nav);

        addPage(sidebar, "Dashboard", new DashboardPanel());
        if (user.isAdmin()) {
            addPage(sidebar, "Owners", new OwnersPanel());
            addPage(sidebar, "My Cars", new CarsPanel());
        }
        addPage(sidebar, "Service Records", new ServicesPanel());
        if (user.isAdmin()) {
            addPage(sidebar, "Parts", new PartsPanel());
        }
        addPage(sidebar, "Reminders", new RemindersPanel());
        if (user.isAdmin()) {
            addPage(sidebar, "Mechanics", new MechanicsPanel());
        }

        sidebar.add(Box.createVerticalGlue());
        JButton pw = navButton("Change Password");
        pw.addActionListener(e -> changePassword(this));
        sidebar.add(pw);
        JButton out = navButton("Log Out");
        out.addActionListener(e -> {
            if (UI.confirm(this, "Log out?")) {
                Services.auth.logout();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        sidebar.add(out);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header(user), BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        show("Dashboard", navButtons.get(0));
    }

    private JPanel header(User user) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(0x141414));
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.RED),
                BorderFactory.createEmptyBorder(16, 30, 16, 30)));
        JLabel title = Theme.label("WORKSHOP", Theme.FONT.deriveFont(Font.BOLD, 28f), Theme.RED);
        title.setIcon(Theme.logo());
        title.setIconTextGap(12);
        JLabel sub = Theme.label("    Workshop Management System", Theme.FONT.deriveFont(16f), Theme.MUTED);
        JPanel left = Theme.row(title, sub);
        h.add(left, BorderLayout.WEST);
        JLabel who = Theme.label(" " + user.getFullName() + " (" + (user.isAdmin() ? "Admin" : "Mechanic") + ") ",
                Theme.BOLD, Color.WHITE);
        who.setOpaque(true);
        who.setBackground(Theme.RED);
        who.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        h.add(who, BorderLayout.EAST);
        return h;
    }

    private void addPage(JPanel sidebar, String name, JComponent page) {
        content.add(page, name);
        JButton b = navButton(name);
        b.addActionListener(e -> show(name, b));
        navButtons.add(b);
        sidebar.add(b);
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(Theme.FONT.deriveFont(17f));
        b.setForeground(Theme.MUTED);
        b.setBackground(Theme.SIDEBAR);
        b.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 10));
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // highlight the clicked tab and reload its data
    private void show(String name, JButton active) {
        for (JButton b : navButtons) {
            b.setBackground(b == active ? Theme.RED : Theme.SIDEBAR);
            b.setForeground(b == active ? Color.WHITE : Theme.MUTED);
        }
        cards.show(content, name);
        for (Component c : content.getComponents()) {
            if (c.isVisible() && c instanceof Refreshable) {
                UI.run(this, ((Refreshable) c)::refresh);
            }
        }
    }

    public static boolean changePassword(Component parent) {
        FormDialog f = new FormDialog(parent, "Change Password")
                .password("Current password").password("New password").password("Confirm new password");
        return f.open(() -> Services.auth.changePassword(f.value("Current password"), f.value("New password"),
                f.value("Confirm new password")));
    }
}
