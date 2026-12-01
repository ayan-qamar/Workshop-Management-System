package gui.panels;

import gui.DataTable;
import gui.FormDialog;
import gui.Theme;
import gui.UI;
import models.User;
import services.Services;
import utils.AppException;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public class MechanicsPanel extends JPanel implements Refreshable {
    private final DataTable<User> table = new DataTable<>(
            new String[] {"ID", "Name", "Username", "Phone", "Status"},
            u -> new Object[] {u.getId(), u.getFullName(), u.getUsername(), u.getPhone(),
                u.isActive() ? "Active" : "Inactive"});

    public MechanicsPanel() {
        super(new BorderLayout());
        JButton add = Theme.button("Add Mechanic");
        JButton edit = Theme.button("Edit");
        JButton reset = Theme.button("Reset Password");
        JButton toggle = Theme.button("Activate / Deactivate");
        JButton delete = Theme.button("Delete");
        add.addActionListener(e -> add());
        edit.addActionListener(e -> withSelected(this::edit));
        reset.addActionListener(e -> withSelected(this::reset));
        toggle.addActionListener(e -> withSelected(u -> {
            if (UI.run(this, () -> Services.mechanics.setActive(u.getId(), !u.isActive()))) refresh();
        }));
        delete.addActionListener(e -> withSelected(u -> {
            if (UI.confirm(this, "Delete " + u.getFullName() + "?")
                    && UI.run(this, () -> Services.mechanics.delete(u.getId()))) {
                refresh();
            }
        }));
        add(Theme.page("Mechanics", table, add, edit, reset, toggle, delete));
    }

    private void add() {
        FormDialog f = new FormDialog(this, "Add Mechanic")
                .text("Name", "").text("Username", "").text("Phone", "")
                .password("Password").password("Confirm password");
        if (f.open(() -> {
            if (!f.value("Password").equals(f.value("Confirm password"))) {
                throw new AppException("Passwords do not match.");
            }
            Services.mechanics.add(f.value("Name"), f.value("Username"), f.value("Phone"), f.value("Password"));
        })) {
            refresh();
        }
    }

    private void edit(User u) {
        FormDialog f = new FormDialog(this, "Edit Mechanic").text("Name", u.getFullName()).text("Phone", u.getPhone());
        if (f.open(() -> Services.mechanics.update(u.getId(), f.value("Name"), f.value("Phone")))) {
            refresh();
        }
    }

    private void reset(User u) {
        FormDialog f = new FormDialog(this, "Reset Password - " + u.getUsername())
                .password("New password").password("Confirm password");
        if (f.open(() -> {
            if (!f.value("New password").equals(f.value("Confirm password"))) {
                throw new AppException("Passwords do not match.");
            }
            Services.mechanics.resetPassword(u.getId(), f.value("New password"));
        })) {
            UI.info(this, "Password reset. " + u.getFullName() + " must change it at next login.");
        }
    }

    private void withSelected(java.util.function.Consumer<User> action) {
        User u = table.selected();
        if (u == null) UI.info(this, "Select a mechanic first.");
        else action.accept(u);
    }

    @Override
    public void refresh() {
        table.setData(Services.mechanics.all());
    }
}
