package model;
public class ChiTietGiamSat {
    private CanBo canBo;
    private String khuVucGiamSat;
    private int caThi;
    public ChiTietGiamSat(CanBo cb, String kv, int caThi) {
        this.canBo = cb; this.khuVucGiamSat = kv; this.caThi = caThi;
    }
    public CanBo getCanBo() { return canBo; }
    public String getKhuVucGiamSat() { return khuVucGiamSat; }
}