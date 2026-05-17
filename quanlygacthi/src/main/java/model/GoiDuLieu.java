package model;
import java.io.Serializable;

public class GoiDuLieu implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Chiều Client gửi lên
    public byte[] fileCanBo;
    public byte[] filePhongThi;
    
    // Chiều Server trả về
    public int caThiDaXep; // Trả về số ca thi vừa được xếp để Client đặt tên file
    public byte[] ketQuaPhanCong;
    public byte[] ketQuaGiamSat;
    public String thongBaoLoi;

    public boolean isSuccess() {
        return thongBaoLoi == null || thongBaoLoi.isEmpty();
    }
}