package gui.panels;

import algorithms.LinearSearch;
import gui.DataTable;
import gui.FormDialog;
import gui.Theme;
import gui.UI;
import models.Car;
import models.Owner;
import services.Services;
import utils.Validator;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;

public class OwnersPanel extends JPanel implements Refreshable {
    private final JTextField search = new JTextField(20);
    private final DataTable<Owner> table = new DataTable<>(
            new String[] {"ID", "Name", "Phone", "Email", "Address"},
            o -> new Object[] {o.getId(), o.getName(), o.getPhone(), o.getEmail(), o.getAddress()});

    public OwnersPanel() {
        super(new BorderLayout());
        JButton add = Theme.button("Add Owner");
        JButton edit = Theme.button("Edit");
        JButton cars = Theme.button("View Cars");
        JButton delete = Theme.button("Delete");
        add.addActionListener(e -> edit(new Owner()));
        edit.addActionListener(e -> withSelected(this::edit));
        table.onDoubleClick(this::edit);
        cars.addActionListener(e -> withSelected(this::showCars));
        delete.addActionListener(e -> withSelected(o -> {
            if (UI.confirm(this, "Delete " + o.getName() + "?") && UI.run(this, () -> Services.owners.delete(o.getId()))) {
                refresh();
            }
        }));
        search.addActionListener(e -> refresh());

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(Theme.row(new JLabel("Search (press Enter):"), search), BorderLayout.NORTH);
        body.add(table, BorderLayout.CENTER);
        add(Theme.page("Owners", body, add, edit, cars, delete));
    }

    private void edit(Owner o) {
        FormDialog f = new FormDialog(this, o.getId() == 0 ? "Add Owner" : "Edit Owner")
                .text("Name", o.getName()).text("Phone", o.getPhone())
                .text("Email", o.getEmail()).text("Address", o.getAddress());
        boolean saved = f.open(() -> {
            o.setName(Validator.required(f.value("Name"), "Name"));
            o.setPhone(Validator.phone(f.value("Phone")));
            o.setEmail(Validator.email(f.value("Email")));
            o.setAddress(Validator.optional(f.value("Address")));
            Services.owners.save(o);
        });
        if (saved) refresh();
    }

    private void showCars(Owner o) {
        StringBuilder sb = new StringBuilder(o.getName() + "'s cars:\n\n");
        for (Car c : Services.cars.all()) {
            if (c.getOwnerId() == o.getId()) {
                sb.append("#").append(c.getId()).append("  ").append(c).append("  (").append(c.getMileage()).append(" km)\n");
            }
        }
        UI.info(this, sb.toString());
    }

    private void withSelected(java.util.function.Consumer<Owner> action) {
        Owner o = table.selected();
        if (o == null) UI.info(this, "Select an owner first.");
        else action.accept(o);
    }

    @Override
    public void refresh() {
        table.setData(LinearSearch.filter(Services.owners.all(), search.getText(),
                o -> o.getName() + " " + o.getPhone() + " " + o.getEmail()));
    }
}
