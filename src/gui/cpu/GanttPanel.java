// =====================================================
// Gantt Chart (shared by the CPU scheduling screens)
// ICS26012 - Operating Systems
//
// Draws boxes where 1 time unit = 30 pixels,
// so longer bursts are wider boxes. Idle is gray.
//
// It only needs 3 lists (label, start, end), so any CPU
// algorithm (Priority, Multilevel Queue) can use it.
// =====================================================

package gui.cpu;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class GanttPanel extends JPanel {

    // ----- what to draw (null = nothing yet) -----
    ArrayList<String> labels = null;
    ArrayList<Integer> starts = null;
    ArrayList<Integer> ends = null;

    int unit = 30;   // pixels per time unit


    public GanttPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 90));
    }


    // ----- called after Compute -----
    public void draw(ArrayList<String> labels, ArrayList<Integer> starts, ArrayList<Integer> ends) {
        this.labels = labels;
        this.starts = starts;
        this.ends = ends;

        int last = ends.get(ends.size() - 1);
        setPreferredSize(new Dimension(40 + last * unit, 90));
        revalidate();   // lets the scroll bar know the new width
        repaint();      // redraw
    }


    // ----- called after Reset -----
    public void clear() {
        labels = null;
        starts = null;
        ends = null;
        setPreferredSize(new Dimension(600, 90));
        revalidate();
        repaint();
    }


    // ----- the actual drawing -----
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (labels == null || labels.isEmpty()) return;

        FontMetrics fm = g.getFontMetrics();
        int y = 15;          // top of the boxes
        int height = 40;     // height of the boxes

        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            int start = starts.get(i);
            int end = ends.get(i);

            int x = 20 + start * unit;
            int width = (end - start) * unit;

            // box color: gray for idle, light blue for processes
            if (label.equals("Idle")) {
                g.setColor(Color.LIGHT_GRAY);
            } else {
                g.setColor(new Color(173, 216, 230));
            }
            g.fillRect(x, y, width, height);

            // box outline
            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            // label in the middle of the box
            g.drawString(label, x + (width - fm.stringWidth(label)) / 2, y + 25);

            // start time below the box
            g.drawString("" + start, x - fm.stringWidth("" + start) / 2, y + height + 15);
        }

        // end time of the last box
        int last = ends.get(ends.size() - 1);
        int x = 20 + last * unit;
        g.drawString("" + last, x - fm.stringWidth("" + last) / 2, y + height + 15);
    }
}
