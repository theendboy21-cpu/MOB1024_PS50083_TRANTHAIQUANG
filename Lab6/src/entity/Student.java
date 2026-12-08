package entity;

/** Ánh xạ bảng dbo.student: mỗi cột -> 1 thuộc tính, mỗi dòng -> 1 đối tượng. */
public class Student {

    private int studentId;       // student_id INT IDENTITY (PK)
    private String studentName;  // student_name NVARCHAR(100) NOT NULL
    private String gender;       // gender NVARCHAR(10) NULL
    private Double gpa;          // gpa FLOAT NULL -> dùng Double (wrapper) để chứa được null

    public Student() {
    }

    /** Dùng khi THÊM MỚI: chưa có id vì id do CSDL tự sinh (IDENTITY). */
    public Student(String studentName, String gender, Double gpa) {
        this.studentName = studentName;
        this.gender = gender;
        this.gpa = gpa;
    }

    public Student(int studentId, String studentName, String gender, Double gpa) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.gender = gender;
        this.gpa = gpa;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Double getGpa() {
        return gpa;
    }

    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    @Override
    public String toString() {
        return String.format("%-3d | %-20s | %-4s | %s", studentId, studentName,
                gender == null ? "-" : gender, gpa == null ? "-" : String.format("%.2f", gpa));
    }
}
