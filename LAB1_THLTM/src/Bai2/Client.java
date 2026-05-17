package Bai2;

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
    private JComboBox<String> modeBox;
    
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
            "Nhập Port của Server.\nĐể trống sẽ dùng mặc định (5001):",
            "Kết nối đến Server",
            JOptionPane.QUESTION_MESSAGE
        );

        if (portStr == null || portStr.trim().isEmpty()) {
            serverPort = 5001;
        } else {
            try {
                serverPort = Integer.parseInt(portStr.trim());
            } catch (NumberFormatException e) {
                serverPort = 5001;
            }
        }

        setTitle("TCP Math Client - Connected to: " + serverIP + ":" + serverPort);
        setSize(550, 400); // Tăng chiều cao để chứa dòng gợi ý
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(600, 200);
        setLayout(new BorderLayout(10, 10));

        // --- KHU VỰC NHẬP LIỆU ---
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modeBox = new JComboBox<>(new String[]{"Deg", "Rad"}); // Đổi Deg lên mặc định cho dễ hiểu
        leftPanel.add(modeBox);
        leftPanel.add(new JLabel("  Phép tính: "));

        inputField = new JTextField();
        sendButton = new JButton("Calculate");
        
        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(inputField, BorderLayout.CENTER);
        topPanel.add(sendButton, BorderLayout.EAST);

        // Thêm dòng Text gợi ý cách gõ Lũy thừa và Căn
        JLabel hintLabel = new JLabel("💡 Gợi ý cú pháp: Lũy thừa dùng ký hiệu '^' (VD: 2^3). Căn bậc 2 gõ 'sqrt(x)' (VD: sqrt(16)).");
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));

        topContainer.add(topPanel, BorderLayout.CENTER);
        topContainer.add(hintLabel, BorderLayout.SOUTH);

        // --- KHU VỰC KẾT QUẢ ---
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 15));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10),
                BorderFactory.createLineBorder(Color.GRAY)));

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Sự kiện gửi dữ liệu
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
            resultArea.append(">> Connected to Server at " + serverIP + ":" + serverPort + " successfully!\n\n");
        } catch (IOException e) {
            resultArea.append(">> Cannot connect to Server at " + serverIP + ":" + serverPort + ".\n>> Please make sure the Server is running.\n");
            sendButton.setEnabled(false);
            inputField.setEnabled(false);
            modeBox.setEnabled(false);
        }
    }

    private void sendMessage() {
        String expression = inputField.getText().trim();
        if (expression.isEmpty() || out == null) return;

        // Bọc "DEG" hoặc "RAD" vào chuỗi gửi đi để Server biết hệ đơn vị
        String mode = modeBox.getSelectedItem().toString().equals("Deg") ? "DEG" : "RAD";
        out.println(mode + "|" + expression);
        
        resultArea.append("Bạn gửi biểu thức: " + expression + " (" + mode + ")\n");

        try {
            String response = in.readLine();
            if (response != null) {
                resultArea.append("Kết quả từ Server: " + response + "\n");
            }
            resultArea.append("--------------------------------------\n");
        } catch (IOException ex) {
            resultArea.append(">> Error: Lost connection with Server.\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}