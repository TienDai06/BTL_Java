package Course;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public interface IAction {
    double tinhHocPhi();

    void hienThiThongTin();

    void batDauHoc();

    String toFileString();

    static void save(String filePath, KhoaHoc khoaHoc) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }
        if (khoaHoc == null) {
            throw new IllegalArgumentException("Đối tượng khóa học không được null.");
        }

        File file = new File(filePath.trim());
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        if (filePath.trim().toLowerCase().endsWith(".txt")) {
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
                writer.write(khoaHoc.toFileString());
                writer.newLine();
            }
        } else {
            boolean append = file.exists() && file.length() > 0;
            try (ObjectOutputStream oos = append
                    ? new AppendObjectOutputStream(new FileOutputStream(file, true))
                    : new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(khoaHoc);
            }
        }
    }

    static KhoaHoc load(String filePath) throws IOException, ClassNotFoundException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file không được để trống.");
        }

        File file = new File(filePath.trim());
        if (!file.exists()) {
            throw new FileNotFoundException("Không tìm thấy file: " + filePath);
        }

        if (filePath.trim().toLowerCase().endsWith(".txt")) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                return load(reader);
            }
        }

        if (file.length() == 0) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return load(ois);
        }
    }

    static KhoaHoc load(BufferedReader reader) throws IOException {
        if (reader == null) {
            throw new IllegalArgumentException("BufferedReader không được null.");
        }
        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                try {
                    return KhoaHoc.fromFileString(trimmed);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Lỗi định dạng dữ liệu: " + e.getMessage(), e);
                }
            }
        }
        return null;
    }

    static KhoaHoc load(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        if (ois == null) {
            throw new IllegalArgumentException("ObjectInputStream không được null.");
        }
        try {
            Object obj = ois.readObject();
            if (!(obj instanceof KhoaHoc kh)) {
                throw new IOException("File nhị phân chứa đối tượng không hợp lệ.");
            }
            return kh;
        } catch (EOFException e) {
            return null;
        }
    }

    final class AppendObjectOutputStream extends ObjectOutputStream {
        AppendObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        protected void writeStreamHeader() throws IOException {
            reset();
        }
    }
}
