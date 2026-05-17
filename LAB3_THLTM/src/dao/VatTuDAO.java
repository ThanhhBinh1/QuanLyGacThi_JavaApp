package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.VatTu;

public class VatTuDAO {
    private String jdbcURL = "jdbc:mysql://localhost:3306/QuanLyVatTu?useUnicode=true&characterEncoding=utf8";
    private String jdbcUsername = "root"; // Mặc định của XAMPP
    private String jdbcPassword = "";     // Mặc định của XAMPP không có pass

    protected Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(jdbcURL, jdbcUsername, jdbcPassword);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return connection;
    }

    // Lấy danh sách vật tư
    public List<VatTu> selectAllVatTu() {
        List<VatTu> list = new ArrayList<>();
        String sql = "SELECT * FROM VATTU";
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet rs = preparedStatement.executeQuery()) {
            while (rs.next()) {
                list.add(new VatTu(
                    rs.getString("MaVT"),
                    rs.getString("TenVT"),
                    rs.getString("DonViTinh"),
                    rs.getDouble("DonGia"),
                    rs.getInt("SoLuongTon")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Thêm vật tư mới
    public void insertVatTu(VatTu vt) throws SQLException {
        String sql = "INSERT INTO VATTU (MaVT, TenVT, DonViTinh, DonGia, SoLuongTon) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, vt.getMaVT());
            ps.setString(2, vt.getTenVT());
            ps.setString(3, vt.getDonViTinh());
            ps.setDouble(4, vt.getDonGia());
            ps.setInt(5, vt.getSoLuongTon());
            ps.executeUpdate();
        }
    }

    // Lấy 1 vật tư theo Mã
    public VatTu selectVatTu(String maVT) {
        VatTu vt = null;
        String sql = "SELECT * FROM VATTU WHERE MaVT = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, maVT);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                vt = new VatTu(rs.getString("MaVT"), rs.getString("TenVT"), 
                               rs.getString("DonViTinh"), rs.getDouble("DonGia"), rs.getInt("SoLuongTon"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return vt;
    }

    // Cập nhật vật tư
    public boolean updateVatTu(VatTu vt) throws SQLException {
        boolean rowUpdated;
        String sql = "UPDATE VATTU SET TenVT = ?, DonViTinh = ?, DonGia = ?, SoLuongTon = ? WHERE MaVT = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, vt.getTenVT());
            ps.setString(2, vt.getDonViTinh());
            ps.setDouble(3, vt.getDonGia());
            ps.setInt(4, vt.getSoLuongTon());
            ps.setString(5, vt.getMaVT());
            rowUpdated = ps.executeUpdate() > 0;
        }
        return rowUpdated;
    }

    // Xóa vật tư
    public boolean deleteVatTu(String maVT) throws SQLException {
        boolean rowDeleted;
        String sql = "DELETE FROM VATTU WHERE MaVT = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, maVT);
            rowDeleted = ps.executeUpdate() > 0;
        }
        return rowDeleted;
    }
}