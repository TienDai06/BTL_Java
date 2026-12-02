public class KhoaHoc {
    private String maKhoaHoc;
    private String tenKhoaHoc;
    private int soTinChi;
    private double hocPhi;

    public KhoaHoc() {
    }

    public KhoaHoc(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi) {
        this.maKhoaHoc = maKhoaHoc;
        this.tenKhoaHoc = tenKhoaHoc;
        this.soTinChi = soTinChi;
        this.hocPhi = hocPhi;
    }

    public String getMaKhoaHoc() {
        return maKhoaHoc;
    }

    public void setMaKhoaHoc(String maKhoaHoc) {
        this.maKhoaHoc = maKhoaHoc;
    }

    public String getTenKhoaHoc() {
        return tenKhoaHoc;
    }

    public void setTenKhoaHoc(String tenKhoaHoc) {
        this.tenKhoaHoc = tenKhoaHoc;
    }

    public int getSoTinChi() {
        return soTinChi;
    }

    public void setSoTinChi(int soTinChi) {
        this.soTinChi = soTinChi;
    }

    public double getHocPhi() {
        return hocPhi;
    }

    public void setHocPhi(double hocPhi) {
        this.hocPhi = hocPhi;
    }

    public double tinhHocPhi() {
        return hocPhi;
    }

    public void hienThiThongTin() {
        System.out.printf("Mã KH: %s | Tên KH: %s | Số tín chỉ: %d | Học phí gốc: %.0f VNĐ",
                          maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
    }
}
