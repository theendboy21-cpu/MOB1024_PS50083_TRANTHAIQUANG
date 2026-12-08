# MOB1024 – Lab 6: Kết nối CSDL với JDBC (bản DEMO trên lớp)

> Đây là **khung project** để code trực tiếp cùng nhau trên lớp.
> Đã có sẵn: driver `lib/mssql-jdbc-12.6.3.jre11.jar` (đã khai báo trong `.classpath`), script `sql/Lab6.sql`, URL / USER / PASSWORD trong `DBConnect`, `DBConnect.main()` để test kết nối, entity `Student` và `Tree`, `Main` (chỉ gọi repository và in kết quả).
> **Chưa có:** thân `getConnection()` và toàn bộ code JDBC trong `StudentRepository`, `TreeRepository`. Tìm các chỗ `TODO (DEMO Bài x)` để code.
> Project biên dịch và chạy được ngay: các method chưa code sẽ in "chưa cài đặt" và trả về giá trị rỗng.

## Bắt đầu
```bash
git clone https://github.com/huytv2222/MOB1024_Lab6.git
```
- Clone vào thư mục **không dấu, không khoảng trắng** (vd `D:\Java2\MOB1024_Lab6`) – đường dẫn có dấu tiếng Việt dễ gây lỗi `No suitable driver found`.
- **Eclipse:** *File → Import → Existing Projects into Workspace* → chọn thư mục vừa clone.
- **IntelliJ:** *Open* thư mục → *Project Structure → Libraries → + → Java* → chọn `lib/mssql-jdbc-12.6.3.jre11.jar`; đánh dấu `src` là *Sources Root*.
- **VS Code** (Extension Pack for Java): mở thư mục, `lib/` được tự nhận trong *Referenced Libraries*.
- Cần JDK 17 trở lên.

## Cấu trúc project
```
MOB1024_Lab6/
├── lib/mssql-jdbc-12.6.3.jre11.jar      driver SQL Server (có sẵn)
├── sql/Lab6.sql                          tạo database lab06_jdbc, bảng student, tree + dữ liệu mẫu
└── src/
    ├── connect/DBConnect.java            TODO Bài 1: getConnection()
    ├── entity/Student.java, Tree.java     có sẵn – Bài 2: ánh xạ bảng → class
    ├── repository/StudentRepository.java TODO Bài 3: mapRow, getAll, getById, insert, update, delete
    │                                     TODO Bài 5: findByGpaGreaterThan (sửa code AI)
    ├── repository/TreeRepository.java    TODO Bài 4: làm y hệt cho bảng tree · Bài 5: countByLevel
    └── main/Main.java                    có sẵn – không có câu SQL nào
```

---

## Bài 1 – Tạo CSDL & kết nối (4đ)
1. Mở SSMS → *File → Open* → `sql/Lab6.sql` → *Execute* (F5). Xem dữ liệu bảng `student`, `tree`.
2. Bật đăng nhập `sa` (nếu chưa):
   - Chuột phải server → *Properties → Security* → **SQL Server and Windows Authentication mode**.
   - *Security → Logins → sa* → đặt mật khẩu, tab *Status* → *Login: Enabled*.
   - *SQL Server Configuration Manager → SQL Server Network Configuration → Protocols → TCP/IP* → **Enabled**, restart SQL Server.
3. Sửa `PASSWORD` trong `DBConnect` cho đúng máy. Chạy `DBConnect.main()` **trước khi code** → `Kết nối thất bại: (Bài 1 – ... chưa cài đặt)`.
4. Code 1 dòng: `return DriverManager.getConnection(URL, USER, PASSWORD);` → chạy lại → `Kết nối thành công tới: lab06_jdbc`.
5. **Cố tình làm hỏng** để nhận mặt lỗi:

| Làm hỏng | Thông báo lỗi |
|---|---|
| Sai mật khẩu | `Login failed for user 'sa'` |
| Sai tên database | `Cannot open database "..."` |
| Gỡ jar khỏi Build Path | `No suitable driver found` |
| Tắt TCP/IP / sai cổng | `The TCP/IP connection to the host localhost, port 1433 has failed` |

> Câu hỏi: *Vì sao không cần `Class.forName(...)`?* (JDBC 4.0 tự nạp driver) · *Vì sao URL, user, password chỉ nằm trong DBConnect?* (đổi máy chỉ sửa 1 chỗ)

## Bài 2 – Ánh xạ bảng → class (2đ)
`Student.java`, `Tree.java` có sẵn – đặt cạnh lệnh `CREATE TABLE` trong `sql/Lab6.sql`:

| Cột | Thuộc tính | Lưu ý |
|---|---|---|
| `student_id INT IDENTITY` | `int studentId` | DB tự sinh → constructor **không id** dùng khi thêm mới |
| `student_name NVARCHAR(100) NOT NULL` | `String studentName` | |
| `gender NVARCHAR(10) NULL` | `String gender` | String vốn chứa được null |
| `gpa FLOAT NULL` | `Double gpa` | **wrapper** vì cột cho phép NULL |
| `parent_id INT NULL` (tree) | `Integer parentId` | NULL = node gốc |

> Câu hỏi: *Đổi `Double gpa` thành `double gpa` thì sinh viên chưa có điểm hiện ra sao?* (0.0, sai nghĩa)

## Bài 3 – StudentRepository + Main (2đ)
Khuôn chung cho mọi method (có ở đầu file `StudentRepository.java`):
```java
String sql = "... ? ...";                                  // ① dữ liệu người dùng nhập -> dấu ?
try (Connection conn = DBConnect.getConnection();          // ② mở kết nối
     PreparedStatement ps = conn.prepareStatement(sql)) {  // ③ chuẩn bị câu lệnh
    ps.setXxx(1, ...);                                     // ④ dấu ? đếm từ 1
    // ⑤ SELECT -> executeQuery() -> ResultSet | INSERT/UPDATE/DELETE -> executeUpdate() -> int
} catch (SQLException e) {                                 // ⑥ try-with-resources tự đóng rs -> ps -> conn
    System.out.println("Lỗi: " + e.getMessage());
}
```
1. Chạy `Main` **trước khi code** → toàn "chưa cài đặt", "(Không có dữ liệu)".
2. `mapRow()` → `getAll()`. Chạy → 5 sinh viên.
3. `insert()`: `RETURN_GENERATED_KEYS` lấy id mới; `setNull` khi gpa null. Chạy → Main thử GPA = 5 → **CHECK constraint** chặn, lỗi được `catch`, chương trình vẫn chạy tiếp.
4. `getById()`, `update()`, `delete()`. `delete(9999)` trả về `false` vì `executeUpdate()` = 0 chứ **không ném lỗi**.
5. Mở SSMS `SELECT * FROM student` sau mỗi lần chạy để thấy dữ liệu thật sự đổi.

> Câu hỏi: *Vì sao Main không có câu SQL nào?* · *Dấu `?` đếm từ 0 hay 1?* · *Quên `WHERE` trong DELETE thì sao?* · *Không đóng Connection thì sao?*

## Bài 4 – TreeRepository (1đ)
1. Tự làm dựa vào StudentRepository (chỉ đổi tên bảng, tên cột).
2. Cột `parent_id` có NULL: đọc bằng `getObject("parent_id", Integer.class)`, ghi bằng `setObject(2, parentId, Types.INTEGER)`.
3. Code `getChildren()` → Main in cây đệ quy:
```
└─ University
    └─ Faculty of IT
        └─ Computer Science
            └─ Class CS01
```

## Bài 5 – AI sinh SQL + JDBC rồi tối ưu (1đ)
1. Prompt: *"Viết câu SQL Server và code JDBC (PreparedStatement + ResultSet) ánh xạ sang class Student(studentId, studentName, gender, gpa) cho yêu cầu: tìm tất cả sinh viên có GPA > 3.0"* (và *"đếm số node theo level"* cho bảng tree).
2. So code AI với mẫu "code AI thường đưa ra" trong comment của `findByGpaGreaterThan`, tìm lỗi: nối chuỗi (SQL Injection), không đóng tài nguyên, `SELECT *`, `getDouble` với cột NULL, không bắt `SQLException`.
3. Sửa và code `findByGpaGreaterThan()`, `countByLevel()`. Chạy Main kiểm tra.
