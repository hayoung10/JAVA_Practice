package Level3;

// DFS 깊이 우선 탐색

public class Train_Tracks { // 기차 선로
    private static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3;

    private static final int[] dx = {0, 0, -1, 1};
    private static final int[] dy = {-1, 1, 0, 0};

    private static final int[][] PLACEABLE = {
            {1, 3, 5, 6},
            {1, 3, 4, 7},
            {2, 3, 6, 7},
            {2, 3, 4, 5},
    };

    private static final int[][] NEXT = {
            {-1, -1, -1, -1},
            {LEFT, RIGHT, -1, -1},
            {-1, -1, UP, DOWN},
            {LEFT, RIGHT, UP, DOWN},
            {-1, UP, -1, LEFT},
            {UP, -1, -1, RIGHT},
            {DOWN, -1, RIGHT, -1},
            {-1, DOWN, LEFT, -1}
    };

    int n, m;
    int[][] map, visited;

    public int solution(int[][] grid) {
        n = grid.length;
        m = grid[0].length;

        map = grid;
        visited = new int[n][m];

        int remaining = 0; // 통과해야 하는 선로 횟수
        for(int i = 0; i < n; i++) {
            for(int j = 0; j < m; j++) {
                if(map[i][j] == 3) remaining += 2;
                else if(map[i][j] > 0) remaining++;
            }
        }

        visited[0][0] = 1;

        return dfs(0, 1, RIGHT, remaining - 1);
    }

    private int dfs(int x, int y, int dir, int remaining) {
        if(x < 0 || x >= n || y < 0 || y >= m) return 0;
        if(map[x][y] == -1) return 0;

        int rail = map[x][y];

        if(x == n - 1 && y == m - 1) return NEXT[rail][dir] != -1 && remaining == 1 ? 1 : 0;

        int bit = dir < 2 ? 1 : 2;

        if(rail > 0) {
            int nextDir = NEXT[rail][dir];

            if(nextDir == -1) return 0; // 진입할 수 없는 방향

            // 이미 통과한 선로인지 확인
            if(rail == 3) {
                if((visited[x][y] & bit) != 0) return 0;
            } else {
                if(visited[x][y] != 0) return 0;
            }

            // Backtracking 이용
            visited[x][y] |= bit;
            int count = dfs(x + dx[nextDir], y + dy[nextDir], nextDir, remaining - 1);
            visited[x][y] ^= bit;

            return count;
        }

        // 빈칸에 선로 설치
        int count = 0;

        for(int nextRail : PLACEABLE[dir]) {
            // 경계에는 교차 선로 설치 불가능
            if(nextRail == 3 && (x == 0 || x == n - 1 || y == 0 || y == m - 1)) continue;

            int nextDir = NEXT[nextRail][dir];

            map[x][y] = nextRail;
            visited[x][y] = bit;

            // 교차 선로는 한 번 더 통과
            int nextRemaining = remaining + (nextRail == 3 ? 1 : 0);

            count += dfs(x + dx[nextDir], y + dy[nextDir], nextDir, nextRemaining);

            map[x][y] = 0;
            visited[x][y] = 0;
        }

        return count;
    }
}
