package Bai2;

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
    private JRadioButton rbRad;
    private JRadioButton rbDeg;

    public Client() {
        setTitle("UDP Calculator Client");
        setSize(500, 450);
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

        JLabel lblHint = new JLabel("<html><i>Hỗ trợ: +, -, *, /, ^, (), sin(), cos(), sqrt(), ln(), pi... VD: sin(pi/2) hoặc sin(90)</i></html>");
        lblHint.setForeground(Color.GRAY);
        middlePanel.add(lblHint, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel labelPanel = new JPanel(new BorderLayout());
        labelPanel.add(new JLabel("Biểu thức toán học:"), BorderLayout.WEST);
        
        rbRad = new JRadioButton("Rad", true);
        rbDeg = new JRadioButton("Deg");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbRad);
        bg.add(rbDeg);
        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        modePanel.add(rbRad);
        modePanel.add(rbDeg);
        labelPanel.add(modePanel, BorderLayout.EAST);

        inputPanel.add(labelPanel, BorderLayout.NORTH);
        txtMessage = new JTextField();
        inputPanel.add(txtMessage, BorderLayout.CENTER);
        btnSend = new JButton("Tính toán");
        inputPanel.add(btnSend, BorderLayout.EAST);
        middlePanel.add(inputPanel, BorderLayout.CENTER);

        txtResult = new JTextArea();
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Monospaced", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(txtResult);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Kết quả trả về từ Server"));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(middlePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnSend.addActionListener(e -> sendMessage());
        getRootPane().setDefaultButton(btnSend);
    }

    private void sendMessage() {
        String ip = txtIP.getText().trim();
        String message = txtMessage.getText().trim();
        int port;

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập biểu thức cần tính!");
            return;
        }

        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port phải là số hợp lệ!");
            return;
        }

        String mode = rbRad.isSelected() ? "RAD" : "DEG";
        String payload = mode + ":" + message;

        new Thread(() -> {
            try (DatagramSocket clientSocket = new DatagramSocket()) {
                clientSocket.setSoTimeout(5000);
                InetAddress serverAddress = InetAddress.getByName(ip);

                byte[] sendData = payload.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, port);
                clientSocket.send(sendPacket);

                SwingUtilities.invokeLater(() -> txtResult.setText("Đang chờ Server xử lý...\n"));

                byte[] receiveData = new byte[1024];
                DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                clientSocket.receive(receivePacket);

                String serverResponse = new String(receivePacket.getData(), 0, receivePacket.getLength());

                SwingUtilities.invokeLater(() -> {
                    txtResult.setText("Biểu thức (" + mode + "): " + message + "\n");
                    txtResult.append("========================\n");
                    txtResult.append(serverResponse);
                });
            } catch (java.net.SocketTimeoutException ex) {
                SwingUtilities.invokeLater(() -> txtResult.setText("Lỗi: Server phản hồi quá lâu (Timeout)."));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> txtResult.setText("Lỗi: " + ex.getMessage()));
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}