package com.xiaoming.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class ClientRegisterUI extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton submitButton;
    private JButton cancelButton;
    private static ClientRegisterUI registerUI;
    private Socket socket;

    private ClientRegisterUI() {
        super("Register Screen");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        initAddUserUI();
    }

    public static ClientRegisterUI getInstance() {
        if (registerUI == null) {
            registerUI = new ClientRegisterUI();
        }
        return registerUI;
    }

    private void initAddUserUI() {
        // Create panel
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 240, 240));

        // Set font and color
        Font customFont = new Font("Dialog", Font.BOLD, 18);
        Color primaryColor = new Color(66, 135, 245);
        Color secondaryColor = new Color(204, 204, 204);

        // Title
        JLabel titleLabel = new JLabel("User Registration", SwingConstants.CENTER);
        titleLabel.setBounds(0, 30, 400, 30);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel);

        // Username label
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(60, 80, 150, 30);
        usernameLabel.setFont(customFont);
        panel.add(usernameLabel);

        // Username input field
        usernameField = new JTextField();
        usernameField.setBounds(170, 80, 190, 30);
        usernameField.setFont(customFont);
        panel.add(usernameField);

        // Password label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(60, 130, 150, 30);
        passwordLabel.setFont(customFont);
        panel.add(passwordLabel);

        // Password input field
        passwordField = new JPasswordField();
        passwordField.setBounds(170, 130, 190, 30);
        passwordField.setFont(customFont);
        passwordField.setEchoChar('*');
        panel.add(passwordField);

        // Confirm Password label
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setBounds(5, 180, 200, 30);
        confirmPasswordLabel.setFont(customFont);
        panel.add(confirmPasswordLabel);

        // Confirm Password input field
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(170, 180, 190, 30);
        confirmPasswordField.setFont(customFont);
        confirmPasswordField.setEchoChar('*');
        panel.add(confirmPasswordField);

        // Submit button
        submitButton = new JButton("Submit");
        submitButton.setBounds(50, 240, 150, 30);
        submitButton.setFont(customFont);
        submitButton.setBackground(primaryColor);
        submitButton.setForeground(Color.WHITE);
        panel.add(submitButton);
        submitButton.addActionListener(this);

        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    submitButton.doClick();
                }
            }
        });

        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    submitButton.doClick();
                }
            }
        });

        confirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    submitButton.doClick();
                }
            }
        });

        // Cancel button
        cancelButton = new JButton("Cancel");
        cancelButton.setBounds(200, 240, 150, 30);
        cancelButton.setFont(customFont);
        cancelButton.setBackground(secondaryColor);
        cancelButton.setForeground(Color.BLACK);
        panel.add(cancelButton);
        cancelButton.addActionListener(this);

        // Add panel to frame
        this.add(panel);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton btn = (JButton) e.getSource();
        if (btn == submitButton) {
            try {
                submit();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else if (btn == cancelButton) {
            cancel();
        }
    }

    private void submit() throws Exception {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        // Check if the input is empty
        UIManager.put("OptionPane.okButtonText", "Confirm");

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please confirm your password!", "Warning", JOptionPane.WARNING_MESSAGE);
            confirmPasswordField.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            confirmPasswordField.requestFocus();
            return;
        }

        if (socket == null) {
            socket = new Socket(Constant.SERVER_IP, Constant.SERVER_PORT);
        }

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(0); // 0 means register
        dos.writeUTF(username);
        dos.writeUTF(password);
        dos.flush();

        DataInputStream dis = new DataInputStream(socket.getInputStream());
        if (dis.readInt() == 0) {
            String resultMsg = dis.readUTF();
            if ("success".equals(resultMsg)) {
                JOptionPane.showMessageDialog(this, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else if ("fail".equals(resultMsg)) {
                JOptionPane.showMessageDialog(this, "Registration failed. The username you registered is already in use!", "Error", JOptionPane.ERROR_MESSAGE);
                usernameField.requestFocus();
                return;
            }
        }
        dispose();
    }

    private void cancel() {
        Object[] options = {"Yes", "No"};
        int choice = JOptionPane.showOptionDialog(this, "Are you sure you want to cancel and close the window?", "Cancel Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice == JOptionPane.YES_OPTION) {
            usernameField.setText("");
            passwordField.setText("");
            confirmPasswordField.setText("");
            dispose();
        }
    }

    @Override
    public void dispose() {
        registerUI = null;
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.dispose();
    }

}