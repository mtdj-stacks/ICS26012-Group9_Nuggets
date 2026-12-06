// =====================================================
// Multilevel Queue CPU Scheduling
// Made by: Gabriel Gonzales
// =====================================================

package cpu.multilevelqueue;

import java.util.ArrayList;

public class MultilevelQueue {

    public int n;
    public String[] pid;
    public int[] arrival;
    public int[] burst;
    public int[] priority;
    public int[] queueOf;

    public int[] completion;
    public int[] turnaround;
    public int[] waiting;
    public int[] response;
    public double avgCompletion, avgTurnaround, avgWaiting, avgResponse;
    public double utilization, throughput;
    public int totalTime;

    public ArrayList<String> ganttLabel = new ArrayList<String>();
    public ArrayList<Integer> ganttStart = new ArrayList<Integer>();
    public ArrayList<Integer> ganttEnd = new ArrayList<Integer>();

    int comparePid(String a, String b) {
        if (a.length() != b.length()) {
            return a.length() - b.length();
        }
        return a.compareTo(b);
    }

    boolean comesBefore(int a, int b) {
        if (arrival[a] != arrival[b]) {
            return arrival[a] < arrival[b];
        }
        return comparePid(pid[a], pid[b]) < 0;
    }

    int[] sortByArrival() {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        for (int i = 1; i < n; i++) {
            int current = order[i];
            int j = i - 1;
            while (j >= 0 && comesBefore(current, order[j])) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = current;
        }
        return order;
    }

    void addToGantt(String label, int start, int end) {
        int last = ganttLabel.size() - 1;
        if (last >= 0 && ganttLabel.get(last).equals(label)) {
            ganttEnd.set(last, end);
        } else {
            ganttLabel.add(label);
            ganttStart.add(start);
            ganttEnd.add(end);
        }
    }

    public void runMLQ(int quantum) {
        int[] remaining = new int[n];
        int[] first = new int[n];
        boolean[] admitted = new boolean[n];
        completion = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = burst[i];
            first[i] = -1;
        }

        int[] arrivalOrder = sortByArrival();
        ArrayList<Integer> q1 = new ArrayList<Integer>();
        ArrayList<Integer> q2 = new ArrayList<Integer>();
        ganttLabel.clear();
        ganttStart.clear();
        ganttEnd.clear();

        int time = 0;
        int done = 0;
        int running = -1;
        int sliceUsed = 0;

        while (done < n) {

            for (int k = 0; k < n; k++) {
                int i = arrivalOrder[k];
                if (!admitted[i] && arrival[i] <= time) {
                    admitted[i] = true;
                    if (queueOf[i] == 1) {
                        q1.add(i);
                    } else {
                        q2.add(i);
                    }
                }
            }

            if (running != -1 && queueOf[running] == 1 && sliceUsed == quantum) {
                q1.add(running);
                running = -1;
            }

            if (running != -1 && queueOf[running] == 2 && q1.size() > 0) {
                q2.add(0, running);
                running = -1;
            }

            if (running == -1) {
                if (q1.size() > 0) {
                    running = q1.remove(0);
                    sliceUsed = 0;
                } else if (q2.size() > 0) {
                    running = q2.remove(0);
                } else {
                    addToGantt("Idle", time, time + 1);
                    time++;
                    continue;
                }
                if (first[running] == -1) {
                    first[running] = time;
                }
            }
            remaining[running]--;
            sliceUsed++;
            addToGantt(pid[running], time, time + 1);
            time++;

            if (remaining[running] == 0) {
                completion[running] = time;
                done++;
                running = -1;
            }
        }

        totalTime = time;
        turnaround = new int[n];
        waiting = new int[n];
        response = new int[n];
        int totalBurst = 0;
        int sumCompletion = 0, sumTurnaround = 0, sumWaiting = 0, sumResponse = 0;

        for (int i = 0; i < n; i++) {
            turnaround[i] = completion[i] - arrival[i];
            waiting[i] = turnaround[i] - burst[i];
            response[i] = first[i] - arrival[i];

            totalBurst += burst[i];
            sumCompletion += completion[i];
            sumTurnaround += turnaround[i];
            sumWaiting += waiting[i];
            sumResponse += response[i];
        }
        avgCompletion = (double) sumCompletion / n;
        avgTurnaround = (double) sumTurnaround / n;
        avgWaiting = (double) sumWaiting / n;
        avgResponse = (double) sumResponse / n;
        utilization = (double) totalBurst / totalTime * 100;
        throughput = (double) n / totalTime;
    }
}
