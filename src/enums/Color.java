package rubikscube.enums;

public enum Color {
    U(0), R(1), F(2), D(3), L(4), B(5);

    private final int value;

    Color(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Color fromValue(int value) {
        for (Color c : Color.values()) {
            if (c.value == value) return c;
        }
        throw new IllegalArgumentException("Invalid color value: " + value);
    }
}
