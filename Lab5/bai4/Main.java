package Lab5.bai4;

import Lab5.bai4.io.SafeFileReader;
import Lab5.bai4.io.TestFiles;
import Lab5.model.Student;

import java.io.IOException;
import java.util.List;

/** Bài 4 – Thử lần lượt các tình huống lỗi file. Main chỉ gọi lớp io và in kết quả. */
public class Main {
    public static void main(String[] args) throws IOException {
        TestFiles.prepare();

        System.out.println("=== 1. File không tồn tại ===");
        show(SafeFileReader.readBinary("data/khong_ton_tai.dat"));

        System.out.println("\n=== 2. File rỗng ===");
        show(SafeFileReader.readBinary("data/empty.dat"));

        System.out.println("\n=== 3. File sai định dạng (text đổi đuôi .dat) ===");
        show(SafeFileReader.readBinary("data/wrong_format.dat"));

        System.out.println("\n=== 4. File text có vài dòng sai định dạng ===");
        show(SafeFileReader.readText("data/students_mixed.txt"));

        System.out.println("\n=== 5. File hợp lệ ===");
        show(SafeFileReader.readBinary("data/valid.dat"));

        System.out.println("\n>> Chương trình vẫn chạy đến cuối, không bị dừng đột ngột.");
    }

    private static void show(List<Student> list) {
        System.out.println("   Đọc được " + list.size() + " sinh viên");
        list.forEach(s -> System.out.println("   " + s));
    }
}
