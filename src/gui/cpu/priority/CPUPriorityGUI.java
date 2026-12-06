package gui.cpu.priority;

import cpu.priority.CPUPriority;
import gui.cpu.GanttPanel;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CPUPriorityGUI extends JFrame {

    JSpinner processCount;
    DefaultTableModel inputModel;
    JTable inputTable;
    DefaultTableModel resultModel;
    GanttPanel ganttPanel;
    JTextArea summary;


    public CPUPriorityGUI() {
        setTitle("Priority Scheduling (Non-Preemptive)");
        setSize(950, 720);
        setLocationRelativeTo(null);                  
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   
        setLayout(new BorderLayout(5, 5));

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

        String[] inputColumns = {"PID", "Arrival Time", "Burst Time", "Priority"};
        inputModel = new DefaultTableModel(inputColumns, 0);
        inputTable = new JTable(inputModel);

        String[] resultColumns = {"PID", "Arrival", "Burst", "Priority",
                                  "Completion", "Turnaround", "Waiting", "Response"};
        resultModel = new DefaultTableModel(resultColumns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable resultTable = new JTable(resultModel);

        ganttPanel = new GanttPanel();

        JPanel middle = new JPanel(new GridLayout(3, 1, 5, 5));
        middle.add(withTitle(new JScrollPane(inputTable), "Input (lower number = higher priority)"));
        middle.add(withTitle(new JScrollPane(resultTable), "Results"));
        middle.add(withTitle(new JScrollPane(ganttPanel), "Gantt Chart"));
        add(middle, BorderLayout.CENTER);

        summary = new JTextArea(4, 40);
        summary.setEditable(false);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(withTitle(summary, "Summary"), BorderLayout.SOUTH);

        processCount.addChangeListener(e -> setRows((Integer) processCount.getValue()));
        computeBtn.addActionListener(e -> compute());
        sampleBtn.addActionListener(e -> loadSample());
        resetBtn.addActionListener(e -> reset());
        backBtn.addActionListener(e -> dispose());

        setRows(3);
    }


    JPanel withTitle(JComponent thing, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(thing, BorderLayout.CENTER);
        return panel;
    }


    void setRows(int count) {
        int oldCount = inputModel.getRowCount();
        inputModel.setRowCount(count);

        for (int i = oldCount; i < count; i++) {
            inputModel.setValueAt("P" + (i + 1), i, 0);
        }
    }


    void compute() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }

        int n = inputModel.getRowCount();
        String[] pid = new String[n];
        int[] arrival = new int[n];
        int[] burst = new int[n];
        int[] priority = new int[n];

        for (int row = 0; row < n; row++) {

            Object cell = inputModel.getValueAt(row, 0);
            pid[row] = (cell == null) ? "" : cell.toString().trim();
            if (pid[row].isEmpty()) {
                showError("PID in row " + (row + 1) + " is empty.");
                return;
            }

            for (int j = 0; j < row; j++) {
                if (pid[j].equals(pid[row])) {
                    showError("PID " + pid[row] + " is used more than once.");
                    return;
                }
            }

            arrival[row] = readNumber(row, 1, "Arrival time", 0);
            if (arrival[row] == -1) return;

            burst[row] = readNumber(row, 2, "Burst time", 1);
            if (burst[row] == -1) return;

            priority[row] = readNumber(row, 3, "Priority", 0);
            if (priority[row] == -1) return;
        }

        CPUPriority cpu = new CPUPriority(pid, arrival, burst, priority);
        cpu.run();

        resultModel.setRowCount(0);
        for (int i = 0; i < n; i++) {
            resultModel.addRow(new Object[] {
                pid[i], arrival[i], burst[i], priority[i],
                cpu.completion[i], cpu.turnaround[i], cpu.waiting[i], cpu.response[i]
            });
        }

        String text = "";
        text += String.format("Avg. Completion Time : %.2f ms%n", cpu.average(cpu.completion));
        text += String.format("Avg. Turnaround Time : %.2f ms      CPU Utilization : %.2f %%%n",
                              cpu.average(cpu.turnaround), cpu.cpuUtilization());
        text += String.format("Avg. Waiting Time    : %.2f ms      Throughput      : %.4f processes/ms%n",
                              cpu.average(cpu.waiting), cpu.throughput());
        text += String.format("Avg. Response Time   : %.2f ms", cpu.average(cpu.response));
        summary.setText(text);

        ganttPanel.draw(cpu.ganttLabel, cpu.ganttStart, cpu.ganttEnd);
    }


    int readNumber(int row, int col, String name, int min) {
        Object cell = inputModel.getValueAt(row, col);
        String text = (cell == null) ? "" : cell.toString().trim();
        String where = name + " in row " + (row + 1);

        if (text.isEmpty()) {
            showError(where + " is empty.");
            return -1;
        }

        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showError(where + " must be a whole number.");
            return -1;
        }

        if (number < min || number > 999) {
            showError(where + " must be from " + min + " to 999.");
            return -1;
        }

        return number;
    }


    void loadSample() {
        int[][] sample = {
            {0, 4, 2},
            {1, 3, 1},
            {2, 1, 3},    
            {3, 5, 3},
            {16, 2, 1},   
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


    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }
}
