package model;
import java.util.List;
public class KetQuaCaThi {
    private List<ChiTietPhanCong> dsPhanCong;
    private List<ChiTietGiamSat> dsGiamSat;
    public KetQuaCaThi(List<ChiTietPhanCong> pc, List<ChiTietGiamSat> gs) {
        this.dsPhanCong = pc; this.dsGiamSat = gs;
    }
    public List<ChiTietPhanCong> getDsPhanCong() { return dsPhanCong; }
    public List<ChiTietGiamSat> getDsGiamSat() { return dsGiamSat; }
}