package models;

public class VatTu {
    private String maVT;
    private String tenVT;
    private String donViTinh;
    private double donGia;
    private int soLuongTon;

    public VatTu() {}

    public VatTu(String maVT, String tenVT, String donViTinh, double donGia, int soLuongTon) {
        this.maVT = maVT;
        this.tenVT = tenVT;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.soLuongTon = soLuongTon;
    }

    // Getters and Setters
    public String getMaVT() { return maVT; }
    public void setMaVT(String maVT) { this.maVT = maVT; }

    public String getTenVT() { return tenVT; }
    public void setTenVT(String tenVT) { this.tenVT = tenVT; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }
}