/* =========================================================
   LAB 7 - PHẦN MỞ RỘNG (chạy SAU file sql/Lab7.sql)
   Stored procedure dùng cho demo CallableStatement
   ========================================================= */
USE lab06_jdbc;
GO

CREATE OR ALTER PROCEDURE dbo.sp_employee_by_salary_range
    @min_salary FLOAT,
    @max_salary FLOAT,
    @total INT OUTPUT          -- tham số OUTPUT: trả số lượng tìm được về cho Java
AS
BEGIN
    SET NOCOUNT ON;

    SELECT id, name, salary
    FROM employee
    WHERE salary BETWEEN @min_salary AND @max_salary
    ORDER BY salary DESC;

    SELECT @total = COUNT(*)
    FROM employee
    WHERE salary BETWEEN @min_salary AND @max_salary;
END
GO
