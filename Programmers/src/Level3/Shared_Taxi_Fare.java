package Level3;

// Dijkstra 다익스트라

import java.util.*;

public class Shared_Taxi_Fare { // 합승 택시 요금
    private static final int INF = 1_000_000_000;

    List<int[]>[] graph;

    public int solution(int n, int s, int a, int b, int[][] fares) {
        // 초기화
        graph = new ArrayList[n + 1];

        for(int i = 1; i <= n; i++) {
            graph[i] = new ArrayList<>();
        }

        for(int[] fare : fares) {
            int u = fare[0];
            int v = fare[1];
            int cost = fare[2];

            graph[u].add(new int[]{v, cost});
            graph[v].add(new int[]{u, cost});
        }

        // 최단 거리 계산 (s -> i -> a, s -> i -> b)
        int[] distS = dijkstra(s);
        int[] distA = dijkstra(a);
        int[] distB = dijkstra(b);

        int answer = INF;

        // 최소 택시 요금 계산
        for(int i = 1; i <= n; i++) {
            if(distS[i] == INF || distA[i] == INF || distB[i] == INF) continue;

            answer = Math.min(answer, distS[i] + distA[i] + distB[i]);
        }

        return answer;
    }

    private int[] dijkstra(int start) {
        int[] dist = new int[graph.length];
        Arrays.fill(dist, INF);
        dist[start] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(o -> o[1]));
        pq.offer(new int[]{start, 0});

        while(!pq.isEmpty()) {
            int[] cur = pq.poll();
            int node = cur[0];
            int cost = cur[1];

            if(cost > dist[node]) continue;

            for(int[] next : graph[node]) {
                int nextNode = next[0];
                int nextCost = cost + next[1];

                if(nextCost < dist[nextNode]) {
                    dist[nextNode] = nextCost;
                    pq.offer(new int[]{nextNode, nextCost});
                }
            }
        }

        return dist;
    }
}
