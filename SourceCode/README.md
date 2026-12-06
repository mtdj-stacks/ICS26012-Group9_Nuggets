# CPU and Disk Scheduling Simulator (ICS26012)

Group No.: 9
Group Name: Nuggets
Repository: https://github.com/mtdj-stacks/ICS26012-Group9_Nuggets

Java version: Java 8 (JDK 1.8)

## Folder layout

```
src/
  cpu/                      scheduling logic (no screens)
    priority/               CPUPriority.java - Priority (Non-Preemptive)
    multilevelqueue/        Multilevel Queue (to do)
  disk/                     disk scheduling logic (no screens)
    sstf/                   SSTF (to do)
    clook/                  C-LOOK (to do)
  gui/                      screens
    MainMenuGUI.java        main menu (the program starts here)
    AboutGUI.java           about screen
    cpu/
      GanttPanel.java       gantt chart, shared by the CPU screens
      priority/             CPUPriorityGUI.java - Priority screen
      multilevelqueue/      Multilevel Queue screen (to do)
    disk/
      sstf/                 SSTF screen (to do)
      clook/                C-LOOK screen (to do)
```

Each file starts with a `package` line that matches its folder
(for example, `src/cpu/priority/CPUPriority.java` is `package cpu.priority;`).

## How to run

VS Code: open the SchedulingSimulator folder, open
src/gui/MainMenuGUI.java, and click Run.

Terminal (from the SchedulingSimulator folder):

```
javac -d out $(find src -name "*.java")
java -cp out gui.MainMenuGUI
```

On Windows Command Prompt, compile with:

```
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out gui.MainMenuGUI
```

Build the JAR file:

```
jar cfe SchedulingSimulator.jar gui.MainMenuGUI -C out .
java -jar SchedulingSimulator.jar
```
