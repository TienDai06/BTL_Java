package app;

import Course.KhoaHocOffline;
import Course.KhoaHocOnline;
import management.IManagement;
import management.Management;

import java.io.IOException;
import java.util.Scanner;

public class MainConsole {
    private final Scanner scanner = new Scanner(System.in);
    private final IManagement management = new Management(scanner);

    public static void main(String[] args) {
        new MainConsole().run();
    }

    public void run() {
        while (true) {
            inMenu();
            int chon = docSoNguyen("Chọn chức năng: ");

            try {
                switch (chon) {
                    case 1 -> management.nhapMoiDanhSach();
                    case 2 -> themKhoaHocOnline();
                    case 3 -> themKhoaHocOffline();
                    case 4 -> xoaKhoaHoc();
                    case 5 -> management.inDanhSach();
                    case 6 -> management.batDauHoc(docChuoi("Nhập mã khóa học: "));
                    case 7 -> xemHocPhi();
                    case 8 -> capNhatGiamGia();
                    case 9 -> doiPhongHoc();
                    case 10 -> System.out.printf("Tổng học phí (%d khóa): %.0f VNĐ\n",
                            management.getDanhSach().size(), management.tinhTongHocPhi());
                    case 11 -> luuFile();
                    case 12 -> taiFile();
                    case 0 -> {
                        System.out.println("Đã thoát chương trình.");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ (0–12).");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Lỗi dữ liệu: " + e.getMessage());
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Lỗi file: " + e.getMessage());
            }
        }
    }

    private void inMenu() {
        System.out.println("\n===== QUẢN LÝ KHÓA HỌC =====");
        System.out.println("1. Nhập mới danh sách khóa học");
        System.out.println("2. Thêm Khóa Học Online");
        System.out.println("3. Thêm Khóa Học Offline");
        System.out.println("4. Xóa khóa học theo mã");
        System.out.println("5. Xuất danh sách tất cả các khóa học");
        System.out.println("6. Bắt đầu học theo mã khóa học");
        System.out.println("7. Xem học phí theo mã khóa học");
        System.out.println("8. Cập nhật tỷ lệ giảm giá (Online)");
        System.out.println("9. Đổi phòng học (Offline)");
        System.out.println("10. Tính tổng học phí toàn bộ khóa học");
        System.out.println("11. Lưu danh sách ra file (.dat hoặc .txt)");
        System.out.println("12. Tải danh sách từ file (.dat hoặc .txt)");
        System.out.println("0. Thoát");
    }

    private void themKhoaHocOnline() {
        String ma = docChuoi("Mã khóa học: ");
        String ten = docChuoi("Tên khóa học: ");
        int soTinChi = docSoNguyen("Số tín chỉ: ");
        double hocPhi = docSoThuc("Học phí gốc: ");
        String nenTang = docChuoi("Nền tảng học: ");
        double giamGia = docSoThuc("Tỷ lệ giảm giá (0..1): ");

        management.themPhanTu(new KhoaHocOnline(ma, ten, soTinChi, hocPhi, nenTang, giamGia));
        System.out.println("Đã thêm khóa học Online!");
    }

    private void themKhoaHocOffline() {
        String ma = docChuoi("Mã khóa học: ");
        String ten = docChuoi("Tên khóa học: ");
        int soTinChi = docSoNguyen("Số tín chỉ: ");
        double hocPhi = docSoThuc("Học phí gốc: ");
        String phong = docChuoi("Phòng học: ");
        double phuPhi = docSoThuc("Phụ phí CSVC: ");

        management.themPhanTu(new KhoaHocOffline(ma, ten, soTinChi, hocPhi, phong, phuPhi));
        System.out.println("Đã thêm khóa học Offline!");
    }

    private void xoaKhoaHoc() {
        String ma = docChuoi("Nhập mã khóa học cần xóa: ");
        System.out.println(management.xoaPhanTu(ma)
                ? "Đã xóa khóa học: " + ma
                : "Không tìm thấy khóa học: " + ma);
    }

    private void xemHocPhi() {
        String ma = docChuoi("Nhập mã khóa học: ");
        System.out.printf("Học phí khóa %s: %.0f VNĐ\n", ma, management.xemHocPhi(ma));
    }

    private void capNhatGiamGia() {
        String ma = docChuoi("Nhập mã khóa học Online: ");
        double tyLeMoi = docSoThuc("Nhập tỷ lệ giảm giá mới (0..1): ");
        management.capNhatGiamGiaOnline(ma, tyLeMoi);
        System.out.printf("Đã cập nhật! Học phí mới: %.0f VNĐ\n", management.xemHocPhi(ma));
    }

    private void doiPhongHoc() {
        String ma = docChuoi("Nhập mã khóa học Offline: ");
        String phongMoi = docChuoi("Nhập phòng học mới: ");
        management.doiPhongHocOffline(ma, phongMoi);
        System.out.println("Đã đổi sang phòng: " + phongMoi);
    }

    private void luuFile() throws IOException {
        String path = docDuongDan("Đường dẫn file lưu", "data/khoahoc.dat");
        management.save(path);
        System.out.println("Đã lưu danh sách ra file: " + path);
    }

    private void taiFile() throws IOException, ClassNotFoundException {
        String path = docDuongDan("Đường dẫn file tải", "data/khoahoc.dat");
        management.load(path);
        System.out.printf("Đã tải %d khóa học từ file: %s\n", management.getDanhSach().size(), path);
    }

    private String docDuongDan(String prompt, String defaultPath) {
        System.out.printf("%s (Enter để dùng '%s'): ", prompt, defaultPath);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? defaultPath : line;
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
