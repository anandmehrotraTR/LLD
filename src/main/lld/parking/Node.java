import java.util.HashMap;
import java.util.Map;

public class Node {
    private int x, y, m, n;
    private boolean isLand;
    private boolean isBldg;
    private Map<Node, Integer> bldgDistanceMap;

    private int bldgsReached = 0;
    private int totalDistance = 0;
    private int cellValue;

    public Node(int x, int y, int m, int n, int cellValue) {
        this.x = x;
        this.y = y;
        this.m = m;
        this.n = n;
        this.cellValue = cellValue;
        this.isLand = cellValue == 0;
        this.isBldg =  cellValue == 1;
        bldgDistanceMap = new HashMap<>();
    }
    public int getX() {
        return this.x;
    }
    public int getY() {
        return this.y;
    }

    public boolean updateDistance(int dist, Node node) {
        boolean distanceChanged = false;
        if (bldgDistanceMap.get(node) == null) {
            bldgDistanceMap.put(node, dist);
            totalDistance += dist;
            bldgsReached++;
            distanceChanged = true;
        } else if (bldgDistanceMap.get(node) > dist) {
            totalDistance += dist - bldgDistanceMap.get(node);
            bldgDistanceMap.put(node, dist);
            distanceChanged = true;
        }
        return distanceChanged;
    }

    public int getReachableBuildings() {
        return this.bldgsReached;
    }
    public int getTotalDistance() {
        return this.totalDistance;
    }

    public boolean isLand() {
        return this.isLand;
    }

    public boolean isBuilding() {
        return this.isBldg;
    }
    public int getDistToBldg(int x, int y) {
        int bldgCell = x * n + y;
        return bldgDistanceMap.getOrDefault(bldgCell, Integer.MAX_VALUE);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Node node)) return false;

        return x == node.x && y == node.y;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + y;
        return result;
    }

    public boolean didDistanceChange(Node from) {
        boolean distanceChanged = false;
        for (Node key : from.bldgDistanceMap.keySet()) {
            distanceChanged = this.updateDistance(1 + from.bldgDistanceMap.get(key), key) || distanceChanged;
        }
        return distanceChanged;
    }

    @Override
    public String toString() {
        return "Node[" +
                "y=" + y +
                ", x=" + x +
                ", isLand=" + isLand +
                ", isBldg=" + isBldg +
                ", totalDistance=" + totalDistance +
                ", bldgsReached=" + bldgsReached +
                ']';
    }
}