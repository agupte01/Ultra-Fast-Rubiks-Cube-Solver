package rubikscube;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Pruning {
    
    private static final int MAX_PHASE1_DEPTH = 8;
    private static final int EXTENDED_PHASE1_DEPTH = 10;
    private static boolean phase1Extended = false;
    
    private static int[] flipsliceTwistDepth3;
    private static int[] cornersUdEdgesDepth3;
    
    public static byte[] cornsliceDepth;
    public static byte[] distance;
    
    static {
        distance = new byte[60];
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 3; j++) {
                distance[3*i + j] = (byte)((i / 3) * 3 + j);
                if (i % 3 == 2 && j == 0) distance[3 * i + j] += 3;
                else if (i % 3 == 0 && j == 2) distance[3 * i + j] -= 3;
            }
        }
    }
    
    public static int getFlipsliceTwistDepth3(int ix) {
        int y = flipsliceTwistDepth3[ix / 16];
        y >>= (ix % 16) * 2;
        return y & 3;
    }
    
    public static int getCornersUdEdgesDepth3(int ix) {
        int y = cornersUdEdgesDepth3[ix / 16];
        y >>= (ix % 16) * 2;
        return y & 3;
    }
    
    private static void setFlipsliceTwistDepth3(int ix, int value) {
        int shift = (ix % 16) * 2;
        int base = ix >> 4;
        flipsliceTwistDepth3[base] &= ~(3 << shift) & 0xffffffffL;
        flipsliceTwistDepth3[base] |= value << shift;
    }
    
    private static void setCornersUdEdgesDepth3(int ix, int value) {
        int shift = (ix % 16) * 2;
        int base = ix >> 4;
        cornersUdEdgesDepth3[base] &= ~(3 << shift) & 0xffffffffL;
        cornersUdEdgesDepth3[base] |= value << shift;
    }
    
    public static void createPhase1PrunTable() {
        int total = Defs.N_FLIPSLICE_CLASS * Defs.N_TWIST;
        String fname = "phase1_prun";
        String fnameExt = "phase1_prun_ext";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        Path filePathExt = Paths.get(Defs.FOLDER, fnameExt);
        

        if (Files.exists(filePathExt)) {
            try (DataInputStream dis = new DataInputStream(new GZIPInputStream(new BufferedInputStream(new FileInputStream(filePathExt.toFile()))))) {
                flipsliceTwistDepth3 = new int[total / 16 + 1];
                for (int i = 0; i < flipsliceTwistDepth3.length; i++) flipsliceTwistDepth3[i] = dis.readInt();
                phase1Extended = true;
                System.out.println("Loaded extended Phase 1 pruning table (depth " + EXTENDED_PHASE1_DEPTH + ") from disk");
                return;
            } catch (IOException e) {
                System.out.println("Failed to load extended table, will load default table");
            }
        }
        

        if (!Files.exists(filePath)) {
            flipsliceTwistDepth3 = new int[total / 16 + 1];
            for (int i = 0; i < flipsliceTwistDepth3.length; i++) flipsliceTwistDepth3[i] = 0xffffffff;
            
            CubieCube cc = new CubieCube();
            short[] fsSym = new short[Defs.N_FLIPSLICE_CLASS];
            
            for (int i = 0; i < Defs.N_FLIPSLICE_CLASS; i++) {
                int rep = Symmetries.flipsliceRep[i];
                cc.setSlice(rep / Defs.N_FLIP);
                cc.setFlip(rep % Defs.N_FLIP);
                for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                    CubieCube ss = new CubieCube(Symmetries.symCube[s].cp, Symmetries.symCube[s].co, Symmetries.symCube[s].ep, Symmetries.symCube[s].eo);
                    ss.edgeMultiply(cc);
                    ss.edgeMultiply(Symmetries.symCube[Symmetries.invIdx[s]]);
                    if (ss.getSlice() == rep / Defs.N_FLIP && ss.getFlip() == rep % Defs.N_FLIP) fsSym[i] |= (short)(1 << s);
                }
            }
            
            setFlipsliceTwistDepth3(0, 0);
            int done = 1, depth = 0;
            boolean backsearch = false;
            
            while (done != total && depth < MAX_PHASE1_DEPTH) {
                int depth3 = depth % 3;
                if (depth == 9) backsearch = true;
                int idx = 0;
                
                for (int fsClassidx = 0; fsClassidx < Defs.N_FLIPSLICE_CLASS; fsClassidx++) {
                    int twist = 0;
                    while (twist < Defs.N_TWIST) {
                        if (!backsearch && idx % 16 == 0 && flipsliceTwistDepth3[idx / 16] == 0xffffffff && twist < Defs.N_TWIST - 16) {
                            twist += 16; idx += 16; continue;
                        }
                        boolean match = backsearch ? (getFlipsliceTwistDepth3(idx) == 3) : (getFlipsliceTwistDepth3(idx) == depth3);
                        if (match) {
                            int flipslice = Symmetries.flipsliceRep[fsClassidx];
                            int flip = flipslice % 2048;
                            int slice = flipslice >> 11;
                            for (Move m : Move.values()) {
                                int twist1 = Moves.twistMove[18 * twist + m.getValue()];
                                int flip1 = Moves.flipMove[18 * flip + m.getValue()];
                                int slice1 = Moves.sliceSortedMove[18 * slice * 24 + m.getValue()] / 24;
                                int flipslice1 = (slice1 << 11) + flip1;
                                int fs1Classidx = Symmetries.flipsliceClassidx[flipslice1];
                                int fs1Sym = Symmetries.flipsliceSym[flipslice1];
                                twist1 = Symmetries.twistConj[(twist1 << 4) + fs1Sym];
                                int idx1 = 2187 * fs1Classidx + twist1;
                                
                                if (!backsearch) {
                                    if (getFlipsliceTwistDepth3(idx1) == 3) {
                                        setFlipsliceTwistDepth3(idx1, (depth + 1) % 3);
                                        done++;
                                        int sym = fsSym[fs1Classidx];
                                        if (sym != 1) {
                                            for (int k = 1; k < 16; k++) {
                                                sym >>= 1;
                                                if (sym % 2 == 1) {
                                                    int twist2 = Symmetries.twistConj[(twist1 << 4) + k];
                                                    int idx2 = 2187 * fs1Classidx + twist2;
                                                    if (getFlipsliceTwistDepth3(idx2) == 3) { setFlipsliceTwistDepth3(idx2, (depth + 1) % 3); done++; }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (getFlipsliceTwistDepth3(idx1) == depth3) { setFlipsliceTwistDepth3(idx, (depth + 1) % 3); done++; break; }
                                }
                            }
                        }
                        twist++; idx++;
                    }
                }
                depth++;
            }
            
            try (DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(new BufferedOutputStream(new FileOutputStream(filePath.toFile()))))) {
                for (int val : flipsliceTwistDepth3) dos.writeInt(val);
            } catch (IOException e) {}
        } else {
            try (DataInputStream dis = new DataInputStream(new GZIPInputStream(new BufferedInputStream(new FileInputStream(filePath.toFile()))))) {
                flipsliceTwistDepth3 = new int[total / 16 + 1];
                for (int i = 0; i < flipsliceTwistDepth3.length; i++) flipsliceTwistDepth3[i] = dis.readInt();
            } catch (IOException e) {}
        }
    }
    
    public static void createPhase2PrunTable() {
        int total = Defs.N_CORNERS_CLASS * Defs.N_UD_EDGES;
        String fname = "phase2_prun";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            cornersUdEdgesDepth3 = new int[total / 16];
            for (int i = 0; i < cornersUdEdgesDepth3.length; i++) cornersUdEdgesDepth3[i] = 0xffffffff;
            
            CubieCube cc = new CubieCube();
            short[] cSym = new short[Defs.N_CORNERS_CLASS];
            
            for (int i = 0; i < Defs.N_CORNERS_CLASS; i++) {
                int rep = Symmetries.cornerRep[i];
                cc.setCorners(rep);
                for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                    CubieCube ss = new CubieCube(Symmetries.symCube[s].cp, Symmetries.symCube[s].co, Symmetries.symCube[s].ep, Symmetries.symCube[s].eo);
                    ss.cornerMultiply(cc);
                    ss.cornerMultiply(Symmetries.symCube[Symmetries.invIdx[s]]);
                    if (ss.getCorners() == rep) cSym[i] |= (short)(1 << s);
                }
            }
            
            setCornersUdEdgesDepth3(0, 0);
            int done = 1, depth = 0;
            
            while (depth < 10) {
                int depth3 = depth % 3;
                int idx = 0;
                
                for (int cClassidx = 0; cClassidx < Defs.N_CORNERS_CLASS; cClassidx++) {
                    int udEdge = 0;
                    while (udEdge < Defs.N_UD_EDGES) {
                        if (idx % 16 == 0 && cornersUdEdgesDepth3[idx / 16] == 0xffffffff && udEdge < Defs.N_UD_EDGES - 16) {
                            udEdge += 16; idx += 16; continue;
                        }
                        if (getCornersUdEdgesDepth3(idx) == depth3) {
                            int corner = Symmetries.cornerRep[cClassidx];
                            Move[] phase2Moves = {Move.U1, Move.U2, Move.U3, Move.R2, Move.F2, Move.D1, Move.D2, Move.D3, Move.L2, Move.B2};
                            for (Move m : phase2Moves) {
                                int udEdge1 = Moves.udEdgesMove[18 * udEdge + m.getValue()];
                                int corner1 = Moves.cornersMove[18 * corner + m.getValue()];
                                int c1Classidx = Symmetries.cornerClassidx[corner1];
                                int c1Sym = Symmetries.cornerSym[corner1];
                                udEdge1 = Symmetries.udEdgesConj[(udEdge1 << 4) + c1Sym];
                                int idx1 = 40320 * c1Classidx + udEdge1;
                                
                                if (getCornersUdEdgesDepth3(idx1) == 3) {
                                    setCornersUdEdgesDepth3(idx1, (depth + 1) % 3);
                                    done++;
                                    int sym = cSym[c1Classidx];
                                    if (sym != 1) {
                                        for (int k = 1; k < 16; k++) {
                                            sym >>= 1;
                                            if (sym % 2 == 1) {
                                                int udEdge2 = Symmetries.udEdgesConj[(udEdge1 << 4) + k];
                                                int idx2 = 40320 * c1Classidx + udEdge2;
                                                if (getCornersUdEdgesDepth3(idx2) == 3) { setCornersUdEdgesDepth3(idx2, (depth + 1) % 3); done++; }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        udEdge++; idx++;
                    }
                }
                depth++;
            }
            
            try (DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(new BufferedOutputStream(new FileOutputStream(filePath.toFile()))))) {
                for (int val : cornersUdEdgesDepth3) dos.writeInt(val);
            } catch (IOException e) {}
        } else {
            try (DataInputStream dis = new DataInputStream(new GZIPInputStream(new BufferedInputStream(new FileInputStream(filePath.toFile()))))) {
                cornersUdEdgesDepth3 = new int[total / 16];
                for (int i = 0; i < cornersUdEdgesDepth3.length; i++) cornersUdEdgesDepth3[i] = dis.readInt();
            } catch (IOException e) {}
        }
    }
    
    public static void createPhase2CornsliceprunTable() {
        String fname = "phase2_cornsliceprun";
        Path filePath = Paths.get(Defs.FOLDER, fname);
        
        if (!Files.exists(filePath)) {
            int size = Defs.N_CORNERS * Defs.N_PERM_4;
            cornsliceDepth = new byte[size];
            for (int i = 0; i < size; i++) cornsliceDepth[i] = -1;
            
            cornsliceDepth[0] = 0;
            int done = 1, depth = 0;
            
            while (done != size) {
                for (int corners = 0; corners < Defs.N_CORNERS; corners++) {
                    for (int slice = 0; slice < Defs.N_PERM_4; slice++) {
                        if (cornsliceDepth[Defs.N_PERM_4 * corners + slice] == depth) {
                            Move[] phase2Moves = {Move.U1, Move.U2, Move.U3, Move.R2, Move.F2, Move.D1, Move.D2, Move.D3, Move.L2, Move.B2};
                            for (Move m : phase2Moves) {
                                int corners1 = Moves.cornersMove[18 * corners + m.getValue()];
                                int slice1 = Moves.sliceSortedMove[18 * slice + m.getValue()];
                                int idx1 = Defs.N_PERM_4 * corners1 + slice1;
                                if (cornsliceDepth[idx1] == -1) { cornsliceDepth[idx1] = (byte)(depth + 1); done++; }
                            }
                        }
                    }
                }
                depth++;
            }
            
            try (BufferedOutputStream bos = new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(filePath.toFile())))) {
                bos.write(cornsliceDepth);
            } catch (IOException e) {}
        } else {
            try (BufferedInputStream bis = new BufferedInputStream(new GZIPInputStream(new FileInputStream(filePath.toFile())))) {
                cornsliceDepth = new byte[Defs.N_CORNERS * Defs.N_PERM_4];
                bis.read(cornsliceDepth);
            } catch (IOException e) {}
        }
    }
    
    public static void init() {
        createPhase1PrunTable();
        createPhase2PrunTable();
        createPhase2CornsliceprunTable();
    }
    
    public static synchronized void extendPhase1Table() {
        if (phase1Extended) return;
        
        System.out.println("Extending Phase 1 pruning table to depth " + EXTENDED_PHASE1_DEPTH + "...");
        long startTime = System.currentTimeMillis();
        
        int total = Defs.N_FLIPSLICE_CLASS * Defs.N_TWIST;
        CubieCube cc = new CubieCube();
        short[] fsSym = new short[Defs.N_FLIPSLICE_CLASS];
        
        for (int i = 0; i < Defs.N_FLIPSLICE_CLASS; i++) {
            int rep = Symmetries.flipsliceRep[i];
            cc.setSlice(rep / Defs.N_FLIP);
            cc.setFlip(rep % Defs.N_FLIP);
            for (int s = 0; s < Defs.N_SYM_D4h; s++) {
                CubieCube ss = new CubieCube(Symmetries.symCube[s].cp, Symmetries.symCube[s].co, Symmetries.symCube[s].ep, Symmetries.symCube[s].eo);
                ss.edgeMultiply(cc);
                ss.edgeMultiply(Symmetries.symCube[Symmetries.invIdx[s]]);
                if (ss.getSlice() == rep / Defs.N_FLIP && ss.getFlip() == rep % Defs.N_FLIP) fsSym[i] |= (short)(1 << s);
            }
        }
        
        int done = 0;
        for (int i = 0; i < total; i++) {
            if (getFlipsliceTwistDepth3(i) != 3) done++;
        }
        
        for (int depth = MAX_PHASE1_DEPTH; depth < EXTENDED_PHASE1_DEPTH; depth++) {
            int depth3 = depth % 3;
            int idx = 0;
            
            for (int fsClassidx = 0; fsClassidx < Defs.N_FLIPSLICE_CLASS; fsClassidx++) {
                int twist = 0;
                while (twist < Defs.N_TWIST) {
                    if (idx % 16 == 0 && flipsliceTwistDepth3[idx / 16] == 0xffffffff && twist < Defs.N_TWIST - 16) {
                        twist += 16; idx += 16; continue;
                    }
                    if (getFlipsliceTwistDepth3(idx) == depth3) {
                        int flipslice = Symmetries.flipsliceRep[fsClassidx];
                        int flip = flipslice % 2048;
                        int slice = flipslice >> 11;
                        for (Move m : Move.values()) {
                            int twist1 = Moves.twistMove[18 * twist + m.getValue()];
                            int flip1 = Moves.flipMove[18 * flip + m.getValue()];
                            int slice1 = Moves.sliceSortedMove[18 * slice * 24 + m.getValue()] / 24;
                            int flipslice1 = (slice1 << 11) + flip1;
                            int fs1Classidx = Symmetries.flipsliceClassidx[flipslice1];
                            int fs1Sym = Symmetries.flipsliceSym[flipslice1];
                            twist1 = Symmetries.twistConj[(twist1 << 4) + fs1Sym];
                            int idx1 = 2187 * fs1Classidx + twist1;
                            
                            if (getFlipsliceTwistDepth3(idx1) == 3) {
                                setFlipsliceTwistDepth3(idx1, (depth + 1) % 3);
                                done++;
                                int sym = fsSym[fs1Classidx];
                                if (sym != 1) {
                                    for (int k = 1; k < 16; k++) {
                                        sym >>= 1;
                                        if (sym % 2 == 1) {
                                            int twist2 = Symmetries.twistConj[(twist1 << 4) + k];
                                            int idx2 = 2187 * fs1Classidx + twist2;
                                            if (getFlipsliceTwistDepth3(idx2) == 3) { setFlipsliceTwistDepth3(idx2, (depth + 1) % 3); done++; }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    twist++; idx++;
                }
            }
        }
        
        phase1Extended = true;
        long endTime = System.currentTimeMillis();
        System.out.println("Phase 1 table extended in " + (endTime - startTime) / 1000.0 + " seconds.");
        
        String fnameExt = "phase1_prun_ext";
        Path filePathExt = Paths.get(Defs.FOLDER, fnameExt);
        try (DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(new BufferedOutputStream(new FileOutputStream(filePathExt.toFile()))))) {
            for (int val : flipsliceTwistDepth3) dos.writeInt(val);
            System.out.println("Extended Phase 1 table saved");
        } catch (IOException e) {
            System.out.println("Warning: Failed to save extended table to disk");
        }
    }
    
    public static byte getCornsliceDepth(int corners, int slice) {
        return cornsliceDepth[Defs.N_PERM_4 * corners + slice];
    }
    
    public static byte getDistance(int oldDistance, int newDistanceMod3) {
        return distance[3 * oldDistance + newDistanceMod3];
    }
    
    public static boolean isPhase1Extended() {
        return phase1Extended;
    }
}