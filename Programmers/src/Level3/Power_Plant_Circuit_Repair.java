package Level3;

import java.util.*;

// BFS 너비 우선 탐색
// DP 동적계획법
// Dijkstra 다익스트라

public class Power_Plant_Circuit_Repair { // 발전소 회로 복구
    private static final int INF = 1_000_000_000;
    private static final int[] dx = {-1, 1, 0, 0};
    private static final int[] dy = {0, 0, -1, 1};

    private int n, m, p;

    public int solution(int h, String[] grid, int[][] panels, int[][] seqs) {
        n = grid.length;
        m = grid[0].length();
        p = panels.length;

        int ex = 0, ey = 0; // 엘리베이터 위치
        for(int i = 0; i < n; i++) {
            for(int j = 0; j < m; j++) {
                if(grid[i].charAt(j) == '@') {
                    ex = i;
                    ey = j;
                }
            }
        }

        int[][] dist = new int[p][p]; // 패널 간 거리
        int[] elevatorDist = new int[p]; // 패널에서 엘리베이터까지의 거리

        for(int i = 0; i < p; i++) {
            int x = panels[i][1] - 1;
            int y = panels[i][2] - 1;

            int[][] d = bfs(grid, x, y);
            elevatorDist[i] = d[ex][ey];

            for(int j = 0; j < p; j++) {
                dist[i][j] = d[panels[j][1] - 1][panels[j][2] - 1];
            }
        }

        // 패널 간 최단 거리 계산
        for(int i = 0; i < p; i++) {
            for(int j = 0; j < p; j++) {
                if(panels[i][0] != panels[j][0]) {
                    if(elevatorDist[i] == INF || elevatorDist[j] == INF) {
                        dist[i][j] = INF;
                    } else {
                        dist[i][j] = elevatorDist[i] + Math.abs(panels[i][0] - panels[j][0]) + elevatorDist[j];
                    }
                }
            }
        }

        // prereq[i]: i번째 패널의 선행 활성화 조건 비트마스크
        int[] prereq = new int[p];
        for(int[] seq : seqs) {
            int before = seq[0] - 1;
            int after = seq[1] - 1;

            prereq[after] |= 1 << before;
        }

        int fullMask = (1 << p) - 1; // 모든 패널이 활성화된 상태
        int[][] dp = new int[1 << p][p]; // dp[mask][last]: 해당 활성화 상태와 현재 위치에서의 최소 누적 이동 거리

        for(int[] row : dp) Arrays.fill(row, INF);
        PriorityQueue<State> pq = new PriorityQueue<>();

        // 아무 패널도 활성화하지 않은 상태로 1번 패널에서 출발
        dp[0][0] = 0;
        pq.offer(new State(0, 0, 0));

        while(!pq.isEmpty()) {
            State cur = pq.remove();

            if(cur.cost > dp[cur.mask][cur.idx]) continue;
            if(cur.mask == fullMask) return cur.cost;

            for(int next = 0; next < p; next++) {
                int bit = 1 << next;

                // 이미 활성화한 패널
                if((cur.mask & bit) != 0) continue;

                // 선행 패널이 모두 활성화되지 않은 경우
                if((cur.mask & prereq[next]) != prereq[next]) continue;

                // 이동할 수 없는 패널
                if(dist[cur.idx][next] == INF) continue;

                int nextMask = cur.mask | bit;
                int nextCost = cur.cost + dist[cur.idx][next];

                if(nextCost >= dp[nextMask][next]) continue;

                dp[nextMask][next] = nextCost;
                pq.offer(new State(nextMask, next, nextCost));
            }
        }

        return -1;
    }

    private int[][] bfs(String[] grid, int x, int y) {
        int[][] ret = new int[n][m];
        for(int[] row : ret) Arrays.fill(row, INF);

        Queue<int[]> q = new ArrayDeque<>();
        q.offer(new int[]{x, y});
        ret[x][y] = 0;

        while(!q.isEmpty()) {
            int[] cur = q.poll();
            int cx = cur[0];
            int cy = cur[1];

            for(int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];

                if(nx < 0 || nx >= n || ny < 0 || ny >= m) continue;
                if(grid[nx].charAt(ny) == '#') continue;
                if(ret[nx][ny] != INF) continue;

                ret[nx][ny] = ret[cx][cy] + 1;
                q.offer(new int[]{nx, ny});
            }
        }

        return ret;
    }

    private static class State implements Comparable<State> { // 현재까지의 복구 상태와 이동 비용
        int mask, idx, cost;

        public State(int mask, int idx, int cost) {
            this.mask = mask; // 현재까지 복구한 패널의 집합
            this.idx = idx; // 현재 위치한 패널의 인덱스
            this.cost = cost; // 현재까지 이동한 총거리
        }

        @Override
        public int compareTo(State o) {
            return Integer.compare(this.cost, o.cost);
        }
    }
}
