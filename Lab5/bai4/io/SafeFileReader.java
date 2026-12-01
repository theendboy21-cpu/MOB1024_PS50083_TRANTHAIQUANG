package Lab5.bai4.io;

import Lab5.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Đọc file an toàn: phân biệt từng tình huống lỗi để báo cho người dùng.
 * Mọi method đều trả về danh sách (có thể rỗng) - KHÔNG BAO GIỜ làm dừng chương trình.
 */
public class SafeFileReader {

    /**
     * Đọc file nhị phân .dat chứa List<Student>.
     *
     * TODO (DEMO Bài 4): kiểm tra lần lượt
     *   - !file.exists()        -> "[!] File không tồn tại"
     *   - file.length() == 0    -> "[!] File rỗng"
     *   - đọc bằng ObjectInputStream, obj không phải List -> báo lỗi
     *   - catch StreamCorruptedException -> "Sai định dạng (không phải file đối tượng Java)"
     *   - catch EOFException             -> "File bị cắt cụt / thiếu dữ liệu"
     *   - catch ClassNotFoundException, IOException
     *   Hỏi SV: vì sao 2 catch đầu phải đặt TRƯỚC IOException?
     */
    public static List<Student> readBinary(String path) {
        // TODO
        System.out.println("   (readBinary() chưa cài đặt)");
        return new ArrayList<>();
    }

    /**
     * Đọc file văn bản, mỗi dòng: id,name,gpa.
     *
     * TODO (DEMO Bài 4):
     *   - Đọc bằng BufferedReader (UTF-8), đếm số dòng
     *   - Mỗi dòng split(","): thiếu cột / GPA không phải số -> BỎ QUA dòng đó, báo số dòng
     *     (try-catch NẰM TRONG vòng lặp để các dòng đúng vẫn được đọc)
     *   - catch FileNotFoundException, IOException
     */
    public static List<Student> readText(String path) {
        // TODO
        System.out.println("   (readText() chưa cài đặt)");
        return new ArrayList<>();
    }
}
