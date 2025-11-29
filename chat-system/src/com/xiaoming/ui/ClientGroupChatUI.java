package com.xiaoming.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.DataOutputStream;
import java.net.Socket;

public class ClientGroupChatUI extends JFrame {
    private JTextArea msgContent;
    private JTextArea msgSend;
    private JList<String> onLineUsers;
    private JButton sendButton;
    private Socket socket;

    public ClientGroupChatUI() {
        initClientGroupChatUI();
        this.setVisible(true);
    }

    public ClientGroupChatUI(String username, Socket socket) {
        this();
        setTitle("Chat windows of " + username);
        this.socket = socket;
        new ClientReaderThread(socket, this).start();
    }

    private void initClientGroupChatUI() {
        setSize(800, 700);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set background color
        getContentPane().setBackground(new Color(0xf0, 0xf0, 0xf0));

        // Set font
        Font font = new Font("Dialog", Font.PLAIN, 14);

        // Message content box
        msgContent = new JTextArea(23, 50);
        msgContent.setFont(font);
        msgContent.setBackground(new Color(0xdd, 0xdd, 0xdd));
        msgContent.setEditable(false);

        // Send message box
        msgSend = new JTextArea(4, 40);
        msgSend.setFont(font);
        msgSend.setWrapStyleWord(true);
        msgSend.setLineWrap(true);

        // Online users list
        onLineUsers = new JList<>();
        onLineUsers.setFont(font);
        onLineUsers.setFixedCellWidth(120);
        onLineUsers.setVisibleRowCount(13);

        // Create bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(0xf0, 0xf0, 0xf0));

        // Message input box
        JScrollPane msgSendScrollPane = new JScrollPane(msgSend);
        msgSendScrollPane.setBorder(BorderFactory.createEmptyBorder());
        msgSendScrollPane.setPreferredSize(new Dimension(500, 100));

        // Send button
        sendButton = new JButton("Send");
        sendButton.setFont(font);
        sendButton.setBackground(Color.decode("#009688"));
        sendButton.setForeground(Color.WHITE);

        // button panel
        JPanel btns = new JPanel(new BorderLayout());
        btns.setPreferredSize(new Dimension(120, 100));
        btns.setBackground(new Color(0xf0, 0xf0, 0xf0));
        btns.add(sendButton, BorderLayout.CENTER);

        sendButton.addActionListener(e -> {
            String msg = msgSend.getText();
            if (msg.trim().length() == 0) {
                msgSend.setText("");
                UIManager.put("OptionPane.okButtonText", "Confirm");
                JOptionPane.showMessageDialog(this, "Unable to send blank message", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            msgSend.setText("");
            sendMsgToServer(msg);
            scrollToBottom();
        });

        msgSend.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER  && !e.isShiftDown()) {
                    e.consume();
                    sendButton.doClick();
                }
            }
        });

        bottomPanel.add(msgSendScrollPane, BorderLayout.CENTER);
        bottomPanel.add(btns, BorderLayout.EAST);

        JScrollPane userListScrollPane = new JScrollPane(onLineUsers);
        userListScrollPane.setBorder(BorderFactory.createEmptyBorder());
        userListScrollPane.setPreferredSize(new Dimension(120, 500));

        JScrollPane msgContentScrollPane = new JScrollPane(msgContent);
        msgContentScrollPane.setBorder(BorderFactory.createEmptyBorder());

        this.add(msgContentScrollPane, BorderLayout.CENTER);
        this.add(bottomPanel, BorderLayout.SOUTH);
        this.add(userListScrollPane, BorderLayout.EAST);
    }

    // Send message to server
    private void sendMsgToServer(String msg) {
        try {
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            dos.writeInt(2); // 2 means group chat message
            dos.writeUTF(msg);
            dos.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Update the list of online users
    public void updateOnlineUsers(String[] onlineNames) {
        onLineUsers.setListData(onlineNames);
    }

    // Update the group chat message
    public void setMsgToClientGroupChatUI(String msg) {
        msgContent.append(msg);
        scrollToBottom();
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar verticalScrollBar = ((JScrollPane) msgContent.getParent().getParent()).getVerticalScrollBar();
            if (verticalScrollBar != null) {
                verticalScrollBar.setValue(verticalScrollBar.getMaximum());
            }
        });
    }

}