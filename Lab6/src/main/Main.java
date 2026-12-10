package main;

import entity.Student;
import entity.Tree;
import repository.StudentRepository;
import repository.TreeRepository;

import java.util.List;

/** Main chỉ gọi Repository và hiển thị kết quả - KHÔNG chứa câu SQL nào. */
public class Main {

    public static void main(String[] args) {
        demoStudent();
        demoTree();
    }

    private static void demoStudent() {
        StudentRepository repo = new StudentRepository();

        System.out.println("========== STUDENT: DANH SÁCH BAN ĐẦU ==========");
        printStudents(repo.getAll());

        System.out.println("\n>> Thêm sinh viên mới");
        Student s = new Student("Đỗ Thu Hà", "Nữ", 3.45);
        int newId = repo.insert(s);
        System.out.println(newId > 0 ? "Thêm thành công, id = " + newId : "Thêm thất bại");

        System.out.println("\n>> Thêm sinh viên GPA = 5 (vi phạm CHECK)");
        repo.insert(new Student("Sai GPA", "Nam", 5.0));

        System.out.println("\n>> Cập nhật sinh viên id = " + newId);
        s.setStudentName("Đỗ Thu Hà (đã sửa)");
        s.setGpa(3.75);
        System.out.println(repo.update(s) ? "Cập nhật thành công" : "Cập nhật thất bại");
        System.out.println("Sau khi sửa: " + repo.getById(newId));

        System.out.println("\n>> Bài 5: Sinh viên có GPA > 3.0");
        printStudents(repo.findByGpaGreaterThan(3.0));

        System.out.println("\n>> Xóa sinh viên id = " + newId);
        System.out.println(repo.delete(newId) ? "Xóa thành công" : "Xóa thất bại");
        System.out.println(">> Xóa sinh viên id = 9999 (không tồn tại)");
        System.out.println(repo.delete(9999) ? "Xóa thành công" : "Không có dòng nào bị xóa");

        System.out.println("\n========== STUDENT: DANH SÁCH SAU CÙNG ==========");
        printStudents(repo.getAll());
    }

    private static void demoTree() {
        TreeRepository repo = new TreeRepository();

        System.out.println("\n\n========== TREE: DANH SÁCH NODE ==========");
        repo.getAll().forEach(System.out::println);

        System.out.println("\n>> Cây thư mục (in đệ quy từ gốc):");
        for (Tree root : repo.getAll()) {
            if (root.getParentId() == null) {
                printTree(repo, root, 0);
            }
        }

        System.out.println("\n>> Thêm node 'Class SE03' vào Software Engineering (id 5)");
        Tree t = new Tree("Class SE03", 5, 4);
        int id = repo.insert(t);
        t.setNodeId(id);
        System.out.println("Node mới id = " + id);
        t.setNodeName("Class SE03 - K20");
        System.out.println(repo.update(t) ? "Đổi tên thành công: " + repo.getById(id) : "Đổi tên thất bại");
        System.out.println(repo.delete(id) ? "Đã xóa node " + id : "Xóa thất bại");

        System.out.println("\n>> Bài 5: Số node theo level");
        repo.countByLevel().forEach((level, count) -> System.out.println("   Level " + level + ": " + count + " node"));
    }

    private static void printTree(TreeRepository repo, Tree node, int depth) {
        System.out.println("   " + "    ".repeat(depth) + "└─ " + node.getNodeName());
        for (Tree child : repo.getChildren(node.getNodeId())) {
            printTree(repo, child, depth + 1);
        }
    }

    private static void printStudents(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("(Không có dữ liệu)");
        }
        list.forEach(System.out::println);
    }
}
