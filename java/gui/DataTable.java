package gui;

import algorithms.MergeSort;
import dsa.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Function;

// dark table, click a header to sort that column with merge sort
public class DataTable<T> extends JScrollPane {
    private final String[] columns;
    private final Function<T, Object[]> toRow;
    private Object[] items = new Object[0];
    private Object[][] rows = new Object[0][];
    private int sortCol = -1;
    private boolean asc = true;
    private final Model model = new Model();
    private final JTable table = new JTable(model);

    public DataTable(String[] columns, Function<T, Object[]> toRow) {
        this.columns = columns;
        this.toRow = toRow;
        model.fireTableStructureChanged();
        setViewportView(table);
        setBorder(BorderFactory.createLineBorder(Theme.LINE));
        getViewport().setBackground(Theme.BG);

        table.setRowHeight(40);
        table.setBackground(Theme.BG);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.LINE);
        table.setSelectionBackground(new Color(0x3A1010));
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new CellRenderer());

        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(Theme.RED);
        header.setForeground(Color.WHITE);
        header.setFont(Theme.BOLD);
        header.setHorizontalAlignment(JLabel.CENTER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x990000)));
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 36));
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                if (col >= 0) {
                    asc = col != sortCol || !asc;
                    sortCol = col;
                    sort();
                }
            }
        });
    }

    public void setData(LinkedList<T> data) {
        items = new Object[data.size()];
        rows = new Object[data.size()][];
        int i = 0;
        for (T item : data) {
            items[i] = item;
            rows[i++] = toRow.apply(item);
        }
        if (sortCol >= 0) sort(); else model.fireTableDataChanged();
    }

    public void widths(int... w) {
        for (int i = 0; i < w.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    @SuppressWarnings("unchecked")
    public T selected() {
        int r = table.getSelectedRow();
        return r < 0 ? null : (T) items[r];
    }

    public void onDoubleClick(Consumer<T> action) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selected() != null) action.accept(selected());
            }
        });
    }

    // sort row positions, then move rows and items together
    private void sort() {
        Integer[] order = new Integer[rows.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        MergeSort.sort(order, (a, b) -> {
            int c = compare(rows[a][sortCol], rows[b][sortCol]);
            return asc ? c : -c;
        });
        Object[][] newRows = new Object[rows.length][];
        Object[] newItems = new Object[items.length];
        for (int i = 0; i < order.length; i++) {
            newRows[i] = rows[order[i]];
            newItems[i] = items[order[i]];
        }
        rows = newRows;
        items = newItems;
        model.fireTableDataChanged();
    }

    private static int compare(Object a, Object b) {
        if (a == null) return b == null ? 0 : 1;
        if (b == null) return -1;
        if (a instanceof Number && b instanceof Number) {
            return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue());
        }
        return a.toString().compareToIgnoreCase(b.toString());
    }

    private class Model extends AbstractTableModel {
        public int getRowCount() { return rows.length; }
        public int getColumnCount() { return columns == null ? 0 : columns.length; }
        public String getColumnName(int c) { return columns[c]; }
        public Object getValueAt(int r, int c) { return rows[r][c]; }
    }

    // striped rows; status words get a colour
    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!sel) setBackground(r % 2 == 0 ? new Color(0x1A1A1A) : new Color(0x151515));
            String s = v == null ? "" : v.toString();
            if (s.equals("Overdue") || s.equals("LOW")) setForeground(Theme.RED);
            else if (s.equals("Due Soon") || s.equals("In Progress") || s.equals("Pending")) setForeground(Theme.ORANGE);
            else if (s.equals("Completed") || s.equals("Done") || s.equals("Active")) setForeground(Theme.GREEN);
            else setForeground(Theme.TEXT);
            return this;
        }
    }
}
