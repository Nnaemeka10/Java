import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HabitTrackerModel model = new HabitTrackerModel();
            HabitTrackerView view = new HabitTrackerView();
            new HabitTrackerController(model, view);
            view.show();
        });
    }

    private static final class Habit {
        private final String name;
        private LocalDate lastDone;
        private int streak;

        private Habit(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public LocalDate getLastDone() {
            return lastDone;
        }

        public int getStreak() {
            return streak;
        }

        public void markDone(LocalDate today) {
            if (lastDone == null) {
                streak = 1;
            } else if (lastDone.plusDays(1).equals(today)) {
                streak += 1;
            } else if (!lastDone.equals(today)) {
                streak = 1;
            }
            lastDone = today;
        }

        @Override
        public String toString() {
            String last = (lastDone == null) ? "never" : lastDone.toString();
            return name + " | streak: " + streak + " | last: " + last;
        }
    }

    private static final class HabitTrackerModel {
        private final List<Habit> habits = new ArrayList<>();

        public List<Habit> getHabits() {
            return habits;
        }

        public Habit addHabit(String name) {
            Habit habit = new Habit(name);
            habits.add(habit);
            return habit;
        }

        public void removeHabit(Habit habit) {
            habits.remove(habit);
        }
    }

    private static final class HabitTrackerView {
        private final JFrame frame = new JFrame("Habit Tracker");
        private final JTextField habitField = new JTextField();
        private final JButton addButton = new JButton("Add Habit");
        private final JButton doneButton = new JButton("Mark Done Today");
        private final JButton removeButton = new JButton("Remove");
        private final DefaultListModel<Habit> listModel = new DefaultListModel<>();
        private final JList<Habit> habitList = new JList<>(listModel);

        private HabitTrackerView() {
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(new Dimension(520, 360));
            frame.setLocationRelativeTo(null);

            JPanel root = new JPanel(new BorderLayout(12, 12));
            root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            root.add(buildInputPanel(), BorderLayout.NORTH);
            root.add(buildListPanel(), BorderLayout.CENTER);
            root.add(buildActionPanel(), BorderLayout.SOUTH);

            frame.setContentPane(root);
        }

        private JPanel buildInputPanel() {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(0, 0, 0, 8);
            c.fill = GridBagConstraints.HORIZONTAL;

            c.gridx = 0;
            c.weightx = 0;
            panel.add(new JLabel("New habit:"), c);

            c.gridx = 1;
            c.weightx = 1;
            panel.add(habitField, c);

            c.gridx = 2;
            c.weightx = 0;
            c.insets = new Insets(0, 8, 0, 0);
            panel.add(addButton, c);
            return panel;
        }

        private JPanel buildListPanel() {
            habitList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane scroll = new JScrollPane(habitList);
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createTitledBorder("Your habits"));
            panel.add(scroll, BorderLayout.CENTER);
            return panel;
        }

        private JPanel buildActionPanel() {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(0, 0, 0, 8);
            c.gridx = 0;
            panel.add(doneButton, c);
            c.gridx = 1;
            panel.add(removeButton, c);
            return panel;
        }

        public void show() {
            frame.setVisible(true);
        }
    }

    private static final class HabitTrackerController {
        private final HabitTrackerModel model;
        private final HabitTrackerView view;

        private HabitTrackerController(HabitTrackerModel model, HabitTrackerView view) {
            this.model = model;
            this.view = view;
            wireEvents();
        }

        private void wireEvents() {
            view.addButton.addActionListener(e -> onAddHabit());
            view.doneButton.addActionListener(e -> onMarkDone());
            view.removeButton.addActionListener(e -> onRemove());
        }

        private void onAddHabit() {
            String name = view.habitField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(view.frame, "Please enter a habit name.");
                return;
            }
            Habit habit = model.addHabit(name);
            view.listModel.addElement(habit);
            view.habitField.setText("");
        }

        private void onMarkDone() {
            Habit habit = view.habitList.getSelectedValue();
            if (habit == null) {
                JOptionPane.showMessageDialog(view.frame, "Select a habit first.");
                return;
            }
            habit.markDone(LocalDate.now());
            view.habitList.repaint();
        }

        private void onRemove() {
            Habit habit = view.habitList.getSelectedValue();
            if (habit == null) {
                JOptionPane.showMessageDialog(view.frame, "Select a habit first.");
                return;
            }
            model.removeHabit(habit);
            view.listModel.removeElement(habit);
        }
    }
}
