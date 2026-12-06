// =====================================================
// Priority Scheduling (Non-Preemptive) - GUI
// Made by: <YOUR NAME HERE>
// ICS26012 - Operating Systems
//
// This file is only the screen (inputs, buttons, tables, summary).
// The scheduling itself is in cpu/priority/CPUPriority.java
// The gantt chart drawing is in gui/cpu/GanttPanel.java
// =====================================================

package gui.cpu.priority;

import cpu.priority.CPUPriority;
import gui.cpu.GanttPanel;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CPUPriorityGUI extends JFrame {

    // ----- parts of the screen -----
    JSpinner processCount;
    DefaultTableModel inputModel;
    JTable inputTable;
    DefaultTableModel resultModel;
    GanttPanel ganttPanel;
    JTextArea summary;


    // ----- build the window -----
    public CPUPriorityGUI() {
        setTitle("Priority Scheduling (Non-Preemptive)");
        setSize(950, 720);
        setLocationRelativeTo(null);                  // center on screen
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // closing this won't close the menu
        setLayout(new BorderLayout(5, 5));

        // --- top bar: number of processes + buttons ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Number of processes (1-20):"));
        processCount = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        top.add(processCount);

        JButton computeBtn = new JButton("Compute");
        JButton sampleBtn = new JButton("Load Sample Data");
        JButton resetBtn = new JButton("Reset");
        JButton backBtn = new JButton("Back to Menu");
        top.add(computeBtn);
        top.add(sampleBtn);
        top.add(resetBtn);
        top.add(backBtn);
        add(top, BorderLayout.NORTH);

        // --- input table (user types here) ---
        String[] inputColumns = {"PID", "Arrival Time", "Burst Time", "Priority"};
        inputModel = new DefaultTableModel(inputColumns, 0);
        inputTable = new JTable(inputModel);

        // --- result table (can't be edited) ---
        String[] resultColumns = {"PID", "Arrival", "Burst", "Priority",
                                  "Completion", "Turnaround", "Waiting", "Response"};
        resultModel = new DefaultTableModel(resultColumns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable resultTable = new JTable(resultModel);

        // --- gantt chart ---
        ganttPanel = new GanttPanel();

        // --- put the 3 sections in the middle, stacked ---
        JPanel middle = new JPanel(new GridLayout(3, 1, 5, 5));
        middle.add(withTitle(new JScrollPane(inputTable), "Input (lower number = higher priority)"));
        middle.add(withTitle(new JScrollPane(resultTable), "Results"));
        middle.add(withTitle(new JScrollPane(ganttPanel), "Gantt Chart"));
        add(middle, BorderLayout.CENTER);

        // --- summary at the bottom (averages etc.) ---
        summary = new JTextArea(4, 40);
        summary.setEditable(false);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(withTitle(summary, "Summary"), BorderLayout.SOUTH);

        // --- what each button does ---
        processCount.addChangeListener(e -> setRows((Integer) processCount.getValue()));
        computeBtn.addActionListener(e -> compute());
        sampleBtn.addActionListener(e -> loadSample());
        resetBtn.addActionListener(e -> reset());
        backBtn.addActionListener(e -> dispose());

        // start with 3 empty rows
        setRows(3);
    }


    // ----- helper: puts a border with a title around something -----
    JPanel withTitle(JComponent thing, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(thing, BorderLayout.CENTER);
        return panel;
    }


    // ----- change how many rows the input table has -----
    void setRows(int count) {
        int oldCount = inputModel.getRowCount();
        inputModel.setRowCount(count);

        // give new rows a PID automatically (P1, P2, ...)
        for (int i = oldCount; i < count; i++) {
            inputModel.setValueAt("P" + (i + 1), i, 0);
        }
    }


    // ----- COMPUTE button -----
    void compute() {
        // if the user is still typing in a cell, save it first
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }

        int n = inputModel.getRowCount();
        String[] pid = new String[n];
        int[] arrival = new int[n];
        int[] burst = new int[n];
        int[] priority = new int[n];

        // read and check every row
        for (int row = 0; row < n; row++) {

            // PID must not be empty
            Object cell = inputModel.getValueAt(row, 0);
            pid[row] = (cell == null) ? "" : cell.toString().trim();
            if (pid[row].isEmpty()) {
                showError("PID in row " + (row + 1) + " is empty.");
                return;
            }

            // PID must not repeat
            for (int j = 0; j < row; j++) {
                if (pid[j].equals(pid[row])) {
                    showError("PID " + pid[row] + " is used more than once.");
                    return;
                }
            }

            // numbers (readNumber returns -1 if something is wrong)
            arrival[row] = readNumber(row, 1, "Arrival time", 0);
            if (arrival[row] == -1) return;

            burst[row] = readNumber(row, 2, "Burst time", 1);
            if (burst[row] == -1) return;

            priority[row] = readNumber(row, 3, "Priority", 0);
            if (priority[row] == -1) return;
        }

        // everything is valid -> run the scheduling
        CPUPriority cpu = new CPUPriority(pid, arrival, burst, priority);
        cpu.run();

        // fill the result table
        resultModel.setRowCount(0);
        for (int i = 0; i < n; i++) {
            resultModel.addRow(new Object[] {
                pid[i], arrival[i], burst[i], priority[i],
                cpu.completion[i], cpu.turnaround[i], cpu.waiting[i], cpu.response[i]
            });
        }

        // fill the summary
        String text = "";
        text += String.format("Avg. Completion Time : %.2f ms%n", cpu.average(cpu.completion));
        text += String.format("Avg. Turnaround Time : %.2f ms      CPU Utilization : %.2f %%%n",
                              cpu.average(cpu.turnaround), cpu.cpuUtilization());
        text += String.format("Avg. Waiting Time    : %.2f ms      Throughput      : %.4f processes/ms%n",
                              cpu.average(cpu.waiting), cpu.throughput());
        text += String.format("Avg. Response Time   : %.2f ms", cpu.average(cpu.response));
        summary.setText(text);

        // draw the gantt chart
        ganttPanel.draw(cpu.ganttLabel, cpu.ganttStart, cpu.ganttEnd);
    }


    // ----- read one number from the table and check it -----
    // returns -1 if the input is wrong (and shows an error)
    int readNumber(int row, int col, String name, int min) {
        Object cell = inputModel.getValueAt(row, col);
        String text = (cell == null) ? "" : cell.toString().trim();
        String where = name + " in row " + (row + 1);

        // empty?
        if (text.isEmpty()) {
            showError(where + " is empty.");
            return -1;
        }

        // not a number?
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showError(where + " must be a whole number.");
            return -1;
        }

        // too small or too big?
        if (number < min || number > 999) {
            showError(where + " must be from " + min + " to 999.");
            return -1;
        }

        return number;
    }


    // ----- LOAD SAMPLE DATA button -----
    // TODO: replace these with the facilitator's practice problems
    void loadSample() {
        int[][] sample = {
            // arrival, burst, priority
            {0, 4, 2},
            {1, 3, 1},
            {2, 1, 3},    // same priority as P4, but arrived first
            {3, 5, 3},
            {16, 2, 1},   // arrives late, so the CPU will be idle for a while
        };

        processCount.setValue(sample.length);
        setRows(sample.length);

        for (int i = 0; i < sample.length; i++) {
            inputModel.setValueAt("P" + (i + 1), i, 0);
            inputModel.setValueAt("" + sample[i][0], i, 1);
            inputModel.setValueAt("" + sample[i][1], i, 2);
            inputModel.setValueAt("" + sample[i][2], i, 3);
        }
    }


    // ----- RESET button -----
    void reset() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().cancelCellEditing();
        }
        inputModel.setRowCount(0);
        processCount.setValue(3);
        setRows(3);
        resultModel.setRowCount(0);
        summary.setText("");
        ganttPanel.clear();
    }


    // ----- error popup -----
    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }
}
