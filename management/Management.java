package management;

import Course.IAction;
import Course.KhoaHoc;
import Course.KhoaHocOffline;
import Course.KhoaHocOnline;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Management implements IManagement {
    private final List<KhoaHoc> danhSachKhoaHoc = new ArrayList<>();
    private final Scanner scanner;

    public Management() {
        this(new Scanner(System.in));
    }

    public Management(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner không được null.");
        }
        this.scanner = scanner;
    }

    @Override
    public void nhapMoiDanhSach() {
        int soLuong = docSoNguyen("Nhập số lượng khóa học: ");
        if (soLuong < 0) {
            throw new IllegalArgumentException("Số lượng phải >= 0.");
        }

        List<KhoaHoc> dsMoi = new ArrayList<>();
        for (int i = 0; i < soLuong; i++) {
            System.out.printf("--- Khóa học %d/%d ---\n", i + 1, soLuong);
            dsMoi.add(nhapMotKhoaHoc(dsMoi));
        }
        danhSachKhoaHoc.clear();
        danhSachKhoaHoc.addAll(dsMoi);
        System.out.printf("Đã nhập mới %d khóa học.\n", danhSachKhoaHoc.size());
    }

    @Override
    public void themPhanTu(KhoaHoc khoaHoc) {
        if (khoaHoc == null) {
            throw new IllegalArgumentException("Khóa học không được null.");
        }
        if (timTrongList(danhSachKhoaHoc, khoaHoc.getMaKhoaHoc()) != null) {
            throw new IllegalArgumentException("Mã khóa học đã tồn tại: " + khoaHoc.getMaKhoaHoc());
        }
        danhSachKhoaHoc.add(khoaHoc);
    }

    @Override
    public boolean xoaPhanTu(String maKhoaHoc) {
        KhoaHoc kh = timTheoMa(maKhoaHoc);
        return kh != null && danhSachKhoaHoc.remove(kh);
    }

    @Override
    public void inDanhSach() {
        if (danhSachKhoaHoc.isEmpty()) {
            System.out.println("Danh sách khóa học đang trống.");
            return;
        }
        System.out.println("--- Danh sách khóa học ---");
        for (KhoaHoc kh : danhSachKhoaHoc) {
            kh.hienThiThongTin();
        }
    }

    @Override
    public void save(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }
        File file = new File(filePath.trim());
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        new FileOutputStream(file, false).close();

        for (KhoaHoc kh : danhSachKhoaHoc) {
            IAction.save(filePath, kh);
        }
    }

    @Override
    public void load(String filePath) throws IOException, ClassNotFoundException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }

        File file = new File(filePath.trim());
        if (!file.exists()) {
            throw new FileNotFoundException("Không tìm thấy file: " + filePath);
        }

        List<KhoaHoc> validated = new ArrayList<>();
        if (filePath.trim().toLowerCase().endsWith(".txt")) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                KhoaHoc kh;
                while ((kh = IAction.load(reader)) != null) {
                    themVaoDanhSachTai(validated, kh);
                }
            }
        } else if (file.length() > 0) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                KhoaHoc kh;
                while ((kh = IAction.load(ois)) != null) {
                    themVaoDanhSachTai(validated, kh);
                }
            }
        }

        danhSachKhoaHoc.clear();
        danhSachKhoaHoc.addAll(validated);
    }

    private void themVaoDanhSachTai(List<KhoaHoc> validated, KhoaHoc kh) {
        if (timTrongList(validated, kh.getMaKhoaHoc()) != null) {
            throw new IllegalArgumentException("Dữ liệu file chứa mã khóa học trùng lặp: " + kh.getMaKhoaHoc());
        }
        validated.add(kh);
    }

    @Override
    public KhoaHoc timTheoMa(String maKhoaHoc) {
        if (maKhoaHoc == null || maKhoaHoc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã khóa học không được để trống.");
        }
        return timTrongList(danhSachKhoaHoc, maKhoaHoc);
    }

    @Override
    public void batDauHoc(String maKhoaHoc) {
        timBatBuoc(maKhoaHoc).batDauHoc();
    }

    @Override
    public double xemHocPhi(String maKhoaHoc) {
        return timBatBuoc(maKhoaHoc).tinhHocPhi();
    }

    @Override
    public void capNhatGiamGiaOnline(String maKhoaHoc, double tyLeMoi) {
        KhoaHoc kh = timBatBuoc(maKhoaHoc);
        if (!(kh instanceof KhoaHocOnline online)) {
            throw new IllegalStateException("Khóa học " + kh.getMaKhoaHoc() + " không phải Khóa Học Online.");
        }
        online.setTyLeGiamGia(tyLeMoi);
    }

    @Override
    public void doiPhongHocOffline(String maKhoaHoc, String phongMoi) {
        KhoaHoc kh = timBatBuoc(maKhoaHoc);
        if (!(kh instanceof KhoaHocOffline offline)) {
            throw new IllegalStateException("Khóa học " + kh.getMaKhoaHoc() + " không phải Khóa Học Offline.");
        }
        offline.setPhongHoc(phongMoi);
    }

    @Override
    public double tinhTongHocPhi() {
        double tong = 0;
        for (KhoaHoc kh : danhSachKhoaHoc) {
            tong += kh.tinhHocPhi();
        }
        return tong;
    }

    @Override
    public List<KhoaHoc> getDanhSach() {
        return Collections.unmodifiableList(danhSachKhoaHoc);
    }

    private KhoaHoc timBatBuoc(String ma) {
        KhoaHoc kh = timTheoMa(ma);
        if (kh == null) {
            throw new IllegalStateException("Không tìm thấy khóa học có mã: " + ma);
        }
        return kh;
    }

    private KhoaHoc timTrongList(List<KhoaHoc> list, String ma) {
        String key = ma == null ? "" : ma.trim();
        for (KhoaHoc kh : list) {
            if (kh.getMaKhoaHoc() != null && kh.getMaKhoaHoc().equalsIgnoreCase(key)) {
                return kh;
            }
        }
        return null;
    }

    private KhoaHoc nhapMotKhoaHoc(List<KhoaHoc> dsTam) {
        int loai = docSoNguyen("Loại (1. Online, 2. Offline): ");
        if (loai != 1 && loai != 2) {
            throw new IllegalArgumentException("Chỉ được chọn loại 1 hoặc 2.");
        }
        String ma = docChuoi("Mã khóa học: ");
        if (timTrongList(dsTam, ma) != null) {
            throw new IllegalArgumentException("Mã khóa học bị trùng: " + ma);
        }
        String ten = docChuoi("Tên khóa học: ");
        int soTinChi = docSoNguyen("Số tín chỉ: ");
        double hocPhi = docSoThuc("Học phí gốc: ");

        if (loai == 1) {
            String nenTang = docChuoi("Nền tảng học: ");
            double tyLe = docSoThuc("Tỷ lệ giảm giá (0.1): ");
            return new KhoaHocOnline(ma, ten, soTinChi, hocPhi, nenTang, tyLe);
        }
        String phong = docChuoi("Phòng học: ");
        double phuPhi = docSoThuc("Phụ phí CSVC: ");
        return new KhoaHocOffline(ma, ten, soTinChi, hocPhi, phong, phuPhi);
    }

    private String docChuoi(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int docSoNguyen(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số nguyên hợp lệ.");
            }
        }
    }

    private double docSoThuc(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ.");
            }
        }
    }
}
