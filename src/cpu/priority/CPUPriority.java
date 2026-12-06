// =====================================================
// Priority Scheduling (Non-Preemptive)
// Made by: John Daniel T. Mendez
// ICS26012 - Operating Systems
// =====================================================

package cpu.priority;

import java.util.ArrayList;

public class CPUPriority {

    public int n;
    public String[] pid;
    public int[] arrival;
    public int[] burst;
    public int[] priority;

    public int[] completion;
    public int[] turnaround;
    public int[] waiting;
    public int[] response;

    public ArrayList<String> ganttLabel = new ArrayList<>();
    public ArrayList<Integer> ganttStart = new ArrayList<>();
    public ArrayList<Integer> ganttEnd = new ArrayList<>();


    public CPUPriority(String[] pid, int[] arrival, int[] burst, int[] priority) {
        this.n = pid.length;
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;

        completion = new int[n];
        turnaround = new int[n];
        waiting = new int[n];
        response = new int[n];
    }


    public void run() {
        boolean[] done = new boolean[n];  
        int time = 0;                
        int finished = 0;         

        while (finished < n) {

            int pick = -1;
            for (int i = 0; i < n; i++) {
                if (done[i] || arrival[i] > time) {
                    continue;
                }

                if (pick == -1) {
                    pick = i;   
                } else if (priority[i] < priority[pick]) {
                    pick = i;   
                } else if (priority[i] == priority[pick] && arrival[i] < arrival[pick]) {
                    pick = i;   
                }
            }

            if (pick == -1) {
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i] && arrival[i] < nextArrival) {
                        nextArrival = arrival[i];
                    }
                }
                ganttLabel.add("Idle");
                ganttStart.add(time);
                ganttEnd.add(nextArrival);
                time = nextArrival;
                continue;
            }

            int start = time;
            time = time + burst[pick];

            completion[pick] = time;
            turnaround[pick] = completion[pick] - arrival[pick];
            waiting[pick] = turnaround[pick] - burst[pick];
            response[pick] = start - arrival[pick];

            ganttLabel.add(pid[pick]);
            ganttStart.add(start);
            ganttEnd.add(time);

            done[pick] = true;
            finished++;
        }
    }


    public double average(int[] values) {
        double sum = 0;
        for (int v : values) {
            sum = sum + v;
        }
        return sum / n;
    }

    public int totalTime() {
        return ganttEnd.get(ganttEnd.size() - 1);
    }

    public double cpuUtilization() {
        int busy = 0;
        for (int b : burst) {
            busy = busy + b;
        }
        return busy * 100.0 / totalTime();
    }

    public double throughput() {
        return (double) n / totalTime();
    }
}
