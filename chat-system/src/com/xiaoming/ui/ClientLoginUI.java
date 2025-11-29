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

public class ClientLoginUI extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private Socket socket;

    public ClientLoginUI() {
        super("Login Screen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        initLoginUI();
    }

    private void initLoginUI() {
        // Create panel
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 240, 240));

        // Set font and color
        Font customFont = new Font("Dialog", Font.BOLD, 18);
        Color primaryColor = new Color(66, 135, 245);
        Color secondaryColor = new Color(204, 204, 204);

        // Title
        JLabel titleLabel = new JLabel("LAN Chat Software", SwingConstants.CENTER);
        titleLabel.setBounds(0, 30, 400, 30);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel);

        // Username label
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(50, 100, 150, 30);
        usernameLabel.setFont(customFont);
        panel.add(usernameLabel);

        // Username input field
        usernameField = new JTextField();
        usernameField.setBounds(160, 100, 190, 30);
        usernameField.setFont(customFont);
        panel.add(usernameField);

        // Password label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 150, 150, 30);
        passwordLabel.setFont(customFont);
        panel.add(passwordLabel);

        // Password input field
        passwordField = new JPasswordField();
        passwordField.setBounds(160, 150, 190, 30);
        passwordField.setFont(customFont);
        passwordField.setEchoChar('*');
        panel.add(passwordField);

        // Login button
        loginButton = new JButton("Login");
        loginButton.setBounds(50, 220, 150, 30);
        loginButton.setFont(customFont);
        loginButton.setBackground(primaryColor);
        loginButton.setForeground(Color.WHITE);
        panel.add(loginButton);
        loginButton.addActionListener(this);

        // Register button
        registerButton = new JButton("Register");
        registerButton.setBounds(200, 220, 150, 30);
        registerButton.setFont(customFont);
        registerButton.setBackground(secondaryColor);
        registerButton.setForeground(Color.BLACK);
        panel.add(registerButton);
        registerButton.addActionListener(this);

        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
        });

        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
        });

        // Add panel to frame
        this.add(panel);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton btn = (JButton) e.getSource();
        if (btn == registerButton) {
            register();
        } else if (btn == loginButton) {
            try {
                login();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void register() {
        ClientRegisterUI.getInstance();
    }

    private void login() throws Exception {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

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

        if (socket == null) {
            socket = new Socket(Constant.SERVER_IP, Constant.SERVER_PORT);
        }

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(1);
        dos.writeUTF(username);
        dos.writeUTF(password);
        dos.flush();

        DataInputStream dis = new DataInputStream(socket.getInputStream());
        if (dis.readInt() == 1) {
            String resultMsg = dis.readUTF();
            if ("success".equals(resultMsg)) {
                new ClientGroupChatUI(username, socket);
                dispose();
            } else if ("fail".equals(resultMsg)) {
                JOptionPane.showMessageDialog(this, "Login failed. Please check your username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

}
