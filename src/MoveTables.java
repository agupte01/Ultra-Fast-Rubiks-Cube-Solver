package rubikscube;

import rubikscube.enums.Color;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MoveTables {
    
    public static int[] twistMove;
    public static int[] flipMove;
    public static int[] sliceSortedMove;
    public static int[] uEdgesMove;
    public static int[] dEdgesMove;
    public static int[] udEdgesMove;
    public static int[] cornersMove;
    
    private static CubieCube a = new CubieCube();
    
    public static void initMoveTables() {
        loadTwistMove();
        loadFlipMove();
        loadSliceSortedMove();
        loadUEdgesMove();
        loadDEdgesMove();
        loadUdEdgesMove();
        loadCornersMove();
    }
    
    private static void loadTwistMove() {
        String fname = "move_twist";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            twistMove = new int[Defs.N_TWIST * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_TWIST; i++) {
                a.setTwist(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.cornerMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        twistMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getTwist();
                    }
                    a.cornerMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, twistMove);
        } else {
            twistMove = loadTable(filePath, Defs.N_TWIST * Defs.N_MOVE);
        }
    }
    
    private static void loadFlipMove() {
        String fname = "move_flip";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            flipMove = new int[Defs.N_FLIP * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_FLIP; i++) {
                a.setFlip(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        flipMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getFlip();
                    }
                    a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, flipMove);
        } else {
            flipMove = loadTable(filePath, Defs.N_FLIP * Defs.N_MOVE);
        }
    }
    
    private static void loadSliceSortedMove() {
        String fname = "move_slice_sorted";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            sliceSortedMove = new int[Defs.N_SLICE_SORTED * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_SLICE_SORTED; i++) {
                a.setSliceSorted(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        sliceSortedMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getSliceSorted();
                    }
                    a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, sliceSortedMove);
        } else {
            sliceSortedMove = loadTable(filePath, Defs.N_SLICE_SORTED * Defs.N_MOVE);
        }
    }
    
    private static void loadUEdgesMove() {
        String fname = "move_u_edges";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            uEdgesMove = new int[Defs.N_SLICE_SORTED * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_SLICE_SORTED; i++) {
                a.setUEdges(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        uEdgesMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getUEdges();
                    }
                    a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, uEdgesMove);
        } else {
            uEdgesMove = loadTable(filePath, Defs.N_SLICE_SORTED * Defs.N_MOVE);
        }
    }
    
    private static void loadDEdgesMove() {
        String fname = "move_d_edges";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            dEdgesMove = new int[Defs.N_SLICE_SORTED * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_SLICE_SORTED; i++) {
                a.setDEdges(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        dEdgesMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getDEdges();
                    }
                    a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, dEdgesMove);
        } else {
            dEdgesMove = loadTable(filePath, Defs.N_SLICE_SORTED * Defs.N_MOVE);
        }
    }
    
    private static void loadUdEdgesMove() {
        String fname = "move_ud_edges";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            udEdgesMove = new int[Defs.N_UD_EDGES * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_UD_EDGES; i++) {
                a.setUdEdges(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        if ((j == Color.R || j == Color.F || j == Color.L || j == Color.B) && k != 1) continue;
                        udEdgesMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getUdEdges();
                    }
                    a.edgeMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, udEdgesMove);
        } else {
            udEdgesMove = loadTable(filePath, Defs.N_UD_EDGES * Defs.N_MOVE);
        }
    }
    
    private static void loadCornersMove() {
        String fname = "move_corners";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            cornersMove = new int[Defs.N_CORNERS * Defs.N_MOVE];
            for (int i = 0; i < Defs.N_CORNERS; i++) {
                a.setCorners(i);
                for (Color j : Color.values()) {
                    for (int k = 0; k < 3; k++) {
                        a.cornerMultiply(CubieCube.basicMoveCube[j.getValue()]);
                        cornersMove[Defs.N_MOVE * i + 3 * j.getValue() + k] = a.getCorners();
                    }
                    a.cornerMultiply(CubieCube.basicMoveCube[j.getValue()]);
                }
            }
            saveTable(filePath, cornersMove);
        } else {
            cornersMove = loadTable(filePath, Defs.N_CORNERS * Defs.N_MOVE);
        }
    }
    
    private static void saveTable(Path filePath, int[] data) {
        try {
            Files.createDirectories(filePath.getParent());
            try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(filePath)))) {
                for (int value : data) dos.writeInt(value);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
    
    private static int[] loadTable(Path filePath, int size) {
        int[] data = new int[size];
        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(Files.newInputStream(filePath)))) {
            for (int i = 0; i < size; i++) data[i] = dis.readInt();
        } catch (IOException e) { e.printStackTrace(); }
        return data;
    }
}
