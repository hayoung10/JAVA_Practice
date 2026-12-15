package Level3;

// Binary Search 이분탐색

public class Gold_And_Silver_Transport { // 금과 은 운반하기
    public long solution(int a, int b, int[] g, int[] s, int[] w, int[] t) {
        long left = 0;
        long right = 400_000_000_000_000L;

        while(left < right) {
            long mid = left + (right - left) / 2;

            if(canTransport(a, b, g, s, w, t, mid)) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }

        return left;
    }

    private boolean canTransport(int a, int b, int[] g, int[] s, int[] w, int[] t, long time) {
        long gold = 0, silver = 0, total = 0;
        long requiredTotal = (long) a + b;

        for(int i = 0; i < g.length; i++) {
            // 최대 운반 횟수 계산
            long roundTime = 2L * t[i]; // 왕복 이동 시간
            long moveCount = time / roundTime; // 최대 운반 횟수

            if(time % roundTime >= t[i]) moveCount++;

            long capacity = moveCount * w[i]; // 최대 운반 가능량

            gold += Math.min(g[i], capacity);
            silver += Math.min(s[i], capacity);
            total += Math.min((long) g[i] + s[i], capacity);

            if(gold >= a && silver >= b && total >= requiredTotal) return true;
        }

        return false;
    }
}
