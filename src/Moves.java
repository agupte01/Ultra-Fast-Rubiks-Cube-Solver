package rubikscube;

public class Moves {
    
    public static int[] twistMove;
    public static int[] flipMove;
    public static int[] sliceSortedMove;
    public static int[] uEdgesMove;
    public static int[] dEdgesMove;
    public static int[] udEdgesMove;
    public static int[] cornersMove;
    
    public static void init() {
        MoveTables.initMoveTables();
        twistMove = MoveTables.twistMove;
        flipMove = MoveTables.flipMove;
        sliceSortedMove = MoveTables.sliceSortedMove;
        uEdgesMove = MoveTables.uEdgesMove;
        dEdgesMove = MoveTables.dEdgesMove;
        udEdgesMove = MoveTables.udEdgesMove;
        cornersMove = MoveTables.cornersMove;
    }
    
    private Moves() {}
}
