public class OnlineCourse extends Course {
    private String nenTangHoc;
    private double tyLeGiamGia;

    public OnlineCourse() {
        super();
    }

    public OnlineCourse(String maKhoaHoc, String tenKhoaHoc, int soTinChi, double hocPhi, String nenTangHoc, double tyLeGiamGia) {
        super(maKhoaHoc, tenKhoaHoc, soTinChi, hocPhi);
        this.nenTangHoc = nenTangHoc;
        this.tyLeGiamGia = tyLeGiamGia;
    }

    public String getNenTangHoc() {
        return nenTangHoc;
    }

    public void setNenTangHoc(String nenTangHoc) {
        this.nenTangHoc = nenTangHoc;
    }

    // Lưu ý: Trong sơ đồ của bạn đang gõ nhầm nhẹ thành +getTyeGiamGia(), mình giữ đúng tên chuẩn là getTyLeGiamGia()
    public double getTyLeGiamGia() {
        return tyLeGiamGia;
    }

    public void setTyLeGiamGia(double tyLeGiamGia) {
        this.tyLeGiamGia = tyLeGiamGia;
    }

    @Override
    public double tinhHocPhi() {
        return super.tinhHocPhi() * (1 - tyLeGiamGia);
    }

    @Override
    public void hienThiThongTin() {
        super.hienThiThongTin();
        System.out.printf(" -> Hình thức: Online (%s) | Giảm giá: %.0f%% | Học phí: %.0f VNĐ\n",
                          nenTangHoc, tyLeGiamGia * 100, tinhHocPhi());
    }
}