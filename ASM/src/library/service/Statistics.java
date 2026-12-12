package library.service;

import library.model.CopyStatus;
import library.model.Document;
import library.model.DocumentCopy;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * GIAI ĐOẠN 2 – Kết quả thống kê, tính bằng Stream API + Lambda trên danh sách đã truy vấn.
 * Các thành phần của record đã có sẵn; sinh viên hoàn thiện of() và percentByStatus().
 *
 * @param totalDocuments      tổng số tài liệu
 * @param totalCopies         tổng số bản sao
 * @param copiesByStatus      số bản sao theo từng trạng thái (trạng thái nào chưa có thì ghi 0)
 * @param documentsByCategory số tài liệu theo thể loại (sắp xếp theo tên thể loại)
 * @param topGoodCopies       top 3 tài liệu có nhiều bản sao "Còn tốt" nhất
 * @param needMoreCopies      tài liệu không còn bản sao "Còn tốt" nào (cần bổ sung)
 * @param topAuthors          top 3 tác giả có nhiều tài liệu nhất
 */
public record Statistics(
        long totalDocuments,
        long totalCopies,
        Map<CopyStatus, Long> copiesByStatus,
        Map<String, Long> documentsByCategory,
        List<Document> topGoodCopies,
        List<Document> needMoreCopies,
        Map<String, Long> topAuthors) {

    /**
     * Gợi ý các thao tác Stream:
     *   - tổng bản sao:     docs.stream().mapToLong(d -> d.getCopies().size()).sum()
     *   - theo trạng thái:  flatMap(d -> d.getCopies().stream()) + Collectors.groupingBy(..., Collectors.counting())
     *   - theo thể loại:    groupingBy(Document::getCategory, TreeMap::new, counting())
     *   - top 3:            sorted(Comparator...reversed()).limit(3)
     *   - cần bổ sung:      filter(d -> d.countCopies(CopyStatus.GOOD) == 0)
     */
    public static Statistics of(List<Document> docs) {
        long totalDocuments = docs.size();
        long totalCopies = docs.stream()
                .mapToLong(d -> d.getCopies().size())
                .sum();

        // Đếm theo trạng thái, đảm bảo đủ 3 trạng thái kể cả khi = 0
        Map<CopyStatus, Long> rawByStatus = docs.stream()
                .flatMap(d -> d.getCopies().stream())
                .collect(Collectors.groupingBy(DocumentCopy::getStatus, Collectors.counting()));

        Map<CopyStatus, Long> copiesByStatus = new LinkedHashMap<>();
        for (CopyStatus s : CopyStatus.values()) {
            copiesByStatus.put(s, rawByStatus.getOrDefault(s, 0L));
        }

        // Số tài liệu theo thể loại (TreeMap tự động sắp xếp A -> Z)
        Map<String, Long> documentsByCategory = docs.stream()
                .collect(Collectors.groupingBy(Document::getCategory, TreeMap::new, Collectors.counting()));

        // Top 3 tài liệu có nhiều bản sao GOOD nhất
        List<Document> topGoodCopies = docs.stream()
                .filter(d -> d.countCopies(CopyStatus.GOOD) > 0)
                .sorted(Comparator.comparingLong((Document d) -> d.countCopies(CopyStatus.GOOD)).reversed()
                        .thenComparing(Document::getId))
                .limit(3)
                .toList();

        // Tài liệu không còn bản sao GOOD nào
        List<Document> needMoreCopies = docs.stream()
                .filter(d -> d.countCopies(CopyStatus.GOOD) == 0)
                .toList();

        // Top 3 tác giả có nhiều tài liệu nhất
        Map<String, Long> topAuthors = docs.stream()
                .collect(Collectors.groupingBy(Document::getAuthor, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        return new Statistics(
                totalDocuments,
                totalCopies,
                copiesByStatus,
                documentsByCategory,
                topGoodCopies,
                needMoreCopies,
                topAuthors
        );
    }

    /** Tỉ lệ % bản sao theo trạng thái (totalCopies = 0 thì 0%). */
    public Map<CopyStatus, Double> percentByStatus() {
        return copiesByStatus.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> totalCopies == 0 ? 0.0 : (e.getValue() * 100.0) / totalCopies,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /** Hàm tiện ích nhỏ để in nhanh 1 map (minh họa Function làm tham số). */
    public static <K, V> String format(Map<K, V> map, Function<K, String> keyLabel) {
        return map.entrySet().stream()
                .map(e -> keyLabel.apply(e.getKey()) + ": " + e.getValue())
                .collect(Collectors.joining(" | "));
    }
}
