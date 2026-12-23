package Course;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KhoaHoc implements IAction, Serializable {
    private static final long serialVersionUID = 1L;

    private String maKhoaHoc;
    private String tenKhoaHoc;
    private int soTinChi;
    private double hocPhi;

    public KhoaHoc() {
    }

    public KhoaHoc(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi) {
        setMaKhoaHoc(maKhoaHoc);
        setTenKhoaHoc(tenKhoaHoc);
        setSoTinChi(soTinChi);
        setHocPhi(hocPhi);
    }

    protected static String validateRequiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " không được để trống.");
        }
        return value.trim();
    }

    protected static double validateNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException(fieldName + " phải là số không âm.");
        }
        return value;
    }

    protected static String escapeField(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '|' -> sb.append("\\|");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String[] splitEscapedFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                switch (c) {
                    case '\\' -> current.append('\\');
                    case '|' -> current.append('|');
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> throw new IllegalArgumentException("Ký tự escape không hợp lệ: \\" + c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (escaping) {
            throw new IllegalArgumentException("Dữ liệu kết thúc với dấu '\\' chưa hoàn chỉnh.");
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    protected void kiemTraTrangThaiHopLe() {
        if (maKhoaHoc == null || maKhoaHoc.trim().isEmpty()
                || tenKhoaHoc == null || tenKhoaHoc.trim().isEmpty()
                || soTinChi <= 0
                || hocPhi < 0) {
            throw new IllegalStateException("Thông tin khóa học chưa đầy đủ hoặc không hợp lệ.");
        }
    }

    public String getMaKhoaHoc() {
        return maKhoaHoc;
    }

    public void setMaKhoaHoc(String maKhoaHoc) {
        this.maKhoaHoc = validateRequiredText(maKhoaHoc, "Mã khóa học");
    }

    public String getTenKhoaHoc() {
        return tenKhoaHoc;
    }

    public void setTenKhoaHoc(String tenKhoaHoc) {
        this.tenKhoaHoc = validateRequiredText(tenKhoaHoc, "Tên khóa học");
    }

    public int getSoTinChi() {
        return soTinChi;
    }

    public void setSoTinChi(int soTinChi) {
        if (soTinChi <= 0) {
            throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
        }
        this.soTinChi = soTinChi;
    }

    public double getHocPhi() {
        return hocPhi;
    }

    public void setHocPhi(double hocPhi) {
        this.hocPhi = validateNonNegative(hocPhi, "Học phí");
    }

    @Override
    public double tinhHocPhi() {
        if (Double.isNaN(hocPhi) || Double.isInfinite(hocPhi) || hocPhi < 0) {
            throw new IllegalStateException("Học phí khóa học không hợp lệ.");
        }
        return hocPhi;
    }

    @Override
    public void hienThiThongTin() {
        kiemTraTrangThaiHopLe();
        System.out.printf("Mã KH: %s | Tên KH: %s | Số tín chỉ: %d | Học phí gốc: %.0f VNĐ",
                          maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
    }

    @Override
    public void batDauHoc() {
        kiemTraTrangThaiHopLe();
        System.out.printf("Bắt đầu khóa học %s (%s).\n", tenKhoaHoc, maKhoaHoc);
    }

    @Override
    public String toFileString() {
        kiemTraTrangThaiHopLe();
        return String.format(Locale.ROOT, "KHOAHOC|%s|%s|%d|%.2f",
                escapeField(maKhoaHoc), escapeField(tenKhoaHoc), soTinChi, hocPhi);
    }

    public static KhoaHoc fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Dòng dữ liệu trống.");
        }
        String[] parts = splitEscapedFields(line);
        String loai = parts[0].trim().toUpperCase();
        try {
            return switch (loai) {
                case "ONLINE" -> {
                    if (parts.length != 7) {
                        throw new IllegalArgumentException("Thiếu trường dữ liệu cho Khóa Học Online.");
                    }
                    yield new KhoaHocOnline(
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3].trim()),
                            Double.parseDouble(parts[4].trim()),
                            parts[5],
                            Double.parseDouble(parts[6].trim())
                    );
                }
                case "OFFLINE" -> {
                    if (parts.length != 7) {
                        throw new IllegalArgumentException("Thiếu trường dữ liệu cho Khóa Học Offline.");
                    }
                    yield new KhoaHocOffline(
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3].trim()),
                            Double.parseDouble(parts[4].trim()),
                            parts[5],
                            Double.parseDouble(parts[6].trim())
                    );
                }
                case "KHOAHOC" -> {
                    if (parts.length != 5) {
                        throw new IllegalArgumentException("Thiếu trường dữ liệu cho Khóa Học.");
                    }
                    yield new KhoaHoc(
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3].trim()),
                            Double.parseDouble(parts[4].trim())
                    );
                }
                default -> throw new IllegalArgumentException("Loại khóa học không hợp lệ: " + parts[0]);
            };
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá trị số không hợp lệ.", e);
        }
    }
}
