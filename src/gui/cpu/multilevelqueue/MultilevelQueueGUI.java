package gui.cpu.multilevelqueue;

import cpu.multilevelqueue.MultilevelQueue;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;

public class MultilevelQueueGUI extends JPanel {

    static final int MAX_PROCESSES = 20;
    static final int UNIT = 30;

    static final String[][] SAMPLE = {
            {"P1", "3", "2", "6"},
            {"P2", "4", "10", "5"},
            {"P3", "9", "12", "2"},
            {"P4", "11", "7", "1"},
            {"P5", "13", "2", "7"},
            {"P6", "11", "5", "1"},
            {"P7", "15", "8", "3"},
            {"P8", "18", "4", "1"}};

    static final Color[] COLORS = {
            new Color(173, 216, 230), new Color(255, 218, 185), new Color(200, 230, 200),
            new Color(230, 200, 230), new Color(255, 245, 170), new Color(200, 220, 245),
            new Color(245, 205, 205), new Color(210, 240, 235)};

    DefaultTableModel inputModel = new DefaultTableModel(
            new String[]{"PID", "Arrival", "Burst", "Priority"}, 0);
    JTable inputTable = new JTable(inputModel);
    JTextField quantumField = new JTextField("2", 5);

    DefaultTableModel resultModel = new DefaultTableModel(
            new String[]{"PID", "Queue", "Arrival", "Burst", "Priority",
                    "Completion", "Turnaround", "Waiting", "Response"}, 0) {
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    JTable resultTable = new JTable(resultModel);
    JLabel summaryLabel = new JLabel(" ");
    GanttPanel ganttPanel = new GanttPanel();

    MultilevelQueue mlq = new MultilevelQueue();

    public MultilevelQueueGUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("CPU Scheduling: Multilevel Queue", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        JButton addButton = new JButton("Add Row");
        JButton removeButton = new JButton("Remove Row");
        JButton sampleButton = new JButton("Load Sample Data");
        JButton computeButton = new JButton("Compute MLQ");
        JButton clearButton = new JButton("Reset / Clear");
        computeButton.setBackground(new Color(30, 90, 200));
        computeButton.setForeground(Color.WHITE);
        computeButton.setOpaque(true);

        JPanel buttonRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow1.add(new JLabel("Q1 (RR) Time Quantum:"));
        buttonRow1.add(quantumField);
        buttonRow1.add(addButton);
        buttonRow1.add(removeButton);
        buttonRow1.add(sampleButton);

        JPanel buttonRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow2.add(computeButton);
        buttonRow2.add(clearButton);

        JPanel buttonRows = new JPanel(new GridLayout(2, 1));
        buttonRows.add(buttonRow1);
        buttonRows.add(buttonRow2);

        JPanel left = new JPanel(new BorderLayout(6, 6));
        left.setBorder(BorderFactory.createTitledBorder(
                "1. Process Input (max 20)  |  Q1 = priority 1-2 Round Robin, Q2 = priority 3+ FCFS"));
        left.add(new JScrollPane(inputTable), BorderLayout.CENTER);
        left.add(buttonRows, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(6, 6));
        right.setBorder(BorderFactory.createTitledBorder("2. Results"));
        right.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        right.add(summaryLabel, BorderLayout.SOUTH);

        JPanel middle = new JPanel(new GridLayout(1, 2, 8, 8));
        middle.add(left);
        middle.add(right);
        add(middle, BorderLayout.CENTER);

        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {45, 55, 60, 50, 60, 85, 85, 65, 70};
        for (int c = 0; c < widths.length; c++) {
            resultTable.getColumnModel().getColumn(c).setPreferredWidth(widths[c]);
        }

        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setBorder(BorderFactory.createTitledBorder(
                "3. Gantt Chart (time scale, idle time in gray)"));
        ganttScroll.setPreferredSize(new Dimension(600, 150));
        add(ganttScroll, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addRow());
        removeButton.addActionListener(e -> removeRow());
        sampleButton.addActionListener(e -> loadSample());
        computeButton.addActionListener(e -> compute());
        clearButton.addActionListener(e -> clearAll());

        loadSample();
    }

    void addRow() {
        if (inputModel.getRowCount() >= MAX_PROCESSES) {
            showError("You can enter at most " + MAX_PROCESSES + " processes.");
            return;
        }
        int number = 1;
        while (pidIsUsed("P" + number)) {
            number++;
        }
        inputModel.addRow(new Object[]{"P" + number, "", "", ""});
    }

    boolean pidIsUsed(String name) {
        for (int i = 0; i < inputModel.getRowCount(); i++) {
            if (cellText(i, 0).equals(name)) {
                return true;
            }
        }
        return false;
    }

    void removeRow() {
        int row = inputTable.getSelectedRow();
        if (row < 0) {
            row = inputModel.getRowCount() - 1;
        }
        if (row >= 0) {
            inputModel.removeRow(row);
        }
    }

    void loadSample() {
        quantumField.setText("2");
        inputModel.setRowCount(0);
        for (int i = 0; i < SAMPLE.length; i++) {
            inputModel.addRow(SAMPLE[i]);
        }
    }

    void clearAll() {
        inputModel.setRowCount(0);
        resultModel.setRowCount(0);
        summaryLabel.setText(" ");
        mlq.ganttLabel.clear();
        mlq.ganttStart.clear();
        mlq.ganttEnd.clear();
        mlq.totalTime = 0;
        ganttPanel.refresh();
    }

    void compute() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
        try {
            int quantum = readInput();
            mlq.runMLQ(quantum);
            showResults();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    String cellText(int row, int col) {
        Object value = inputModel.getValueAt(row, col);
        if (value == null) {
            return "";
        }
        return value.toString().trim();
    }

    int readNumber(String text, String where, String name, int min, int max) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException(where + name + " must not be blank.");
        }
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(where + name + " must be a whole number.");
        }
        if (number < min || number > max) {
            throw new IllegalArgumentException(
                    where + name + " must be from " + min + " to " + max + ".");
        }
        return number;
    }

    int readInput() {
        int n = inputModel.getRowCount();
        if (n == 0) {
            throw new IllegalArgumentException("Please enter at least one process.");
        }
        if (n > MAX_PROCESSES) {
            throw new IllegalArgumentException("You can enter at most " + MAX_PROCESSES + " processes.");
        }
        int quantum = readNumber(quantumField.getText().trim(), "", "Time quantum", 1, 999);

        String[] pid = new String[n];
        int[] arrival = new int[n];
        int[] burst = new int[n];
        int[] priority = new int[n];
        int[] queueOf = new int[n];

        for (int i = 0; i < n; i++) {
            String where = "Row " + (i + 1) + ": ";

            pid[i] = cellText(i, 0);
            if (pid[i].isEmpty()) {
                throw new IllegalArgumentException(where + "PID must not be blank.");
            }
            for (int j = 0; j < i; j++) {
                if (pid[j].equals(pid[i])) {
                    throw new IllegalArgumentException(where + "PID \"" + pid[i] + "\" is repeated.");
                }
            }
            arrival[i] = readNumber(cellText(i, 1), where, "Arrival time", 0, 999);
            burst[i] = readNumber(cellText(i, 2), where, "Burst time", 1, 999);
            priority[i] = readNumber(cellText(i, 3), where, "Priority", 0, 999);

            if (priority[i] <= 2) {
                queueOf[i] = 1;
            } else {
                queueOf[i] = 2;
            }
        }

        mlq.n = n;
        mlq.pid = pid;
        mlq.arrival = arrival;
        mlq.burst = burst;
        mlq.priority = priority;
        mlq.queueOf = queueOf;
        return quantum;
    }

    void showResults() {
        resultModel.setRowCount(0);
        for (int i = 0; i < mlq.n; i++) {
            resultModel.addRow(new Object[]{mlq.pid[i], "Q" + mlq.queueOf[i], mlq.arrival[i], mlq.burst[i], mlq.priority[i],
                    mlq.completion[i], mlq.turnaround[i], mlq.waiting[i], mlq.response[i]});
        }
        summaryLabel.setText(String.format(
                "<html>Avg Completion: %.2f &nbsp; Avg Turnaround: %.2f &nbsp; Avg Waiting: %.2f"
                        + " &nbsp; Avg Response: %.2f<br>CPU Utilization: %.2f%% &nbsp;"
                        + " Throughput: %.4f processes/ms</html>",
                mlq.avgCompletion, mlq.avgTurnaround, mlq.avgWaiting, mlq.avgResponse, mlq.utilization, mlq.throughput));
        ganttPanel.refresh();
    }

    class GanttPanel extends JPanel {

        void refresh() {
            setPreferredSize(new Dimension(Math.max(200, mlq.totalTime * UNIT + 60), 90));
            revalidate();
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            FontMetrics metrics = g.getFontMetrics();
            int left = 20, top = 15, height = 40;

            for (int i = 0; i < mlq.ganttLabel.size(); i++) {
                String label = mlq.ganttLabel.get(i);
                int start = mlq.ganttStart.get(i);
                int end = mlq.ganttEnd.get(i);
                int x = left + start * UNIT;
                int width = (end - start) * UNIT;

                if (label.equals("Idle")) {
                    g.setColor(new Color(215, 215, 215));
                } else {
                    int colorNumber = 0;
                    for (int k = 0; k < mlq.n; k++) {
                        if (mlq.pid[k].equals(label)) {
                            colorNumber = k;
                        }
                    }
                    g.setColor(COLORS[colorNumber % COLORS.length]);
                }
                g.fillRect(x, top, width, height);
                g.setColor(Color.BLACK);
                g.drawRect(x, top, width, height);

                if (metrics.stringWidth(label) + 4 <= width) {
                    g.drawString(label, x + (width - metrics.stringWidth(label)) / 2, top + height / 2 + 5);
                }
                String startText = String.valueOf(start);
                g.drawString(startText, x - metrics.stringWidth(startText) / 2, top + height + 18);
            }

            if (mlq.ganttLabel.size() > 0) {
                String endText = String.valueOf(mlq.totalTime);
                g.drawString(endText, left + mlq.totalTime * UNIT - metrics.stringWidth(endText) / 2, top + height + 18);
            }
        }
    }

    public static void open() {
        JFrame frame = new JFrame("CPU Scheduling - Multilevel Queue");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(new MultilevelQueueGUI());
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("This program opens a window, so it needs a screen.");
            return;
        }
        SwingUtilities.invokeLater(() -> open());
    }
}
