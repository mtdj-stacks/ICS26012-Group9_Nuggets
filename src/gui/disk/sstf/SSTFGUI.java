package gui.disk.sstf;

import disk.sstf.SSTF;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SSTFGUI {

    static class GraphPanel extends JPanel {
        private List<Integer> points = new ArrayList<>();
        private int diskSize = 200;

        public void setGraphData(int initialHead, List<Integer> order, int diskSize) {
            this.points = new ArrayList<>();
            this.points.add(initialHead);
            this.points.addAll(order);
            this.diskSize = diskSize;
            repaint();
        }

        public void clearGraph() {
            this.points.clear();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (points.isEmpty()) {
                g2.setColor(Color.GRAY);
                String msg = "Calculate disk movement to view the graph.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                return;
            }

            int padLeft = 45;
            int padRight = 35;
            int padTop = 30;
            int padBottom = 25;
            int plotW = w - padLeft - padRight;
            int plotH = h - padTop - padBottom;

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(padLeft, padTop, padLeft + plotW, padTop);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("0", padLeft - 4, padTop - 8);
            String maxLabel = String.valueOf(diskSize - 1);
            g2.drawString(maxLabel, padLeft + plotW - 12, padTop - 8);

            int steps = points.size();
            int[] xs = new int[steps];
            int[] ys = new int[steps];

            for (int i = 0; i < steps; i++) {
                double ratioX = (diskSize > 1) ? (double) points.get(i) / (diskSize - 1) : 0;
                xs[i] = padLeft + (int) Math.round(ratioX * plotW);
                ys[i] = padTop + (int) Math.round((double) i / Math.max(1, steps - 1) * plotH);
            }

            g2.setColor(new Color(41, 98, 155));
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < steps - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            for (int i = 0; i < steps; i++) {
                g2.setColor(i == 0 ? new Color(200, 60, 60) : new Color(41, 98, 155));
                g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(points.get(i)), xs[i] + 6, ys[i] + 4);
            }
        }
    }

    public static void open() {
        JFrame frame = new JFrame("SSTF Disk Scheduling");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(760, 620);
        frame.setLocationRelativeTo(null);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input"));

        JTextField diskField = new JTextField();
        JTextField headField = new JTextField();
        JTextField reqField = new JTextField();

        JButton runBtn = new JButton("Run SSTF");
        JButton clearBtn = new JButton("Clear");

        inputPanel.add(new JLabel("Disk Size (e.g. 200):"));
        inputPanel.add(diskField);
        inputPanel.add(new JLabel("Initial Head Position:"));
        inputPanel.add(headField);
        inputPanel.add(new JLabel("Requests (space or comma separated):"));
        inputPanel.add(reqField);
        inputPanel.add(clearBtn);
        inputPanel.add(runBtn);

        String[] columns = {"STEP", "FROM", "TO", "MOVES"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(tableModel);
        resultTable.setRowHeight(22);
        JScrollPane tableScroll = new JScrollPane(resultTable);

        JLabel summaryLabel = new JLabel("TM: —    AVG: —");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(6, 4, 2, 4));

        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Results"));
        resultsPanel.add(tableScroll, BorderLayout.CENTER);
        resultsPanel.add(summaryLabel, BorderLayout.SOUTH);

        JPanel topSplit = new JPanel(new GridLayout(1, 2, 10, 0));
        topSplit.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        topSplit.setPreferredSize(new Dimension(760, 260));
        topSplit.add(inputPanel);
        topSplit.add(resultsPanel);

        GraphPanel graphPanel = new GraphPanel();
        graphPanel.setBackground(Color.WHITE);
        JPanel graphWrapper = new JPanel(new BorderLayout());
        graphWrapper.setBorder(BorderFactory.createTitledBorder("Line graph"));
        graphWrapper.add(graphPanel, BorderLayout.CENTER);

        JPanel bottomPadding = new JPanel(new BorderLayout());
        bottomPadding.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottomPadding.add(graphWrapper, BorderLayout.CENTER);

        runBtn.addActionListener(e -> {
            try {
                int diskSize = Integer.parseInt(diskField.getText().trim());
                if (diskSize <= 0) {
                    throw new IllegalArgumentException("Disk size must be greater than 0.");
                }

                int head = Integer.parseInt(headField.getText().trim());
                String rawReqs = reqField.getText().trim();

                if (rawReqs.isEmpty()) {
                    throw new IllegalArgumentException("Please enter at least one disk request.");
                }

                if (head < 0 || head >= diskSize) {
                    throw new IllegalArgumentException(
                        "Head position must be between 0 and " + (diskSize - 1) + "."
                    );
                }

                String[] parts = rawReqs.split("[,\\s]+");
                int[] requests = new int[parts.length];

                for (int i = 0; i < parts.length; i++) {
                    int val = Integer.parseInt(parts[i]);
                    if (val < 0 || val >= diskSize) {
                        throw new IllegalArgumentException(
                            "Request " + val + " is out of range (must be 0 to " + (diskSize - 1) + ")."
                        );
                    }
                    requests[i] = val;
                }

                SSTF.Result res = SSTF.sstf(requests, head, diskSize);

                tableModel.setRowCount(0);
                int current = head;
                for (int i = 0; i < res.order.size(); i++) {
                    int next = res.order.get(i);
                    int move = res.moves.get(i);
                    int high = Math.max(current, next);
                    int low = Math.min(current, next);
                    String moveFormula = high + " - " + low + " = " + move;

                    tableModel.addRow(new Object[]{i + 1, current, next, moveFormula});
                    current = next;
                }

                summaryLabel.setText(String.format("TM: %d    AVG: %.2f", res.total, res.average));
                graphPanel.setGraphData(head, res.order, diskSize);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Please enter valid whole numbers only.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frame,
                    ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            diskField.setText("");
            headField.setText("");
            reqField.setText("");
            tableModel.setRowCount(0);
            summaryLabel.setText("TM: —    AVG: —");
            graphPanel.clearGraph();
        });

        frame.setLayout(new BorderLayout());
        frame.add(topSplit, BorderLayout.NORTH);
        frame.add(bottomPadding, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> open());
    }
}
