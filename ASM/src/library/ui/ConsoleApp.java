package library.ui;

import library.exception.DataAccessException;
import library.exception.DuplicateIdException;
import library.exception.NotFoundException;
import library.model.BulkStatusCondition;
import library.model.CopyStatus;
import library.model.Document;
import library.model.DocumentCopy;
import library.model.Page;
import library.model.SearchCriteria;
import library.model.SortOption;
import library.repository.DocumentRepository;
import library.service.LibraryService;
import library.service.Statistics;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Giao diện menu console. Chỉ gọi LibraryService, không đụng tới file/SQL. */
public class ConsoleApp {

    private static final int PAGE_SIZE = 5;

    private final LibraryService service;
    private final Input in;
    private final DocumentRepository importSource; // nguồn file để chuyển sang DB (null nếu đang ở chế độ file)

    public ConsoleApp(LibraryService service, Input in, DocumentRepository importSource) {
        this.service = service;
        this.in = in;
        this.importSource = importSource;
    }

    public void run() {
        while (true) {
            System.out.println("\n╔════════════════════════════════════════════════╗");
            System.out.println("║        QUẢN LÝ TÀI LIỆU THƯ VIỆN               ║");
            System.out.println("╚════════════════════════════════════════════════╝");
            System.out.println(" Nguồn dữ liệu: " + service.getRepository().getName());
            System.out.println(" 1. Xem danh sách tài liệu (phân trang)");
            System.out.println(" 2. Thêm tài liệu");
            System.out.println(" 3. Sửa tài liệu");
            System.out.println(" 4. Xóa tài liệu");
            System.out.println(" 5. Quản lý bản sao của một tài liệu");
            System.out.println(" 6. Tìm kiếm nâng cao (nhiều tiêu chí + sắp xếp + phân trang)");
            System.out.println(" 7. Cập nhật trạng thái nhiều bản sao cùng lúc");
            System.out.println(" 8. Thống kê");
            if (importSource != null) {
                System.out.println(" 9. Nhập dữ liệu từ file (Giai đoạn 1) vào CSDL");
            }
            System.out.println(" 0. Thoát");
            String choice = in.text("Chọn: ");
            try {
                switch (choice) {
                    case "1" -> browse(SearchCriteria.none(), SortOption.ID_ASC);
                    case "2" -> addDocument();
                    case "3" -> updateDocument();
                    case "4" -> deleteDocument();
                    case "5" -> manageCopies();
                    case "6" -> advancedSearch();
                    case "7" -> bulkUpdate();
                    case "8" -> showStatistics();
                    case "9" -> importFromFile();
                    case "0" -> {
                        System.out.println("Tạm biệt!");
                        return;
                    }
                    default -> System.out.println("! Lựa chọn không hợp lệ");
                }
            } catch (DuplicateIdException | NotFoundException e) {
                System.out.println("! " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("! Dữ liệu không hợp lệ: " + e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("! Lỗi dữ liệu: " + e.getMessage());
            } catch (UnsupportedOperationException e) {
                System.out.println("! Chức năng chưa làm – " + e.getMessage());
            }
        }
    }

    // ===================== TÀI LIỆU =====================

    /** Hiển thị kết quả theo từng trang: n = trang sau, p = trang trước, số = nhảy tới trang, Enter = quay lại. */
    private void browse(SearchCriteria criteria, SortOption sort) {
        int page = 1;
        while (true) {
            Page<Document> result = service.search(criteria, sort, page, PAGE_SIZE);
            if (page > result.totalPages()) { // vd: xóa bớt dữ liệu làm số trang giảm
                page = result.totalPages();
                continue;
            }
            printDocuments(result.items());
            System.out.printf("Trang %d/%d - Tổng %d tài liệu - Sắp xếp: %s%n",
                    result.page(), result.totalPages(), result.totalItems(), sort.getLabel());
            String cmd = in.text("[n] trang sau  [p] trang trước  [số] tới trang  [Enter] quay lại: ").toLowerCase();
            if (cmd.equals("n") && result.hasNext()) {
                page++;
            } else if (cmd.equals("p") && result.hasPrevious()) {
                page--;
            } else if (cmd.matches("\\d+")) {
                page = Math.max(1, Math.min(Integer.parseInt(cmd), result.totalPages()));
            } else if (cmd.isEmpty() || cmd.equals("0")) {
                return;
            } else {
                System.out.println("! Không có trang đó");
            }
        }
    }

    private void addDocument() throws DuplicateIdException {
        System.out.println("--- THÊM TÀI LIỆU ---");
        Document d = new Document(
                in.required("Mã tài liệu: "),
                in.required("Tên tài liệu: "),
                in.required("Tác giả: "),
                in.required("Thể loại: "));
        service.addDocument(d);
        System.out.println("✔ Đã thêm tài liệu " + d.getId());
    }

    private void updateDocument() throws NotFoundException {
        System.out.println("--- SỬA TÀI LIỆU ---");
        Document d = service.getDocument(in.required("Mã tài liệu cần sửa: "));
        System.out.println("Hiện tại: " + d);
        System.out.println("(Enter để giữ nguyên giá trị cũ)");
        String title = in.text("Tên mới: ");
        String author = in.text("Tác giả mới: ");
        String category = in.text("Thể loại mới: ");
        if (!title.isEmpty()) d.setTitle(title);
        if (!author.isEmpty()) d.setAuthor(author);
        if (!category.isEmpty()) d.setCategory(category);
        service.updateDocument(d);
        System.out.println("✔ Đã cập nhật: " + service.getDocument(d.getId()));
    }

    private void deleteDocument() throws NotFoundException {
        System.out.println("--- XÓA TÀI LIỆU ---");
        Document d = service.getDocument(in.required("Mã tài liệu cần xóa: "));
        System.out.println(d);
        if (in.confirm("Xóa tài liệu này và " + d.getCopies().size() + " bản sao của nó?")) {
            service.deleteDocument(d.getId());
            System.out.println("✔ Đã xóa");
        } else {
            System.out.println("Đã hủy");
        }
    }

    // ===================== BẢN SAO =====================

    private void manageCopies() throws NotFoundException {
        String docId = service.getDocument(in.required("Mã tài liệu: ")).getId();
        while (true) {
            Document d = service.getDocument(docId);
            System.out.println("\n--- BẢN SAO CỦA: " + d.getTitle() + " (" + d.getId() + ") ---");
            printCopies(d.getCopies());
            System.out.println(" 1. Thêm 1 bản sao   2. Thêm nhiều bản sao   3. Sửa trạng thái   4. Xóa bản sao   0. Quay lại");
            String c = in.text("Chọn: ");
            try {
                switch (c) {
                    case "1" -> {
                        String copyId = in.required("Mã bản sao (vd " + docId + "-C01): ");
                        CopyStatus status = in.status("Trạng thái", false);
                        service.addCopy(docId, copyId, status);
                        System.out.println("✔ Đã thêm bản sao " + copyId.toUpperCase());
                    }
                    case "2" -> { // GIAI ĐOẠN 2: cần hoàn thiện LibraryService.addCopies + repository.insertCopies
                        int qty = in.integer("Số lượng bản sao cần thêm: ", 1, 100);
                        CopyStatus status = in.status("Trạng thái", false);
                        System.out.println("✔ Đã thêm (transaction): " + service.addCopies(docId, qty, status));
                    }
                    case "3" -> {
                        String copyId = in.required("Mã bản sao: ");
                        checkCopyBelongs(d, copyId);
                        service.updateCopyStatus(copyId, in.status("Trạng thái mới", false));
                        System.out.println("✔ Đã cập nhật");
                    }
                    case "4" -> {
                        String copyId = in.required("Mã bản sao cần xóa: ");
                        checkCopyBelongs(d, copyId);
                        service.deleteCopy(copyId);
                        System.out.println("✔ Đã xóa");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("! Lựa chọn không hợp lệ");
                }
            } catch (DuplicateIdException | NotFoundException e) {
                System.out.println("! " + e.getMessage());
            } catch (IllegalArgumentException | DataAccessException e) {
                System.out.println("! " + e.getMessage());
            } catch (UnsupportedOperationException e) {
                System.out.println("! Chức năng chưa làm – " + e.getMessage());
            }
        }
    }

    /** Chỉ cho sửa/xóa bản sao thuộc đúng tài liệu đang chọn. */
    private void checkCopyBelongs(Document d, String copyId) throws NotFoundException {
        boolean belongs = d.getCopies().stream().anyMatch(c -> c.getId().equalsIgnoreCase(copyId.trim()));
        if (!belongs) {
            throw new NotFoundException("bản sao thuộc tài liệu " + d.getId(), copyId);
        }
    }

    // ===================== NÂNG CAO – GIAI ĐOẠN 2 =====================

    /**
     * Menu 6. Gợi ý:
     *   1. Nhập các tiêu chí: tên, tác giả, thể loại (Enter = bỏ qua) và trạng thái bản sao: in.status("...", true)
     *   2. In danh sách SortOption.values() cho người dùng chọn kiểu sắp xếp
     *   3. Gọi browse(new SearchCriteria(...), sort) – hàm browse đã có sẵn phần phân trang
     */
    private void advancedSearch() {
        System.out.println("--- TÌM KIẾM NÂNG CAO (Enter để bỏ qua tiêu chí) ---");
        String title = in.text("Tên tài liệu chứa: ");
        String author = in.text("Tác giả chứa: ");
        String category = in.text("Thể loại chứa: ");
        CopyStatus status = in.status("Có bản sao trạng thái", true);

        System.out.println("Sắp xếp theo:");
        SortOption[] options = SortOption.values();
        for (int i = 0; i < options.length; i++) {
            System.out.printf(" %d. %s%n", i + 1, options[i].getLabel());
        }
        int sortIdx = in.integer("Chọn kiểu sắp xếp: ", 1, options.length);
        SortOption sort = options[sortIdx - 1];

        SearchCriteria criteria = new SearchCriteria(title, author, category, status);
        browse(criteria, sort);
    }

    /**
     * Menu 7. Gợi ý: 2 lựa chọn con
     *   1. Theo danh sách mã: nhập "TL001-C01, TL001-C02", tách bằng split(","), chọn trạng thái mới
     *      → service.updateCopyStatusByIds(...)
     *   2. Theo điều kiện: mã tài liệu / thể loại / trạng thái hiện tại (Enter = bỏ qua) + trạng thái mới
     *      → new BulkStatusCondition(...), hỏi in.confirm(...) rồi service.updateCopyStatusByCondition(...)
     *   In ra số bản sao đã cập nhật.
     */
    private void bulkUpdate() {
        System.out.println("--- CẬP NHẬT TRẠNG THÁI NHIỀU BẢN SAO ---");
        System.out.println(" 1. Theo danh sách mã bản sao");
        System.out.println(" 2. Theo điều kiện lọc (mã tài liệu / thể loại / trạng thái cũ)");
        System.out.println(" 0. Quay lại");
        String choice = in.text("Chọn: ");
        switch (choice) {
            case "1" -> {
                String rawIds = in.required("Nhập danh sách mã (cách nhau bởi dấu phẩy, vd TL001-C01, TL001-C02): ");
                CopyStatus newStatus = in.status("Trạng thái mới", false);
                List<String> idList = Arrays.asList(rawIds.split(","));
                int count = service.updateCopyStatusByIds(idList, newStatus);
                System.out.println("✔ Đã cập nhật thành công " + count + " bản sao.");
            }
            case "2" -> {
                System.out.println("(Enter để bỏ qua tiêu chí không lọc)");
                String docId = in.text("Mã tài liệu: ");
                String category = in.text("Thể loại: ");
                CopyStatus fromStatus = in.status("Trạng thái hiện tại", true);
                CopyStatus toStatus = in.status("Trạng thái mới", false);

                BulkStatusCondition condition = new BulkStatusCondition(
                        docId.isEmpty() ? null : docId,
                        category.isEmpty() ? null : category,
                        fromStatus,
                        toStatus
                );
                if (in.confirm("Xác nhận cập nhật hàng loạt bản sao thỏa điều kiện?")) {
                    int count = service.updateCopyStatusByCondition(condition);
                    System.out.println("✔ Đã cập nhật " + count + " bản sao.");
                } else {
                    System.out.println("Đã hủy.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("! Lựa chọn không hợp lệ");
        }
    }

    /**
     * Menu 8. Gọi service.statistics() rồi in: tổng tài liệu, tổng bản sao, bản sao theo trạng thái (kèm %),
     * số tài liệu theo thể loại, top 3 tài liệu nhiều bản tốt, tài liệu cần bổ sung, top tác giả.
     */
    private void showStatistics() {
        Statistics st = service.statistics();
        Map<CopyStatus, Double> percents = st.percentByStatus();

        System.out.println("\n================ THỐNG KÊ THƯ VIỆN ================");
        System.out.printf("• Tổng số tài liệu: %d | Tổng số bản sao: %d%n", st.totalDocuments(), st.totalCopies());

        System.out.println("• Bản sao theo trạng thái:");
        st.copiesByStatus().forEach((status, count) ->
                System.out.printf("   - %-10s: %d bản (%.1f%%)%n", status.getLabel(), count, percents.get(status))
        );

        System.out.println("• Số tài liệu theo thể loại:");
        if (st.documentsByCategory().isEmpty()) {
            System.out.println("   (Chưa có dữ liệu)");
        } else {
            System.out.println("   " + Statistics.format(st.documentsByCategory(), k -> k));
        }

        System.out.println("• Top 3 tài liệu có nhiều bản sao 'Còn tốt' nhất:");
        if (st.topGoodCopies().isEmpty()) {
            System.out.println("   (Không có)");
        } else {
            st.topGoodCopies().forEach(d -> System.out.println("   - " + d));
        }

        System.out.println("• Tài liệu cần bổ sung (0 bản 'Còn tốt'):");
        if (st.needMoreCopies().isEmpty()) {
            System.out.println("   (Không có)");
        } else {
            st.needMoreCopies().forEach(d -> System.out.println("   - " + d));
        }

        System.out.println("• Top 3 tác giả nhiều tài liệu nhất:");
        if (st.topAuthors().isEmpty()) {
            System.out.println("   (Không có)");
        } else {
            System.out.println("   " + Statistics.format(st.topAuthors(), k -> k));
        }
        System.out.println("===================================================");
    }

    /**
     * Menu 9 (chỉ hiện khi chạy chế độ SQL Server). Chuyển dữ liệu file của Giai đoạn 1 vào CSDL:
     * in số tài liệu trong importSource, hỏi xác nhận, gọi service.importFrom(importSource) và in kết quả.
     */
    private void importFromFile() {
        if (importSource == null) {
            System.out.println("! Chức năng chỉ dùng khi chạy với CSDL");
            return;
        }
        List<Document> fileDocs = importSource.findAll();
        long totalFileCopies = fileDocs.stream().mapToLong(d -> d.getCopies().size()).sum();
        System.out.printf("Nguồn file (%s) hiện có: %d tài liệu và %d bản sao.%n",
                importSource.getName(), fileDocs.size(), totalFileCopies);

        if (fileDocs.isEmpty()) {
            System.out.println("! File nguồn đang trống, không có gì để nhập.");
            return;
        }
        if (in.confirm("Tiến hành nhập dữ liệu vào SQL Server (bỏ qua mã đã trùng)?")) {
            int[] res = service.importFrom(importSource);
            System.out.printf("✔ Hoàn tất! Đã thêm mới %d tài liệu và %d bản sao vào CSDL.%n", res[0], res[1]);
        } else {
            System.out.println("Đã hủy.");
        }
    }

    // ===================== IN DỮ LIỆU =====================

    private void printDocuments(List<Document> docs) {
        System.out.println("-".repeat(130));
        System.out.printf("%-7s | %-32s | %-20s | %-20s | %s%n", "Mã", "Tên tài liệu", "Tác giả", "Thể loại", "Bản sao");
        System.out.println("-".repeat(130));
        if (docs.isEmpty()) {
            System.out.println("(Không có tài liệu nào)");
        }
        docs.forEach(System.out::println);
        System.out.println("-".repeat(130));
    }

    private void printCopies(List<DocumentCopy> copies) {
        if (copies.isEmpty()) {
            System.out.println("(Chưa có bản sao)");
            return;
        }
        System.out.printf("%-12s | %-8s | %s%n", "Mã bản sao", "Tài liệu", "Trạng thái");
        copies.forEach(System.out::println);
    }
}
