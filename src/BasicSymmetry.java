package rubikscube;

public enum BasicSymmetry {
    ROT_URF3(0), ROT_F2(1), ROT_U4(2), MIRR_LR2(3);

    private final int value;

    BasicSymmetry(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
