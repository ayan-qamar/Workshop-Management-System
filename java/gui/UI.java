package gui;

import utils.AppException;

import javax.swing.JOptionPane;
import java.awt.Component;

// dialogs + one wrapper so a button action never crashes the app
public final class UI {

    public interface Action {
        void run() throws Exception;
    }

    private UI() {
    }

    // returns true if the action worked, otherwise shows the error
    public static boolean run(Component parent, Action action) {
        try {
            action.run();
            return true;
        } catch (AppException e) {
            error(parent, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            error(parent, "Something went wrong: " + e.getMessage());
        }
        return false;
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Workshop", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static String ask(Component parent, String msg) {
        return JOptionPane.showInputDialog(parent, msg);
    }
}
