package Course;

import java.util.Locale;

public class KhoaHocOffline extends KhoaHoc {
    private static final long serialVersionUID = 1L;

    private String phongHoc;
    private double phuPhiCSVC;

    public KhoaHocOffline() {
        super();
    }

    public KhoaHocOffline(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi, String phongHoc, double phuPhiCSVC) {
        super(maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
        setPhongHoc(phongHoc);
        setPhuPhiCSVC(phuPhiCSVC);
    }

    @Override
    protected void kiemTraTrangThaiHopLe() {
        super.kiemTraTrangThaiHopLe();
        if (phongHoc == null || phongHoc.trim().isEmpty()) {
            throw new IllegalStateException("Phòng học chưa được thiết lập.");
        }
        if (Double.isNaN(phuPhiCSVC) || Double.isInfinite(phuPhiCSVC) || phuPhiCSVC < 0) {
            throw new IllegalStateException("Phụ phí cơ sở vật chất không hợp lệ.");
        }
    }

    public String getPhongHoc() {
        return phongHoc;
    }

    public void setPhongHoc(String phongHoc) {
        this.phongHoc = validateRequiredText(phongHoc, "Phòng học");
    }

    public double getPhuPhiCSVC() {
        return phuPhiCSVC;
    }

    public void setPhuPhiCSVC(double phuPhiCSVC) {
        this.phuPhiCSVC = validateNonNegative(phuPhiCSVC, "Phụ phí cơ sở vật chất");
    }

    @Override
    public double tinhHocPhi() {
        if (Double.isNaN(phuPhiCSVC) || Double.isInfinite(phuPhiCSVC) || phuPhiCSVC < 0) {
            throw new IllegalStateException("Phụ phí cơ sở vật chất không hợp lệ để tính học phí.");
        }
        return super.tinhHocPhi() + phuPhiCSVC;
    }

    @Override
    public void hienThiThongTin() {
        kiemTraTrangThaiHopLe();
        super.hienThiThongTin();
        System.out.printf(" -> Hình thức: Offline (Phòng %s) | Phụ phí CSVC: %.0f | Học phí: %.0f VNĐ\n",
                          phongHoc, phuPhiCSVC, tinhHocPhi());
    }

    @Override
    public void batDauHoc() {
        kiemTraTrangThaiHopLe();
        System.out.printf("Bắt đầu học trực tiếp khóa %s tại phòng %s.\n", getTenKhoaHoc(), phongHoc);
    }

    @Override
    public String toFileString() {
        kiemTraTrangThaiHopLe();
        return String.format(Locale.ROOT, "OFFLINE|%s|%s|%d|%.2f|%s|%.2f",
                sanitizeField(getMaKhoaHoc()), sanitizeField(getTenKhoaHoc()),
                getSoTinChi(), getHocPhi(), sanitizeField(phongHoc), phuPhiCSVC);
    }
}
