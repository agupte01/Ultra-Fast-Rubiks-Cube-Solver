package rubikscube;

import rubikscube.enums.Corner;
import rubikscube.enums.Edge;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CubieCube {
    
    public Corner[] cp;
    public byte[] co;
    public Edge[] ep;
    public byte[] eo;
    
    public static final String CUBE_OK = "OK";
    
    private static final Corner[] cpU = {Corner.UBR, Corner.URF, Corner.UFL, Corner.ULB, Corner.DFR, Corner.DLF, Corner.DBL, Corner.DRB};
    private static final byte[] coU = {0, 0, 0, 0, 0, 0, 0, 0};
    private static final Edge[] epU = {Edge.UB, Edge.UR, Edge.UF, Edge.UL, Edge.DR, Edge.DF, Edge.DL, Edge.DB, Edge.FR, Edge.FL, Edge.BL, Edge.BR};
    private static final byte[] eoU = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    private static final Corner[] cpR = {Corner.DFR, Corner.UFL, Corner.ULB, Corner.URF, Corner.DRB, Corner.DLF, Corner.DBL, Corner.UBR};
    private static final byte[] coR = {2, 0, 0, 1, 1, 0, 0, 2};
    private static final Edge[] epR = {Edge.FR, Edge.UF, Edge.UL, Edge.UB, Edge.BR, Edge.DF, Edge.DL, Edge.DB, Edge.DR, Edge.FL, Edge.BL, Edge.UR};
    private static final byte[] eoR = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    private static final Corner[] cpF = {Corner.UFL, Corner.DLF, Corner.ULB, Corner.UBR, Corner.URF, Corner.DFR, Corner.DBL, Corner.DRB};
    private static final byte[] coF = {1, 2, 0, 0, 2, 1, 0, 0};
    private static final Edge[] epF = {Edge.UR, Edge.FL, Edge.UL, Edge.UB, Edge.DR, Edge.FR, Edge.DL, Edge.DB, Edge.UF, Edge.DF, Edge.BL, Edge.BR};
    private static final byte[] eoF = {0, 1, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0};
    
    private static final Corner[] cpD = {Corner.URF, Corner.UFL, Corner.ULB, Corner.UBR, Corner.DLF, Corner.DBL, Corner.DRB, Corner.DFR};
    private static final byte[] coD = {0, 0, 0, 0, 0, 0, 0, 0};
    private static final Edge[] epD = {Edge.UR, Edge.UF, Edge.UL, Edge.UB, Edge.DF, Edge.DL, Edge.DB, Edge.DR, Edge.FR, Edge.FL, Edge.BL, Edge.BR};
    private static final byte[] eoD = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    private static final Corner[] cpL = {Corner.URF, Corner.ULB, Corner.DBL, Corner.UBR, Corner.DFR, Corner.UFL, Corner.DLF, Corner.DRB};
    private static final byte[] coL = {0, 1, 2, 0, 0, 2, 1, 0};
    private static final Edge[] epL = {Edge.UR, Edge.UF, Edge.BL, Edge.UB, Edge.DR, Edge.DF, Edge.FL, Edge.DB, Edge.FR, Edge.UL, Edge.DL, Edge.BR};
    private static final byte[] eoL = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    private static final Corner[] cpB = {Corner.URF, Corner.UFL, Corner.UBR, Corner.DRB, Corner.DFR, Corner.DLF, Corner.ULB, Corner.DBL};
    private static final byte[] coB = {0, 0, 1, 2, 0, 0, 2, 1};
    private static final Edge[] epB = {Edge.UR, Edge.UF, Edge.UL, Edge.BR, Edge.DR, Edge.DF, Edge.DL, Edge.BL, Edge.FR, Edge.FL, Edge.UB, Edge.DB};
    private static final byte[] eoB = {0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 1};
    
    public static final CubieCube[] basicMoveCube = new CubieCube[6];
    public static final CubieCube[] moveCube = new CubieCube[18];
    
    static {
        basicMoveCube[0] = new CubieCube(cpU, coU, epU, eoU);
        basicMoveCube[1] = new CubieCube(cpR, coR, epR, eoR);
        basicMoveCube[2] = new CubieCube(cpF, coF, epF, eoF);
        basicMoveCube[3] = new CubieCube(cpD, coD, epD, eoD);
        basicMoveCube[4] = new CubieCube(cpL, coL, epL, eoL);
        basicMoveCube[5] = new CubieCube(cpB, coB, epB, eoB);
        
        for (int c = 0; c < 6; c++) {
            CubieCube cc = new CubieCube();
            for (int k = 0; k < 3; k++) {
                cc.multiply(basicMoveCube[c]);
                moveCube[3 * c + k] = new CubieCube(cc.cp, cc.co, cc.ep, cc.eo);
            }
        }
    }
    
    public CubieCube() {
        cp = new Corner[8];
        for (int i = 0; i < 8; i++) cp[i] = Corner.values()[i];
        co = new byte[8];
        ep = new Edge[12];
        for (int i = 0; i < 12; i++) ep[i] = Edge.values()[i];
        eo = new byte[12];
    }
    
    public CubieCube(Corner[] cp, byte[] co, Edge[] ep, byte[] eo) {
        this.cp = new Corner[8];
        System.arraycopy(cp, 0, this.cp, 0, 8);
        this.co = new byte[8];
        System.arraycopy(co, 0, this.co, 0, 8);
        this.ep = new Edge[12];
        System.arraycopy(ep, 0, this.ep, 0, 12);
        this.eo = new byte[12];
        System.arraycopy(eo, 0, this.eo, 0, 12);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CubieCube)) return false;
        CubieCube other = (CubieCube) obj;
        for (int i = 0; i < 8; i++) if (cp[i] != other.cp[i] || co[i] != other.co[i]) return false;
        for (int i = 0; i < 12; i++) if (ep[i] != other.ep[i] || eo[i] != other.eo[i]) return false;
        return true;
    }
    
    public FaceCube toFaceletCube() {
        FaceCube fc = new FaceCube();
        for (Corner i : Corner.values()) {
            int iOrd = i.getValue();
            Corner j = cp[iOrd];
            int ori = co[iOrd];
            for (int k = 0; k < 3; k++) {
                fc.setFacelet(Defs.CORNER_FACELET[iOrd][(k + ori) % 3].getValue(), Defs.CORNER_COLOR[j.getValue()][k]);
            }
        }
        for (Edge i : Edge.values()) {
            int iOrd = i.getValue();
            Edge j = ep[iOrd];
            int ori = eo[iOrd];
            for (int k = 0; k < 2; k++) {
                fc.setFacelet(Defs.EDGE_FACELET[iOrd][(k + ori) % 2].getValue(), Defs.EDGE_COLOR[j.getValue()][k]);
            }
        }
        return fc;
    }
    
    public void cornerMultiply(CubieCube b) {
        Corner[] cPerm = new Corner[8];
        byte[] cOri = new byte[8];
        for (Corner c : Corner.values()) {
            int cOrd = c.getValue();
            cPerm[cOrd] = cp[b.cp[cOrd].getValue()];
            byte oriA = co[b.cp[cOrd].getValue()];
            byte oriB = b.co[cOrd];
            byte ori = 0;
            if (oriA < 3 && oriB < 3) ori = (byte)((oriA + oriB) % 3);
            else if (oriA < 3 && oriB >= 3) { ori = (byte)(oriA + oriB); if (ori >= 6) ori -= 3; }
            else if (oriA >= 3 && oriB < 3) { ori = (byte)(oriA - oriB); if (ori < 3) ori += 3; }
            else { ori = (byte)(oriA - oriB); if (ori < 0) ori += 3; }
            cOri[cOrd] = ori;
        }
        System.arraycopy(cPerm, 0, cp, 0, 8);
        System.arraycopy(cOri, 0, co, 0, 8);
    }
    
    public void edgeMultiply(CubieCube b) {
        Edge[] ePerm = new Edge[12];
        byte[] eOri = new byte[12];
        for (Edge e : Edge.values()) {
            int eOrd = e.getValue();
            ePerm[eOrd] = ep[b.ep[eOrd].getValue()];
            eOri[eOrd] = (byte)((b.eo[eOrd] + eo[b.ep[eOrd].getValue()]) % 2);
        }
        System.arraycopy(ePerm, 0, ep, 0, 12);
        System.arraycopy(eOri, 0, eo, 0, 12);
    }
    
    public void multiply(CubieCube b) {
        cornerMultiply(b);
        edgeMultiply(b);
    }
    
    public void invCubieCube(CubieCube d) {
        for (Edge e : Edge.values()) d.ep[ep[e.getValue()].getValue()] = e;
        for (Edge e : Edge.values()) d.eo[e.getValue()] = eo[d.ep[e.getValue()].getValue()];
        for (Corner c : Corner.values()) d.cp[cp[c.getValue()].getValue()] = c;
        for (Corner c : Corner.values()) {
            byte ori = co[d.cp[c.getValue()].getValue()];
            if (ori >= 3) d.co[c.getValue()] = ori;
            else { d.co[c.getValue()] = (byte)(-ori); if (d.co[c.getValue()] < 0) d.co[c.getValue()] += 3; }
        }
    }
    
    public int cornerParity() {
        int s = 0;
        for (int i = 7; i > 0; i--) for (int j = i - 1; j >= 0; j--) if (cp[j].getValue() > cp[i].getValue()) s++;
        return s % 2;
    }
    
    public int edgeParity() {
        int s = 0;
        for (int i = 11; i > 0; i--) for (int j = i - 1; j >= 0; j--) if (ep[j].getValue() > ep[i].getValue()) s++;
        return s % 2;
    }
    
    public List<Integer> symmetries() {
        List<Integer> s = new ArrayList<>();
        CubieCube d = new CubieCube();
        for (int j = 0; j < Defs.N_SYM; j++) {
            CubieCube c = new CubieCube(Symmetries.symCube[j].cp, Symmetries.symCube[j].co, Symmetries.symCube[j].ep, Symmetries.symCube[j].eo);
            c.multiply(this);
            c.multiply(Symmetries.symCube[Symmetries.invIdx[j]]);
            if (this.equals(c)) s.add(j);
            c.invCubieCube(d);
            if (this.equals(d)) s.add(j + Defs.N_SYM);
        }
        return s;
    }
    
    public int getTwist() {
        int ret = 0;
        for (int i = 0; i < 7; i++) ret = 3 * ret + co[i];
        return ret;
    }
    
    public void setTwist(int twist) {
        int twistParity = 0;
        for (int i = 6; i >= 0; i--) { co[i] = (byte)(twist % 3); twistParity += co[i]; twist /= 3; }
        co[7] = (byte)((3 - twistParity % 3) % 3);
    }
    
    public int getFlip() {
        int ret = 0;
        for (int i = 0; i < 11; i++) ret = 2 * ret + eo[i];
        return ret;
    }
    
    public void setFlip(int flip) {
        int flipParity = 0;
        for (int i = 10; i >= 0; i--) { eo[i] = (byte)(flip % 2); flipParity += eo[i]; flip /= 2; }
        eo[11] = (byte)((2 - flipParity % 2) % 2);
    }
    
    public int getSlice() {
        int a = 0, x = 0;
        for (int j = 11; j >= 0; j--) {
            if (ep[j].getValue() >= 8 && ep[j].getValue() <= 11) { a += Misc.cNk(11 - j, x + 1); x++; }
        }
        return a;
    }
    
    public void setSlice(int idx) {
        Edge[] sliceEdge = {Edge.FR, Edge.FL, Edge.BL, Edge.BR};
        Edge[] otherEdge = {Edge.UR, Edge.UF, Edge.UL, Edge.UB, Edge.DR, Edge.DF, Edge.DL, Edge.DB};
        for (int i = 0; i < 12; i++) ep[i] = null;
        int x = 4;
        for (int j = 0; j < 12; j++) {
            if (idx - Misc.cNk(11 - j, x) >= 0) { ep[j] = sliceEdge[4 - x]; idx -= Misc.cNk(11 - j, x); x--; }
        }
        x = 0;
        for (int j = 0; j < 12; j++) if (ep[j] == null) { ep[j] = otherEdge[x]; x++; }
    }
    
    public int getSliceSorted() {
        int a = 0, x = 0;
        int[] edge4 = new int[4];
        for (int j = 11; j >= 0; j--) {
            if (ep[j].getValue() >= 8 && ep[j].getValue() <= 11) { a += Misc.cNk(11 - j, x + 1); edge4[3 - x] = ep[j].getValue(); x++; }
        }
        int b = 0;
        for (int j = 3; j > 0; j--) { int k = 0; while (edge4[j] != j + 8) { Misc.rotateLeft(edge4, 0, j); k++; } b = (j + 1) * b + k; }
        return 24 * a + b;
    }
    
    public void setSliceSorted(int idx) {
        Edge[] sliceEdge = {Edge.FR, Edge.FL, Edge.BL, Edge.BR};
        Edge[] otherEdge = {Edge.UR, Edge.UF, Edge.UL, Edge.UB, Edge.DR, Edge.DF, Edge.DL, Edge.DB};
        int b = idx % 24, a = idx / 24;
        for (int i = 0; i < 12; i++) ep[i] = null;
        int j = 1;
        while (j < 4) { int k = b % (j + 1); b /= j + 1; while (k > 0) { Misc.rotateRight(sliceEdge, 0, j); k--; } j++; }
        int x = 4;
        for (j = 0; j < 12; j++) { if (a - Misc.cNk(11 - j, x) >= 0) { ep[j] = sliceEdge[4 - x]; a -= Misc.cNk(11 - j, x); x--; } }
        x = 0;
        for (j = 0; j < 12; j++) if (ep[j] == null) { ep[j] = otherEdge[x]; x++; }
    }
    
    public int getCorners() {
        Corner[] perm = new Corner[8];
        System.arraycopy(cp, 0, perm, 0, 8);
        int b = 0;
        for (int j = 7; j > 0; j--) { int k = 0; while (perm[j].getValue() != j) { Misc.rotateLeft(perm, 0, j); k++; } b = (j + 1) * b + k; }
        return b;
    }
    
    public void setCorners(int idx) {
        for (int i = 0; i < 8; i++) cp[i] = Corner.values()[i];
        for (int j = 0; j < 8; j++) { int k = idx % (j + 1); idx /= j + 1; while (k > 0) { Misc.rotateRight(cp, 0, j); k--; } }
    }
    
    public int getUdEdges() {
        Edge[] perm = new Edge[8];
        System.arraycopy(ep, 0, perm, 0, 8);
        int b = 0;
        for (int j = 7; j > 0; j--) { int k = 0; while (perm[j].getValue() != j) { Misc.rotateLeft(perm, 0, j); k++; } b = (j + 1) * b + k; }
        return b;
    }
    
    public void setUdEdges(int idx) {
        for (int i = 0; i < 8; i++) ep[i] = Edge.values()[i];
        for (int j = 0; j < 8; j++) { int k = idx % (j + 1); idx /= j + 1; while (k > 0) { Misc.rotateRight(ep, 0, j); k--; } }
    }
    
    public int getUEdges() {
        int a = 0, x = 0;
        int[] edge4 = new int[4];
        Edge[] epMod = new Edge[12];
        System.arraycopy(ep, 0, epMod, 0, 12);
        for (int j = 0; j < 4; j++) Misc.rotateRight(epMod, 0, 11);
        for (int j = 11; j >= 0; j--) {
            if (epMod[j].getValue() >= 0 && epMod[j].getValue() <= 3) { a += Misc.cNk(11 - j, x + 1); edge4[3 - x] = epMod[j].getValue(); x++; }
        }
        int b = 0;
        for (int j = 3; j > 0; j--) { int k = 0; while (edge4[j] != j) { Misc.rotateLeft(edge4, 0, j); k++; } b = (j + 1) * b + k; }
        return 24 * a + b;
    }
    
    public void setUEdges(int idx) {
        Edge[] sliceEdge = {Edge.UR, Edge.UF, Edge.UL, Edge.UB};
        Edge[] otherEdge = {Edge.DR, Edge.DF, Edge.DL, Edge.DB, Edge.FR, Edge.FL, Edge.BL, Edge.BR};
        int b = idx % 24, a = idx / 24;
        for (int i = 0; i < 12; i++) ep[i] = null;
        int j = 1;
        while (j < 4) { int k = b % (j + 1); b /= j + 1; while (k > 0) { Misc.rotateRight(sliceEdge, 0, j); k--; } j++; }
        int x = 4;
        for (j = 0; j < 12; j++) { if (a - Misc.cNk(11 - j, x) >= 0) { ep[j] = sliceEdge[4 - x]; a -= Misc.cNk(11 - j, x); x--; } }
        x = 0;
        for (j = 0; j < 12; j++) if (ep[j] == null) { ep[j] = otherEdge[x]; x++; }
        for (j = 0; j < 4; j++) Misc.rotateLeft(ep, 0, 11);
    }
    
    public int getDEdges() {
        int a = 0, x = 0;
        int[] edge4 = new int[4];
        Edge[] epMod = new Edge[12];
        System.arraycopy(ep, 0, epMod, 0, 12);
        for (int j = 0; j < 4; j++) Misc.rotateRight(epMod, 0, 11);
        for (int j = 11; j >= 0; j--) {
            if (epMod[j].getValue() >= 4 && epMod[j].getValue() <= 7) { a += Misc.cNk(11 - j, x + 1); edge4[3 - x] = epMod[j].getValue(); x++; }
        }
        int b = 0;
        for (int j = 3; j > 0; j--) { int k = 0; while (edge4[j] != j + 4) { Misc.rotateLeft(edge4, 0, j); k++; } b = (j + 1) * b + k; }
        return 24 * a + b;
    }
    
    public void setDEdges(int idx) {
        Edge[] sliceEdge = {Edge.DR, Edge.DF, Edge.DL, Edge.DB};
        Edge[] otherEdge = {Edge.FR, Edge.FL, Edge.BL, Edge.BR, Edge.UR, Edge.UF, Edge.UL, Edge.UB};
        int b = idx % 24, a = idx / 24;
        for (int i = 0; i < 12; i++) ep[i] = null;
        int j = 1;
        while (j < 4) { int k = b % (j + 1); b /= j + 1; while (k > 0) { Misc.rotateRight(sliceEdge, 0, j); k--; } j++; }
        int x = 4;
        for (j = 0; j < 12; j++) { if (a - Misc.cNk(11 - j, x) >= 0) { ep[j] = sliceEdge[4 - x]; a -= Misc.cNk(11 - j, x); x--; } }
        x = 0;
        for (j = 0; j < 12; j++) if (ep[j] == null) { ep[j] = otherEdge[x]; x++; }
        for (j = 0; j < 4; j++) Misc.rotateLeft(ep, 0, 11);
    }
    
    public void randomize() {
        Random rand = new Random();
        setEdges(rand.nextInt(479001600));
        int p = edgeParity();
        while (true) { setCorners(rand.nextInt(40320)); if (p == cornerParity()) break; }
        setFlip(rand.nextInt(2048));
        setTwist(rand.nextInt(2187));
    }
    
    private void setEdges(int idx) {
        for (int i = 0; i < 12; i++) ep[i] = Edge.values()[i];
        for (int j = 0; j < 12; j++) { int k = idx % (j + 1); idx /= j + 1; while (k > 0) { Misc.rotateRight(ep, 0, j); k--; } }
    }
    
    public String verify() {
        int[] edgeCount = new int[12];
        for (Edge e : Edge.values()) edgeCount[ep[e.getValue()].getValue()]++;
        for (int i = 0; i < 12; i++) if (edgeCount[i] != 1) return "Error: Some edges are undefined.";
        int s = 0;
        for (Edge e : Edge.values()) s += eo[e.getValue()];
        if (s % 2 != 0) return "Error: Total edge flip is wrong.";
        int[] cornerCount = new int[8];
        for (Corner c : Corner.values()) cornerCount[cp[c.getValue()].getValue()]++;
        for (int i = 0; i < 8; i++) if (cornerCount[i] != 1) return "Error: Some corners are undefined.";
        s = 0;
        for (Corner c : Corner.values()) s += co[c.getValue()];
        if (s % 3 != 0) return "Error: Total corner twist is wrong.";
        if (edgeParity() != cornerParity()) return "Error: Wrong edge and corner parity";
        return CUBE_OK;
    }
}
