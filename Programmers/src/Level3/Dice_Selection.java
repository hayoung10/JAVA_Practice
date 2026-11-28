package Level3;

// DFS 깊이 우선 탐색
// Prefix Sum 누적합
// DP 동적계획법

public class Dice_Selection { // 주사위 고르기
    int n, half, maxSum;
    int[][] dices;
    boolean[] selected; // selected[i]: i번째 주사위가 A의 주사위인지 여부

    int maxWin;
    int[] answer;

    public int[] solution(int[][] dice) {
        n = dice.length;
        half = n / 2;
        maxSum = half * 100; // 주사위 눈의 최대 합

        dices = dice;
        selected = new boolean[n];

        maxWin = -1;
        answer = new int[half];

        // 1번 주사위를 A에 포함 → 중복 조합 탐색 방지
        selected[0] = true;
        selectDice(1, 1);

        return answer;
    }

    private void selectDice(int start, int depth) { // 주사위 조합 선택 (DFS + 백트레킹)
        if(depth == half) {
            calculateWin();
            return;
        }

        for(int i = start; i <= n - (half - depth); i++) {
            selected[i] = true;
            selectDice(i + 1, depth + 1);
            selected[i] = false;
        }
    }

    private void calculateWin() { // A와 B의 승리 횟수 계산 (Prefix Sum)
        int[] countsA = generateSumCounts(true);
        int[] countsB = generateSumCounts(false);

        int winA = 0, winB = 0; // 승리 횟수
        int prefixA = 0, prefixB = 0; // 주사위 눈의 합이 sum보다 작은 경우의 수

        for(int sum = 0; sum <= maxSum; sum++) {
            winA += countsA[sum] * prefixB;
            winB += countsB[sum] * prefixA;

            prefixA += countsA[sum];
            prefixB += countsB[sum];
        }

        if(winA > maxWin) {
            maxWin = winA;
            updateAnswer(true);
        }

        if(winB > maxWin) {
            maxWin = winB;
            updateAnswer(false);
        }
    }

    private int[] generateSumCounts(boolean team) { // 주사위 눈의 합별 빈도 계산 (DP)
        int[] counts = new int[maxSum + 1]; // counts[sum]: 주사위 눈의 합이 sum인 경우의 수
        counts[0] = 1;

        int limit = 0;

        for(int i = 0; i < n; i++) {
            if(selected[i] != team) continue;

            int[] nextCounts = new int[maxSum + 1];

            for(int sum = 0; sum <= limit; sum++) {
                if(counts[sum] == 0) continue;

                for(int d : dices[i]) {
                    nextCounts[sum + d] += counts[sum];
                }
            }

            counts = nextCounts;
            limit += 100;
        }

        return counts;
    }

    private void updateAnswer(boolean team) { // 최대 승리 횟수를 가진 주사위 조합 갱신
        int idx = 0;

        for(int i = 0; i < n; i++) {
            if(selected[i] == team) {
                answer[idx++] = i + 1;
            }
        }
    }
}
