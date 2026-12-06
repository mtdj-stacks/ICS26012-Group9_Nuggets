# CPU and Disk Scheduling Simulator

ICS26012 – Operating Systems
Final Period Project
Group 9 – Nuggets

GitHub Repository:
https://github.com/mtdj-stacks/ICS26012-Group9_Nuggets

## Group Members and Assigned Algorithms

- Gonzales, Gabriel – Multilevel Queue (CPU)
- Mendez, John Daniel – Priority, Non-Preemptive (CPU)
- Cabading, Mico Aljon – SSTF (Disk)
- Fronda, Samuel – C-LOOK (Disk)

---

## Specifications

- Java 8 or newer
- Java SE and Swing only (no external libraries)
- No database or internet connection required
- Works on Windows, macOS, and Linux
- Screen resolution of 1280 × 720 or larger

**CPU scheduling**

- Up to 20 processes
- Inputs: arrival time, burst time, and priority (whole numbers)
- Outputs: Gantt chart (including idle time), completion, turnaround, waiting, and response time of each process, their averages, CPU utilization, and throughput
- Lower priority number = higher priority. Ties go to the earlier arrival, then the lower PID.
- Multilevel Queue: priority 1–2 goes to Q1 (Round Robin, with a time quantum you set), priority 3 and up goes to Q2 (FCFS). Q1 always runs before Q2.

**Disk scheduling**

- Inputs: request queue and initial head position (SSTF also asks for the disk size, C-LOOK for the direction)
- SSTF outputs: each head movement, total head movement, average seek distance, and a line graph
- C-LOOK outputs: seek sequence and total head movement

---

## Installation

**1. Check if Java is installed**

Open Command Prompt (Windows) or Terminal (macOS/Linux) and type:

```
java -version
```

If a version number appears, Java is installed. Go to step 3.

**2. Install Java (only if it is missing)**

1. Go to **https://adoptium.net/** and download the latest version for your computer.
   (You can also use **https://www.oracle.com/java/technologies/downloads/**)
2. Run the installer and keep the default options.
3. Close and reopen Command Prompt or Terminal, then type `java -version` again to check.

**3. Get the program**

Download and extract the project ZIP file to any folder.

---

## How to Run

Double-click **SchedulingSimulator.jar**. The Main Menu opens.

If double-clicking does not work, open Command Prompt or Terminal in the project folder and type:

```
java -jar SchedulingSimulator.jar
```

---

## How to Use

1. On the Main Menu, choose an algorithm.
2. Enter the inputs (or click **Load Sample Data** where available).
3. Click **Compute** or **Run** to see the results.
4. Click **Reset** or **Clear** to start over. Close the window to go back to the Main Menu.

If an input is wrong, a message tells you what to fix.
