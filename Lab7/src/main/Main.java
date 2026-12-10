package main;

import service.EmployeeService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        EmployeeService service = new EmployeeService();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n========= QUẢN LÝ NHÂN VIÊN (JDBC) =========");
            System.out.println("1. Xem danh sách");
            System.out.println("2. Thêm nhân viên (ID tự tăng)");
            System.out.println("3. Cập nhật nhân viên theo id");
            System.out.println("4. Xóa nhân viên theo id");
            System.out.println("5. Tìm nhân viên theo mã (Bài 4)");
            System.out.println("6. Tìm theo tên (mở rộng)");
            System.out.println("7. Tìm theo khoảng lương - Stored Procedure (mở rộng)");
            System.out.println("8. Tăng lương nhiều người - Transaction (mở rộng)");
            System.out.println("9. Chèn nhân viên vào ID chỉ định (mở rộng)");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            String c = sc.nextLine().trim();

            try {
                switch (c) {
                    case "1" -> service.showAll();
                    case "2" -> service.add();
                    case "3" -> service.update();
                    case "4" -> service.delete();
                    case "5" -> service.findById();
                    case "6" -> service.searchByName();
                    case "7" -> service.findBySalaryRange();
                    case "8" -> service.raise();
                    case "9" -> service.addWithId();
                    case "0" -> {
                        System.out.println("Tạm biệt!");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ");
                }
            } catch (NumberFormatException e) {
                System.out.println("=> Dữ liệu số không hợp lệ!");
            } catch (IllegalArgumentException e) {
                System.out.println("=> Lỗi dữ liệu: " + e.getMessage());
            }
        }
    }
}