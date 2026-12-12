package library.service;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Tầng nghiệp vụ: kiểm tra dữ liệu, kiểm tra trùng mã, rồi mới gọi Repository.
 * Không biết (và không cần biết) dữ liệu đang được lưu ở file hay CSDL.
 */
public class LibraryService {

    private final DocumentRepository repository;

    public LibraryService(DocumentRepository repository) {
        this.repository = repository;
    }

    public DocumentRepository getRepository() {
        return repository;
    }

    // ===================== TÀI LIỆU =====================

    public List<Document> getAllDocuments() {
        return repository.findAll();
    }

    public Document getDocument(String id) throws NotFoundException {
        return repository.findById(normalizeId(id))
                .orElseThrow(() -> new NotFoundException("tài liệu", id));
    }

    public void addDocument(Document d) throws DuplicateIdException {
        d.setId(normalizeId(d.getId()));
        validate(d);
        if (repository.existsDocument(d.getId())) {
            throw new DuplicateIdException("Tài liệu", d.getId());
        }
        repository.insertDocument(d);
    }

    public void updateDocument(Document d) throws NotFoundException {
        d.setId(normalizeId(d.getId()));
        validate(d);
        if (!repository.updateDocument(d)) {
            throw new NotFoundException("tài liệu", d.getId());
        }
    }

    public void deleteDocument(String id) throws NotFoundException {
        if (!repository.deleteDocument(normalizeId(id))) {
            throw new NotFoundException("tài liệu", id);
        }
    }

    // ===================== BẢN SAO =====================

    public List<DocumentCopy> getCopies(String documentId) throws NotFoundException {
        return getDocument(documentId).getCopies();
    }

    public void addCopy(String documentId, String copyId, CopyStatus status)
            throws NotFoundException, DuplicateIdException {
        String docId = normalizeId(documentId);
        String cId = normalizeId(copyId);
        if (!repository.existsDocument(docId)) {
            throw new NotFoundException("tài liệu", docId);
        }
        if (repository.existsCopy(cId)) {
            throw new DuplicateIdException("Bản sao", cId);
        }
        repository.insertCopy(new DocumentCopy(cId, docId, status));
    }

    /**
     * GIAI ĐOẠN 2 – Thêm nhiều bản sao cùng lúc, mã tự sinh dạng TL001-C04, TL001-C05...
     * Trả về danh sách mã đã tạo.
     */
    public List<String> addCopies(String documentId, int quantity, CopyStatus status) throws NotFoundException {
        if (quantity < 1 || quantity > 100) {
            throw new IllegalArgumentException("Số lượng phải từ 1 đến 100");
        }
        Document doc = getDocument(documentId);
        String docId = doc.getId();

        List<DocumentCopy> newCopies = new ArrayList<>();
        List<String> createdIds = new ArrayList<>();
        int index = 1;

        while (newCopies.size() < quantity) {
            String candidateId = String.format("%s-C%02d", docId, index++);
            if (!repository.existsCopy(candidateId)) {
                newCopies.add(new DocumentCopy(candidateId, docId, status));
                createdIds.add(candidateId);
            }
        }
        repository.insertCopies(newCopies);
        return createdIds;
    }

    public void updateCopyStatus(String copyId, CopyStatus status) throws NotFoundException {
        if (!repository.updateCopyStatus(normalizeId(copyId), status)) {
            throw new NotFoundException("bản sao", copyId);
        }
    }

    public void deleteCopy(String copyId) throws NotFoundException {
        if (!repository.deleteCopy(normalizeId(copyId))) {
            throw new NotFoundException("bản sao", copyId);
        }
    }

    /**
     * GIAI ĐOẠN 2 – Đổi trạng thái nhiều bản sao theo danh sách mã.
     */
    public int updateCopyStatusByIds(List<String> copyIds, CopyStatus status) {
        if (copyIds == null) {
            throw new IllegalArgumentException("Danh sách mã bản sao không được rỗng");
        }
        List<String> normalized = copyIds.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(LibraryService::normalizeId)
                .distinct()
                .toList();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Cần nhập ít nhất 1 mã bản sao hợp lệ");
        }
        return repository.updateCopyStatusByIds(normalized, status);
    }

    /** GIAI ĐOẠN 2 – Đổi trạng thái mọi bản sao thỏa điều kiện. */
    public int updateCopyStatusByCondition(BulkStatusCondition condition) {
        return repository.updateCopyStatusByCondition(condition);
    }

    // ===================== TÌM KIẾM / PHÂN TRANG =====================

    public Page<Document> search(SearchCriteria criteria, SortOption sort, int page, int size) {
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("Số trang và kích thước trang phải >= 1");
        }
        return repository.search(criteria, sort, page, size);
    }

    // ===================== THỐNG KÊ (Stream API + Lambda) =====================

    public Statistics statistics() {
        return Statistics.of(repository.findAll());
    }

    // ===================== CHUYỂN DỮ LIỆU GIỮA 2 NGUỒN =====================

    /**
     * GIAI ĐOẠN 2 – Chép toàn bộ tài liệu + bản sao từ nguồn khác (vd file của Giai đoạn 1) vào repository hiện tại.
     * Tài liệu/bản sao đã tồn tại (trùng mã) sẽ được bỏ qua.
     *
     * @return mảng {số tài liệu đã thêm, số bản sao đã thêm}
     */
    public int[] importFrom(DocumentRepository source) {
        List<Document> sourceDocs = source.findAll();
        int addedDocs = 0;
        List<DocumentCopy> copiesToInsert = new ArrayList<>();

        for (Document srcDoc : sourceDocs) {
            String docId = normalizeId(srcDoc.getId());
            if (!repository.existsDocument(docId)) {
                Document cleanDoc = new Document(docId, srcDoc.getTitle(), srcDoc.getAuthor(), srcDoc.getCategory());
                repository.insertDocument(cleanDoc);
                addedDocs++;
            }
            for (DocumentCopy srcCopy : srcDoc.getCopies()) {
                String copyId = normalizeId(srcCopy.getId());
                if (!repository.existsCopy(copyId)) {
                    copiesToInsert.add(new DocumentCopy(copyId, docId, srcCopy.getStatus()));
                }
            }
        }
        if (!copiesToInsert.isEmpty()) {
            repository.insertCopies(copiesToInsert);
        }
        return new int[]{addedDocs, copiesToInsert.size()};
    }

    // ===================== KIỂM TRA DỮ LIỆU =====================

    private static String normalizeId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã không được để trống");
        }
        String result = id.trim().toUpperCase();
        if (!result.matches("[A-Z0-9_-]{1,30}")) {
            throw new IllegalArgumentException("Mã chỉ gồm chữ không dấu, số, '-' hoặc '_' (tối đa 30 ký tự)");
        }
        return result;
    }

    private static void validate(Document d) {
        if (d.getId().length() > 20) {
            throw new IllegalArgumentException("Mã tài liệu tối đa 20 ký tự");
        }
        requireText(d.getTitle(), "Tên tài liệu", 200);
        requireText(d.getAuthor(), "Tác giả", 100);
        requireText(d.getCategory(), "Thể loại", 100);
        d.setTitle(d.getTitle().trim());
        d.setAuthor(d.getAuthor().trim());
        d.setCategory(d.getCategory().trim());
    }

    private static void requireText(String value, String field, int max) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " không được để trống");
        }
        if (value.trim().length() > max) {
            throw new IllegalArgumentException(field + " tối đa " + max + " ký tự");
        }
    }
}