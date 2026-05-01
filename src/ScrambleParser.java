package rubikscube;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Parse scramble txt files and convert to face notation.
 */
public class ScrambleParser {
    
    public static String parseScrambleTxt(String filename) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filename));
        
        if (lines.size() != 9) {
            throw new IllegalArgumentException("Expected 9 lines, got " + lines.size());
        }
        
        StringBuilder colorString = new StringBuilder();
        
        for (int i = 0; i < 3; i++) {
            String line = lines.get(i).trim();
            colorString.append(line);
        }
        
        char[][] lFace = new char[3][3];
        char[][] fFace = new char[3][3];
        char[][] rFace = new char[3][3];
        char[][] bFace = new char[3][3];
        
        for (int row = 0; row < 3; row++) {
            String line = lines.get(3 + row);
            lFace[row][0] = line.charAt(0);
            lFace[row][1] = line.charAt(1);
            lFace[row][2] = line.charAt(2);
            fFace[row][0] = line.charAt(3);
            fFace[row][1] = line.charAt(4);
            fFace[row][2] = line.charAt(5);
            rFace[row][0] = line.charAt(6);
            rFace[row][1] = line.charAt(7);
            rFace[row][2] = line.charAt(8);
            bFace[row][0] = line.charAt(9);
            bFace[row][1] = line.charAt(10);
            bFace[row][2] = line.charAt(11);
        }
        
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                colorString.append(rFace[row][col]);
            }
        }
        
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                colorString.append(fFace[row][col]);
            }
        }
        
        for (int i = 6; i < 9; i++) {
            String line = lines.get(i).trim();
            colorString.append(line);
        }
        
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                colorString.append(lFace[row][col]);
            }
        }
        
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                colorString.append(bFace[row][col]);
            }
        }
        
        return colorString.toString();
    }
    
    public static String colorToFace(String colorString) {
        if (colorString.length() != 54) {
            throw new IllegalArgumentException("String must be 54 characters, got " + colorString.length());
        }
        
        char uColor = colorString.charAt(4);
        char rColor = colorString.charAt(13);
        char fColor = colorString.charAt(22);
        char dColor = colorString.charAt(31);
        char lColor = colorString.charAt(40);
        char bColor = colorString.charAt(49);
        
        Map<Character, Character> colorToFaceMap = new HashMap<>();
        colorToFaceMap.put(uColor, 'U');
        colorToFaceMap.put(rColor, 'R');
        colorToFaceMap.put(fColor, 'F');
        colorToFaceMap.put(dColor, 'D');
        colorToFaceMap.put(lColor, 'L');
        colorToFaceMap.put(bColor, 'B');
        
        Set<Character> colors = new HashSet<>();
        colors.add(uColor);
        colors.add(rColor);
        colors.add(fColor);
        colors.add(dColor);
        colors.add(lColor);
        colors.add(bColor);
        
        if (colors.size() != 6) {
            throw new IllegalArgumentException("Duplicate center colors found!");
        }
        
        StringBuilder result = new StringBuilder();
        for (char c : colorString.toCharArray()) {
            Character face = colorToFaceMap.get(c);
            if (face == null) {
                throw new IllegalArgumentException("Invalid color: " + c);
            }
            result.append(face);
        }
        
        return result.toString();
    }
}
