package com.xiaoming.ui;

import java.io.DataInputStream;
import java.net.Socket;

public class ClientReaderThread extends Thread {
    private Socket socket;
    private DataInputStream dis;
    private ClientGroupChatUI clientGroupChatUI;

    public ClientReaderThread(Socket socket, ClientGroupChatUI clientGroupChatUI) {
        this.socket = socket;
        this.clientGroupChatUI = clientGroupChatUI;
    }

    @Override
    public void run() {
        try {
            dis = new DataInputStream(socket.getInputStream());
            while (true) {
                int type = dis.readInt(); // 2 3 4
                switch (type) {
                    case 2:
                        // Online user list message
                        updateClientOnlineUserList();
                        break;
                    case 3:
                        // Group chat message
                        getMsgToClientGroupChatUI();
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateClientOnlineUserList() throws Exception {
        int count = dis.readInt(); // Online user count
        String[] names = new String[count];
        for (int i = 0; i < count; i++) {
            String username = dis.readUTF(); // Online user name
            names[i] = username;
        }
        clientGroupChatUI.updateOnlineUsers(names);
    }

    private void getMsgToClientGroupChatUI() throws Exception {
        String msg = dis.readUTF();
        clientGroupChatUI.setMsgToClientGroupChatUI(msg);
    }
}
