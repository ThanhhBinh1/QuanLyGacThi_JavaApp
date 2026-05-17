package Bai1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Client extends JFrame {
    private JTextField inputField;
    private JTextArea resultArea;
    private JButton sendButton;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String serverIP;
    private int serverPort;

    public Client() {
        serverIP = JOptionPane.showInputDialog(
            this,
            "Nhập địa chỉ IP của Server.\nĐể trống nếu Server chạy trên cùng máy (localhost):",
            "Kết nối đến Server",
            JOptionPane.QUESTION_MESSAGE
        );

        if (serverIP == null || serverIP.trim().isEmpty()) {
            serverIP = "localhost";
        }

        String portStr = JOptionPane.showInputDialog(
            this,
            "Nhập Port của Server.\nĐể trống sẽ dùng mặc định (5000):",
            "Kết nối đến Server",
            JOptionPane.QUESTION_MESSAGE
        );

        if (portStr == null || portStr.trim().isEmpty()) {
            serverPort = 5000;
        } else {
            try {
                serverPort = Integer.parseInt(portStr.trim());
            } catch (NumberFormatException e) {
                serverPort = 5000;
            }
        }

        setTitle("TCP Client - Connected to: " + serverIP + ":" + serverPort);
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(600, 200);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        inputField = new JTextField();
        sendButton = new JButton("Send to Server");
        
        topPanel.add(new JLabel("Enter string: "), BorderLayout.WEST);
        topPanel.add(inputField, BorderLayout.CENTER);
        topPanel.add(sendButton, BorderLayout.EAST);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10),
                BorderFactory.createLineBorder(Color.GRAY)));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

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
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            resultArea.append(">> Successfully connected to Server at " + serverIP + ":" + serverPort + "!\n\n");
        } catch (IOException e) {
            resultArea.append(">> Unable to connect to Server at " + serverIP + ":" + serverPort + ".\n>> Please make sure the Server is running and IP/Port are correct.\n");
            sendButton.setEnabled(false);
            inputField.setEnabled(false);
        }
    }

    private void sendMessage() {
        String message = inputField.getText();
        if (message.isEmpty() || out == null) return;

        out.println(message);
        resultArea.append("You sent: " + message + "\n");
        inputField.setText("");

        try {
            String response = in.readLine();
            if (response != null) {
                String[] parts = response.split("\\|");
                if (parts.length == 3) {
                    resultArea.append("Server trả về:\n");
                    resultArea.append(" + In hoa    : " + parts[0] + "\n");
                    resultArea.append(" + In thường : " + parts[1] + "\n");
                    resultArea.append(" + Số từ     : " + parts[2] + "\n");
                }
            }
            resultArea.append("--------------------------------------\n");
        } catch (IOException ex) {
            resultArea.append(">> Lost Connection to Server.\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Client().setVisible(true);
        });
    }
}