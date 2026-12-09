package Course;

import java.util.Locale;

public class KhoaHocOnline extends KhoaHoc {
    private static final long serialVersionUID = 1L;
    private String nenTangHoc;
    private double tyLeGiamGia;

    public KhoaHocOnline() {
        super();
    }

    public KhoaHocOnline(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi, String nenTangHoc, double tyLeGiamGia) {
        super(maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
        setNenTangHoc(nenTangHoc);
        setTyLeGiamGia(tyLeGiamGia);
    }

    @Override
    protected void kiemTraTrangThaiHopLe() {
        super.kiemTraTrangThaiHopLe();
        if (nenTangHoc == null || nenTangHoc.trim().isEmpty()) {
            throw new IllegalStateException("Nền tảng học chưa được thiết lập.");
        }
        if (Double.isNaN(tyLeGiamGia) || Double.isInfinite(tyLeGiamGia)
                || tyLeGiamGia < 0 || tyLeGiamGia > 1) {
            throw new IllegalStateException("Tỷ lệ giảm giá không hợp lệ.");
        }
    }

    public String getNenTangHoc() {
        return nenTangHoc;
    }

    public void setNenTangHoc(String nenTangHoc) {
        this.nenTangHoc = validateRequiredText(nenTangHoc, "Nền tảng học");
    }

    public double getTyLeGiamGia() {
        return tyLeGiamGia;
    }

    public void setTyLeGiamGia(double tyLeGiamGia) {
        if (Double.isNaN(tyLeGiamGia) || Double.isInfinite(tyLeGiamGia)
                || tyLeGiamGia < 0 || tyLeGiamGia > 1) {
            throw new IllegalArgumentException("Tỷ lệ giảm giá phải nằm trong khoảng từ 0 đến 1.");
        }
        this.tyLeGiamGia = tyLeGiamGia;
    }

    @Override
    public double tinhHocPhi() {
        if (Double.isNaN(tyLeGiamGia) || Double.isInfinite(tyLeGiamGia)
                || tyLeGiamGia < 0 || tyLeGiamGia > 1) {
            throw new IllegalStateException("Tỷ lệ giảm giá không hợp lệ để tính học phí.");
        }
        return super.tinhHocPhi() * (1 - tyLeGiamGia);
    }

    @Override
    public void hienThiThongTin() {
        kiemTraTrangThaiHopLe();
        super.hienThiThongTin();
        System.out.printf(" -> Hình thức: Online (%s) | Giảm giá: %.0f%% | Học phí: %.0f VNĐ\n",
                          nenTangHoc, tyLeGiamGia * 100, tinhHocPhi());
    }

    @Override
    public void batDauHoc() {
        kiemTraTrangThaiHopLe();
        System.out.printf("Bắt đầu học trực tuyến khóa %s trên nền tảng %s.\n", getTenKhoaHoc(), nenTangHoc);
    }

    @Override
    public String toFileString() {
        kiemTraTrangThaiHopLe();
        return String.format(Locale.ROOT, "ONLINE|%s|%s|%d|%.2f|%s|%.4f",
                sanitizeField(getMaKhoaHoc()), sanitizeField(getTenKhoaHoc()),
                getSoTinChi(), getHocPhi(), sanitizeField(nenTangHoc), tyLeGiamGia);
    }
}
