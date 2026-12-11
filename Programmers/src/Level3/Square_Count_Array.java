package Level3;

// Prefix Sum 누적합
// Binary Search 이분탐색

public class Square_Count_Array { // 제곱 개수 배열
    int N;
    int[] arr;
    long[] len, sum;

    public long[] solution(int[] arr, long l, long r) {
        N = arr.length;
        this.arr = arr;
        len = new long[N + 1]; // length[i]: 앞에서부터 i개 구역의 누적 길이
        sum = new long[N + 1]; // sum[i]: 앞에서부터 i개 구역의 누적 합

        // 누적 길이 및 누적 합 계산
        for(int i = 0; i < arr.length; i++) {
            len[i + 1] = len[i] + arr[i];
            sum[i + 1] = sum[i] + (long) arr[i] * arr[i];
        }

        long size = r - l + 1;
        long K = getSum(r) - getSum(l - 1);

        long curSum = getSum(size);
        long C = 0;

        int left = 0, right = 0;
        long start = 0, end = size;

        while (end < len[N]) {
            // 구역 갱신
            while (len[left + 1] <= start) left++;
            while (len[right + 1] <= end) right++;

            long move = Math.min(len[left + 1] - start, len[right + 1] - end); // 최대 이동 횟수
            long diff = (long) arr[right] - arr[left];

            // 구간 합이 K인 이동 횟수 구하기
            if(diff == 0) {
                if(curSum == K) C += move;
            } else {
                long gap = K - curSum; // K에 도달하기 위해 필요한 변화량

                if(gap % diff == 0) {
                    long steps = gap / diff; // K에 도달하기 위해 필요한 이동 횟수

                    if(0 <= steps && steps < move) C++;
                }
            }

            curSum += diff * move;
            start += move;
            end += move;
        }

        if(curSum == K) C++;

        return new long[]{K, C};
    }

    private long getSum(long pos) { // 0~pos까지의 원소 누적 합
        if(pos == 0) return 0;

        int left = 0, right = N - 1;

        while(left < right) {
            int mid = left + (right - left) / 2;

            if(len[mid + 1] < pos) left = mid + 1;
            else right = mid;
        }

        return sum[left] + (pos - len[left]) * arr[left];
    }
}
