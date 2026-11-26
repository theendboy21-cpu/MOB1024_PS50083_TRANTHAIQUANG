package bai2.exception;
/**
 * Custom exception: phát sinh khi thêm nhân viên trùng mã.
 *
 * TODO (DEMO Bài 2):
 *   - Kế thừa Exception (checked) -> nơi gọi BẮT BUỘC try-catch hoặc throws tiếp
 *   - Constructor nhận id, gọi super("Mã nhân viên '" + id + "' đã tồn tại")
 */
public class DuplicateEmployeeException extends Exception {
    public DuplicateEmployeeException(String id){
        super("Mã nhân viên" + id + "đã tồn tại");
    }
}