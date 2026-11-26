package bai2.exception;


/**
 * Custom exception: phát sinh khi lương âm.
 *
 * TODO (DEMO Bài 2):
 *   - Kế thừa Exception (checked)
 *   - Constructor nhận salary, gọi super("Lương không hợp lệ: ...")
 */
public class InvalidSalaryException extends Exception {
    public InvalidSalaryException(double salary){
        super("Lương không hợp lệ"+salary);
    }
}