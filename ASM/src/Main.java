import exception.DuplicateIdException;
import model.Copy;
import model.CopyStatus;
import model.Document;
import service.LibraryService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        Scanner sc = new Scanner(System.in);
        service.loadFromFile(); // Tự động nạp dữ liệu khi mở chương trình

        while (true) {
            System.out.println("\n===== QUẢN LÝ THƯ VIỆN - GIAI ĐOẠN 1 =====");
            System.out.println("1. Thêm tài liệu");
            System.out.println("2. Sửa tài liệu");
            System.out.println("3. Xóa tài liệu");
            System.out.println("4. Xem toàn bộ tài liệu & bản sao");
            System.out.println("5. Xem bản sao theo từng tài liệu");
            System.out.println("6. Thêm bản sao cho tài liệu");
            System.out.println("7. Cập nhật trạng thái bản sao");
            System.out.println("8. Xóa bản sao");
            System.out.println("9. Lưu dữ liệu ra file");
            System.out.println("0. Lưu và Thoát");
            System.out.print("Chọn chức năng: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    String id = inputNonEmpty(sc, "Nhập mã tài liệu: ");
                    String title = inputNonEmpty(sc, "Nhập tên tài liệu: ");
                    String author = inputNonEmpty(sc, "Nhập tác giả: ");
                    try {
                        service.addDocument(new Document(id, title, author));
                        System.out.println("Thêm tài liệu thành công!");
                    } catch (DuplicateIdException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 2:
                    String editId = inputNonEmpty(sc, "Nhập mã tài liệu cần sửa: ");
                    if (service.getDocumentById(editId) == null) {
                        System.out.println("Không tìm thấy mã tài liệu!");
                        break;
                    }
                    String newTitle = inputNonEmpty(sc, "Tên mới: ");
                    String newAuthor = inputNonEmpty(sc, "Tác giả mới: ");
                    service.updateDocument(editId, newTitle, newAuthor);
                    System.out.println("Cập nhật thành công!");
                    break;
                case 3:
                    String delId = inputNonEmpty(sc, "Nhập mã tài liệu cần xóa: ");
                    System.out.println(service.deleteDocument(delId)
                            ? "Xóa thành công!" : "Không tìm thấy mã tài liệu!");
                    break;
                case 4:
                    service.displayAllDocuments();
                    break;
                case 5:
                    String viewDocId = inputNonEmpty(sc, "Nhập mã tài liệu cần xem bản sao: ");
                    service.displayCopiesByDocument(viewDocId);
                    break;
                case 6:
                    String targetDocId = inputNonEmpty(sc, "Nhập mã tài liệu cần thêm bản sao: ");
                    if (service.getDocumentById(targetDocId) == null) {
                        System.out.println("Không tìm thấy tài liệu có mã: " + targetDocId);
                        break;
                    }
                    String copyId = inputNonEmpty(sc, "Nhập mã bản sao: ");
                    CopyStatus status = chooseStatus(sc);
                    try {
                        service.addCopyToDocument(targetDocId, new Copy(copyId, status));
                        System.out.println("Thêm bản sao thành công!");
                    } catch (DuplicateIdException | IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 7:
                    String dId = inputNonEmpty(sc, "Nhập mã tài liệu: ");
                    String cId = inputNonEmpty(sc, "Nhập mã bản sao: ");
                    CopyStatus newStatus = chooseStatus(sc);
                    System.out.println(service.updateCopyStatus(dId, cId, newStatus)
                            ? "Cập nhật trạng thái thành công!" : "Không tìm thấy tài liệu hoặc bản sao!");
                    break;
                case 8:
                    String docDelCopy = inputNonEmpty(sc, "Nhập mã tài liệu: ");
                    String copyDel = inputNonEmpty(sc, "Nhập mã bản sao cần xóa: ");
                    System.out.println(service.deleteCopy(docDelCopy, copyDel)
                            ? "Xóa bản sao thành công!" : "Không tìm thấy dữ liệu!");
                    break;
                case 9:
                    service.saveToFile();
                    break;
                case 0:
                    service.saveToFile();
                    System.out.println("Đã thoát chương trình.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    // Hàm ép nhập chuỗi không được để trống
    private static String inputNonEmpty(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Dữ liệu không được để trống, vui lòng nhập lại!");
        }
    }

    private static CopyStatus chooseStatus(Scanner sc) {
        while (true) {
            System.out.print("Chọn trạng thái (1: Còn tốt | 2: Hư hỏng | 3: Mất): ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": return CopyStatus.GOOD;
                case "2": return CopyStatus.DAMAGED;
                case "3": return CopyStatus.LOST;
                default: System.out.println("Chỉ được chọn 1, 2 hoặc 3!");
            }
        }
    }
}