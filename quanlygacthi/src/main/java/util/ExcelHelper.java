package util;
import model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class ExcelHelper {

    public static List<CanBo> docDanhSachCanBo(InputStream is) throws Exception {
        List<CanBo> danhSach = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String maGV = getCellValueAsString(row.getCell(1));
                String hoTen = getCellValueAsString(row.getCell(2));
                String ngaySinh = getCellValueAsString(row.getCell(3));
                String donVi = getCellValueAsString(row.getCell(4));
                if (maGV != null && !maGV.trim().isEmpty()) {
                    danhSach.add(new CanBo(maGV, hoTen, ngaySinh, donVi));
                }
            }
        }
        return danhSach;
    }

    public static List<PhongThi> docDanhSachPhongThi(InputStream is) throws Exception {
        List<PhongThi> danhSach = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheet("DS phong thi");
            if (sheet == null) sheet = (workbook.getNumberOfSheets() > 1) ? workbook.getSheetAt(1) : workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String tenPhong = getCellValueAsString(row.getCell(1));
                String ghiChu = getCellValueAsString(row.getCell(2));
                if (tenPhong != null && !tenPhong.trim().isEmpty()) {
                    danhSach.add(new PhongThi(tenPhong, ghiChu));
                }
            }
        }
        return danhSach;
    }

    public static byte[] xuatFilePhanCongBytes(KetQuaCaThi kq) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            List<ChiTietPhanCong> dsPhanCong = kq.getDsPhanCong();
            int caThi = dsPhanCong.isEmpty() ? 1 : dsPhanCong.get(0).getCaThi();
            Sheet sheet = workbook.createSheet("Ca_" + caThi);
            
            Row row0 = sheet.createRow(0); Row row1 = sheet.createRow(1);
            row0.createCell(0).setCellValue("STT"); row0.createCell(1).setCellValue("Mã GV");
            row0.createCell(2).setCellValue("Họ và tên"); row0.createCell(3).setCellValue("GIÁM THỊ");
            row1.createCell(3).setCellValue("Giám thi 1"); row1.createCell(4).setCellValue("Giám thi 2");
            row0.createCell(5).setCellValue("Phòng thi");

            sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0)); sheet.addMergedRegion(new CellRangeAddress(0, 1, 1, 1));
            sheet.addMergedRegion(new CellRangeAddress(0, 1, 2, 2)); sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 4));
            sheet.addMergedRegion(new CellRangeAddress(0, 1, 5, 5));

            int rowIndex = 2; int sttCounter = 1;
            for (ChiTietPhanCong pc : dsPhanCong) {
                Row r1 = sheet.createRow(rowIndex++);
                r1.createCell(0).setCellValue(String.format("%02d", sttCounter++)); r1.createCell(1).setCellValue(pc.getGiamThi1().getMaGV());
                r1.createCell(2).setCellValue(pc.getGiamThi1().getHoTen()); r1.createCell(3).setCellValue("X");
                r1.createCell(4).setCellValue(""); r1.createCell(5).setCellValue(pc.getPhongThi().getTenPhong());

                Row r2 = sheet.createRow(rowIndex++);
                r2.createCell(0).setCellValue(String.format("%02d", sttCounter++)); r2.createCell(1).setCellValue(pc.getGiamThi2().getMaGV());
                r2.createCell(2).setCellValue(pc.getGiamThi2().getHoTen()); r2.createCell(3).setCellValue("");
                r2.createCell(4).setCellValue("X"); r2.createCell(5).setCellValue(pc.getPhongThi().getTenPhong());
            }
            for (int i = 0; i <= 5; i++) sheet.autoSizeColumn(i);
            workbook.write(bos); return bos.toByteArray();
        }
    }

    public static byte[] xuatFileGiamSatBytes(KetQuaCaThi kq) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            List<ChiTietGiamSat> dsGiamSat = kq.getDsGiamSat();
            int caThi = kq.getDsPhanCong().isEmpty() ? 1 : kq.getDsPhanCong().get(0).getCaThi();
            Sheet sheet = workbook.createSheet("Ca_" + caThi);
            
            Row header = sheet.createRow(0);
            String[] columns = {"STT", "Mã GV", "Họ và tên", "Phòng thi được giám sát"};
            for (int i = 0; i < columns.length; i++) header.createCell(i).setCellValue(columns[i]);

            int rowIndex = 1; int sttCounter = 1;
            for (ChiTietGiamSat gs : dsGiamSat) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(String.format("%02d", sttCounter++)); row.createCell(1).setCellValue(gs.getCanBo().getMaGV());
                row.createCell(2).setCellValue(gs.getCanBo().getHoTen()); row.createCell(3).setCellValue(gs.getKhuVucGiamSat());
            }
            for (int i = 0; i < columns.length; i++) sheet.autoSizeColumn(i);
            workbook.write(bos); return bos.toByteArray();
        }
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                String text = cell.getStringCellValue().trim();
                if (text.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
                    String[] parts = text.split("/"); return parts[2] + "-" + parts[1] + "-" + parts[0];
                }
                return text;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); return sdf.format(cell.getDateCellValue());
                }
                double value = cell.getNumericCellValue();
                if (value == Math.floor(value)) return String.valueOf((long) value);
                return String.valueOf(value);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }
}