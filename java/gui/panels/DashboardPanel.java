package gui.panels;

import dsa.LinkedQueue;
import gui.DataTable;
import gui.StatCard;
import gui.Theme;
import models.ServiceRecord;
import models.ServiceStatus;
import models.User;
import services.Services;
import utils.Session;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.DecimalFormat;

public class DashboardPanel extends JPanel implements Refreshable {
    private final boolean admin = Session.isAdmin();
    private final StatCard c1, c2, c3, c4, c5;
    private final DataTable<ServiceRecord> recent = new DataTable<>(
            new String[] {"ID", "Car ID", "Service Type", "Date", "Cost (PKR)", "Mileage", "Notes"},
            r -> new Object[] {r.getId(), r.getCarId(), r.getServiceType(), r.getDate().toString(), r.getCost(),
                r.getMileage(), r.getNotes()});

    public DashboardPanel() {
        super(new BorderLayout());
        if (admin) {
            c1 = new StatCard("Total Cars", Theme.RED);
            c2 = new StatCard("Owners", Theme.PURPLE);
            c3 = new StatCard("Services Logged", Theme.BLUE);
            c4 = new StatCard("Total Spent", Theme.GREEN);
        } else {
            c1 = new StatCard("Pending Jobs", Theme.RED);
            c2 = new StatCard("In Progress", Theme.PURPLE);
            c3 = new StatCard("Completed Jobs", Theme.BLUE);
            c4 = new StatCard("Next Job", Theme.GREEN);
        }
        c5 = new StatCard("Pending Reminders", Theme.ORANGE);

        recent.widths(50, 60, 180, 110, 110, 100, 300);
        JPanel cards = new JPanel(new GridLayout(1, 5, 22, 0));
        cards.setOpaque(false);
        for (StatCard c : new StatCard[] {c1, c2, c3, c4, c5}) {
            cards.add(c);
        }
        JPanel lower = new JPanel(new BorderLayout(0, 24));
        lower.setOpaque(false);
        lower.add(Theme.label(admin ? "Recent Services" : "My Recent Jobs",
                Theme.FONT.deriveFont(Font.BOLD, 22f), Theme.RED), BorderLayout.NORTH);
        lower.add(recent, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 40));
        body.setOpaque(false);
        body.add(cards, BorderLayout.NORTH);
        body.add(lower, BorderLayout.CENTER);
        add(Theme.page("Dashboard", body));
    }

    @Override
    public void refresh() {
        if (admin) {
            c1.setValue(String.valueOf(Services.cars.count()));
            c2.setValue(String.valueOf(Services.owners.count()));
            c3.setValue(String.valueOf(Services.records.count()));
            c4.setValue("PKR " + new DecimalFormat("#,##0").format(Services.records.totalSpent()));
        } else {
            User me = Session.user();
            c1.setValue(String.valueOf(Services.records.countFor(me.getId(), ServiceStatus.PENDING)));
            c2.setValue(String.valueOf(Services.records.countFor(me.getId(), ServiceStatus.IN_PROGRESS)));
            c3.setValue(String.valueOf(Services.records.countFor(me.getId(), ServiceStatus.COMPLETED)));
            LinkedQueue<ServiceRecord> queue = Services.records.jobQueue(me.getId());
            c4.setValue(queue.isEmpty() ? "-" : "#" + queue.peek().getId());
        }
        c5.setValue(String.valueOf(Services.reminders.pendingCount()));
        recent.setData(Services.records.recent(15));
    }
}
