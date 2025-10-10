package helpers;

import java.util.*;

// Helper untuk menghasilkan basis monomial dan menghitung jumlahnya
public class MonomialHelper {
    public List<int[]> generateMonomials(int k, int degree) {
        List<int[]> result = new ArrayList<>();
        int[] current = new int[k];
        for (int d = 0; d <= degree; d++) {
            backtrack(result, current, 0, d);
        }
        return result;
    }

    // Backtracking untuk menghasilkan eksponen
    private void backtrack(List<int[]> result, int[] current, int idx, int remaining) {
        if (idx == current.length - 1) {
            current[idx] = remaining;
            result.add(Arrays.copyOf(current, current.length));
            return;
        }
        for (int i = 0; i <= remaining; i++) {
            current[idx] = i;
            backtrack(result, current, idx + 1, remaining - i);
        }
    }
    // Menghitung jumlah monomial dengan kombinasi
    public long countMonomials(int k, int degree) {
        return combination(degree + k, k);
    }
    // Fungsi kombinasi (n choose r)
    private long combination(int n, int r) {
        long res = 1;
        for (int i = 1; i <= r; i++) {
            res = res * (n - r + i) / i;
        }
        return res;
    }
}
