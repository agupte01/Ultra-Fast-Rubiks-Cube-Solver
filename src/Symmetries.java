package rubikscube;

import rubikscube.enums.Corner;
import rubikscube.enums.Edge;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Symmetries {
    
    private static final int INVALID = 65535;
    
    private static final Corner[] cpROT_URF3 = {Corner.URF, Corner.DFR, Corner.DLF, Corner.UFL, Corner.UBR, Corner.DRB, Corner.DBL, Corner.ULB};
    private static final byte[] coROT_URF3 = {1, 2, 1, 2, 2, 1, 2, 1};
    private static final Edge[] epROT_URF3 = {Edge.UF, Edge.FR, Edge.DF, Edge.FL, Edge.UB, Edge.BR, Edge.DB, Edge.BL, Edge.UR, Edge.DR, Edge.DL, Edge.UL};
    private static final byte[] eoROT_URF3 = {1, 0, 1, 0, 1, 0, 1, 0, 1, 1, 1, 1};
    
    private static final Corner[] cpROT_F2 = {Corner.DLF, Corner.DFR, Corner.DRB, Corner.DBL, Corner.UFL, Corner.URF, Corner.UBR, Corner.ULB};
    private static final byte[] coROT_F2 = {0, 0, 0, 0, 0, 0, 0, 0};
    private static final Edge[] epROT_F2 = {Edge.DL, Edge.DF, Edge.DR, Edge.DB, Edge.UL, Edge.UF, Edge.UR, Edge.UB, Edge.FL, Edge.FR, Edge.BR, Edge.BL};
    private static final byte[] eoROT_F2 = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    private static final Corner[] cpROT_U4 = {Corner.UBR, Corner.URF, Corner.UFL, Corner.ULB, Corner.DRB, Corner.DFR, Corner.DLF, Corner.DBL};
    private static final byte[] coROT_U4 = {0, 0, 0, 0, 0, 0, 0, 0};
    private static final Edge[] epROT_U4 = {Edge.UB, Edge.UR, Edge.UF, Edge.UL, Edge.DB, Edge.DR, Edge.DF, Edge.DL, Edge.BR, Edge.FR, Edge.FL, Edge.BL};
    private static final byte[] eoROT_U4 = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1};
    
    private static final Corner[] cpMIRR_LR2 = {Corner.UFL, Corner.URF, Corner.UBR, Corner.ULB, Corner.DLF, Corner.DFR, Corner.DRB, Corner.DBL};
    private static final byte[] coMIRR_LR2 = {3, 3, 3, 3, 3, 3, 3, 3};
    private static final Edge[] epMIRR_LR2 = {Edge.UL, Edge.UF, Edge.UR, Edge.UB, Edge.DL, Edge.DF, Edge.DR, Edge.DB, Edge.FL, Edge.FR, Edge.BR, Edge.BL};
    private static final byte[] eoMIRR_LR2 = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    public static final CubieCube[] basicSymCube = new CubieCube[4];
    public static final CubieCube[] symCube = new CubieCube[Defs.N_SYM];
    public static final byte[] invIdx = new byte[Defs.N_SYM];
    public static final byte[] multSym = new byte[Defs.N_SYM * Defs.N_SYM];
    public static final short[] conjMove = new short[Defs.N_MOVE * Defs.N_SYM];
    
    public static int[] twistConj;
    public static int[] udEdgesConj;
    public static int[] flipsliceClassidx;
    public static byte[] flipsliceSym;
    public static int[] flipsliceRep;
    public static int[] cornerClassidx;
    public static byte[] cornerSym;
    public static int[] cornerRep;
    
    static {
        basicSymCube[0] = new CubieCube(cpROT_URF3, coROT_URF3, epROT_URF3, eoROT_URF3);
        basicSymCube[1] = new CubieCube(cpROT_F2, coROT_F2, epROT_F2, eoROT_F2);
        basicSymCube[2] = new CubieCube(cpROT_U4, coROT_U4, epROT_U4, eoROT_U4);
        basicSymCube[3] = new CubieCube(cpMIRR_LR2, coMIRR_LR2, epMIRR_LR2, eoMIRR_LR2);
        
        fillSymCubeList();
        fillInvIdxArray();
        generateGroupTable();
        generateConjMoveTable();
        
        Path folderPath = Paths.get(Defs.FOLDER);
        if (!Files.exists(folderPath)) {
            try { Files.createDirectories(folderPath); } catch (IOException e) {}
        }
        
        createTwistConjTable();
        createUdEdgesConjTable();
        createFlipsliceSymTables();
        createCornerSymTables();
    }
    
    private static void fillSymCubeList() {
        CubieCube cc = new CubieCube();
        int idx = 0;
        for (int urf3 = 0; urf3 < 3; urf3++) {
            for (int f2 = 0; f2 < 2; f2++) {
                for (int u4 = 0; u4 < 4; u4++) {
                    for (int lr2 = 0; lr2 < 2; lr2++) {
                        symCube[idx] = new CubieCube(cc.cp, cc.co, cc.ep, cc.eo);
                        idx++;
                        cc.multiply(basicSymCube[3]);
                    }
                    cc.multiply(basicSymCube[2]);
                }
                cc.multiply(basicSymCube[1]);
            }
            cc.multiply(basicSymCube[0]);
        }
    }
    
    private static void fillInvIdxArray() {
        for (int j = 0; j < Defs.N_SYM; j++) {
            for (int i = 0; i < Defs.N_SYM; i++) {
                CubieCube cc = new CubieCube(symCube[j].cp, symCube[j].co, symCube[j].ep, symCube[j].eo);
                cc.cornerMultiply(symCube[i]);
                if (cc.cp[0] == Corner.URF && cc.cp[1] == Corner.UFL && cc.cp[2] == Corner.ULB) {
                    invIdx[j] = (byte)i;
                    break;
                }
            }
        }
    }
    
    private static void generateGroupTable() {
        for (int i = 0; i < Defs.N_SYM; i++) {
            for (int j = 0; j < Defs.N_SYM; j++) {
                CubieCube cc = new CubieCube(symCube[i].cp, symCube[i].co, symCube[i].ep, symCube[i].eo);
                cc.multiply(symCube[j]);
                for (int k = 0; k < Defs.N_SYM; k++) {
                    if (cc.equals(symCube[k])) { multSym[Defs.N_SYM * i + j] = (byte)k; break; }
                }
            }
        }
    }
    
    private static void generateConjMoveTable() {
        for (int s = 0; s < Defs.N_SYM; s++) {
            for (Move m : Move.values()) {
                CubieCube ss = new CubieCube(symCube[s].cp, symCube[s].co, symCube[s].ep, symCube[s].eo);
                ss.multiply(CubieCube.moveCube[m.getValue()]);
                ss.multiply(symCube[invIdx[s]]);
                for (Move m2 : Move.values()) {
                    if (ss.equals(CubieCube.moveCube[m2.getValue()])) { conjMove[Defs.N_MOVE * s + m.getValue()] = (short)m2.getValue(); break; }
                }
            }
        }
    }
    
    private static void createTwistConjTable() {
        String fname = "conj_twist";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            twistConj = new int[Defs.N_TWIST * Defs.N_SYM_D4h];
            for (int t = 0; t < Defs.N_TWIST; t++) {
                CubieCube cc = new CubieCube();
                cc.setTwist(t);
                for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                    CubieCube ss = new CubieCube(symCube[s].cp, symCube[s].co, symCube[s].ep, symCube[s].eo);
                    ss.cornerMultiply(cc);
                    ss.cornerMultiply(symCube[invIdx[s]]);
                    twistConj[Defs.N_SYM_D4h * t + s] = ss.getTwist();
                }
            }
            try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(filePath.toFile())))) {
                for (int val : twistConj) dos.writeInt(val);
            } catch (IOException e) {}
        } else {
            try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(filePath.toFile())))) {
                twistConj = new int[Defs.N_TWIST * Defs.N_SYM_D4h];
                for (int i = 0; i < twistConj.length; i++) twistConj[i] = dis.readInt();
            } catch (IOException e) {}
        }
    }
    
    private static void createUdEdgesConjTable() {
        String fname = "conj_ud_edges";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            udEdgesConj = new int[Defs.N_UD_EDGES * Defs.N_SYM_D4h];
            for (int t = 0; t < Defs.N_UD_EDGES; t++) {
                CubieCube cc = new CubieCube();
                cc.setUdEdges(t);
                for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                    CubieCube ss = new CubieCube(symCube[s].cp, symCube[s].co, symCube[s].ep, symCube[s].eo);
                    ss.edgeMultiply(cc);
                    ss.edgeMultiply(symCube[invIdx[s]]);
                    udEdgesConj[Defs.N_SYM_D4h * t + s] = ss.getUdEdges();
                }
            }
            try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(filePath.toFile())))) {
                for (int val : udEdgesConj) dos.writeInt(val);
            } catch (IOException e) {}
        } else {
            try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(filePath.toFile())))) {
                udEdgesConj = new int[Defs.N_UD_EDGES * Defs.N_SYM_D4h];
                for (int i = 0; i < udEdgesConj.length; i++) udEdgesConj[i] = dis.readInt();
            } catch (IOException e) {}
        }
    }
    
    private static void createFlipsliceSymTables() {
        String fname1 = "fs_classidx", fname2 = "fs_sym", fname3 = "fs_rep";
        Path path1 = Paths.get(Defs.FOLDER, fname1), path2 = Paths.get(Defs.FOLDER, fname2), path3 = Paths.get(Defs.FOLDER, fname3);
        
        if (!Files.exists(path1) || !Files.exists(path2) || !Files.exists(path3)) {
            flipsliceClassidx = new int[Defs.N_FLIP * Defs.N_SLICE];
            flipsliceSym = new byte[Defs.N_FLIP * Defs.N_SLICE];
            flipsliceRep = new int[Defs.N_FLIPSLICE_CLASS];
            for (int i = 0; i < flipsliceClassidx.length; i++) flipsliceClassidx[i] = INVALID;
            
            int classidx = 0;
            CubieCube cc = new CubieCube();
            for (int slc = 0; slc < Defs.N_SLICE; slc++) {
                cc.setSlice(slc);
                for (int flip = 0; flip < Defs.N_FLIP; flip++) {
                    cc.setFlip(flip);
                    int idx = Defs.N_FLIP * slc + flip;
                    if (flipsliceClassidx[idx] == INVALID) {
                        flipsliceClassidx[idx] = classidx;
                        flipsliceSym[idx] = 0;
                        flipsliceRep[classidx] = idx;
                    } else continue;
                    
                    for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                        CubieCube ss = new CubieCube(symCube[invIdx[s]].cp, symCube[invIdx[s]].co, symCube[invIdx[s]].ep, symCube[invIdx[s]].eo);
                        ss.edgeMultiply(cc);
                        ss.edgeMultiply(symCube[s]);
                        int idxNew = Defs.N_FLIP * ss.getSlice() + ss.getFlip();
                        if (flipsliceClassidx[idxNew] == INVALID) {
                            flipsliceClassidx[idxNew] = classidx;
                            flipsliceSym[idxNew] = (byte)s;
                        }
                    }
                    classidx++;
                }
            }
            
            try {
                try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(path1.toFile())))) {
                    for (int val : flipsliceClassidx) dos.writeInt(val);
                }
                try (FileOutputStream fos = new FileOutputStream(path2.toFile())) { fos.write(flipsliceSym); }
                try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(path3.toFile())))) {
                    for (int val : flipsliceRep) dos.writeInt(val);
                }
            } catch (IOException e) {}
        } else {
            try {
                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(path1.toFile())))) {
                    flipsliceClassidx = new int[Defs.N_FLIP * Defs.N_SLICE];
                    for (int i = 0; i < flipsliceClassidx.length; i++) flipsliceClassidx[i] = dis.readInt();
                }
                try (FileInputStream fis = new FileInputStream(path2.toFile())) {
                    flipsliceSym = new byte[Defs.N_FLIP * Defs.N_SLICE];
                    fis.read(flipsliceSym);
                }
                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(path3.toFile())))) {
                    flipsliceRep = new int[Defs.N_FLIPSLICE_CLASS];
                    for (int i = 0; i < flipsliceRep.length; i++) flipsliceRep[i] = dis.readInt();
                }
            } catch (IOException e) {}
        }
    }
    
    private static void createCornerSymTables() {
        String fname1 = "co_classidx", fname2 = "co_sym", fname3 = "co_rep";
        Path path1 = Paths.get(Defs.FOLDER, fname1), path2 = Paths.get(Defs.FOLDER, fname2), path3 = Paths.get(Defs.FOLDER, fname3);
        
        if (!Files.exists(path1) || !Files.exists(path2) || !Files.exists(path3)) {
            cornerClassidx = new int[Defs.N_CORNERS];
            cornerSym = new byte[Defs.N_CORNERS];
            cornerRep = new int[Defs.N_CORNERS_CLASS];
            for (int i = 0; i < cornerClassidx.length; i++) cornerClassidx[i] = INVALID;
            
            int classidx = 0;
            CubieCube cc = new CubieCube();
            for (int cp = 0; cp < Defs.N_CORNERS; cp++) {
                cc.setCorners(cp);
                if (cornerClassidx[cp] == INVALID) {
                    cornerClassidx[cp] = classidx;
                    cornerSym[cp] = 0;
                    cornerRep[classidx] = cp;
                } else continue;
                
                for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                    CubieCube ss = new CubieCube(symCube[invIdx[s]].cp, symCube[invIdx[s]].co, symCube[invIdx[s]].ep, symCube[invIdx[s]].eo);
                    ss.cornerMultiply(cc);
                    ss.cornerMultiply(symCube[s]);
                    int cpNew = ss.getCorners();
                    if (cornerClassidx[cpNew] == INVALID) {
                        cornerClassidx[cpNew] = classidx;
                        cornerSym[cpNew] = (byte)s;
                    }
                }
                classidx++;
            }
            
            try {
                try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(path1.toFile())))) {
                    for (int val : cornerClassidx) dos.writeInt(val);
                }
                try (FileOutputStream fos = new FileOutputStream(path2.toFile())) { fos.write(cornerSym); }
                try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(path3.toFile())))) {
                    for (int val : cornerRep) dos.writeInt(val);
                }
            } catch (IOException e) {}
        } else {
            try {
                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(path1.toFile())))) {
                    cornerClassidx = new int[Defs.N_CORNERS];
                    for (int i = 0; i < cornerClassidx.length; i++) cornerClassidx[i] = dis.readInt();
                }
                try (FileInputStream fis = new FileInputStream(path2.toFile())) {
                    cornerSym = new byte[Defs.N_CORNERS];
                    fis.read(cornerSym);
                }
                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(path3.toFile())))) {
                    cornerRep = new int[Defs.N_CORNERS_CLASS];
                    for (int i = 0; i < cornerRep.length; i++) cornerRep[i] = dis.readInt();
                }
            } catch (IOException e) {}
        }
    }
}
