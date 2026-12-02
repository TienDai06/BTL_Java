public class OfflineCourse extends Course {
    // Theo sơ đồ của bạn 2 thuộc tính này đang để dấu '+' (public)
    public String phongHoc;
    public double phuPhiCSVC;

    public OfflineCourse() {
        super();
    }

    public OfflineCourse(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi, String phongHoc, double phuPhiCSVC) {
        super(maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
        this.phongHoc = phongHoc;
        this.phuPhiCSVC = phuPhiCSVC;
    }

    public String getPhongHoc() {
        return phongHoc;
    }

    public void setPhongHoc(String phongHoc) {
        this.phongHoc = phongHoc;
    }

    public double getPhuPhiCSVC() {
        return phuPhiCSVC;
    }

    public void setPhuPhiCSVC(double phuPhiCSVC) {
        this.phuPhiCSVC = phuPhiCSVC;
    }

    @Override
    public double tinhHocPhi() {
        return super.tinhHocPhi() + phuPhiCSVC;
    }

    @Override
    public void hienThiThongTin() {
        super.hienThiThongTin();
        System.out.printf(" -> Hình thức: Offline (Phòng %s) | Phụ phí CSVC: %.0f | Học phí: %.0f VNĐ\n",
                          phongHoc, phuPhiCSVC, tinhHocPhi());
    }
}