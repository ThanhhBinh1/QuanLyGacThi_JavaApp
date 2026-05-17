package model;
import java.util.HashSet;
import java.util.Set;

public class CanBo {
    private String maGV, hoTen, ngaySinh, donViCongTac;
    private Set<String> phongDaGac = new HashSet<>();
    private Set<String> nguoiDaGhep = new HashSet<>();

    public CanBo(String maGV, String hoTen, String ngaySinh, String donViCongTac) {
        this.maGV = maGV; this.hoTen = hoTen; this.ngaySinh = ngaySinh; this.donViCongTac = donViCongTac;
    }
    public String getMaGV() { return maGV; }
    public String getHoTen() { return hoTen; }
    public String getNgaySinh() { return ngaySinh; }
    public String getDonViCongTac() { return donViCongTac; }

    public void themPhongDaGac(String phong) { phongDaGac.add(phong); }
    public boolean daTungGacPhong(String phong) { return phongDaGac.contains(phong); }
    public void themNguoiGhepCung(String maGVKem) { nguoiDaGhep.add(maGVKem); }
    public boolean daTungGhepCung(String maGVKem) { return nguoiDaGhep.contains(maGVKem); }
}