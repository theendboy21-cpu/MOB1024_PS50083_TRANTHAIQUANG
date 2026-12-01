package Lab5.model;

/**
 * Model sinh viên – dùng chung cho các bài.
 *
 * TODO (DEMO Bài 2): muốn ghi bằng ObjectOutputStream thì class phải
 *   - implements Serializable   ("marker interface" – không có method nào cần cài đặt)
 *   - khai báo: private static final long serialVersionUID = 1L;
 *   Thử ghi TRƯỚC khi implements để SV thấy NotSerializableException.
 */
import java.io.Serializable;



public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private double gpa;

    public Student(String id, String name, double gpa) {
        this.id = id;
        this.name = name;
        this.gpa = gpa;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

  

    @Override
    public String toString() {
        return String.format("%-6s | %-20s | GPA: %.2f", id, name, gpa);
    }
}
