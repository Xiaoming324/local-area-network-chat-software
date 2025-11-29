package com.xiaoming.server;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Locale;
import java.util.Properties;

public class ServerReaderThread extends Thread {
    private Socket socket;
    private boolean isLogin = false;

    public ServerReaderThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            while (true) {
                int type = dis.readInt(); // 0、1、2、3
                switch (type) {
                    case 0:
                        // Register message
                        String username = dis.readUTF();
                        String password = dis.readUTF();
                        register(username, password);
                        break;
                    case 1:
                        // Login message
                        String username1 = dis.readUTF();
                        String password1 = dis.readUTF();
                        if (login(username1, password1)) {
                            LocalDateTime now = LocalDateTime.now();
                            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE a", Locale.ENGLISH);
                            String nowStr = dtf.format(now);
                            System.out.println(nowStr + " " + socket.getInetAddress().getHostAddress() + " Client connects successfully......");
                            isLogin = true;
                            // Store the successfully logged-in client socket in the ONLINE_SOCKETS collection
                            Server.ONLINE_SOCKETS.put(socket, username1);
                            // Update the list of online users for all clients
                            updateClientOnlineUserList();
                        }
                        break;
                    case 2:
                        // Group chat message
                        String msg = dis.readUTF();
                        sendMsgToAll(msg);
                        break;
                }
            }
        } catch (Exception e) {
            if (isLogin) {
                LocalDateTime now = LocalDateTime.now();
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE a", Locale.ENGLISH);
                String nowStr = dtf.format(now);
                System.out.println(nowStr + " " + socket.getInetAddress().getHostAddress() + " Client has gone offline.......");
                Server.ONLINE_SOCKETS.remove(socket);
                updateClientOnlineUserList();
            }
        }
    }

    private void register(String username, String password) throws Exception {
        String resultMsg = "success";
        if (exists(username)) {
            resultMsg = "fail";
        } else {
            // Save username and password to the file
            Properties properties = new Properties();
            properties.setProperty(username, password);
            properties.store(new FileWriter(Constant.USERS_FILE_PATH, true), "");
        }

        // Return result to the client
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(0); // 0 means register result message
        dos.writeUTF(resultMsg);
        dos.flush();
    }

    public boolean exists(String username) throws Exception {
        File file = new File(Constant.USERS_FILE_PATH);
        if (file.exists()) {
            // Extract all usernames and check if the current username exists
            Properties properties = new Properties();
            properties.load(new FileReader(file));
            if (properties.containsKey(username)) {
                return true;
            }
        }
        return false;
    }

    private boolean login(String username, String password) throws Exception {
        boolean result = true;
        String resultMsg = "success";
        File file = new File(Constant.USERS_FILE_PATH);
        if (file.exists()) {
            // Extract all usernames and check if the current username exists
            Properties properties = new Properties();
            properties.load(new FileReader(file));
            // Get password based on username
            String rightPassword = properties.getProperty(username);
            if (rightPassword == null) {
                resultMsg = "fail"; // Wrong username
                result = false;
            } else {
                // Compare passwords
                if (!rightPassword.equals(password)) {
                    resultMsg = "fail"; // Wrong password
                    result = false;
                }
            }
        } else {
            resultMsg = "fail"; // No user information is currently available
            result = false;
        }

        // Return result to the client
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(1); // 1 means login result message
        dos.writeUTF(resultMsg);
        dos.flush();

        return result;
    }

    // Update the list of online users for all clients
    private void updateClientOnlineUserList() {
        Collection<String> onlineUsers = Server.ONLINE_SOCKETS.values();
        for (Socket socket : Server.ONLINE_SOCKETS.keySet()) {
            try {
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                dos.writeInt(2); // 2 means online user list message
                dos.writeInt(onlineUsers.size()); // Online user count
                for (String onlineUser : onlineUsers) {
                    dos.writeUTF(onlineUser);
                }
                dos.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Send messages sent by the current client to all online sockets
    private void sendMsgToAll(String msg) {
        // Assemble message
        StringBuilder sb = new StringBuilder();
        String username = Server.ONLINE_SOCKETS.get(socket);

        // Get time
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE a", Locale.ENGLISH);
        String nowStr = dtf.format(now);

        String msgResult = sb.append(username).append(" ").append(nowStr).append("\r\n").append(msg).append("\r\n").toString();

        // Send assembled messages to all online sockets
        for (Socket socket : Server.ONLINE_SOCKETS.keySet()) {
            try {
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                dos.writeInt(3); // 3 means group chat message
                dos.writeUTF(msgResult);
                dos.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
