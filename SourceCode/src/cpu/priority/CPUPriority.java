// =====================================================
// Priority Scheduling (Non-Preemptive)
// Made by: <YOUR NAME HERE>
// ICS26012 - Operating Systems
//
// Rules we follow:
//  - lower priority number = higher priority
//  - once a process starts, it runs until it is done
//  - if there's a tie: earlier arrival goes first,
//    then the lower PID (the one higher up in the table)
//  - if nothing has arrived yet, the CPU is idle
// =====================================================

package cpu.priority;

import java.util.ArrayList;

public class CPUPriority {

    // ----- inputs (the GUI gives us these) -----
    // (public so the GUI in the gui package can read them)
    public int n;
    public String[] pid;
    public int[] arrival;
    public int[] burst;
    public int[] priority;

    // ----- answers (we compute these) -----
    public int[] completion;
    public int[] turnaround;
    public int[] waiting;
    public int[] response;

    // ----- gantt chart -----
    // each box has a label (P1, P2, Idle), a start time, and an end time
    public ArrayList<String> ganttLabel = new ArrayList<>();
    public ArrayList<Integer> ganttStart = new ArrayList<>();
    public ArrayList<Integer> ganttEnd = new ArrayList<>();


    // ----- constructor: save the inputs -----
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


    // ----- the actual scheduling -----
    public void run() {
        boolean[] done = new boolean[n];   // true once a process is finished
        int time = 0;                      // the current time
        int finished = 0;                  // how many processes are done

        while (finished < n) {

            // find the process that should run next
            int pick = -1;
            for (int i = 0; i < n; i++) {
                // skip if already done or hasn't arrived yet
                if (done[i] || arrival[i] > time) {
                    continue;
                }

                if (pick == -1) {
                    pick = i;   // first one we found
                } else if (priority[i] < priority[pick]) {
                    pick = i;   // better priority
                } else if (priority[i] == priority[pick] && arrival[i] < arrival[pick]) {
                    pick = i;   // same priority but arrived earlier
                }
                // if still tied, we keep the one found first (lower PID)
            }

            // nobody has arrived yet -> CPU is idle until the next arrival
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

            // run the picked process all the way (non-preemptive)
            int start = time;
            time = time + burst[pick];

            // compute its values
            completion[pick] = time;
            turnaround[pick] = completion[pick] - arrival[pick];
            waiting[pick] = turnaround[pick] - burst[pick];
            response[pick] = start - arrival[pick];

            // add it to the gantt chart
            ganttLabel.add(pid[pick]);
            ganttStart.add(start);
            ganttEnd.add(time);

            done[pick] = true;
            finished++;
        }
    }


    // ----- averages and other stats -----
    public double average(int[] values) {
        double sum = 0;
        for (int v : values) {
            sum = sum + v;
        }
        return sum / n;
    }

    // total time = when the last box in the gantt chart ends
    public int totalTime() {
        return ganttEnd.get(ganttEnd.size() - 1);
    }

    // CPU utilization = busy time / total time * 100
    public double cpuUtilization() {
        int busy = 0;
        for (int b : burst) {
            busy = busy + b;
        }
        return busy * 100.0 / totalTime();
    }

    // throughput = number of processes / total time
    public double throughput() {
        return (double) n / totalTime();
    }
}
