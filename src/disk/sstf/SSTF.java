// =====================================================
// Shortest Seek Time First (SSTF) Disk Scheduling
// Made by: Mico Aljon Cabading
// =====================================================
package disk.sstf;

import java.util.ArrayList;
import java.util.List;

public class SSTF {

    public static class Result {
        public List<Integer> order;
        public List<Integer> moves;
        public int total;
        public double average;

        public Result(List<Integer> order, List<Integer> moves, int total, double average) {
            this.order = order;
            this.moves = moves;
            this.total = total;
            this.average = average;
        }
    }

    public static Result sstf(int[] requests, int head, int diskSize) {
        List<Integer> pending = new ArrayList<>();
        for (int r : requests) {
            pending.add(r);
        }

        List<Integer> order = new ArrayList<>();
        List<Integer> moves = new ArrayList<>();
        int total = 0;

        while (!pending.isEmpty()) {
            int best = pending.get(0);
            for (int r : pending) {
                if (Math.abs(r - head) < Math.abs(best - head)
                        || (Math.abs(r - head) == Math.abs(best - head) && r < best)) {
                    best = r;
                }
            }

            int move = Math.abs(best - head);
            total = total + move;
            head = best;
            order.add(best);
            moves.add(move);
            pending.remove(Integer.valueOf(best));
        }

        double average = (double) total / requests.length;
        return new Result(order, moves, total, average);
    }
}
