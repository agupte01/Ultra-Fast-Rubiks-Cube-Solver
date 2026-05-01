package rubikscube;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;


public class Solver {

    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();
        if (args.length != 2) {
            System.err.println("Usage: java rubikscube.Solver <input_file> <output_file>");
            System.exit(1);
        }

        String inputFile = args[0];
        String outputFile = args[1];

        try {
            Moves.init();
            Pruning.init();

            String colorString = ScrambleParser.parseScrambleTxt(inputFile);
            String faceString = ScrambleParser.colorToFace(colorString);

            FaceCube fc = new FaceCube();
            Object result = fc.fromString(faceString);
            if (!result.equals(true)) {
                System.err.println("Error: Invalid cube - " + result);
                System.exit(1);
            }

            CubieCube cc = fc.toCubieCube();
            String verifyResult = cc.verify();
            if (!verifyResult.equals(CubieCube.CUBE_OK)) {
                System.err.println("Error: Cube verification failed - " + verifyResult);
                System.exit(1);
            }

            String solution = solve(faceString, 24, 60.0);
            String moves = solution.split("\\(")[0].trim();

            StringBuilder translated = new StringBuilder();
            for (String move : moves.split("\\s+")) {
                if (move.isEmpty())
                    continue;
                char face = move.charAt(0);
                int count = move.charAt(1) - '0';
                for (int i = 0; i < count; i++) {
                    translated.append(face);
                }
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
                writer.println(translated.toString());
            }
            long endTime = System.currentTimeMillis();
            double totalSeconds = (endTime - startTime) / 1000.0;
            System.out.printf("Solution found in %.3f seconds%n", totalSeconds);

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    public static String solve(String cubestring, int maxLength, double timeout) {
        FaceCube fc = new FaceCube();
        Object result = fc.fromString(cubestring);
        if (!result.equals(true)) {
            return result.toString();
        }

        CubieCube cc = fc.toCubieCube();
        String s = cc.verify();
        if (!s.equals(CubieCube.CUBE_OK)) {
            return s;
        }

        List<Thread> myThreads = new ArrayList<>();
        long startTime = System.nanoTime();

        AtomicInteger shortestLength = new AtomicInteger(999);
        List<List<Move>> solutions = Collections.synchronizedList(new ArrayList<>());
        AtomicBoolean terminated = new AtomicBoolean(false);

        List<Integer> syms = cc.symmetries();
        List<Integer> tr = new ArrayList<>();

        Set<Integer> rotSyms = new HashSet<>();
        rotSyms.add(16);
        rotSyms.add(20);
        rotSyms.add(24);
        rotSyms.add(28);

        boolean hasRotSym = false;
        for (int sym : syms) {
            if (rotSyms.contains(sym)) {
                hasRotSym = true;
                break;
            }
        }

        if (hasRotSym) {
            tr.add(0);
            tr.add(3);
        } else {
            for (int i = 0; i < 6; i++) {
                tr.add(i);
            }
        }

        boolean hasAntiSym = false;
        for (int sym : syms) {
            if (sym >= 48 && sym < 96) {
                hasAntiSym = true;
                break;
            }
        }

        if (hasAntiSym) {
            List<Integer> filtered = new ArrayList<>();
            for (int i : tr) {
                if (i < 3) {
                    filtered.add(i);
                }
            }
            tr = filtered;
        }

        for (int i : tr) {
            SolverThread th = new SolverThread(cc, i % 3, i / 3, maxLength, timeout,
                    startTime, solutions, terminated, shortestLength);
            myThreads.add(th);
            th.start();
        }

        for (Thread t : myThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }


        if (solutions.isEmpty() && !Pruning.isPhase1Extended()) {
            Pruning.extendPhase1Table();
            
     
            myThreads.clear();
            solutions.clear();
            terminated.set(false);
            shortestLength.set(999);
            startTime = System.nanoTime();
            
            for (int i : tr) {
                SolverThread th = new SolverThread(cc, i % 3, i / 3, maxLength, timeout,
                        startTime, solutions, terminated, shortestLength);
                myThreads.add(th);
                th.start();
            }
            
            for (Thread t : myThreads) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }

        StringBuilder result1 = new StringBuilder();
        if (solutions.size() > 0) {
            List<Move> lastSolution = solutions.get(solutions.size() - 1);
            for (Move m : lastSolution) {
                result1.append(m.name()).append(" ");
            }
        }

        return result1.toString() + "(" + (result1.length() / 3) + "f)";
    }
}

class SolverThread extends Thread {

    private CubieCube cbCube;
    private CoordCube coCube;
    private int rot;
    private int inv;
    private List<Move> sofarPhase1;
    private List<Move> sofarPhase2;
    private boolean phase2Done;
    private final Object lock = new Object();
    private int retLength;
    private double timeout;
    private long startTime;
    private int cornerSave;

    private List<List<Move>> solutions;
    private AtomicBoolean terminated;
    private AtomicInteger shortestLength;

    public SolverThread(CubieCube cbCube, int rot, int inv, int retLength, double timeout,
            long startTime, List<List<Move>> solutions, AtomicBoolean terminated,
            AtomicInteger shortestLength) {
        this.cbCube = cbCube;
        this.rot = rot;
        this.inv = inv;
        this.retLength = retLength;
        this.timeout = timeout;
        this.startTime = startTime;
        this.solutions = solutions;
        this.terminated = terminated;
        this.shortestLength = shortestLength;
        this.cornerSave = 0;
    }

    private void searchPhase2(int corners, int udEdges, int sliceSorted, int dist, int togoPhase2) {
        if (terminated.get() || phase2Done)
            return;

        if (togoPhase2 == 0) {
            if (sliceSorted != 0 || corners != 0 || udEdges != 0)
                return;
            synchronized (lock) {
                List<Move> man = new ArrayList<>(sofarPhase1);
                man.addAll(sofarPhase2);

                if (solutions.isEmpty() || solutions.get(solutions.size() - 1).size() > man.size()) {
                    if (inv == 1) {
                        Collections.reverse(man);
                        for (int i = 0; i < man.size(); i++) {
                            Move m = man.get(i);
                            int moveIdx = m.getValue();
                            man.set(i, Move.values()[(moveIdx / 3) * 3 + (2 - moveIdx % 3)]);
                        }
                    }

                    for (int i = 0; i < man.size(); i++) {
                        Move m = man.get(i);
                        man.set(i, Move.values()[Symmetries.conjMove[Defs.N_MOVE * 16 * rot + m.getValue()]]);
                    }

                    solutions.add(man);
                    shortestLength.set(man.size());
                }

                if (shortestLength.get() <= retLength) {
                    terminated.set(true);
                }
            }
            phase2Done = true;
        } else {
            for (Move m : Move.values()) {
                if (m == Move.R1 || m == Move.R3 || m == Move.F1 || m == Move.F3 ||
                        m == Move.L1 || m == Move.L3 || m == Move.B1 || m == Move.B3) {
                    continue;
                }

                if (!sofarPhase2.isEmpty()) {
                    int diff = sofarPhase2.get(sofarPhase2.size() - 1).getValue() / 3 - m.getValue() / 3;
                    if (diff == 0 || diff == 3 || diff == -3)
                        continue;
                } else if (!sofarPhase1.isEmpty()) {
                    int diff = sofarPhase1.get(sofarPhase1.size() - 1).getValue() / 3 - m.getValue() / 3;
                    if (diff == 0 || diff == 3 || diff == -3)
                        continue;
                }

                int cornersNew = Moves.cornersMove[18 * corners + m.getValue()] & 0xFFFF;
                int udEdgesNew = Moves.udEdgesMove[18 * udEdges + m.getValue()] & 0xFFFF;
                int sliceSortedNew = Moves.sliceSortedMove[18 * sliceSorted + m.getValue()] & 0xFFFF;

                int classidx = Symmetries.cornerClassidx[cornersNew] & 0xFFFF;
                int sym = Symmetries.cornerSym[cornersNew] & 0xFF;
                int distNewMod3 = Pruning.getCornersUdEdgesDepth3(
                        40320 * classidx + (Symmetries.udEdgesConj[(udEdgesNew << 4) + sym] & 0xFFFF));
                int distNew;
                if (distNewMod3 == 3) {
                    distNew = 15;//11;
                } else {
                    int distIdx = 3 * dist + distNewMod3;
                    distNew = (distIdx >= 0 && distIdx < 60) ? Pruning.distance[distIdx] : 11;
                }


                int cornsliceIdx = 24 * cornersNew + sliceSortedNew;
                int cornsliceVal = (cornsliceIdx >= 0 && cornsliceIdx < Defs.N_CORNERS * Defs.N_PERM_4)
                        ? Pruning.cornsliceDepth[cornsliceIdx]
                        : 100;
                if (Math.max(distNew, cornsliceVal) >= togoPhase2) {
                    continue;
                }

                sofarPhase2.add(m);
                searchPhase2(cornersNew, udEdgesNew, sliceSortedNew, distNew, togoPhase2 - 1);
                sofarPhase2.remove(sofarPhase2.size() - 1);
            }
        }
    }

    private void search(int flip, int twist, int sliceSorted, int dist, int togoPhase1) {
        if (terminated.get())
            return;

        double elapsed = (System.nanoTime() - startTime) / 1_000_000_000.0;
        if (elapsed > timeout) {
            terminated.set(true);
            return;
        }

        if (togoPhase1 == 0) {
            Move m = !sofarPhase1.isEmpty() ? sofarPhase1.get(sofarPhase1.size() - 1) : Move.U1;

            int corners;
            if (m == Move.R3 || m == Move.F3 || m == Move.L3 || m == Move.B3) {
                corners = Moves.cornersMove[18 * cornerSave + m.getValue() - 1] & 0xFFFF;
            } else {
                corners = coCube.corners;
                for (Move move : sofarPhase1) {
                    corners = Moves.cornersMove[18 * corners + move.getValue()] & 0xFFFF;
                }
                cornerSave = corners;
            }

            int togo2Limit = Math.min(shortestLength.get() - sofarPhase1.size(), 15);

            if (corners >= Defs.N_CORNERS || sliceSorted >= Defs.N_PERM_4)
                return;
            if (Pruning.cornsliceDepth[24 * corners + sliceSorted] >= togo2Limit)
                return;

            int uEdges = coCube.uEdges;
            int dEdges = coCube.dEdges;
            for (Move move : sofarPhase1) {
                uEdges = Moves.uEdgesMove[18 * uEdges + move.getValue()] & 0xFFFF;
                dEdges = Moves.dEdgesMove[18 * dEdges + move.getValue()] & 0xFFFF;
            }


            if (uEdges >= Defs.N_U_EDGES_PHASE2)
                return;
            int udEdges = CoordCube.getUdEdgesFromUAndD(uEdges, dEdges % 24);

            int dist2 = CoordCube.getDepthPhase2(corners, udEdges);
            for (int togo2 = dist2; togo2 < togo2Limit; togo2++) {
                sofarPhase2 = new ArrayList<>();
                phase2Done = false;
                searchPhase2(corners, udEdges, sliceSorted, dist2, togo2);
                if (phase2Done)
                    break;
            }
        } else {
            for (Move m : Move.values()) {
                if (dist == 0 && togoPhase1 < 5) {
                    if (m == Move.U1 || m == Move.U2 || m == Move.U3 || m == Move.R2 ||
                            m == Move.F2 || m == Move.D1 || m == Move.D2 || m == Move.D3 ||
                            m == Move.L2 || m == Move.B2) {
                        continue;
                    }
                }

                if (!sofarPhase1.isEmpty()) {
                    int diff = sofarPhase1.get(sofarPhase1.size() - 1).getValue() / 3 - m.getValue() / 3;
                    if (diff == 0 || diff == 3 || diff == -3)
                        continue;
                }

                int flipNew = Moves.flipMove[18 * flip + m.getValue()] & 0xFFFF;
                int twistNew = Moves.twistMove[18 * twist + m.getValue()] & 0xFFFF;
                int sliceSortedNew = Moves.sliceSortedMove[18 * sliceSorted + m.getValue()] & 0xFFFF;

                int flipslice = 2048 * (sliceSortedNew / 24) + flipNew;
                int classidx = Symmetries.flipsliceClassidx[flipslice] & 0xFFFF;
                int sym = Symmetries.flipsliceSym[flipslice] & 0xFF;
                int distNewMod3 = Pruning.getFlipsliceTwistDepth3(
                        2187 * classidx + (Symmetries.twistConj[(twistNew << 4) + sym] & 0xFFFF));
                int distNew;
                if (distNewMod3 == 3) {
                    distNew = 20;
                } else {
                    int distIdx = 3 * dist + distNewMod3;
                    distNew = (distIdx >= 0 && distIdx < 60) ? Pruning.distance[distIdx] : 20;
                }

                if (distNew >= togoPhase1)
                    continue;

                sofarPhase1.add(m);
                search(flipNew, twistNew, sliceSortedNew, distNew, togoPhase1 - 1);
                sofarPhase1.remove(sofarPhase1.size() - 1);
            }
        }
    }

    @Override
    public void run() {
        CubieCube cb = null;

        if (rot == 0) {
            cb = new CubieCube(cbCube.cp, cbCube.co, cbCube.ep, cbCube.eo);
        } else if (rot == 1) {
            cb = new CubieCube(Symmetries.symCube[32].cp, Symmetries.symCube[32].co,
                    Symmetries.symCube[32].ep, Symmetries.symCube[32].eo);
            cb.multiply(cbCube);
            cb.multiply(Symmetries.symCube[16]);
        } else if (rot == 2) {
            cb = new CubieCube(Symmetries.symCube[16].cp, Symmetries.symCube[16].co,
                    Symmetries.symCube[16].ep, Symmetries.symCube[16].eo);
            cb.multiply(cbCube);
            cb.multiply(Symmetries.symCube[32]);
        }

        if (inv == 1) {
            CubieCube tmp = new CubieCube();
            cb.invCubieCube(tmp);
            cb = tmp;
        }

        coCube = new CoordCube(cb);
        int dist = coCube.getDepthPhase1();

        for (int togo1 = dist; togo1 < 20; togo1++) {
            if (terminated.get())
                break;
            sofarPhase1 = new ArrayList<>();
            search(coCube.flip, coCube.twist, coCube.sliceSorted, dist, togo1);
        }
    }
}
