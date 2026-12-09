import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;

class Solution {

    private void sortArraysWithEndTime(int[] startTime, int[] endTime, int[] profit) {
        int n = startTime.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++)
            order[i] = i;
        Arrays.sort(order, Comparator.comparingInt((Integer i) -> endTime[i])
                .thenComparing(i -> startTime[i]));

        int[] st = new int[n];
        int[] et = new int[n];
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            st[i] = startTime[order[i]];
            et[i] = endTime[order[i]];
            p[i] = profit[order[i]];
        }

        for (int i = 0; i < n; i++) {
            startTime[i] = st[i];
            endTime[i] = et[i];
            profit[i] = p[i];
        }
    }

    private int floorIndex(int[] arr, int target) {
        int left = 0, right = arr.length - 1;
        int ans = -1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (arr[mid] <= target) {
                ans = mid; // candidate
                left = mid + 1; // try to find a larger one
            } else {
                right = mid - 1;
            }
        }

        return ans;
    }

    public int jobScheduling(int[] startTime, int[] endTime, int[] profit) {
        this.sortArraysWithEndTime(startTime, endTime, profit);
        int n = startTime.length;
        int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int prv = floorIndex(endTime, startTime[i - 1]);
            dp[i] = Math.max(dp[i - 1], profit[i - 1] + ((prv > -1) ? dp[prv + 1] : 0));

        }
        return dp[n];
    }
}

public class Main {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(br.readLine().trim());

        int[] startTime = new int[n];
        int[] endTime = new int[n];
        int[] profit = new int[n];

        for (int i = 0; i < n; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            startTime[i] = Integer.parseInt(st.nextToken());
            endTime[i] = Integer.parseInt(st.nextToken());
            profit[i] = Integer.parseInt(st.nextToken());
        }

        Solution sol = new Solution();
        System.out.println(sol.jobScheduling(startTime, endTime, profit));
    }
}