package rubikscube.enums;

public enum Edge {
    UR(0), UF(1), UL(2), UB(3), DR(4), DF(5), DL(6), DB(7), FR(8), FL(9), BL(10), BR(11);

    private final int value;

    Edge(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Edge fromValue(int value) {
        for (Edge e : Edge.values()) {
            if (e.value == value) return e;
        }
        throw new IllegalArgumentException("Invalid edge value: " + value);
    }
}
