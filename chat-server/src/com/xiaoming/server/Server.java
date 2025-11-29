package com.xiaoming.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Server {
    public static final Map<Socket, String> ONLINE_SOCKETS = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Start the server system......");
        try {
            ServerSocket serverSocket = new ServerSocket(Constant.PORT);
            // The main thread is responsible for accepting client requests
            while (true) {
                Socket socket = serverSocket.accept();
                // Handle this socket in a separate thread to support multiple clients communicating simultaneously
                new ServerReaderThread(socket).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
