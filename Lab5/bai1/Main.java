package Lab5.bai1;

import Lab5.bai1.io.NameFile;

import java.util.ArrayList;
import java.util.List;

/** Bài 1 – Main chỉ gọi lớp io và in kết quả. */
public class Main {

    private static final String FILE_PATH = "data/names.txt";

    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        names.add("Nguyễn Văn An");
        names.add("Trần Thị Bình");
        names.add("Lê Hoàng Cường");
        names.add("Phạm Ngọc Diệp");
        names.add("Vũ Minh Đức");

        if (NameFile.write(FILE_PATH, names)) {
            System.out.println("Đã ghi " + names.size() + " tên vào " + FILE_PATH);
        }

        System.out.println("\n===== NỘI DUNG FILE =====");
        List<String> lines = NameFile.read(FILE_PATH);
        for (int i = 0; i < lines.size(); i++) {
            System.out.println((i + 1) + ". " + lines.get(i));
        }
    }
}
