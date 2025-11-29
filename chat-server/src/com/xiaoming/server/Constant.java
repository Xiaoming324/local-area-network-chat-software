package com.xiaoming.server;

public class Constant {
    public static final int PORT = 8080;
    public static final String USERS_FILE_PATH = "chat-server\\src\\users_data.properties";

    private Constant() {
        throw new UnsupportedOperationException("Cannot instantiate constants class");
    }
}
