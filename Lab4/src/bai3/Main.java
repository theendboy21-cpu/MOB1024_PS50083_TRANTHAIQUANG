package bai3;

import bai1.model.Student;
import bai2.model.Employee;
import bai3.service.GenericManager;

public class Main {
    public static void main(String[] args) {
        // TODO (DEMO Bài 3):
        //   1. Tạo GenericManager<Student> và GenericManager<Employee>  -> 1 class, 2 kiểu
        //   2. add dữ liệu mẫu ở trên vào từng manager
        //   3. In size() và display() của từng manager
        //   4. Student first = studentManager.get(0);   -> KHÔNG cần ép kiểu
        //   5. Thử studentManager.add(employees[0]);     -> LỖI BIÊN DỊCH (Generics bắt sai kiểu)
        Student[] students = {
                new Student("SV01", "Nguyễn Văn A", 8.5),
                new Student("SV02", "Trần Thị B", 7.8)
        };
        Employee[] employees = {
                new Employee("NV01", "Lê Văn C", 12000000),
                new Employee("NV02", "Phạm Thị D", 15000000)
        };
        GenericManager<Student> studentManager = new GenericManager<>();
        GenericManager<Employee> employeeManager = new GenericManager<>();
        for (Student s : students) {
            studentManager.add(s);
        }
        for (Employee e : employees) {
            employeeManager.add(e);
        }

        System.out.println("=== DANH SÁCH SINH VIÊN (Số lượng: " + studentManager.size() + ") ===");
        studentManager.display();

        System.out.println("=== DANH SÁCH NHÂN VIÊN (Số lượng: " + employeeManager.size() + ") ===");
        employeeManager.display();

        Student first = studentManager.get(0);
        System.out.println("Sinh viên đầu tiên: " + first);
    }
}