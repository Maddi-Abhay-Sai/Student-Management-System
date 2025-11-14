package com.sms.ui;

import com.sms.dao.UserDAO;
import com.sms.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private final JTextField tfUsername = new JTextField(18);
    private final JPasswordField pfPassword = new JPasswordField(18);
    private boolean succeeded = false;
    private User loggedInUser;

    public LoginDialog(Frame parent) {
        super(parent, "Administrator Login", true);
        init(parent);
    }

    private void init(Frame parent) {
        // top icon + title
        JLabel title = new JLabel("Student Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        center.add(new JLabel("Username:"), c);
        c.gridx = 1;
        center.add(tfUsername, c);

        c.gridx = 0; c.gridy = 1;
        center.add(new JLabel("Password:"), c);
        c.gridx = 1;
        center.add(pfPassword, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogin = new JButton("Login");
        JButton btnCancel = new JButton("Cancel");
        btnLogin.setPreferredSize(new Dimension(90,28));
        btnCancel.setPreferredSize(new Dimension(90,28));
        buttons.add(btnLogin);
        buttons.add(btnCancel);

        btnLogin.addActionListener(e -> doLogin());
        btnCancel.addActionListener(e -> { succeeded = false; setVisible(false); });

        getContentPane().setLayout(new BorderLayout(10,10));
        getContentPane().add(title, BorderLayout.NORTH);
        getContentPane().add(center, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    private void doLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(pfPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UserDAO dao = new UserDAO();
        User u = dao.authenticate(user, pass);
        if (u != null) {
            loggedInUser = u;
            succeeded = true;
            setVisible(false);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Login", JOptionPane.ERROR_MESSAGE);
            tfUsername.setText("");
            pfPassword.setText("");
            succeeded = false;
        }
    }

    public boolean isSucceeded() { return succeeded; }
    public User getLoggedInUser() { return loggedInUser; }
}
