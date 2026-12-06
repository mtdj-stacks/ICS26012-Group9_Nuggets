// =====================================================
// C-LOOK Disk Scheduling
// Made by: Samuel Fronda
// =====================================================
package disk.clook;

import java.util.*;
import java.util.List;

public class CLook {

   public static String solve(String queueText, String headText, String direction) {
       if (queueText.trim().isEmpty())
           throw new IllegalArgumentException("Enter at least one request.");
       List<Integer> queue = new ArrayList<Integer>();
       for (String s : queueText.trim().split("[,\\s]+")) {
           queue.add(parse(s, "Request \"" + s + "\""));
       }
       int head = parse(headText.trim(), "Initial head position");
       boolean right = direction.equals("Right");
       Collections.sort(queue);
       List<Integer> ahead = new ArrayList<Integer>();
       List<Integer> behind = new ArrayList<Integer>();
       for (int r : queue) {
           if (right) { if (r >= head) ahead.add(r); else behind.add(r); }
           else       { if (r <= head) ahead.add(r); else behind.add(r); }
       }
       if (!right) {
           Collections.reverse(ahead);
           Collections.reverse(behind);
       }
       List<Integer> sequence = new ArrayList<Integer>();
       sequence.add(head);
       int total = 0, current = head;
       for (int r : ahead) {
           total += Math.abs(r - current);
           current = r;
           sequence.add(r);
       }
       if (!behind.isEmpty()) {
           total += Math.abs(current - behind.get(0));
           current = behind.get(0);
           for (int r : behind) {
               total += Math.abs(r - current);
               current = r;
               sequence.add(r);
           }
       }
       StringBuilder sb = new StringBuilder("Seek Sequence: ");
       for (int i = 0; i < sequence.size(); i++) {
           if (i > 0) sb.append(", ");
           sb.append(sequence.get(i));
       }
       sb.append("\n\nTotal Head Movement: ").append(total);
       return sb.toString();
   }

   static int parse(String s, String what) {
       try {
           int n = Integer.parseInt(s);
           if (n < 0) throw new IllegalArgumentException(what + " cannot be negative.");
           return n;
       } catch (NumberFormatException e) {
           throw new IllegalArgumentException(what + " must be a whole number.");
       }
   }
}
