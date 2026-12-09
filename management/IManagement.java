package management;

import Course.KhoaHoc;

import java.io.IOException;
import java.util.List;

public interface IManagement {
    void nhapMoiDanhSach();

    void themPhanTu(KhoaHoc khoaHoc);

    boolean xoaPhanTu(String maKhoaHoc);

    void inDanhSach();

    void save(String filePath) throws IOException;

    void load(String filePath) throws IOException, ClassNotFoundException;

    KhoaHoc timTheoMa(String maKhoaHoc);

    void batDauHoc(String maKhoaHoc);

    double xemHocPhi(String maKhoaHoc);

    void capNhatGiamGiaOnline(String maKhoaHoc, double tyLeMoi);

    void doiPhongHocOffline(String maKhoaHoc, String phongMoi);

    double tinhTongHocPhi();

    List<KhoaHoc> getDanhSach();
}
