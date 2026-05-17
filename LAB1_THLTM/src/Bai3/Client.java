package Bai3;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.*;

public class Client extends JFrame {
    private JTextField inputField;
    private JTextArea chatArea;
    private JButton sendButton;
    
    private Socket socket;
    // Thay đổi sang DataInputStream và DataOutputStream
    private DataInputStream in;
    private DataOutputStream out;
    
    private String clientName;
    private String serverIP;
    private int serverPort;

    public Client() {
        serverIP = JOptionPane.showInputDialog(
            this,
            "Enter Server IP (e.g., 10.247.45.14).\nLeave blank for localhost:",
            "Connect to Server",
            JOptionPane.QUESTION_MESSAGE
        );

        if (serverIP == null || serverIP.trim().isEmpty()) {
            serverIP = "localhost";
        }

        String portStr = JOptionPane.showInputDialog(
            this,
            "Enter Server Port.\nLeave blank for default (5002):",
            "Connect to Server",
            JOptionPane.QUESTION_MESSAGE
        );

        if (portStr == null || portStr.trim().isEmpty()) {
            serverPort = 5002;
        } else {
            try {
                serverPort = Integer.parseInt(portStr.trim());
            } catch (NumberFormatException e) {
                serverPort = 5002;
            }
        }

        clientName = JOptionPane.showInputDialog(
            this,
            "Enter your name to join the chat room:",
            "Join Chat Room",
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (clientName == null || clientName.trim().isEmpty()) {
            clientName = "Guest_" + (int)(Math.random() * 1000);
        }

        setTitle("Chat Room - " + clientName + " - Connected to: " + serverIP + ":" + serverPort);
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(600, 200);
        setLayout(new BorderLayout(10, 10));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        inputField = new JTextField();
        sendButton = new JButton("Gửi");
        
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        ActionListener sendAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        };
        sendButton.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        connectToServer();
    }

    private void connectToServer() {
        try {
            socket = new Socket(serverIP, serverPort);
            // Khởi tạo luồng dữ liệu đúng chuẩn của Server
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            // 1. Gửi tên (name) ngay lập tức để Server đăng ký user
            out.writeUTF(clientName);
            out.flush();

            // 2. Mở luồng lắng nghe tin nhắn từ Server trả về
            new Thread(() -> {
                try {
                    while (true) {
                        String message = in.readUTF();
                        appendMessage(message);
                    }
                } catch (IOException e) {
                    appendMessage(">> Error: Lost connection with Server.");
                }
            }).start();

        } catch (IOException e) {
            appendMessage(">> Cannot connect to Chat Server at " + serverIP + ":" + serverPort + ".");
            sendButton.setEnabled(false);
            inputField.setEnabled(false);
        }
    }

    private void sendMessage() {
        try {
            String message = inputField.getText().trim();
            if (message.isEmpty() || out == null) return;
            
            // Chỉ gửi nội dung tin nhắn, Server sẽ tự thêm tên vào
            out.writeUTF(message);
            out.flush();
            
            inputField.setText("");
        } catch (IOException ex) {
            appendMessage(">> Error: Failed to send message.");
        }
    }

    private void appendMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}