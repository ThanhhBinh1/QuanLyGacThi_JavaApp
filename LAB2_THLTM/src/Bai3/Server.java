package Bai3;

import javax.swing.*;
import java.awt.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Server extends JFrame {
    private JTextField txtPort;
    private JTextArea txtLog;
    private JButton btnStart;
    private JTextField txtMessage;
    private JButton btnSend;
    private DatagramSocket serverSocket;
    private Thread serverThread;
    private boolean isRunning = false;
    private final Set<SocketAddress> activeClients = ConcurrentHashMap.newKeySet();

    public Server() {
        setTitle("UDP Chat Room Server (Admin)");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Port:"));
        txtPort = new JTextField("9876", 10);
        topPanel.add(txtPort);
        btnStart = new JButton("Khởi động Server");
        topPanel.add(btnStart);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(txtLog);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Nội dung phòng Chat"));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtMessage = new JTextField();
        btnSend = new JButton("Server Gửi");
        btnSend.setEnabled(false);
        
        bottomPanel.add(new JLabel("Server chat: "), BorderLayout.WEST);
        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> {
            if (!isRunning) startServer();
            else stopServer();
        });

        btnSend.addActionListener(e -> sendServerMessage());
        txtMessage.addActionListener(e -> {
            if (isRunning) sendServerMessage();
        });
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(txtPort.getText().trim());
            serverSocket = new DatagramSocket(port);
            isRunning = true;
            btnStart.setText("Dừng Server");
            btnSend.setEnabled(true);
            txtPort.setEditable(false);
            log("=== Server đang chạy ở cổng: " + port + " ===");

            serverThread = new Thread(() -> {
                byte[] receiveData = new byte[1024];
                while (isRunning) {
                    try {
                        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                        serverSocket.receive(receivePacket);

                        String message = new String(receivePacket.getData(), 0, receivePacket.getLength());
                        SocketAddress clientAddress = receivePacket.getSocketAddress();

                        activeClients.add(clientAddress);
                        log(message);
                        broadcastMessage(message);
                    } catch (Exception ex) {
                        if (isRunning) log("Lỗi: " + ex.getMessage());
                    }
                }
            });
            serverThread.start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể khởi động Server: " + ex.getMessage());
        }
    }

    private void sendServerMessage() {
        String msg = txtMessage.getText().trim();
        if (!msg.isEmpty()) {
            String fullMessage = "[SERVER TỔNG]: " + msg;
            log(fullMessage);
            broadcastMessage(fullMessage);
            txtMessage.setText("");
        }
    }

    private void broadcastMessage(String message) {
        byte[] sendData = message.getBytes();
        for (SocketAddress clientAddress : activeClients) {
            try {
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientAddress);
                serverSocket.send(sendPacket);
            } catch (Exception e) {
                System.out.println("Lỗi khi gửi đến " + clientAddress);
            }
        }
    }

    private void stopServer() {
        isRunning = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        activeClients.clear();
        btnStart.setText("Khởi động Server");
        btnSend.setEnabled(false);
        txtPort.setEditable(true);
        log("=== Server đã dừng. ===");
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtLog.append(msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}