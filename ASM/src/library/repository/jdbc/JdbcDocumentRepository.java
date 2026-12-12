package library.repository.jdbc;

import library.exception.DataAccessException;
import library.model.BulkStatusCondition;
import library.model.CopyStatus;
import library.model.Document;
import library.model.DocumentCopy;
import library.model.Page;
import library.model.SearchCriteria;
import library.model.SortOption;
import library.repository.DocumentRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * GIAI ĐOẠN 2: lưu dữ liệu trong SQL Server bằng JDBC.
 *
 * Sinh viên hoàn thiện các method có đánh dấu "TODO GĐ2" (Eclipse: Window ›
 * Show View › Tasks để xem hết).
 * Yêu cầu kỹ thuật của đề:
 * - Kết nối bằng JDBC, 100% câu lệnh dùng PreparedStatement (tham số ?)
 * - Áp dụng JOIN khi truy vấn (đọc tài liệu kèm bản sao)
 * - Dùng Transaction khi thao tác nhiều bản sao (setAutoCommit(false) →
 * commit() / rollback())
 * - Mọi SQLException bọc lại thành DataAccessException để tầng trên xử lý
 *
 * Gợi ý mẫu một method:
 * 
 * <pre>
 *   String sql = "SELECT ... WHERE id = ?";
 *   try (Connection conn = DBConnect.getConnection();
 *        PreparedStatement ps = conn.prepareStatement(sql)) {
 *       ps.setString(1, id);
 *       try (ResultSet rs = ps.executeQuery()) { ... }
 *   } catch (SQLException e) {
 *       throw new DataAccessException("Lỗi ...", e);
 *   }
 * </pre>
 * 
 * Tham khảo cách làm cùng chức năng trên bộ nhớ trong FileDocumentRepository
 * (Giai đoạn 1).
 */
public class JdbcDocumentRepository implements DocumentRepository {

    public JdbcDocumentRepository() {
        // thử kết nối ngay khi khởi tạo để báo lỗi sớm (sai user/password, chưa chạy
        // script SQL...)
        try (Connection ignored = DBConnect.getConnection()) {
            // kết nối OK
        } catch (SQLException e) {
            throw new DataAccessException("Không kết nối được CSDL library_db", e);
        }
    }

    @Override
    public String getName() {
        return "SQL Server - library_db";
    }

    // Hàm tiện ích gom kết quả LEFT JOIN thành danh sách Document kèm DocumentCopy
    private List<Document> mapDocumentsWithCopies(ResultSet rs) throws SQLException {
        Map<String, Document> map = new LinkedHashMap<>();
        while (rs.next()) {
            String docId = rs.getString("doc_id");
            Document doc = map.computeIfAbsent(docId, id -> {
                try {
                    return new Document(
                            id,
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"));
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });

            String copyId = rs.getString("copy_id");
            if (copyId != null) {
                CopyStatus status = CopyStatus.valueOf(rs.getString("status"));
                doc.getCopies().add(new DocumentCopy(copyId, docId, status));
            }
        }
        return new ArrayList<>(map.values());
    }
    // ===================== TÀI LIỆU =====================

    /**
     * Toàn bộ tài liệu, mỗi tài liệu kèm danh sách bản sao.
     * Gợi ý: 1 câu SELECT ... FROM DOCUMENT d LEFT JOIN DOCUMENT_COPY c ON
     * c.document_id = d.id ORDER BY d.id, c.id
     * (LEFT JOIN để tài liệu chưa có bản sao vẫn hiện). Kết quả JOIN lặp tài liệu
     * (mỗi bản sao 1 dòng)
     * → gom lại bằng Map<String, Document> (LinkedHashMap để giữ thứ tự).
     */
    @Override
    public List<Document> findAll() {
        String sql = """
                SELECT d.id AS doc_id, d.title, d.author, d.category,
                       c.id AS copy_id, c.status
                FROM DOCUMENT d
                LEFT JOIN DOCUMENT_COPY c ON c.document_id = d.id
                ORDER BY d.id ASC, c.id ASC
                """;
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return mapDocumentsWithCopies(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách tài liệu", e);
        }
    }

    /** Gợi ý: dùng lại câu JOIN của findAll() thêm "WHERE d.id = ?". */
    @Override
    public Optional<Document> findById(String id) {
        String sql = """
                SELECT d.id AS doc_id, d.title, d.author, d.category,
                       c.id AS copy_id, c.status
                FROM DOCUMENT d
                LEFT JOIN DOCUMENT_COPY c ON c.document_id = d.id
                WHERE d.id = ?
                ORDER BY c.id ASC
                """;
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<Document> list = mapDocumentsWithCopies(rs);
                return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm tài liệu " + id, e);
        }
    }

    @Override
    public boolean existsDocument(String id) {
        String sql = "SELECT 1 FROM DOCUMENT WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra tồn tại tài liệu " + id, e);
        }
    }

    @Override
    public void insertDocument(Document document) {
        String sql = "INSERT INTO DOCUMENT (id, title, author, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, document.getId());
            ps.setString(2, document.getTitle());
            ps.setString(3, document.getAuthor());
            ps.setString(4, document.getCategory());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm tài liệu " + document.getId(), e);
        }
    }

    /** Trả về false nếu không có dòng nào được cập nhật (mã không tồn tại). */
    @Override
    public boolean updateDocument(Document document) {
        String sql = "UPDATE DOCUMENT SET title = ?, author = ?, category = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, document.getTitle());
            ps.setString(2, document.getAuthor());
            ps.setString(3, document.getCategory());
            ps.setString(4, document.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật tài liệu " + document.getId(), e);
        }
    }

    /**
     * Xóa tài liệu và toàn bộ bản sao.
     * Lưu ý khóa ngoại: phải xóa DOCUMENT_COPY trước rồi mới xóa DOCUMENT, và làm 2
     * lệnh trong CÙNG 1 transaction.
     */
    @Override
    public boolean deleteDocument(String id) {
        String deleteCopiesSql = "DELETE FROM DOCUMENT_COPY WHERE document_id = ?";
        String deleteDocSql = "DELETE FROM DOCUMENT WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCopies = conn.prepareStatement(deleteCopiesSql);
                    PreparedStatement psDoc = conn.prepareStatement(deleteDocSql)) {
                psCopies.setString(1, id);
                psCopies.executeUpdate();

                psDoc.setString(1, id);
                int rows = psDoc.executeUpdate();

                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa tài liệu " + id, e);
        }
    }

    // ===================== BẢN SAO =====================

    @Override
    public boolean existsCopy(String copyId) {
        String sql = "SELECT 1 FROM DOCUMENT_COPY WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra bản sao " + copyId, e);
        }
    }

    @Override
    public Optional<DocumentCopy> findCopyById(String copyId) {
        String sql = "SELECT id, document_id, status FROM DOCUMENT_COPY WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new DocumentCopy(
                            rs.getString("id"),
                            rs.getString("document_id"),
                            CopyStatus.valueOf(rs.getString("status"))));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm bản sao " + copyId, e);
        }
    }

    @Override
    public void insertCopy(DocumentCopy copy) {
        String sql = "INSERT INTO DOCUMENT_COPY (id, document_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copy.getId());
            ps.setString(2, copy.getDocumentId());
            ps.setString(3, copy.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm bản sao " + copy.getId(), e);
        }
    }

    @Override
    public boolean updateCopyStatus(String copyId, CopyStatus status) {
        String sql = "UPDATE DOCUMENT_COPY SET status = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, copyId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật trạng thái bản sao " + copyId, e);
        }
    }

    @Override
    public boolean deleteCopy(String copyId) {
        String sql = "DELETE FROM DOCUMENT_COPY WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copyId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa bản sao " + copyId, e);
        }
    }

    // ===================== NÂNG CAO =====================

    /**
     * Tìm kiếm nhiều tiêu chí + sắp xếp + phân trang (page bắt đầu từ 1).
     * Gợi ý:
     * B1. Ghép WHERE động: bắt đầu " WHERE 1 = 1", tiêu chí nào có
     * (criteria.hasTitle()...) thì thêm
     * " AND d.title LIKE ?" và lưu giá trị "%từ khóa%" vào một List<Object> params.
     * Tiêu chí trạng thái: AND EXISTS (SELECT 1 FROM DOCUMENT_COPY x WHERE
     * x.document_id = d.id AND x.status = ?)
     * B2. SELECT COUNT(*) với cùng WHERE → tổng số tài liệu (để tính số trang).
     * B3. Lấy 1 trang: ORDER BY sort.getOrderBySql() OFFSET ? ROWS FETCH NEXT ?
     * ROWS ONLY,
     * OFFSET = (page - 1) * size. Nhớ LEFT JOIN để lấy bản sao của các tài liệu
     * trong trang.
     * B4. return new Page<>(items, page, size, total);
     * Tên cột ORDER BY không truyền được bằng dấu ?, nên chỉ dùng chuỗi lấy từ enum
     * SortOption (chống SQL Injection).
     */
    @Override
    public Page<Document> search(SearchCriteria criteria, SortOption sort, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (criteria.hasTitle()) {
            where.append(" AND d.title LIKE ?");
            params.add("%" + criteria.title().trim() + "%");
        }
        if (criteria.hasAuthor()) {
            where.append(" AND d.author LIKE ?");
            params.add("%" + criteria.author().trim() + "%");
        }
        if (criteria.hasCategory()) {
            where.append(" AND d.category LIKE ?");
            params.add("%" + criteria.category().trim() + "%");
        }
        if (criteria.hasStatus()) {
            where.append(" AND EXISTS (SELECT 1 FROM DOCUMENT_COPY x WHERE x.document_id = d.id AND x.status = ?)");
            params.add(criteria.status().name());
        }

        String countSql = "SELECT COUNT(*) FROM DOCUMENT d" + where;
        String pageSql = """
                SELECT sub.id AS doc_id, sub.title, sub.author, sub.category,
                       c.id AS copy_id, c.status
                FROM (
                    SELECT d.id, d.title, d.author, d.category
                    FROM DOCUMENT d
                """ + where + """
                ORDER BY\s""" + sort.getOrderBySql() + """
                    OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                ) sub
                LEFT JOIN DOCUMENT_COPY c ON c.document_id = sub.id
                ORDER BY\s""" + sort.getOrderBySql().replace("d.", "sub.") + ", c.id ASC";

        try (Connection conn = DBConnect.getConnection()) {
            long total = 0;
            try (PreparedStatement psCount = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) {
                    psCount.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = psCount.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }

            if (total == 0) {
                return new Page<>(List.of(), page, size, 0);
            }

            try (PreparedStatement psPage = conn.prepareStatement(pageSql)) {
                int idx = 1;
                for (Object param : params) {
                    psPage.setObject(idx++, param);
                }
                psPage.setInt(idx++, (page - 1) * size);
                psPage.setInt(idx, size);

                try (ResultSet rs = psPage.executeQuery()) {
                    List<Document> items = mapDocumentsWithCopies(rs);
                    return new Page<>(items, page, size, total);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm tài liệu", e);
        }
    }

    /**
     * Thêm nhiều bản sao: thành công TẤT CẢ hoặc KHÔNG thêm bản nào.
     * Gợi ý: setAutoCommit(false) → addBatch() từng bản → executeBatch() →
     * commit(); lỗi thì rollback().
     */
    @Override
    public void insertCopies(List<DocumentCopy> copies) {
        if (copies == null || copies.isEmpty())
            return;
        String sql = "INSERT INTO DOCUMENT_COPY (id, document_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (DocumentCopy c : copies) {
                    ps.setString(1, c.getId());
                    ps.setString(2, c.getDocumentId());
                    ps.setString(3, c.getStatus().name());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm hàng loạt bản sao (đã rollback)", e);
        }
    }

    /**
     * Đổi trạng thái theo danh sách mã. Có 1 mã không tồn tại thì rollback, KHÔNG
     * đổi bản nào.
     * Gợi ý: executeBatch() trả về int[] số dòng bị ảnh hưởng của từng lệnh; phần
     * tử nào = 0 là mã không tồn tại.
     */
    @Override
    public int updateCopyStatusByIds(List<String> copyIds, CopyStatus status) {
        String sql = "UPDATE DOCUMENT_COPY SET status = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String id : copyIds) {
                    ps.setString(1, status.name());
                    ps.setString(2, id);
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                for (int i = 0; i < results.length; i++) {
                    if (results[i] == 0) {
                        conn.rollback();
                        throw new DataAccessException(
                                "Bản sao '" + copyIds.get(i) + "' không tồn tại - đã hủy toàn bộ cập nhật");
                    }
                }
                conn.commit();
                return copyIds.size();
            } catch (SQLException | DataAccessException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật hàng loạt bản sao", e);
        }
    }

    /**
     * Đổi trạng thái mọi bản sao thỏa điều kiện (mã tài liệu / thể loại / trạng
     * thái hiện tại).
     * Gợi ý SQL Server: UPDATE c SET c.status = ? FROM DOCUMENT_COPY c JOIN
     * DOCUMENT d ON d.id = c.document_id WHERE 1 = 1 ...
     * rồi ghép thêm điều kiện giống search(). Chạy trong transaction, trả về số
     * dòng đã cập nhật.
     */
    @Override
    public int updateCopyStatusByCondition(BulkStatusCondition condition) {
        StringBuilder sql = new StringBuilder("""
                UPDATE c
                SET c.status = ?
                FROM DOCUMENT_COPY c
                JOIN DOCUMENT d ON d.id = c.document_id
                WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();
        params.add(condition.toStatus().name());

        if (condition.hasDocumentId()) {
            sql.append(" AND d.id = ?");
            params.add(condition.documentId().trim().toUpperCase());
        }
        if (condition.hasCategory()) {
            sql.append(" AND d.category = ?");
            params.add(condition.category().trim());
        }
        if (condition.fromStatus() != null) {
            sql.append(" AND c.status = ?");
            params.add(condition.fromStatus().name());
        }

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                int updated = ps.executeUpdate();
                conn.commit();
                return updated;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật bản sao theo điều kiện", e);
        }
    }
}
