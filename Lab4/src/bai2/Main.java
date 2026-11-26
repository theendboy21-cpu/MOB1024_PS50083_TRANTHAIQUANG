package bai2;

import bai2.exception.DuplicateEmployeeException;
import bai2.exception.InvalidSalaryException;
import bai2.model.Employee;
import bai2.service.EmployeeService;

import java.util.Scanner;

public class Main {
    @SuppressWarnings("resource") // không đóng Scanner(System.in): đóng nó sẽ đóng luôn System.in
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EmployeeService service = new EmployeeService();

        while (true) {
            System.out.println("\n===== QUẢN LÝ NHÂN VIÊN =====");
            System.out.println("1. Thêm nhân viên");
            System.out.println("2. Tìm nhân viên theo mã");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Tạm biệt!");
                break;
            }
            switch (choice) {
                case "1" -> {
                    try {
                        // TODO (DEMO Bài 2): sau khi add() có "throws", dòng service.add(...) sẽ báo
                        // lỗi biên dịch
                        // -> bọc try-catch, bắt RIÊNG từng loại để thông báo cụ thể:
                        // DuplicateEmployeeException -> "[Trùng mã] ..."
                        // InvalidSalaryException -> "[Lương sai] ..."
                        // NumberFormatException -> "Lương phải là số!"
                        System.out.print("Mã NV: ");
                        String id = sc.nextLine().trim();
                        System.out.print("Tên NV: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Lương: ");
                        double salary = Double.parseDouble(sc.nextLine().trim());

                        service.add(new Employee(id, name, salary));
                        System.out.println("=> Thêm thành công!");

                    } catch (DuplicateEmployeeException e) {
                        System.out.println("[Trùng mã] " + e.getMessage());
                    } catch (InvalidSalaryException e) {
                        System.out.println("[Lương sai] " + e.getMessage());
                    }

                }
                case "2" -> {
                    System.out.print("Nhập mã cần tìm: ");
                    Employee e = service.findById(sc.nextLine().trim());
                    if (e == null) {
                        System.out.println("=> Không tìm thấy nhân viên");
                    } else {
                        e.inThongTin();
                    }
                }
                default -> System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }
}