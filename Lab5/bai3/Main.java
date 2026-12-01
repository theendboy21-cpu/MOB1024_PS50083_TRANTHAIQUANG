package Lab5.bai3;

import Lab5.bai3.service.StudentService;
import Lab5.model.Student;

import java.util.Scanner;

/** Bài 3 – Menu quản lý sinh viên có lưu file. Main chỉ nhập / xuất, mọi xử lý nằm trong StudentService. */
public class Main {
    @SuppressWarnings("resource") // không đóng Scanner(System.in): đóng nó sẽ đóng luôn System.in
    public static void main(String[] args) {
        StudentService service = new StudentService("data/students_service.dat");
        service.loadFromFile(); // 1. đọc khi khởi động

        Scanner sc = new Scanner(System.in);
        String choice;
        do {
            System.out.println("\n===== QUẢN LÝ SINH VIÊN (lưu file) =====");
            System.out.println("1. Thêm  2. Xem danh sách  3. Xóa  0. Lưu & thoát");
            System.out.print("Chọn: ");
            choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    try {
                        System.out.print("Mã: ");
                        String id = sc.nextLine().trim();
                        System.out.print("Tên: ");
                        String name = sc.nextLine().trim();
                        System.out.print("GPA: ");
                        double gpa = Double.parseDouble(sc.nextLine().trim());
                        System.out.println(service.add(new Student(id, name, gpa))
                                ? "=> Đã thêm" : "=> Trùng mã!");
                    } catch (NumberFormatException e) {
                        System.out.println("=> GPA phải là số");
                    }
                }
                case "2" -> {
                    if (service.getAll().isEmpty()) System.out.println("(Trống)");
                    service.getAll().forEach(System.out::println);
                }
                case "3" -> {
                    System.out.print("Mã cần xóa: ");
                    System.out.println(service.delete(sc.nextLine().trim()) ? "=> Đã xóa" : "=> Không tìm thấy");
                }
                case "0" -> service.saveToFile(); // 2. ghi khi kết thúc
                default -> System.out.println("Không hợp lệ");
            }
        } while (!choice.equals("0"));
    }
}
