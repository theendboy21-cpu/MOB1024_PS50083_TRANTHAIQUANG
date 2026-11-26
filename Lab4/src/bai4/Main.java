package bai4;

import bai1.model.Student;
import bai4.exception.EmptyListException;
import bai4.service.GenericManager;

public class Main {
     public static void main(String[] args) {
        // TODO (DEMO Bài 4):
        //   1. Tạo GenericManager<Student> manager (dùng Student của Bài 1)
        //   2. Lần 1 – danh sách RỖNG: gọi getFirst()/getLast() -> thấy EmptyListException
        //   3. Thêm 3 sinh viên
        //   4. Lần 2 – đã có dữ liệu: gọi lại -> thấy kết quả
        //   Gợi ý: viết hàm tryGetFirstAndLast(manager) dùng try - catch - finally
        //          (finally in "(Đã kiểm tra xong)" để thấy nó LUÔN chạy)
        GenericManager<Student> student = new GenericManager<>();
        System.out.println("=== LẦN 1: DANH SÁCH RỖNG ===");
        tryGetFirstAndLast(student);
        student.add(new Student("SV01", "Nguyễn Văn A", 8.5));
        student.add(new Student("SV02", "Trần Thị B", 7.8));
        student.add(new Student("SV03", "Lê Văn C", 9.0));
        System.out.println("=== LẦN 2: DANH SÁCH CÓ DỮ LIỆU ===");
        tryGetFirstAndLast(student);
    }
    public static void tryGetFirstAndLast(GenericManager<Student> manager) {
        try {
            System.out.println("Sinh viên đầu tiên: " + manager.getFirst());
            System.out.println("Sinh viên cuối cùng: " + manager.getLast());
        } catch (EmptyListException e) {
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            System.out.println("(Đã kiểm tra xong)");

        }

    }
}


