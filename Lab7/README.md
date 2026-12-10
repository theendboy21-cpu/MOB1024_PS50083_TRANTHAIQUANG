# MOB1024 – Lab 7: JDBC nâng cao (bản DEMO trên lớp)

> Đây là **khung project** để code trực tiếp cùng nhau trên lớp.
> Đã có sẵn: driver `lib/mssql-jdbc-12.6.3.jre11.jar` (đã khai báo trong `.classpath`), script `sql/`, `DBConnect` (làm xong ở Lab 6, dùng lại nguyên), entity `Employee`, `Main` (menu 8 chức năng, chỉ gọi repository).
> **Chưa có:** toàn bộ code JDBC trong `EmployeeRepository`. Tìm các chỗ `TODO (DEMO Bài x)` / `TODO (DEMO Mở rộng – menu x)` để code.
> Project biên dịch và chạy được ngay: menu chạy bình thường, các method chưa code in "chưa cài đặt" và trả về giá trị rỗng.

## Bắt đầu
```bash
git clone https://github.com/huytv2222/MOB1024_Lab7.git
```
- Clone vào thư mục **không dấu, không khoảng trắng** (vd `D:\Java2\MOB1024_Lab7`) – đường dẫn có dấu tiếng Việt dễ gây lỗi `No suitable driver found`.
- **Eclipse:** *File → Import → Existing Projects into Workspace* → chọn thư mục vừa clone.
- **IntelliJ:** *Open* thư mục → *Project Structure → Libraries → + → Java* → chọn `lib/mssql-jdbc-12.6.3.jre11.jar`; đánh dấu `src` là *Sources Root*.
- **VS Code** (Extension Pack for Java): mở thư mục, `lib/` được tự nhận trong *Referenced Libraries*.
- Cần JDK 17 trở lên.

## Cấu trúc project
```
MOB1024_Lab7/
├── lib/mssql-jdbc-12.6.3.jre11.jar       driver SQL Server (có sẵn)
├── sql/Lab7.sql                           tạo bảng employee + 5 dòng mẫu (trong DB lab06_jdbc)
├── sql/Lab7_mo_rong.sql                   stored procedure cho menu 7 (chạy sau Lab7.sql)
└── src/
    ├── connect/DBConnect.java             có sẵn – dùng lại từ Lab 6
    ├── entity/Employee.java               có sẵn – Bài 2
    ├── repository/EmployeeRepository.java TODO Bài 3: mapRow, getAll, insert, update, delete
    │                                      TODO Bài 4: findById
    │                                      TODO Mở rộng: searchByName, findBySalaryRange, raiseSalaries
    └── main/Main.java                     có sẵn – menu, không có câu SQL nào
```

---

## Bài 1 + 2 – Kết nối & Entity (4đ)
1. Mở SSMS, chạy `sql/Lab7.sql` (F5), rồi `sql/Lab7_mo_rong.sql` nếu làm phần mở rộng. Lab 7 dùng **chung database** `lab06_jdbc` với Lab 6, chỉ thêm bảng `employee(id INT IDENTITY PK, name NVARCHAR(100), salary FLOAT)`.
2. Sửa `PASSWORD` trong `DBConnect` cho đúng máy, chạy `DBConnect.main()` → *Kết nối thành công*.
   (Cách bật tài khoản `sa`, TCP/IP và các lỗi kết nối: xem README của Lab 6.)
3. `Employee.java`: 3 constructor – rỗng / **không id** (thêm mới, id do IDENTITY sinh) / đủ (đọc từ DB).
4. Chạy `Main` **trước khi code** → menu chạy được nhưng mọi chức năng báo "chưa cài đặt".

## Bài 3 – CRUD trong EmployeeRepository (3đ)
| Method | SQL | Thực thi |
|---|---|---|
| `getAll()` | `SELECT id, name, salary FROM employee ORDER BY id` | `Statement` thường + `executeQuery()` (câu không có tham số) |
| `insert(e)` | `INSERT INTO employee (name, salary) VALUES (?, ?)` | `executeUpdate()` + `getGeneratedKeys()` lấy id mới |
| `update(e)` | `UPDATE employee SET name = ?, salary = ? WHERE id = ?` | `executeUpdate() > 0` |
| `delete(id)` | `DELETE FROM employee WHERE id = ?` | `executeUpdate() > 0` |

1. `mapRow()` → `getAll()`. Chạy menu 1 → 5 nhân viên.
2. `insert()`: in thử `rows` để thấy `executeUpdate()` trả về **1** (số dòng), không phải bảng. Chạy menu 2 → id mới = 6.
3. `update()`, `delete()`: cùng một khuôn, chỉ khác câu SQL. Chạy menu 4 với id = 99 → không có exception, `executeUpdate()` = 0 → "Không có nhân viên id = 99".
4. Mở SSMS `SELECT * FROM employee` sau mỗi thao tác.

> Câu hỏi: *SELECT khác INSERT/UPDATE/DELETE ở chỗ nào?* · *Vì sao phải kiểm tra giá trị trả về của `executeUpdate()`?* · *Xóa id 5 rồi thêm mới, id mới là 5 hay số khác?* (IDENTITY không dùng lại số cũ)

## Bài 4 – Tìm theo mã (1đ)
1. `findById()`: `if (rs.next())` (tối đa 1 dòng) thay vì `while`; không thấy → `null`.
2. Chạy menu 5 với id có và không có. Chạy menu 3 (Cập nhật) để thấy Main dùng `findById` báo "Không tồn tại" **trước** khi gọi `update`.

## Phần mở rộng (điểm cộng khi vấn đáp)
| Menu | Method | Điểm nhấn |
|---|---|---|
| 6 | `searchByName` | `%` ghép vào **giá trị** của `setString`, không ghép vào câu SQL |
| 7 | `findBySalaryRange` | `CallableStatement` + `registerOutParameter`; OUTPUT chỉ đọc được **sau** khi đọc hết ResultSet |
| 8 | `raiseSalaries` | `setAutoCommit(false)` → `addBatch` → `executeBatch` → `commit` / `rollback`. Nhập `1,2` → commit; nhập `1,99` → rollback, id 1 **không** được tăng. Thử bỏ `setAutoCommit(false)` → id 1 bị tăng dù id 99 lỗi |

## Bài 5 – Nhờ AI chấm điểm (2đ)
Gửi `EmployeeRepository.java` + `Main.java` vừa code với prompt:
> *"Chấm điểm (thang 10) và nhận xét code JDBC sau theo: dùng PreparedStatement, xử lý SQLException, đóng tài nguyên, tách tầng Repository, kiểm tra kết quả executeUpdate. Đề xuất cải thiện."*

Đối chiếu góp ý của AI: try-with-resources, kiểm tra `> 0`, không nối chuỗi SQL, không SQL trong Main, transaction cho thao tác nhiều bước.
