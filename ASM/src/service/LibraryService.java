package service;

import exception.DuplicateIdException;
import model.Copy;
import model.CopyStatus;
import model.Document;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class LibraryService {

    private Map<String, Document> documentMap = new LinkedHashMap<>();
    private final String FILE_PATH = "library_data.dat";

    // Hàm hỗ trợ chuẩn hóa mã ID (viết hoa, xóa khoảng trắng thừa)
    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    // --- QUẢN LÝ TÀI LIỆU ---
    public void addDocument(Document doc) throws DuplicateIdException {
        String id = normalizeId(doc.getDocId());
        if (documentMap.containsKey(id)) {
            throw new DuplicateIdException("Lỗi: Mã tài liệu '" + id + "' đã tồn tại!");
        }
        documentMap.put(id, doc);
    }

    public Document getDocumentById(String docId) {
        return documentMap.get(normalizeId(docId));
    }

    public boolean updateDocument(String docId, String newTitle, String newAuthor) {
        Document doc = getDocumentById(docId);
        if (doc == null) return false;
        doc.setTitle(newTitle);
        doc.setAuthor(newAuthor);
        return true;
    }

    public boolean deleteDocument(String docId) {
        return documentMap.remove(normalizeId(docId)) != null;
    }

    public void displayAllDocuments() {
        if (documentMap.isEmpty()) {
            System.out.println("Danh sách tài liệu trống.");
            return;
        }
        for (Document doc : documentMap.values()) {
            System.out.println(doc);
            if (doc.getCopies().isEmpty()) {
                System.out.println("   (Chưa có bản sao nào)");
            } else {
                for (Copy copy : doc.getCopies()) {
                    System.out.println("   -> " + copy);
                }
            }
        }
    }

    // --- QUẢN LÝ BẢN SAO THEO TÀI LIỆU ---
    public void addCopyToDocument(String docId, Copy newCopy) throws DuplicateIdException {
        Document doc = getDocumentById(docId);
        if (doc == null) {
            throw new IllegalArgumentException("Không tìm thấy tài liệu có mã: " + docId);
        }

        for (Copy c : doc.getCopies()) {
            if (c.getCopyId().equalsIgnoreCase(newCopy.getCopyId().trim())) {
                throw new DuplicateIdException("Lỗi: Mã bản sao '" + newCopy.getCopyId() + "' đã tồn tại trong tài liệu này!");
            }
        }
        doc.getCopies().add(newCopy);
    }

    public void displayCopiesByDocument(String docId) {
        Document doc = getDocumentById(docId);
        if (doc == null) {
            System.out.println("Không tìm thấy tài liệu có mã: " + docId);
            return;
        }
        System.out.println(doc);
        if (doc.getCopies().isEmpty()) {
            System.out.println("   Tài liệu này chưa có bản sao nào.");
        } else {
            for (Copy c : doc.getCopies()) {
                System.out.println("   -> " + c);
            }
        }
    }

    public boolean updateCopyStatus(String docId, String copyId, CopyStatus newStatus) {
        Document doc = getDocumentById(docId);
        if (doc != null) {
            for (Copy c : doc.getCopies()) {
                if (c.getCopyId().equalsIgnoreCase(copyId.trim())) {
                    c.setStatus(newStatus);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean deleteCopy(String docId, String copyId) {
        Document doc = getDocumentById(docId);
        if (doc != null) {
            return doc.getCopies().removeIf(c -> c.getCopyId().equalsIgnoreCase(copyId.trim()));
        }
        return false;
    }

    // --- LƯU VÀ ĐỌC DỮ LIỆU TỪ FILE ---
    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(documentMap);
            System.out.println("Lưu dữ liệu thành công vào file " + FILE_PATH);
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu file: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("Chưa có file dữ liệu cũ. Khởi tạo danh sách mới.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            documentMap = (Map<String, Document>) ois.readObject();
            System.out.println("Đọc dữ liệu thành công từ file " + FILE_PATH);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Lỗi khi đọc file: " + e.getMessage());
        }
    }
}