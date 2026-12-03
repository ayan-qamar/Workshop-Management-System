package gui.panels;

import algorithms.LinearSearch;
import gui.DataTable;
import gui.FormDialog;
import gui.Theme;
import gui.UI;
import models.Car;
import models.Owner;
import models.ServiceRecord;
import services.Services;
import utils.AppException;
import utils.Validator;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.Year;

public class CarsPanel extends JPanel implements Refreshable {
    private final JTextField search = new JTextField(20);
    private final DataTable<Car> table = new DataTable<>(
            new String[] {"ID", "Reg No", "Make", "Model", "Year", "Mileage", "Owner"},
            c -> new Object[] {c.getId(), c.getRegNo(), c.getMake(), c.getModel(), c.getYear(), c.getMileage(),
                c.getOwnerName()});

    public CarsPanel() {
        super(new BorderLayout());
        JButton add = Theme.button("Add Car");
        JButton edit = Theme.button("Edit");
        JButton history = Theme.button("History");
        JButton delete = Theme.button("Delete");
        add.addActionListener(e -> edit(new Car()));
        edit.addActionListener(e -> withSelected(this::edit));
        table.onDoubleClick(this::history);
        history.addActionListener(e -> withSelected(this::history));
        delete.addActionListener(e -> withSelected(c -> {
            if (UI.confirm(this, "Delete " + c.getRegNo() + "?") && UI.run(this, () -> Services.cars.delete(c.getId()))) {
                refresh();
            }
        }));
        search.addActionListener(e -> refresh());

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(Theme.row(new JLabel("Search (press Enter):"), search), BorderLayout.NORTH);
        body.add(table, BorderLayout.CENTER);
        add(Theme.page("My Cars", body, add, edit, history, delete));
    }

    private void edit(Car c) {
        Owner[] owners = Services.owners.all().toArray(new Owner[0]);
        if (owners.length == 0) {
            UI.info(this, "Add an owner first.");
            return;
        }
        Owner current = null;
        for (Owner o : owners) {
            if (o.getId() == c.getOwnerId()) current = o;
        }
        FormDialog f = new FormDialog(this, c.getId() == 0 ? "Add Car" : "Edit Car")
                .combo("Owner", owners, current).text("Reg No", c.getRegNo())
                .text("Make", c.getMake()).text("Model", c.getModel())
                .text("Year", c.getId() == 0 ? "" : c.getYear()).text("Mileage", c.getMileage());
        boolean saved = f.open(() -> {
            Owner owner = f.selected("Owner");
            if (owner == null) throw new AppException("Pick an owner.");
            c.setOwnerId(owner.getId());
            c.setRegNo(Validator.regNo(f.value("Reg No")));
            c.setMake(Validator.required(f.value("Make"), "Make"));
            c.setModel(Validator.required(f.value("Model"), "Model"));
            c.setYear(Validator.number(f.value("Year"), "Year", 1950, Year.now().getValue() + 1));
            c.setMileage(Validator.number(f.value("Mileage"), "Mileage", 0, 2_000_000));
            Services.cars.save(c);
        });
        if (saved) refresh();
    }

    // newest service first (built with LinkedList.addFirst)
    private void history(Car c) {
        StringBuilder sb = new StringBuilder("Service history of " + c + "\n\n");
        int n = 0;
        for (ServiceRecord r : Services.cars.history(c.getId())) {
            sb.append(r.getDate()).append("   ").append(r.getServiceType()).append("   PKR ").append(r.getCost())
                    .append("   ").append(r.getMileage()).append(" km   ").append(r.getStatus()).append('\n');
            n++;
        }
        UI.info(this, n == 0 ? sb + "No services yet." : sb.toString());
    }

    private void withSelected(java.util.function.Consumer<Car> action) {
        Car c = table.selected();
        if (c == null) UI.info(this, "Select a car first.");
        else action.accept(c);
    }

    @Override
    public void refresh() {
        table.setData(LinearSearch.filter(Services.cars.all(), search.getText(),
                c -> c.getRegNo() + " " + c.getMake() + " " + c.getModel() + " " + c.getOwnerName()));
    }
}
