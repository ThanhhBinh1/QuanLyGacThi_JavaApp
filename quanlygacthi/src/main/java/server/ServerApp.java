package server;

import model.GoiDuLieu;
import model.KetQuaCaThi;
import util.ExcelHelper;
import util.SchedulerService;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ServerApp extends JFrame {
    private static final int PORT = 8888;
    private JTextArea txtLog;
    private ServerSocket serverSocket;
    private boolean isRunning = false;
    private Thread serverThread;
    private JButton btnToggle;

    public ServerApp() {
        setTitle("Máy chủ - Hệ thống Xếp lịch Gác thi");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Setup theme Nimbus
        try { for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
        }} catch (Exception e) {}

        JPanel pnlTop = new JPanel();
        btnToggle = new JButton("▶ KHỞI ĐỘNG SERVER");
        btnToggle.setFont(new Font("Arial", Font.BOLD, 14));
        btnToggle.setBackground(new Color(40, 167, 69));
        btnToggle.setForeground(Color.WHITE);
        btnToggle.addActionListener(e -> toggleServer());
        pnlTop.add(btnToggle);
        add(pnlTop, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(txtLog);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Nhật ký hoạt động (Logs)"));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void toggleServer() {
        if (!isRunning) {
            isRunning = true;
            btnToggle.setText("⏹ DỪNG SERVER");
            btnToggle.setBackground(new Color(220, 53, 69));
            log("Đang khởi động Server tại Port " + PORT + "...");
            
            serverThread = new Thread(() -> {
                try {
                    serverSocket = new ServerSocket(PORT);
                    log("Server đã chạy! Đang chờ Client kết nối...");
                    while (isRunning) {
                        Socket socket = serverSocket.accept();
                        log("Nhận kết nối từ Client: " + socket.getInetAddress().getHostAddress());
                        new Thread(new ClientHandler(socket, this)).start();
                    }
                } catch (IOException e) {
                    if (isRunning) log("Lỗi mạng: " + e.getMessage());
                }
            });
            serverThread.start();
        } else {
            isRunning = false;
            btnToggle.setText("▶ KHỞI ĐỘNG SERVER");
            btnToggle.setBackground(new Color(40, 167, 69));
            try { if (serverSocket != null) serverSocket.close(); } catch (IOException e) {}
            log("Server đã dừng.");
        }
    }

    public void log(String msg) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        SwingUtilities.invokeLater(() -> txtLog.append("[" + time + "] " + msg + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerApp().setVisible(true));
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private ServerApp gui;

    public ClientHandler(Socket socket, ServerApp gui) {
        this.socket = socket; this.gui = gui;
    }

    @Override
    public void run() {
        try (ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
            
            GoiDuLieu reqData = (GoiDuLieu) ois.readObject();
            gui.log("Đã nhận file từ Client. Đang xử lý ca thi tiếp theo...");
            
            GoiDuLieu resData = new GoiDuLieu();
            try {
                InputStream isCanBo = new ByteArrayInputStream(reqData.fileCanBo);
                InputStream isPhongThi = new ByteArrayInputStream(reqData.filePhongThi);
                List<model.CanBo> dsCanBo = ExcelHelper.docDanhSachCanBo(isCanBo);
                List<model.PhongThi> dsPhongThi = ExcelHelper.docDanhSachPhongThi(isPhongThi);
                
                KetQuaCaThi kq = SchedulerService.phanCongTuDong(dsCanBo, dsPhongThi);
                
                resData.caThiDaXep = kq.getDsPhanCong().isEmpty() ? 1 : kq.getDsPhanCong().get(0).getCaThi();
                resData.ketQuaPhanCong = ExcelHelper.xuatFilePhanCongBytes(kq);
                resData.ketQuaGiamSat = ExcelHelper.xuatFileGiamSatBytes(kq);
                
                gui.log("Xử lý thành công Ca " + resData.caThiDaXep + ". Đang gửi trả Client.");
            } catch (Exception e) {
                e.printStackTrace();
                resData.thongBaoLoi = "Lỗi xử lý Server: " + e.getMessage();
                gui.log("Lỗi xử lý: " + e.getMessage());
            }
            oos.writeObject(resData); oos.flush();
            gui.log("Hoàn tất phiên phục vụ Client.\n");

        } catch (Exception e) {
            gui.log("Lỗi giao tiếp Client: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}