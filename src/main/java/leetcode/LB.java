package leetcode;

import java.util.*;

public class LB {
    public static void main(String[] args) {
        int m = 5;// request
        int n = 3;// server
        int[] at = new int[]{2, 4, 1, 8, 9};
        int[] bt = new int[]{7, 9, 2, 4, 5};

        int[][] req = new int[5][3];
        for (int i = 0; i < m; i++) {
            req[i] = new int[]{at[i], bt[i], i};
        }
        Arrays.sort(req, (x, y) -> {
            if (x[0] == y[0]) {
                return x[2] - y[2];
            }
            return x[0] - y[0];
        });

        int[] server = new int[n];
        Queue<int[]> q = new PriorityQueue<>((x, y) -> {
            if (x[0] == y[0]) {
                return x[1] - y[1];
            }
            return x[0] - y[0];
        });
        for (int i = 0; i < n; i++) {
            q.add(new int[]{0, i});
        }
        TreeMap<Integer, Integer> map = new TreeMap<>();
        map.put(Integer.MAX_VALUE, null);
        int[] result = new int[m];
        for (int i = 0; i < m; i++) {
            int j = 0;
            for (; j < n; j++) {
                int arrival = req[i][0];
                if(map.ceilingKey(arrival) == Integer.MAX_VALUE){

                }
                    if (req[i][0] >= server[j]) {
                    result[req[i][2]] = j + 1;
                    server[j] = req[i][0] + req[i][1];
                    break;
                }
            }
            if (j == n) {
                result[req[i][2]] = -1;
            }
        }
        System.out.println(Arrays.toString(result));

    }
}
