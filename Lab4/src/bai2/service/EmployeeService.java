package bai2.service;

import bai2.exception.DuplicateEmployeeException;
import bai2.exception.InvalidSalaryException;
import bai2.model.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeService {

    private final List<Employee> employees = new ArrayList<>();

    /**
     * Thêm nhân viên.
     *
     * TODO (DEMO Bài 2):
     * - Khai báo: throws DuplicateEmployeeException, InvalidSalaryException
     * - Trùng mã (findById != null) -> throw new DuplicateEmployeeException(...)
     * - Lương < 0 -> throw new InvalidSalaryException(...)
     */
    public void add(Employee e) throws DuplicateEmployeeException, InvalidSalaryException {
        // TODO: kiểm tra và throw custom exception
        if (findById(e.getId()) != null) {
            throw new DuplicateEmployeeException("Mã nhân viên " + e.getId() + " đã tồn tại");
        }
        if (e.getSalary() <0) {
            throw new InvalidSalaryException(e.getSalary());
        }
        employees.add(e);
    }

    /** Trả về null nếu không tìm thấy. */
    public Employee findById(String id) {
        for (Employee e : employees) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }
}