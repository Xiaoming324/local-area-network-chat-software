# Local Area Network Chat Software

A LAN-based desktop chat application built with Java Swing and TCP socket programming.  
It provides login, registration, and group chat within a local network.

---

## Tech Stack

- **Language:** Java
- **UI:** Swing
- **Networking:** TCP sockets (`ServerSocket`, `Socket`)
- **Concurrency:** Multithreading

---

## Main Features

- Desktop client with login, registration, and chat windows  
- TCP socket communication between clients and server within a local network  
- Multi-threaded server to handle multiple concurrent client connections  
- Real-time message broadcasting to all online users in a chat group

---

## Project Structure

```text
local-area-network-chat-software/
├── chat-server   # Server-side code (accepts connections, broadcasts messages)
└── chat-system   # Client-side Swing application
