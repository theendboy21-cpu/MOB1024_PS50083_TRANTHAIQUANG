package entity;

/** Ánh xạ bảng dbo.tree (cấu trúc cây: mỗi node trỏ tới node cha qua parent_id). */
public class Tree {

    private int nodeId;         // node_id INT IDENTITY (PK)
    private String nodeName;    // node_name NVARCHAR(100) NOT NULL
    private Integer parentId;   // parent_id INT NULL -> Integer để chứa null (node gốc)
    private int level;          // level INT NOT NULL

    public Tree() {
    }

    public Tree(String nodeName, Integer parentId, int level) {
        this.nodeName = nodeName;
        this.parentId = parentId;
        this.level = level;
    }

    public Tree(int nodeId, String nodeName, Integer parentId, int level) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.parentId = parentId;
        this.level = level;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return String.format("%-3d | %-22s | parent: %-4s | level %d",
                nodeId, nodeName, parentId == null ? "NULL" : parentId, level);
    }
}
