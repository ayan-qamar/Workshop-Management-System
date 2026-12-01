package gui;

import dsa.HashTable;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/*
 * Small reusable form: add fields, then open(saveAction).
 * If saveAction throws, the error is shown and the dialog stays open so the user can fix it.
 */
public class FormDialog extends JDialog {
    private final JPanel form = new JPanel(new GridBagLayout());
    private final HashTable<String, JComponent> fields = new HashTable<>();
    private int row;
    private boolean saved;

    public FormDialog(Component parent, String title) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        form.setBackground(Theme.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
    }

    public FormDialog text(String label, Object value) {
        return add(label, new JTextField(value == null ? "" : value.toString(), 22));
    }

    public FormDialog password(String label) {
        return add(label, new JPasswordField(22));
    }

    public <T> FormDialog combo(String label, T[] options, T selected) {
        JComboBox<T> box = new JComboBox<>(options);
        if (selected != null) box.setSelectedItem(selected);
        return add(label, box);
    }

    private FormDialog add(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(5, 0, 5, 12);
        c.anchor = GridBagConstraints.WEST;
        form.add(Theme.label(label, Theme.BOLD, Theme.TEXT), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
        fields.put(label, field);
        return this;
    }

    public String value(String label) {
        JComponent f = fields.get(label);
        if (f instanceof JPasswordField) return new String(((JPasswordField) f).getPassword());
        return ((JTextField) f).getText();
    }

    @SuppressWarnings("unchecked")
    public <T> T selected(String label) {
        return (T) ((JComboBox<?>) fields.get(label)).getSelectedItem();
    }

    public boolean open(UI.Action saveAction) {
        JButton save = Theme.button("Save");
        JButton cancel = Theme.button("Cancel", new Color(0x444444));
        save.addActionListener(e -> {
            if (UI.run(this, saveAction)) {
                saved = true;
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Theme.CARD);
        buttons.add(cancel);
        buttons.add(save);
        JPanel root = new JPanel(new BorderLayout());
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }
}
