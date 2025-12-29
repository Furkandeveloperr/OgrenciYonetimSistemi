package app;

import javax.swing.SwingUtilities;

import ui.LoginFrame;
import util.DBConnection;

public class Main {
    public static void main(String[] args) {
        DBConnection.initDatabase();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
   