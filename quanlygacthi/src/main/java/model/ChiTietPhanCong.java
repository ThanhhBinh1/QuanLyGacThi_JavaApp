package model;
public class ChiTietPhanCong {
    private PhongThi phongThi;
    private CanBo giamThi1, giamThi2;
    private int caThi;
    public ChiTietPhanCong(PhongThi pt, CanBo gt1, CanBo gt2, int caThi) {
        this.phongThi = pt; this.giamThi1 = gt1; this.giamThi2 = gt2; this.caThi = caThi;
    }
    public PhongThi getPhongThi() { return phongThi; }
    public CanBo getGiamThi1() { return giamThi1; }
    public CanBo getGiamThi2() { return giamThi2; }
    public int getCaThi() { return caThi; }
}