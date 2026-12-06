# CPU and Disk Scheduling Simulator

ICS26012 – Operating Systems
Final Period Project
Section: 3ITH | Group 9 - Nuggets

GitHub Repository:
https://github.com/mtdj-stacks/ICS26012-Group9_Nuggets

## Group Members and Assigned Algorithms

- Gonzales – Multilevel Queue (CPU)
- Mendez – Priority, Non-Preemptive (CPU)
- Cabading – SSTF (Disk)
- Fronda – C-LOOK (Disk)

---

## Specifications

- Java 8 or newer
- Java SE and Swing only (no external libraries)
- No database or internet connection required
- Works on Windows, macOS, and Linux
- Screen resolution of 1024 × 768 or larger

**CPU scheduling**

- Up to 20 processes
- Inputs: arrival time, burst time, and priority (whole numbers)
- Outputs: Gantt chart (including idle time), completion, turnaround, waiting, and response time of each process, their averages, CPU utilization, and throughput
- Lower priority number = higher priority. Ties go to the earlier arrival, then the lower PID.

**Disk scheduling**

- Cylinders from 0 to N−1 (default 200)
- Outputs: order of service, total head movement, and average seek distance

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
2. Enter the inputs in the table.
3. Click **Compute** to see the results.
4. Click **Reset** to start over, or **Back to Menu** to choose another algorithm.

If an input is wrong, a message tells you what to fix.
