package Lab5.bai4.io;

import Lab5.model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SafeFileReader {

    @SuppressWarnings("unchecked")
    public static List<Student> readBinary(String path) {
        List<Student> list = new ArrayList<>();
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("[!] File không tồn tại: " + path);
            return list;
        }
        if (file.length() == 0) {
            System.out.println("[!] File rỗng: " + path);
            return list;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();

            if (obj instanceof List<?>) {
                list = (List<Student>) obj;
            } else {
                System.out.println("[!] Dữ liệu bên trong không phải là danh sách (List).");
            }

        } catch (StreamCorruptedException e) {
            System.out.println("[!] Sai định dạng (không phải file đối tượng Java): " + e.getMessage());
        } catch (EOFException e) {
            System.out.println("[!] File bị cắt cụt / thiếu dữ liệu: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("[!] Không tìm thấy định nghĩa lớp Student tương thích: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[!] Lỗi đọc/ghi hệ thống khi mở file nhị phân: " + e.getMessage());
        }

        return list;
    }

    public static List<Student> readText(String path) {
        List<Student> list = new ArrayList<>();
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("[!] File không tồn tại: " + path);
            return list;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] parts = line.split(",");
                    if (parts.length < 3) {
                        throw new IllegalArgumentException("Thiếu cột dữ liệu (cần đủ id,name,gpa)");
                    }

                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    double gpa = Double.parseDouble(parts[2].trim());

                    list.add(new Student(id, name, gpa));

                } catch (NumberFormatException e) {
                    System.out.println(
                            "[!] Bỏ qua dòng " + lineNumber + ": GPA không phải là số hợp lệ ('" + line + "')");
                } catch (IllegalArgumentException e) {
                    System.out.println("[!] Bỏ qua dòng " + lineNumber + ": " + e.getMessage() + " ('" + line + "')");
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("[!] Không tìm thấy file: " + path);
        } catch (IOException e) {
            System.out.println("[!] Lỗi đọc file văn bản: " + e.getMessage());
        }

        return list;
    }
}