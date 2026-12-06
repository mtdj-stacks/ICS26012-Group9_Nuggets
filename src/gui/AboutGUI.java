package gui;

import java.awt.*;
import javax.swing.*;

public class AboutGUI extends JFrame {
    public AboutGUI() {
        setTitle("About");
        setSize(460, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JTextArea info = new JTextArea(
              "ICS26012 - Operating Systems\n"
            + "CPU and Disk Scheduling Simulator\n\n"
            + "Group 9 - Nuggets\n\n"
            + "Members:\n"
            + "  Gonzales, Gabriel - Multilevel Queue\n"
            + "  Mendez, John Daniel - Priority (Non-Preemptive)\n"
            + "  Cabading, Mico Aljon - SSTF\n"
            + "  Fronda, Samuel - C-LOOK\n\n"
            + "github.com/mtdj-stacks/ICS26012-Group9_Nuggets"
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
