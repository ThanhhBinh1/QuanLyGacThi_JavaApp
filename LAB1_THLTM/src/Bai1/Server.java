package Bai1;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server extends JFrame {
    private JTextArea logArea;
    private ServerSocket serverSocket;
    private final int PORT = 5000;

    public Server() {
        setTitle("TCP Server");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(100, 200);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                log("Waiting for connections on port " + PORT + "...\n");

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    log("Client is connected: " + clientSocket.getInetAddress().getHostAddress() + "\n");
                    handleClient(clientSocket);
                }
            } catch (IOException e) {
                log("Server error: " + e.getMessage() + "\n");
            }
        }).start();
    }

    private void handleClient(Socket socket) {
        new Thread(() -> {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
            ) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    log("Received from Client: " + inputLine + "\n");

                    String upper = inputLine.toUpperCase();
                    String lower = inputLine.toLowerCase();
                    int wordCount = inputLine.trim().isEmpty() ? 0 : inputLine.trim().split("\\s+").length;

                    String response = upper + "|" + lower + "|" + wordCount;
                    out.println(response);
                    
                    log("Server response sent to Client.\n");
                }
            } catch (IOException e) {
                log("Client has disconnected.\n");
            }
        }).start();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Server().setVisible(true);
        });
    }
}