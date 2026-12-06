package gui.disk.clook;

import disk.clook.CLook;
import javax.swing.*;
import java.awt.*;

public class CLookGUI extends JFrame {
   JTextField queueField = new JTextField();
   JTextField headField = new JTextField();
   JComboBox<String> dirBox = new JComboBox<String>(new String[]{"Right", "Left"});
   JTextArea output = new JTextArea();
   public CLookGUI() {
       super("C-LOOK Disk Scheduling");
       JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
       form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
       form.add(bold(new JLabel("Requests (space or comma separated):")));
       form.add(queueField);
       form.add(bold(new JLabel("Initial Head Position:")));
       form.add(headField);
       form.add(bold(new JLabel("Direction:")));
       form.add(dirBox);
       JButton clearBtn = new JButton("Clear");
       JButton runBtn = new JButton("Run C-LOOK");
       form.add(clearBtn);
       form.add(runBtn);
       output.setEditable(false);
       output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
       output.setLineWrap(true);
       output.setWrapStyleWord(true);
       JScrollPane scroll = new JScrollPane(output);
       scroll.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
       add(form, BorderLayout.NORTH);
       add(scroll, BorderLayout.CENTER);
       runBtn.addActionListener(e -> run());
       clearBtn.addActionListener(e -> {
           queueField.setText("");
           headField.setText("");
           dirBox.setSelectedIndex(0);
           output.setText("");
       });
       setSize(480, 380);
       setLocationRelativeTo(null);
       setDefaultCloseOperation(DISPOSE_ON_CLOSE);
   }
   static JLabel bold(JLabel l) {
       l.setFont(l.getFont().deriveFont(Font.BOLD));
       return l;
   }
   void run() {
       try {
           output.setText(CLook.solve(queueField.getText(), headField.getText(),
                   dirBox.getSelectedItem().toString()));
       } catch (IllegalArgumentException ex) {
           output.setText("Error: " + ex.getMessage());
       }
   }
   public static void main(String[] args) {
       try {
           UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
       } catch (Exception ignored) { }
       SwingUtilities.invokeLater(() -> new CLookGUI().setVisible(true));
   }
}
