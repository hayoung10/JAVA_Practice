package Level3;

import java.util.Arrays;

// DP 동적계획법

public class Countdown { // 카운트다운
    public int[] solution(int target) {
        int[] scores = new int[61]; // -1: 획득 불가, 0: 더블/트리플, 1: 싱글/불
        Arrays.fill(scores, -1);

        for(int i = 1; i <= 20; i++) {
            scores[i * 2] = 0;
            scores[i * 3] = 0;
        }

        for(int i = 1; i <= 20; i++) {
            scores[i] = 1;
        }
        scores[50] = 1;

        int[] darts = new int[target + 1]; // darts[i]: i점을 얻는 최소 다트 횟수
        int[] singles = new int[target + 1]; // singles[i]: 최소 다트 횟수일 때의 최대 싱글/불 횟수

        Arrays.fill(darts, target + 1);

        darts[0] = 0;
        for(int i = 1; i <= target; i++) { // i: 얻으려는 점수
            for(int score = 1; score <= Math.min(i, 60); score++) { // score: 이번판 다트 점수
                if(scores[score] == -1) continue;

                int nextDarts = darts[i - score] + 1;
                int nextSingles = singles[i - score] + scores[score];

                if(nextDarts < darts[i] || (nextDarts == darts[i] && nextSingles > singles[i])) {
                    darts[i] = nextDarts;
                    singles[i] = nextSingles;
                }
            }
        }

        return new int[]{darts[target], singles[target]};
    }
}
