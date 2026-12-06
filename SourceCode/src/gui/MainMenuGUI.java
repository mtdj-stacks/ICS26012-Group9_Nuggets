// =====================================================
// Main Menu - this is where the program starts
// (run this file)
// =====================================================

package gui;

import gui.cpu.priority.CPUPriorityGUI;
import java.awt.*;
import javax.swing.*;

public class MainMenuGUI extends JFrame {

    public MainMenuGUI() {
        setTitle("CPU and Disk Scheduling Simulator");
        setSize(420, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- title at the top -----
        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 10));
        add(title, BorderLayout.NORTH);

        // ----- CPU scheduling buttons -----
        JPanel cpuPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        cpuPanel.setBorder(BorderFactory.createTitledBorder("CPU Scheduling"));
        JButton priorityBtn = new JButton("Priority (Non-Preemptive)");
        JButton mlqBtn = new JButton("Multilevel Queue");
        cpuPanel.add(priorityBtn);
        cpuPanel.add(mlqBtn);

        // ----- disk scheduling buttons -----
        JPanel diskPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        diskPanel.setBorder(BorderFactory.createTitledBorder("Disk Scheduling"));
        JButton sstfBtn = new JButton("SSTF");
        JButton clookBtn = new JButton("C-LOOK");
        diskPanel.add(sstfBtn);
        diskPanel.add(clookBtn);

        // put both groups in the middle
        JPanel middle = new JPanel(new GridLayout(2, 1, 10, 10));
        middle.setBorder(BorderFactory.createEmptyBorder(5, 30, 5, 30));
        middle.add(cpuPanel);
        middle.add(diskPanel);
        add(middle, BorderLayout.CENTER);

        // ----- about and exit buttons at the bottom -----
        JPanel bottom = new JPanel();
        JButton aboutBtn = new JButton("About");
        JButton exitBtn = new JButton("Exit");
        bottom.add(aboutBtn);
        bottom.add(exitBtn);
        add(bottom, BorderLayout.SOUTH);

        // ----- what each button does -----
        priorityBtn.addActionListener(e -> new CPUPriorityGUI().setVisible(true));

        // placeholders - groupmates will replace these with their own GUIs
        mlqBtn.addActionListener(e -> notDoneYet());
        sstfBtn.addActionListener(e -> notDoneYet());
        clookBtn.addActionListener(e -> notDoneYet());

        aboutBtn.addActionListener(e -> new AboutGUI().setVisible(true));
        exitBtn.addActionListener(e -> System.exit(0));
    }


    // ----- message for the buttons that aren't done yet -----
    void notDoneYet() {
        JOptionPane.showMessageDialog(this, "This part is not done yet.");
    }


    // ----- start the program -----
    public static void main(String[] args) {
        new MainMenuGUI().setVisible(true);
    }
}
