package Bai2;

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
        setTitle("UDP Calculator Server");
        setSize(450, 350);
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
            if (!isRunning) startServer();
            else stopServer();
        });
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(txtPort.getText().trim());
            serverSocket = new DatagramSocket(port);
            isRunning = true;
            btnStart.setText("Stop Server");
            log("Server tính toán đang chạy ở cổng: " + port);

            serverThread = new Thread(() -> {
                byte[] receiveData = new byte[1024];
                while (isRunning) {
                    try {
                        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                        serverSocket.receive(receivePacket);

                        String data = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();
                        InetAddress clientIP = receivePacket.getAddress();
                        int clientPort = receivePacket.getPort();

                        String mode = "RAD";
                        String expression = data;
                        if (data.startsWith("RAD:") || data.startsWith("DEG:")) {
                            mode = data.substring(0, 3);
                            expression = data.substring(4);
                        }

                        log("Nhận từ " + clientIP.getHostAddress() + " [" + mode + "]: " + expression);

                        String response;
                        try {
                            double result = eval(expression, mode);
                            response = "Kết quả: " + result;
                            log("Đã tính: " + result);
                        } catch (Exception ex) {
                            response = "Lỗi cú pháp toán học: " + ex.getMessage();
                            log(response);
                        }

                        byte[] sendData = response.getBytes();
                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientIP, clientPort);
                        serverSocket.send(sendPacket);
                    } catch (Exception ex) {
                        if (isRunning) log("Lỗi kết nối: " + ex.getMessage());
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

    public static double eval(final String str, final String mode) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Ký tự không mong muốn: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    if (func.equals("pi")) {
                        x = Math.PI;
                    } else {
                        x = parseFactor();
                        if (func.equals("sqrt")) x = Math.sqrt(x);
                        else if (func.equals("sin")) x = Math.sin(mode.equals("DEG") ? Math.toRadians(x) : x);
                        else if (func.equals("cos")) x = Math.cos(mode.equals("DEG") ? Math.toRadians(x) : x);
                        else if (func.equals("tan")) x = Math.tan(mode.equals("DEG") ? Math.toRadians(x) : x);
                        else if (func.equals("log")) x = Math.log10(x);
                        else if (func.equals("ln")) x = Math.log(x);
                        else throw new RuntimeException("Hàm không xác định: " + func);
                    }
                } else {
                    throw new RuntimeException("Ký tự không hợp lệ: " + (char) ch);
                }
                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}