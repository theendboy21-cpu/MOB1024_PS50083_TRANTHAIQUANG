package bai1.service;

import bai1.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentService {

    private final List<Student> students = new ArrayList<>();

    /**
     * Thêm sinh viên.
     *
     * TODO (DEMO Bài 1): kiểm tra dữ liệu, sai thì ném IllegalArgumentException
     * - id rỗng / null -> "Mã sinh viên không được để trống"
     * - name rỗng / null -> "Tên sinh viên không được để trống"
     * - gpa ngoài [0, 4] -> "GPA phải nằm trong khoảng 0 - 4"
     */
    public void add(Student s) throws IllegalArgumentException {
        // TODO: throw new IllegalArgumentException(...) khi dữ liệu sai
        if(s.getId() == null || s.getId().isBlank()){
            throw  new IllegalArgumentException("Mã sinh viên không được để trống");
        }
        if (s.getName() == null || s.getName().isBlank()) {
            throw  new IllegalArgumentException("Tên sinh viên không được để trống");
        }
        if (s.getGpa() <0 || s.getGpa() >4) {
            throw  new IllegalArgumentException("GPA phải nằm trong khoảng o - 4");
        }
        students.add(s);
    }

    public void showAll() {
        if (students.isEmpty()) {
            System.out.println("(Danh sách trống)");
            return;
        }
        for (Student s : students) {
            s.inThongTin();
        }
    }
}