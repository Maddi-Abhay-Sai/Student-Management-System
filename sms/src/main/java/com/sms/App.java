package com.sms;

import com.sms.model.User;
import com.sms.ui.LoginDialog;
import com.sms.ui.mainframe; // your existing MainFrame that accepts User

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignore) {}

            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            if (login.isSucceeded()) {
                User user = login.getLoggedInUser();
                // If your MainFrame has constructor MainFrame(User), use that.
                // Otherwise, modify MainFrame to accept the User or set a static session holder.
                mainframe main = new mainframe(user);
                main.setVisible(true);
            } else {
                // Exit if login cancelled or failed
                System.exit(0);
            }
        });
    }
}
