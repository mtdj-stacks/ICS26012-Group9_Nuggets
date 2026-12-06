package gui.cpu;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class GanttPanel extends JPanel {

    ArrayList<String> labels = null;
    ArrayList<Integer> starts = null;
    ArrayList<Integer> ends = null;

    int unit = 30;   


    public GanttPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 90));
    }


    public void draw(ArrayList<String> labels, ArrayList<Integer> starts, ArrayList<Integer> ends) {
        this.labels = labels;
        this.starts = starts;
        this.ends = ends;

        int last = ends.get(ends.size() - 1);
        setPreferredSize(new Dimension(40 + last * unit, 90));
        revalidate();   
        repaint();      
    }


    public void clear() {
        labels = null;
        starts = null;
        ends = null;
        setPreferredSize(new Dimension(600, 90));
        revalidate();
        repaint();
    }


    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (labels == null || labels.isEmpty()) return;

        FontMetrics fm = g.getFontMetrics();
        int y = 15;          
        int height = 40;    

        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            int start = starts.get(i);
            int end = ends.get(i);

            int x = 20 + start * unit;
            int width = (end - start) * unit;

            if (label.equals("Idle")) {
                g.setColor(Color.LIGHT_GRAY);
            } else {
                g.setColor(new Color(173, 216, 230));
            }
            g.fillRect(x, y, width, height);

            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            g.drawString(label, x + (width - fm.stringWidth(label)) / 2, y + 25);

            g.drawString("" + start, x - fm.stringWidth("" + start) / 2, y + height + 15);
        }

        int last = ends.get(ends.size() - 1);
        int x = 20 + last * unit;
        g.drawString("" + last, x - fm.stringWidth("" + last) / 2, y + height + 15);
    }
}
