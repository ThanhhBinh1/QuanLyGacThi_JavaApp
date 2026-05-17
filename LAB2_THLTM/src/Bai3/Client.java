package Bai3;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Client extends JFrame {
    private JTextField txtIP, txtPort, txtName, txtMessage;
    private JTextArea txtChatArea;
    private JButton btnJoin, btnSend;
    private DatagramSocket clientSocket;
    private InetAddress serverAddress;
    private int serverPort;
    private boolean isConnected = false;
    private Thread listenThread;

    public Client() {
        setTitle("UDP Chat Room Client");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Server IP:"));
        txtIP = new JTextField("localhost");
        topPanel.add(txtIP);
        
        topPanel.add(new JLabel("Port:"));
        txtPort = new JTextField("9876");
        topPanel.add(txtPort);

        topPanel.add(new JLabel("Tên bạn:"));
        txtName = new JTextField();
        topPanel.add(txtName);

        btnJoin = new JButton("Tham gia");
        topPanel.add(btnJoin);

        txtChatArea = new JTextArea();
        txtChatArea.setEditable(false);
        txtChatArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(txtChatArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Phòng Chat"));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtMessage = new JTextField();
        btnSend = new JButton("Gửi");
        btnSend.setEnabled(false);
        
        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnJoin.addActionListener(e -> toggleConnection());
        btnSend.addActionListener(e -> sendMessage());
        txtMessage.addActionListener(e -> {
            if (isConnected) sendMessage();
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (isConnected) {
                    sendToServer("[" + txtName.getText().trim() + " đã rời khỏi phòng]");
                }
            }
        });
    }

    private void toggleConnection() {
        if (!isConnected) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tên của bạn!");
                return;
            }
            try {
                serverAddress = InetAddress.getByName(txtIP.getText().trim());
                serverPort = Integer.parseInt(txtPort.getText().trim());
                clientSocket = new DatagramSocket();
                
                isConnected = true;
                btnJoin.setText("Rời phòng");
                txtName.setEditable(false);
                btnSend.setEnabled(true);
                
                startListening();
                sendToServer("[" + name + " đã tham gia phòng chat]");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối: " + ex.getMessage());
            }
        } else {
            sendToServer("[" + txtName.getText().trim() + " đã rời khỏi phòng]");
            isConnected = false;
            btnJoin.setText("Tham gia");
            txtName.setEditable(true);
            btnSend.setEnabled(false);
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        }
    }

    private void sendMessage() {
        String message = txtMessage.getText().trim();
        if (!message.isEmpty()) {
            String fullMessage = txtName.getText().trim() + ": " + message;
            sendToServer(fullMessage);
            txtMessage.setText("");
        }
    }

    private void sendToServer(String msg) {
        try {
            byte[] sendData = msg.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, serverPort);
            clientSocket.send(sendPacket);
        } catch (Exception ex) {
            appendChat("Lỗi gửi tin: " + ex.getMessage());
        }
    }

    private void startListening() {
        listenThread = new Thread(() -> {
            byte[] receiveData = new byte[1024];
            while (isConnected) {
                try {
                    DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                    clientSocket.receive(receivePacket);
                    String receivedMsg = new String(receivePacket.getData(), 0, receivePacket.getLength());
                    appendChat(receivedMsg);
                } catch (Exception ex) {
                    if (isConnected) appendChat("Mất kết nối tới máy chủ.");
                }
            }
        });
        listenThread.start();
    }

    private void appendChat(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtChatArea.append(msg + "\n");
            txtChatArea.setCaretPosition(txtChatArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}