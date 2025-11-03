# CPD Projects

Group members:

1. &lt;Frederica&gt; &lt;Pereira&gt; (&lt;up202108167&gt;)
2. &lt;Miguel&gt; &lt;Sousa&gt; (&lt;up202207986&gt;)
3. &lt;Mário&gt; &lt;Silva&gt; (&lt;up202108841&gt;)

Path to Report: g16/assign1/doc/CPD_Report.pdf

# CPD 2024/2025 – Chat System with AI Rooms

## Project Overview

This project implements a concurrent chat system in Java using TCP sockets. It features multiple chat rooms, user authentication with token support, and AI-generated responses using a locally hosted LLM (Ollama).

---

## How to Run

### Prerequisites
- Java 21 or higher
- Docker Desktop (Windows/macOS/Linux)
- Ollama installed (and running a model such as `llama3`)
- Gson library (`gson-2.10.1.jar`)

---

### Setup Steps

#### 1. Start Ollama Docker Container

```bash
docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama
```

Then in a separate terminal:

```bash
ollama run llama3
```

---

#### 2. Compile the Project

```bash
javac -d out -cp gson-2.10.1.jar src/**/*.java
```

#### 3. Run the Server

```bash
java -cp out server.ChatServer
```

#### 4. Run the Client

```bash
java -cp out;gson-2.10.1.jar client.ChatClient
```

---

## Features

- User login via username/password or token
- Persistent token file per user
- Room listing, creation and joining
- Chat history when joining rooms
- AI-powered rooms using Ollama (local LLM)
- Commands: `/leave`, `/exit`, `JOIN <room>`, `LIST`
- Support for multiple clients and rooms
- Virtual thread-based concurrency (Java 21+)

---

## Testing Instructions

1. Launch the server
2. Connect two or more clients
3. Try `/leave` and joining new or previous rooms
4. Test AI interaction in rooms like `ai-helpdesk`
5. Shut down a client and reconnect using the saved token

---

## Client Commands

- `LIST`: Show available rooms
- `JOIN <room>`: Join or create a chat room
- `/leave`: Leave current room
- `/exit`: Exit server
- Messages typed directly are sent to all in the room

---

## Project Structure

```
assign2/
  └── src/
        ├── server/
        │     ├── AuthManager.java
        │     ├── ChatRoom.java
        │     ├── ClientHandler.java
        │     ├── RoomManager.java
        │     ├── ChatServer.java
        │     └── OllamaClient.java
        └── client/
              └── ChatClient.java
```

---

## Notes

- Ollama must be running with a valid model (e.g. `llama3`)
- Token files are saved as `token_<username>.txt`
- AI room responses depend on the quality of the model running
