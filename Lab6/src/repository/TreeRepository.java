package repository;

import entity.Tree;

import connect.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bài 4 – Repository cho bảng dbo.tree.
 * Bảng: tree(node_id INT IDENTITY PK, node_name NVARCHAR(100) NOT NULL, parent_id INT NULL, level INT NOT NULL)
 */
public class TreeRepository {

    private Tree mapRow(ResultSet rs) throws SQLException {
        return new Tree(
                rs.getInt("node_id"),
                rs.getString("node_name"),
                rs.getObject("parent_id", Integer.class), // Lấy Integer để giữ nguyên giá trị null từ DB
                rs.getInt("level")
        );
    }

    public List<Tree> getAll() {
        List<Tree> list = new ArrayList<>();
        String sql = "SELECT node_id, node_name, parent_id, level FROM dbo.tree ORDER BY level, parent_id, node_id";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tree getById(int id) {
        String sql = "SELECT node_id, node_name, parent_id, level FROM dbo.tree WHERE node_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Tree> getChildren(int parentId) {
        List<Tree> list = new ArrayList<>();
        String sql = "SELECT node_id, node_name, parent_id, level FROM dbo.tree WHERE parent_id = ? ORDER BY node_id";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int insert(Tree t) {
        String sql = "INSERT INTO dbo.tree (node_name, parent_id, level) VALUES (?, ?, ?)";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, t.getNodeName());
            // Xử lý an toàn khi parentId là null (node gốc) hoặc có giá trị Integer
            ps.setObject(2, t.getParentId(), Types.INTEGER);
            ps.setInt(3, t.getLevel());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean update(Tree t) {
        String sql = "UPDATE dbo.tree SET node_name = ?, parent_id = ?, level = ? WHERE node_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getNodeName());
            ps.setObject(2, t.getParentId(), Types.INTEGER);
            ps.setInt(3, t.getLevel());
            ps.setInt(4, t.getNodeId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM dbo.tree WHERE node_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Map<Integer, Integer> countByLevel() {
        Map<Integer, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT level, COUNT(*) AS total FROM dbo.tree GROUP BY level ORDER BY level";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getInt("level"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}