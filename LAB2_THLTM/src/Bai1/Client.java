package Bai1;

import javax.swing.*;
import java.awt.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Client extends JFrame {
    private JTextField txtIP;
    private JTextField txtPort;
    private JTextField txtMessage;
    private JTextArea txtResult;
    private JButton btnSend;

    public Client() {
        setTitle("UDP Client");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(new JLabel("Server IP:"));
        txtIP = new JTextField("localhost");
        topPanel.add(txtIP);

        topPanel.add(new JLabel("Server Port:"));
        txtPort = new JTextField("9876");
        topPanel.add(txtPort);

        JPanel middlePanel = new JPanel(new BorderLayout(5, 5));
        middlePanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        middlePanel.add(new JLabel("Chuỗi cần gửi:"), BorderLayout.WEST);

        txtMessage = new JTextField();
        middlePanel.add(txtMessage, BorderLayout.CENTER);

        btnSend = new JButton("Gửi");
        middlePanel.add(btnSend, BorderLayout.EAST);

        txtResult = new JTextArea();
        txtResult.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(txtResult);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Kết quả từ Server"));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(middlePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnSend.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {
        String ip = txtIP.getText().trim();
        String message = txtMessage.getText().trim();
        int port;

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập chuỗi cần gửi!");
            return;
        }

        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port phải là số hợp lệ!");
            return;
        }

        new Thread(() -> {
            try (DatagramSocket clientSocket = new DatagramSocket()) {
                clientSocket.setSoTimeout(5000);
                InetAddress serverAddress = InetAddress.getByName(ip);

                byte[] sendData = message.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, port);
                clientSocket.send(sendPacket);

                SwingUtilities.invokeLater(() -> txtResult.setText("Đang chờ phản hồi...\n"));

                byte[] receiveData = new byte[1024];
                DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                clientSocket.receive(receivePacket);

                String serverResponse = new String(receivePacket.getData(), 0, receivePacket.getLength());

                SwingUtilities.invokeLater(() -> {
                    txtResult.setText("Đã gửi: " + message + "\n\n");
                    txtResult.append("Kết quả từ Server:\n" + serverResponse);
                });
            } catch (java.net.SocketTimeoutException ex) {
                SwingUtilities.invokeLater(() -> txtResult.setText("Lỗi: Quá thời gian kết nối."));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> txtResult.setText("Lỗi: " + ex.getMessage()));
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}