package service;

import entity.Employee;
import repository.EmployeeRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class EmployeeService {

    private final EmployeeRepository repo = new EmployeeRepository();
    private final Scanner sc = new Scanner(System.in);

    public void showAll() {
        print(repo.getAll());
    }

    public void add() {
        String name = ask("Tên: ");
        double salary = askDouble("Lương: ");
        if (name.isEmpty() || salary < 0) {
            System.out.println("=> Tên không được rỗng và lương phải >= 0");
            return;
        }
        int id = repo.insert(new Employee(name, salary));
        System.out.println(id > 0 ? "=> Thêm thành công, id mới = " + id : "=> Thêm thất bại");
        showAll();
    }

    public void addWithId() {
        int id = askInt("Id muốn chèn: ");
        if (id <= 0) {
            System.out.println("=> ID phải lớn hơn 0!");
            return;
        }
        if (repo.findById(id) != null) {
            System.out.println("=> ID = " + id + " đã tồn tại, không thể chèn đè!");
            return;
        }
        String name = ask("Tên: ");
        double salary = askDouble("Lương: ");
        if (name.isEmpty() || salary < 0) {
            System.out.println("=> Tên không được rỗng và lương phải >= 0");
            return;
        }
        boolean ok = repo.insertWithId(new Employee(id, name, salary));
        System.out.println(ok ? "=> Chèn thành công, id = " + id : "=> Chèn thất bại");
        showAll();
    }

    public void update() {
        int id = askInt("Id cần sửa: ");
        Employee e = repo.findById(id);
        if (e == null) {
            System.out.println("=> Không tồn tại nhân viên id = " + id);
            return;
        }
        System.out.println("Hiện tại: " + e);
        String name = ask("Tên mới (Enter để giữ nguyên): ");
        String salary = ask("Lương mới (Enter để giữ nguyên): ");
        if (!name.isEmpty()) {
            e.setName(name);
        }
        if (!salary.isEmpty()) {
            e.setSalary(Double.parseDouble(salary));
        }
        System.out.println(repo.update(e) ? "=> Cập nhật thành công" : "=> Cập nhật thất bại");
        showAll();
    }

    public void delete() {
        int id = askInt("Id cần xóa: ");
        System.out.println(repo.delete(id) ? "=> Xóa thành công" : "=> Không có nhân viên id = " + id);
        showAll();
    }

    public void findById() {
        int id = askInt("Nhập mã nhân viên: ");
        Employee e = repo.findById(id);
        if (e != null) {
            System.out.println("=> Tìm kiếm THÀNH CÔNG:");
            System.out.println("   " + e);
        } else {
            System.out.println("=> Tìm kiếm THẤT BẠI: không có nhân viên mã " + id);
        }
    }

    public void searchByName() {
        String keyword = ask("Từ khóa tên: ");
        print(repo.searchByName(keyword));
    }

    public void findBySalaryRange() {
        double min = askDouble("Lương từ: ");
        double max = askDouble("Lương đến: ");
        print(repo.findBySalaryRange(min, max));
    }

    public void raise() {
        String[] parts = ask("Danh sách id (cách nhau dấu phẩy): ").split(",");
        List<Integer> ids = Arrays.stream(parts)
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
        double percent = askDouble("Tăng bao nhiêu %: ");
        System.out.println(
                repo.raiseSalaries(ids, percent) ? "=> Đã tăng lương (commit)" : "=> Không thay đổi gì (rollback)");
        showAll();
    }

    private void print(List<Employee> list) {
        if (list.isEmpty()) {
            System.out.println("(Không có dữ liệu)");
            return;
        }
        System.out.println("ID   | Tên                    |          Lương");
        list.forEach(System.out::println);
    }

    private String ask(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }

    private int askInt(String msg) {
        return Integer.parseInt(ask(msg));
    }

    private double askDouble(String msg) {
        return Double.parseDouble(ask(msg));
    }
}