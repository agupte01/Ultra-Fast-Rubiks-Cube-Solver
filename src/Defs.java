package rubikscube;

import rubikscube.enums.Facelet;
import rubikscube.enums.Color;

public class Defs {
    
    public static final Facelet[][] CORNER_FACELET = {
        {Facelet.U9, Facelet.R1, Facelet.F3},
        {Facelet.U7, Facelet.F1, Facelet.L3},
        {Facelet.U1, Facelet.L1, Facelet.B3},
        {Facelet.U3, Facelet.B1, Facelet.R3},
        {Facelet.D3, Facelet.F9, Facelet.R7},
        {Facelet.D1, Facelet.L9, Facelet.F7},
        {Facelet.D7, Facelet.B9, Facelet.L7},
        {Facelet.D9, Facelet.R9, Facelet.B7}
    };

    public static final Facelet[][] EDGE_FACELET = {
        {Facelet.U6, Facelet.R2}, {Facelet.U8, Facelet.F2},
        {Facelet.U4, Facelet.L2}, {Facelet.U2, Facelet.B2},
        {Facelet.D6, Facelet.R8}, {Facelet.D2, Facelet.F8},
        {Facelet.D4, Facelet.L8}, {Facelet.D8, Facelet.B8},
        {Facelet.F6, Facelet.R4}, {Facelet.F4, Facelet.L6},
        {Facelet.B6, Facelet.L4}, {Facelet.B4, Facelet.R6}
    };

    public static final Color[][] CORNER_COLOR = {
        {Color.U, Color.R, Color.F}, {Color.U, Color.F, Color.L},
        {Color.U, Color.L, Color.B}, {Color.U, Color.B, Color.R},
        {Color.D, Color.F, Color.R}, {Color.D, Color.L, Color.F},
        {Color.D, Color.B, Color.L}, {Color.D, Color.R, Color.B}
    };

    public static final Color[][] EDGE_COLOR = {
        {Color.U, Color.R}, {Color.U, Color.F}, {Color.U, Color.L}, {Color.U, Color.B},
        {Color.D, Color.R}, {Color.D, Color.F}, {Color.D, Color.L}, {Color.D, Color.B},
        {Color.F, Color.R}, {Color.F, Color.L}, {Color.B, Color.L}, {Color.B, Color.R}
    };

    public static final int N_PERM_4 = 24;
    public static final int N_CHOOSE_8_4 = 70;
    public static final int N_MOVE = 18;
    public static final int N_TWIST = 2187;
    public static final int N_FLIP = 2048;
    public static final int N_SLICE_SORTED = 11880;
    public static final int N_SLICE = N_SLICE_SORTED / N_PERM_4;
    public static final int N_FLIPSLICE_CLASS = 64430;
    public static final int N_U_EDGES_PHASE2 = 1680;
    public static final int N_CORNERS = 40320;
    public static final int N_CORNERS_CLASS = 2768;
    public static final int N_UD_EDGES = 40320;
    public static final int N_SYM = 48;
    public static final int N_SYM_D4h = 16;
    public static final String FOLDER = "rubikscube";
    
    private Defs() {}
}
