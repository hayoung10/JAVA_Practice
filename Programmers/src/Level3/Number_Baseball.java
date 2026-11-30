package Level3;

import java.util.*;
import java.util.function.Function;

public class Number_Baseball { // 숫자 야구
    private static final int INF = Integer.MAX_VALUE;

    int[][] digits = new int[10000][4]; // 숫자 num의 i번째 자릿수
    int[] masks = new int[10000]; // 숫자 num에 포함된 숫자들의 비트마스크

    public int solution(int n, Function<Integer, String> submit) {
        List<Integer> candidates = new ArrayList<>(); // 비밀번호 후보

        // 초기화 및 비밀번호 후보 생성
        for(int i = 1000; i <= 9999; i++) {
            int temp = i;
            int mask = 0;

            for(int j = 3; j >= 0; j--) {
                int digit = temp % 10;

                digits[i][j] = digit;
                mask |= 1 << digit;

                temp /= 10;
            }

            masks[i] = mask;

            // 0을 포함하지 않고 서로 다른 숫자 4개로 구성된 비밀번호
            if((mask & 1) == 0 && Integer.bitCount(mask) == 4) {
                candidates.add(i);
            }
        }

        int[] openers = {1234, 5678}; // 처음에 제출할 숫자들

        for(int used = 0; used < n; used++) {
            if(candidates.size() == 1) {
                return candidates.get(0);
            }

            int guess; // 제출할 숫자

            if(used < openers.length) guess = openers[used];
            else guess = selectGuess(candidates);

            String result = submit.apply(guess); // 숫자 제출

            int strike = result.charAt(0) - '0';
            int ball = result.charAt(3) - '0';
            int score = strike * 5 + ball;

            if(strike == 4) return guess;

            // 제출 결과와 일치하는 후보만 유지
            candidates = filterCandidates(candidates, guess, score);
        }

        return candidates.size() == 1 ? candidates.get(0) : -1;
    }

    private int getScore(int candidate, int guess) {
        int strike = 0, ball = 0;

        for(int i = 0; i < 4; i++) {
            int digit = digits[guess][i];

            if(digits[candidate][i] == digit) strike++;
            else if((masks[candidate] & (1 << digit)) != 0) ball++;
        }

        return strike * 5 + ball;
    }

    // 제출 결과와 일치하는 비밀번호 후보 필터링
    private List<Integer> filterCandidates(List<Integer> candidates, int guess, int score) {
        List<Integer> nextCandidates = new ArrayList<>();

        for(int candidate : candidates) {
            if(getScore(candidate, guess) == score) {
                nextCandidates.add(candidate);
            }
        }

        return nextCandidates;
    }

    // 다음 제출 숫자 선택 (Minimax)
    private int selectGuess(List<Integer> candidates) {
        int bestGuess = candidates.get(0);
        int minWorst = INF;
        int minSquareSum = INF;

        int[] counts = new int[21]; // counts[score]: 결과가 score인 비밀번호 후보 개수

        for(int guess = 1000; guess <= 9999; guess++) {
            Arrays.fill(counts, 0);

            int worst = 0;

            // 제출 결과별 후보 개수 계산
            for(int candidate : candidates) {
                int score = getScore(candidate, guess);

                counts[score]++;
                worst = Math.max(worst, counts[score]);

                if(worst > minWorst) break;
            }

            if(worst > minWorst) continue;

            int squareSum = 0;
            for(int count : counts) {
                squareSum += count * count;
            }

            // 최악의 경우 남는 후보가 가장 적은 숫자 선택
            if(worst < minWorst || (worst == minWorst && squareSum < minSquareSum)) {
                minWorst = worst;
                minSquareSum = squareSum;
                bestGuess = guess;
            }
        }

        return bestGuess;
    }
}
