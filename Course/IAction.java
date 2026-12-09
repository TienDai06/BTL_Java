package Course;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public interface IAction {
    double tinhHocPhi();

    void hienThiThongTin();

    void batDauHoc();

    String toFileString();

    static void save(String filePath, List<KhoaHoc> danhSach) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }
        if (danhSach == null) {
            throw new IllegalArgumentException("Danh sách khóa học không được null.");
        }

        File file = new File(filePath.trim());
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        if (filePath.trim().toLowerCase().endsWith(".txt")) {
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                for (KhoaHoc kh : danhSach) {
                    if (kh != null) {
                        writer.write(kh.toFileString());
                        writer.newLine();
                    }
                }
            }
        } else {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(new ArrayList<>(danhSach));
            }
        }
    }

    static List<KhoaHoc> load(String filePath) throws IOException, ClassNotFoundException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }

        File file = new File(filePath.trim());
        if (!file.exists()) {
            throw new FileNotFoundException("Không tìm thấy file: " + filePath);
        }

        if (filePath.trim().toLowerCase().endsWith(".txt")) {
            List<KhoaHoc> result = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                int lineNum = 0;
                while ((line = reader.readLine()) != null) {
                    lineNum++;
                    if (!line.trim().isEmpty()) {
                        try {
                            result.add(KhoaHoc.fromFileString(line.trim()));
                        } catch (IllegalArgumentException e) {
                            throw new IOException("Lỗi định dạng tại dòng " + lineNum + ": " + e.getMessage(), e);
                        }
                    }
                }
            }
            return result;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (!(obj instanceof List<?> rawList)) {
                throw new IOException("File nhị phân không chứa danh sách hợp lệ.");
            }
            List<KhoaHoc> result = new ArrayList<>();
            for (Object item : rawList) {
                if (!(item instanceof KhoaHoc kh)) {
                    throw new IOException("File nhị phân chứa phần tử không hợp lệ.");
                }
                result.add(kh);
            }
            return result;
        }
    }
}
