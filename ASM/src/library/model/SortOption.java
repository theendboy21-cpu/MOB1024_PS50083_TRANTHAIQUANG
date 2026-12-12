package library.model;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Các kiểu sắp xếp tài liệu.
 * Mỗi lựa chọn có sẵn: (1) đoạn ORDER BY cho SQL, (2) Comparator cho xử lý
 * trong bộ nhớ.
 * Tên cột trong ORDER BY KHÔNG thể truyền bằng dấu ? của PreparedStatement,
 * nên chỉ cho phép chọn trong danh sách cố định này (an toàn, chống SQL
 * Injection).
 */
public enum SortOption {
    TITLE_ASC("Tên tài liệu A → Z", "d.title ASC, d.id ASC"),
    TITLE_DESC("Tên tài liệu Z → A", "d.title DESC, d.id ASC"),
    AUTHOR_ASC("Tác giả A → Z", "d.author ASC, d.title ASC, d.id ASC"),
    AUTHOR_DESC("Tác giả Z → A", "d.author DESC, d.title ASC, d.id ASC"),
    CATEGORY_ASC("Thể loại A → Z", "d.category ASC, d.title ASC, d.id ASC"),
    CATEGORY_DESC("Thể loại Z → A", "d.category DESC, d.title ASC, d.id ASC"),
    ID_ASC("Mã tài liệu", "d.id ASC");

    private static final Collator VI = Collator.getInstance(Locale.forLanguageTag("vi-VN"));

    private final String label;
    private final String orderBySql;

    SortOption(String label, String orderBySql) {
        this.label = label;
        this.orderBySql = orderBySql;
    }

    public String getLabel() {
        return label;
    }

    public String getOrderBySql() {
        return orderBySql;
    }

    public Comparator<Document> comparator() {
        Comparator<Document> byTitle = (a, b) -> VI.compare(a.getTitle(), b.getTitle());
        Comparator<Document> byAuthor = (a, b) -> VI.compare(a.getAuthor(), b.getAuthor());
        Comparator<Document> byCategory = (a, b) -> VI.compare(a.getCategory(), b.getCategory());
        Comparator<Document> byId = Comparator.comparing(Document::getId);
        return switch (this) {
            case TITLE_ASC -> byTitle.thenComparing(byId);
            case TITLE_DESC -> byTitle.reversed().thenComparing(byId);
            case AUTHOR_ASC -> byAuthor.thenComparing(byTitle).thenComparing(byId);
            case AUTHOR_DESC -> byAuthor.reversed().thenComparing(byTitle).thenComparing(byId);
            case CATEGORY_ASC -> byCategory.thenComparing(byTitle).thenComparing(byId);
            case CATEGORY_DESC -> byCategory.reversed().thenComparing(byTitle).thenComparing(byId);
            case ID_ASC -> byId;
        };
    }
}