package rubikscube;

public enum Move {
    U1(0), U2(1), U3(2), R1(3), R2(4), R3(5), F1(6), F2(7), F3(8),
    D1(9), D2(10), D3(11), L1(12), L2(13), L3(14), B1(15), B2(16), B3(17);

    private final int value;

    Move(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Move fromValue(int value) {
        for (Move m : Move.values()) {
            if (m.value == value) return m;
        }
        throw new IllegalArgumentException("Invalid move value: " + value);
    }
}
