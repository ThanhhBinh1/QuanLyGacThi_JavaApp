package client;

import model.GoiDuLieu;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class ClientApp extends JFrame {
    private JTextField txtIp, txtPort;
    private File fileCanBo, filePhongThi;
    private JLabel lblFileCanBo, lblFilePhongThi;

    public ClientApp() {
        setTitle("Client - Giao Việc Gác Thi");
        setSize(480, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Setup theme Nimbus
        try { for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
        }} catch (Exception e) {}

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Cấu hình mạng
        JPanel pnlNetwork = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlNetwork.add(new JLabel("IP Server: "));
        txtIp = new JTextField("127.0.0.1", 12); pnlNetwork.add(txtIp);
        pnlNetwork.add(new JLabel("  Port: "));
        txtPort = new JTextField("8888", 5); pnlNetwork.add(txtPort);
        mainPanel.add(pnlNetwork);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 2. Chọn file cán bộ
        JPanel pnlCanBo = new JPanel(new BorderLayout(10, 0));
        JButton btnCanBo = new JButton("📁 File Cán Bộ");
        lblFileCanBo = new JLabel("Chưa chọn file...");
        lblFileCanBo.setForeground(Color.GRAY);
        btnCanBo.addActionListener(e -> fileCanBo = chonFile(lblFileCanBo));
        pnlCanBo.add(btnCanBo, BorderLayout.WEST);
        pnlCanBo.add(lblFileCanBo, BorderLayout.CENTER);
        mainPanel.add(pnlCanBo);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 3. Chọn file phòng thi
        JPanel pnlPhong = new JPanel(new BorderLayout(10, 0));
        JButton btnPhong = new JButton("📁 File Phòng Thi");
        lblFilePhongThi = new JLabel("Chưa chọn file...");
        lblFilePhongThi.setForeground(Color.GRAY);
        btnPhong.addActionListener(e -> filePhongThi = chonFile(lblFilePhongThi));
        pnlPhong.add(btnPhong, BorderLayout.WEST);
        pnlPhong.add(lblFilePhongThi, BorderLayout.CENTER);
        mainPanel.add(pnlPhong);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // 4. Nút Xử lý
        JButton btnSubmit = new JButton("⚡ XẾP LỊCH CA TIẾP THEO");
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 14));
        btnSubmit.setBackground(new Color(0, 123, 255));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSubmit.addActionListener(e -> thucHienGuiServer());
        mainPanel.add(btnSubmit);

        add(mainPanel);
    }

    private File chonFile(JLabel label) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile(); 
            label.setText(f.getName()); 
            label.setForeground(new Color(40, 167, 69)); // Chuyển màu xanh khi đã chọn
            return f;
        }
        return null;
    }

    private void thucHienGuiServer() {
        if (fileCanBo == null || filePhongThi == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đủ 2 file Excel đầu vào!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE); 
            return;
        }
        try {
            GoiDuLieu req = new GoiDuLieu();
            req.fileCanBo = Files.readAllBytes(fileCanBo.toPath());
            req.filePhongThi = Files.readAllBytes(filePhongThi.toPath());

            try (Socket socket = new Socket(txtIp.getText(), Integer.parseInt(txtPort.getText()));
                 ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
                
                oos.writeObject(req); oos.flush();
                GoiDuLieu res = (GoiDuLieu) ois.readObject();
                
                if (!res.isSuccess()) {
                    JOptionPane.showMessageDialog(this, res.thongBaoLoi, "Lỗi từ Server", JOptionPane.ERROR_MESSAGE);
                } else {
                    File folder = new File("KetQuaGacThi");
                    if (!folder.exists()) folder.mkdir();
                    
                    // Tự động gắn tên ca thi vào đuôi file để không bị đè
                    String filePC = "DANHSACH_PHANCONG_Ca_" + res.caThiDaXep + ".xlsx";
                    String fileGS = "DANHSACH_GIAMSAT_Ca_" + res.caThiDaXep + ".xlsx";
                    
                    Files.write(new File(folder, filePC).toPath(), res.ketQuaPhanCong);
                    Files.write(new File(folder, fileGS).toPath(), res.ketQuaGiamSat);
                    
                    JOptionPane.showMessageDialog(this, 
                        "Thành công! Đã xếp xong Ca " + res.caThiDaXep + ".\nFile được lưu tại: /KetQuaGacThi/" + filePC,
                        "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể kết nối đến Server!\nChi tiết: " + ex.getMessage(), "Lỗi Mạng", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientApp().setVisible(true));
    }
}