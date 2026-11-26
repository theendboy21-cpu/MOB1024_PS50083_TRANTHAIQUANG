package bai1;

import bai1.model.Student;
import bai1.service.StudentService;

import java.util.Scanner;

public class Main {
    @SuppressWarnings("resource") // không đóng Scanner(System.in): đóng nó sẽ đóng luôn System.in
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentService service = new StudentService();

        while (true) {
            System.out.println("\n===== QUẢN LÝ SINH VIÊN =====");
            System.out.println("1. Thêm sinh viên");
            System.out.println("2. Hiển thị danh sách");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Tạm biệt!");
                break;
            }
            switch (choice) {
                case "1" -> {
                    // TODO (DEMO Bài 1): bọc phần nhập + add trong try-catch
                    // - catch NumberFormatException (nhập GPA là chữ) -> đặt TRƯỚC
                    // - catch IllegalArgumentException (service ném ra) -> đặt SAU
                    // Hỏi SV: vì sao thứ tự catch quan trọng?
                    try {

                    
                    System.out.print("Mã SV: ");
                    String id = sc.nextLine();
                    System.out.print("Tên SV: ");
                    String name = sc.nextLine();
                    System.out.print("GPA: ");
                    double gpa = Double.parseDouble(sc.nextLine().trim());

                    service.add(new Student(id.trim(), name.trim(), gpa));
                    System.out.println("=> Thêm thành công!");
                }
                    catch (IllegalArgumentException e){
                        System.out.println(e.getMessage());
                    }

                }
                case "2" -> service.showAll();
                default -> System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }
}