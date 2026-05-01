package rubikscube;

import rubikscube.enums.Color;
import rubikscube.enums.Corner;
import rubikscube.enums.Edge;
import rubikscube.enums.Facelet;

public class FaceCube {
    
    private Color[] f;
    
    public FaceCube() {
        f = new Color[54];
        int index = 0;
        for (int i = 0; i < 9; i++) f[index++] = Color.U;
        for (int i = 0; i < 9; i++) f[index++] = Color.R;
        for (int i = 0; i < 9; i++) f[index++] = Color.F;
        for (int i = 0; i < 9; i++) f[index++] = Color.D;
        for (int i = 0; i < 9; i++) f[index++] = Color.L;
        for (int i = 0; i < 9; i++) f[index++] = Color.B;
    }
    
    public Color[] getFacelets() { return f; }
    
    public void setFacelet(int index, Color color) {
        if (index >= 0 && index < 54) f[index] = color;
    }
    
    public Color getFacelet(int index) {
        return (index >= 0 && index < 54) ? f[index] : null;
    }
    
    @Override
    public String toString() { return toFaceletString(); }
    
    public Object fromString(String s) {
        if (s.length() < 54) return "Error: String contains less than 54 facelets.";
        if (s.length() > 54) return "Error: String contains more than 54 facelets.";
        
        int[] cnt = new int[6];
        for (int i = 0; i < 54; i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case 'U': f[i] = Color.U; cnt[0]++; break;
                case 'R': f[i] = Color.R; cnt[1]++; break;
                case 'F': f[i] = Color.F; cnt[2]++; break;
                case 'D': f[i] = Color.D; cnt[3]++; break;
                case 'L': f[i] = Color.L; cnt[4]++; break;
                case 'B': f[i] = Color.B; cnt[5]++; break;
                default: return "Error: Invalid character '" + ch + "'.";
            }
        }
        for (int count : cnt) {
            if (count != 9) return "Error: Not exactly 9 facelets of each color.";
        }
        return true;
    }
    
    public String toFaceletString() {
        StringBuilder sb = new StringBuilder(54);
        for (int i = 0; i < 54; i++) {
            switch (f[i]) {
                case U: sb.append('U'); break;
                case R: sb.append('R'); break;
                case F: sb.append('F'); break;
                case D: sb.append('D'); break;
                case L: sb.append('L'); break;
                case B: sb.append('B'); break;
            }
        }
        return sb.toString();
    }
    
    public CubieCube toCubieCube() {
        CubieCube cc = new CubieCube();
        
        for (Corner i : Corner.values()) {
            int iVal = i.getValue();
            Facelet[] fac = Defs.CORNER_FACELET[iVal];
            int ori;
            for (ori = 0; ori < 3; ori++) {
                Color color = f[fac[ori].getValue()];
                if (color == Color.U || color == Color.D) break;
            }
            Color col1 = f[fac[(ori + 1) % 3].getValue()];
            Color col2 = f[fac[(ori + 2) % 3].getValue()];
            for (Corner j : Corner.values()) {
                Color[] col = Defs.CORNER_COLOR[j.getValue()];
                if (col1 == col[1] && col2 == col[2]) {
                    cc.cp[iVal] = j;
                    cc.co[iVal] = (byte)ori;
                    break;
                }
            }
        }
        
        for (Edge i : Edge.values()) {
            int iVal = i.getValue();
            for (Edge j : Edge.values()) {
                Facelet[] edgeFac = Defs.EDGE_FACELET[iVal];
                Color[] edgeCol = Defs.EDGE_COLOR[j.getValue()];
                if (f[edgeFac[0].getValue()] == edgeCol[0] && f[edgeFac[1].getValue()] == edgeCol[1]) {
                    cc.ep[iVal] = j;
                    cc.eo[iVal] = 0;
                    break;
                }
                if (f[edgeFac[0].getValue()] == edgeCol[1] && f[edgeFac[1].getValue()] == edgeCol[0]) {
                    cc.ep[iVal] = j;
                    cc.eo[iVal] = 1;
                    break;
                }
            }
        }
        return cc;
    }
}
