package Bai2;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server extends JFrame {
    private JTextArea logArea;
    private ServerSocket serverSocket;
    private final int PORT = 5001;

    public Server() {
        setTitle("TCP Math Server");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(100, 200);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        add(new JScrollPane(logArea), BorderLayout.CENTER);
        
        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                log("Đang chờ kết nối tại Port " + PORT + "...\n");

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    log("Client đã kết nối: " + clientSocket.getInetAddress() + "\n");
                    handleClient(clientSocket);
                }
            } catch (IOException e) {
                log("Lỗi Server: " + e.getMessage() + "\n");
            }
        }).start();
    }

    private void handleClient(Socket socket) {
        new Thread(() -> {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
            ) {
                String input;
                while ((input = in.readLine()) != null) {
                    log("Nhận được: " + input + "\n");

                    try {
                        String[] parts = input.split("\\|");
                        boolean isDegree = false;
                        String expression = input;

                        // Tách chuỗi để xem Client đang gửi hệ Độ (DEG) hay Radian (RAD)
                        if (parts.length == 2) {
                            isDegree = parts[0].equals("DEG");
                            expression = parts[1];
                        }

                        // Viết thường toàn bộ để xử lý SQRT hay sqrt đều được
                        double result = evaluateExpression(expression.toLowerCase(), isDegree);
                        out.println(String.valueOf(result));
                        log("Trả về kết quả: " + result + "\n");
                    } catch (Exception e) {
                        out.println("Lỗi: Biểu thức không hợp lệ!");
                        log("Lỗi xử lý biểu thức.\n");
                    }
                }
            } catch (IOException e) {
                log("Client đã ngắt kết nối.\n");
            }
        }).start();
    }

    // Bộ phân tích cú pháp toán học (Hỗ trợ +, -, *, /, ^, sqrt, sin, cos...)
    private double evaluateExpression(final String str, final boolean isDegree) {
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
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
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
                    
                    if (func.equals("pi")) return Math.PI;
                    if (func.equals("e")) return Math.E;

                    x = parseFactor();
                    // --- XỬ LÝ CĂN VÀ CÁC HÀM SIÊU VIỆT Ở ĐÂY ---
                    if (func.equals("sqrt")) x = Math.sqrt(x);
                    else if (func.equals("sin")) x = Math.sin(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("cos")) x = Math.cos(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("tan")) x = Math.tan(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("log")) x = Math.log10(x);
                    else if (func.equals("ln")) x = Math.log(x);
                    else throw new RuntimeException("Unknown function: " + func);
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                // --- XỬ LÝ LŨY THỪA (^) Ở ĐÂY ---
                if (eat('^')) x = Math.pow(x, parseFactor());

                return x;
            }
        }.parse();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}