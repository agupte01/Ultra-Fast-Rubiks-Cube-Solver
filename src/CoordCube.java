package rubikscube;

import rubikscube.enums.Edge;
import java.io.*;
import java.nio.file.*;

public class CoordCube {
    
    public static final int SOLVED = 0;
    private static final int SOLVED_U_EDGES = 1656;
    
    public int twist, flip, sliceSorted, uEdges, dEdges, corners, udEdges;
    public int flipsliceClassidx, flipsliceSym, flipsliceRep;
    public int cornerClassidx, cornerSym, cornerRep;
    
    private static short[] uEdgesPlusDEdgesToUdEdges = null;
    
    public CoordCube() {
        this.twist = SOLVED;
        this.flip = SOLVED;
        this.sliceSorted = SOLVED;
        this.uEdges = SOLVED_U_EDGES;
        this.dEdges = SOLVED;
        this.corners = SOLVED;
        this.udEdges = SOLVED;
    }
    
    public CoordCube(CubieCube cc) {
        this.twist = cc.getTwist();
        this.flip = cc.getFlip();
        this.sliceSorted = cc.getSliceSorted();
        this.uEdges = cc.getUEdges();
        this.dEdges = cc.getDEdges();
        this.corners = cc.getCorners();
        this.udEdges = (this.sliceSorted < Defs.N_PERM_4) ? cc.getUdEdges() : -1;
        
        int flipsliceIdx = Defs.N_FLIP * (this.sliceSorted / Defs.N_PERM_4) + this.flip;
        this.flipsliceClassidx = Symmetries.flipsliceClassidx[flipsliceIdx];
        this.flipsliceSym = Symmetries.flipsliceSym[flipsliceIdx];
        this.flipsliceRep = Symmetries.flipsliceRep[this.flipsliceClassidx];
        
        this.cornerClassidx = Symmetries.cornerClassidx[this.corners];
        this.cornerSym = Symmetries.cornerSym[this.corners];
        this.cornerRep = Symmetries.cornerRep[this.cornerClassidx];
    }
    
    public int getDepthPhase1() {
        int slice = this.sliceSorted / Defs.N_PERM_4;
        int flip = this.flip;
        int twist = this.twist;
        
        int flipslice = Defs.N_FLIP * slice + flip;
        int classidx = Symmetries.flipsliceClassidx[flipslice];
        int sym = Symmetries.flipsliceSym[flipslice];
        int depthMod3 = Pruning.getFlipsliceTwistDepth3(Defs.N_TWIST * classidx + Symmetries.twistConj[(twist << 4) + sym]);
        
        int depth = 0;
        while (flip != SOLVED || slice != SOLVED || twist != SOLVED) {
            if (depth >= 20) return 20;
            if (depthMod3 == 0) depthMod3 = 3;
            
            boolean foundMove = false;
            for (Move m : Move.values()) {
                int moveIdx = m.getValue();
                int twist1 = Moves.twistMove[Defs.N_MOVE * twist + moveIdx];
                int flip1 = Moves.flipMove[Defs.N_MOVE * flip + moveIdx];
                int slice1 = Moves.sliceSortedMove[Defs.N_MOVE * slice * Defs.N_PERM_4 + moveIdx] / Defs.N_PERM_4;
                
                int flipslice1 = Defs.N_FLIP * slice1 + flip1;
                int classidx1 = Symmetries.flipsliceClassidx[flipslice1];
                int sym1 = Symmetries.flipsliceSym[flipslice1];
                
                if (Pruning.getFlipsliceTwistDepth3(Defs.N_TWIST * classidx1 + Symmetries.twistConj[(twist1 << 4) + sym1]) == depthMod3 - 1) {
                    depth++;
                    twist = twist1;
                    flip = flip1;
                    slice = slice1;
                    depthMod3--;
                    foundMove = true;
                    break;
                }
            }
            if (!foundMove) return depth;
        }
        return depth;
    }
    
    public static int getDepthPhase2(int corners, int udEdges) {
        int classidx = Symmetries.cornerClassidx[corners];
        int sym = Symmetries.cornerSym[corners];
        int depthMod3 = Pruning.getCornersUdEdgesDepth3(Defs.N_UD_EDGES * classidx + Symmetries.udEdgesConj[(udEdges << 4) + sym]);
        
        if (depthMod3 == 3) return 15;//11;
        
        int depth = 0;
        while (corners != SOLVED || udEdges != SOLVED) {
            if (depth >= 20) return 20;
            if (depthMod3 == 0) depthMod3 = 3;
            
            Move[] phase2Moves = {Move.U1, Move.U2, Move.U3, Move.R2, Move.F2, Move.D1, Move.D2, Move.D3, Move.L2, Move.B2};
            boolean foundMove = false;
            for (Move m : phase2Moves) {
                int moveIdx = m.getValue();
                int corners1 = Moves.cornersMove[Defs.N_MOVE * corners + moveIdx];
                int udEdges1 = Moves.udEdgesMove[Defs.N_MOVE * udEdges + moveIdx];
                
                int classidx1 = Symmetries.cornerClassidx[corners1];
                int sym1 = Symmetries.cornerSym[corners1];
                
                if (Pruning.getCornersUdEdgesDepth3(Defs.N_UD_EDGES * classidx1 + Symmetries.udEdgesConj[(udEdges1 << 4) + sym1]) == depthMod3 - 1) {
                    depth++;
                    corners = corners1;
                    udEdges = udEdges1;
                    depthMod3--;
                    foundMove = true;
                    break;
                }
            }
            if (!foundMove) return depth;
        }
        return depth;
    }
    
    public static void createPhase2EdgemergeTable() {
        String fname = "phase2_edgemerge";
        File file = new File(Defs.FOLDER, fname);
        
        if (!file.exists()) {
            uEdgesPlusDEdgesToUdEdges = new short[Defs.N_U_EDGES_PHASE2 * Defs.N_PERM_4];
            
            CubieCube cU = new CubieCube();
            CubieCube cD = new CubieCube();
            CubieCube cUd = new CubieCube();
            
            Edge[] edgeU = {Edge.UR, Edge.UF, Edge.UL, Edge.UB};
            Edge[] edgeD = {Edge.DR, Edge.DF, Edge.DL, Edge.DB};
            Edge[] edgeUd = {Edge.UR, Edge.UF, Edge.UL, Edge.UB, Edge.DR, Edge.DF, Edge.DL, Edge.DB};
            
            for (int i = 0; i < Defs.N_U_EDGES_PHASE2; i++) {
                cU.setUEdges(i);
                for (int j = 0; j < Defs.N_CHOOSE_8_4; j++) {
                    cD.setDEdges(j * Defs.N_PERM_4);
                    boolean invalid = false;
                    
                    for (Edge e : edgeUd) {
                        int eIdx = e.getValue();
                        cUd.ep[eIdx] = null;
                        if (contains(edgeU, cU.ep[eIdx])) cUd.ep[eIdx] = cU.ep[eIdx];
                        if (contains(edgeD, cD.ep[eIdx])) cUd.ep[eIdx] = cD.ep[eIdx];
                        if (cUd.ep[eIdx] == null) { invalid = true; break; }
                    }
                    
                    if (!invalid) {
                        for (int k = 0; k < Defs.N_PERM_4; k++) {
                            cD.setDEdges(j * Defs.N_PERM_4 + k);
                            for (Edge e : edgeUd) {
                                int eIdx = e.getValue();
                                if (contains(edgeU, cU.ep[eIdx])) cUd.ep[eIdx] = cU.ep[eIdx];
                                if (contains(edgeD, cD.ep[eIdx])) cUd.ep[eIdx] = cD.ep[eIdx];
                            }
                            uEdgesPlusDEdgesToUdEdges[Defs.N_PERM_4 * i + k] = (short) cUd.getUdEdges();
                        }
                    }
                }
            }
            
            try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
                for (short value : uEdgesPlusDEdgesToUdEdges) dos.writeShort(value);
            } catch (IOException e) { e.printStackTrace(); }
        } else {
            try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
                uEdgesPlusDEdgesToUdEdges = new short[Defs.N_U_EDGES_PHASE2 * Defs.N_PERM_4];
                for (int i = 0; i < uEdgesPlusDEdgesToUdEdges.length; i++) uEdgesPlusDEdgesToUdEdges[i] = dis.readShort();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }
    
    private static boolean contains(Edge[] array, Edge value) {
        if (value == null) return false;
        for (Edge edge : array) if (edge == value) return true;
        return false;
    }
    
    public static int getUdEdgesFromUAndD(int uEdges, int k) {
        return uEdgesPlusDEdgesToUdEdges[Defs.N_PERM_4 * uEdges + k] & 0xFFFF;
    }
    
    static { createPhase2EdgemergeTable(); }
}
