package Bai1;

import javax.swing.*;
import java.awt.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Server extends JFrame {
    private JTextField txtPort;
    private JTextArea txtLog;
    private JButton btnStart;
    private DatagramSocket serverSocket;
    private Thread serverThread;
    private boolean isRunning = false;

    public Server() {
        setTitle("UDP Server");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Port:"));
        txtPort = new JTextField("9876", 10);
        topPanel.add(txtPort);

        btnStart = new JButton("Start Server");
        topPanel.add(btnStart);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(txtLog);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnStart.addActionListener(e -> {
            if (!isRunning) {
                startServer();
            } else {
                stopServer();
            }
        });
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(txtPort.getText().trim());
            serverSocket = new DatagramSocket(port);
            isRunning = true;
            btnStart.setText("Stop Server");
            log("Server đang chạy ở cổng: " + port);

            serverThread = new Thread(() -> {
                byte[] receiveData = new byte[1024];
                while (isRunning) {
                    try {
                        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                        serverSocket.receive(receivePacket);

                        String clientMessage = new String(receivePacket.getData(), 0, receivePacket.getLength());
                        InetAddress clientIP = receivePacket.getAddress();
                        int clientPort = receivePacket.getPort();

                        log("Nhận từ " + clientIP.getHostAddress() + ": " + clientMessage);

                        String upper = clientMessage.toUpperCase();
                        String lower = clientMessage.toLowerCase();
                        int wordCount = clientMessage.trim().isEmpty() ? 0 : clientMessage.trim().split("\\s+").length;

                        String response = "1. In hoa: " + upper + "\n2. In thường: " + lower + "\n3. Số từ: " + wordCount;
                        byte[] sendData = response.getBytes();

                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientIP, clientPort);
                        serverSocket.send(sendPacket);
                    } catch (Exception ex) {
                        if (isRunning) {
                            log("Lỗi: " + ex.getMessage());
                        }
                    }
                }
            });
            serverThread.start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể khởi động Server: " + ex.getMessage());
        }
    }

    private void stopServer() {
        isRunning = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        btnStart.setText("Start Server");
        log("Server đã dừng.");
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}