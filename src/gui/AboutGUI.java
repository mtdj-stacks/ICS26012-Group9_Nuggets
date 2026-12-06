package gui;

import java.awt.*;
import javax.swing.*;

public class AboutGUI extends JFrame {

    public AboutGUI() {
        setTitle("About");
        setSize(380, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JTextArea info = new JTextArea(
              "ICS26012 - Operating Systems\n"
            + "CPU and Disk Scheduling Simulator\n\n"
            + "Group No.: <number>\n\n"
            + "Members:\n"
            + "  Mendez, John Daniel   - Priority (Non-Preemptive)\n"
            + "  Gonzales, Gabriel     - Multilevel Queue\n"
            + "  Cabading, Mico Aljon  - SSTF\n"
            + "  Fronda, Samuel        - C-LOOK"
        );
        info.setEditable(false);
        info.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        info.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        add(info, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        bottom.add(closeBtn);
        add(bottom, BorderLayout.SOUTH);
    }
}
