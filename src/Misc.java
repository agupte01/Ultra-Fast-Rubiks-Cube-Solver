package rubikscube;

import rubikscube.enums.Corner;
import rubikscube.enums.Edge;

public class Misc {
    
    public static void rotateRight(int[] arr, int left, int right) {
        int temp = arr[right];
        for (int i = right; i > left; i--) arr[i] = arr[i - 1];
        arr[left] = temp;
    }
    
    public static void rotateRight(byte[] arr, int left, int right) {
        byte temp = arr[right];
        for (int i = right; i > left; i--) arr[i] = arr[i - 1];
        arr[left] = temp;
    }
    
    public static void rotateRight(Corner[] arr, int left, int right) {
        Corner temp = arr[right];
        for (int i = right; i > left; i--) arr[i] = arr[i - 1];
        arr[left] = temp;
    }
    
    public static void rotateRight(Edge[] arr, int left, int right) {
        Edge temp = arr[right];
        for (int i = right; i > left; i--) arr[i] = arr[i - 1];
        arr[left] = temp;
    }
    
    public static void rotateLeft(int[] arr, int left, int right) {
        int temp = arr[left];
        for (int i = left; i < right; i++) arr[i] = arr[i + 1];
        arr[right] = temp;
    }
    
    public static void rotateLeft(byte[] arr, int left, int right) {
        byte temp = arr[left];
        for (int i = left; i < right; i++) arr[i] = arr[i + 1];
        arr[right] = temp;
    }
    
    public static void rotateLeft(Corner[] arr, int left, int right) {
        Corner temp = arr[left];
        for (int i = left; i < right; i++) arr[i] = arr[i + 1];
        arr[right] = temp;
    }
    
    public static void rotateLeft(Edge[] arr, int left, int right) {
        Edge temp = arr[left];
        for (int i = left; i < right; i++) arr[i] = arr[i + 1];
        arr[right] = temp;
    }
    
    public static int cNk(int n, int k) {
        if (n < k) return 0;
        if (k > n / 2) k = n - k;
        int s = 1, i = n, j = 1;
        while (i != n - k) {
            s *= i;
            s /= j;
            i--;
            j++;
        }
        return s;
    }
    
    private Misc() {}
}
