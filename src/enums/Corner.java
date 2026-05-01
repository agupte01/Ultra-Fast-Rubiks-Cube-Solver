package rubikscube.enums;

public enum Corner {
    URF(0), UFL(1), ULB(2), UBR(3), DFR(4), DLF(5), DBL(6), DRB(7);

    private final int value;

    Corner(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Corner fromValue(int value) {
        for (Corner c : Corner.values()) {
            if (c.value == value) return c;
        }
        throw new IllegalArgumentException("Invalid corner value: " + value);
    }
}
