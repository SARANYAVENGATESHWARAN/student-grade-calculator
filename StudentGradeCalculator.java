import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class StudentGradeCalculator extends JFrame {
    private JPanel mainPanel;
    private JPanel inputPanel;
    private JButton calculateBtn, clearBtn, saveBtn;
    private JLabel totalLabel, averageLabel, gradeLabel;
    private ArrayList<JTextField> markFields = new ArrayList<>();
    private int subjectCount;

    public StudentGradeCalculator() {
        setTitle("🎓 Student Grade Calculator");
        setSize(600, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(220, 240, 255),
                        0, getHeight(), new Color(210, 235, 245));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(mainPanel);

        JLabel title = new JLabel("Student Grade Calculator", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(10, 60, 90));
        mainPanel.add(title, BorderLayout.NORTH);

        inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(inputPanel);
        scroll.setBorder(null);
        mainPanel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        JButton setCountBtn = new JButton("Set Number of Subjects");
        stylePrimaryButton(setCountBtn);
        setCountBtn.addActionListener(e -> askSubjectCount());
        controls.add(setCountBtn);

        calculateBtn = new JButton("Calculate");
        stylePrimaryButton(calculateBtn);
        calculateBtn.addActionListener(e -> calculate());
        calculateBtn.setEnabled(false);
        controls.add(calculateBtn);

        clearBtn = new JButton("Clear");
        styleSecondaryButton(clearBtn);
        clearBtn.addActionListener(e -> clearInputs());
        clearBtn.setEnabled(false);
        controls.add(clearBtn);

        saveBtn = new JButton("Save CSV");
        styleSecondaryButton(saveBtn);
        saveBtn.addActionListener(e -> saveCSV());
        saveBtn.setEnabled(false);
        controls.add(saveBtn);

        bottom.add(controls, BorderLayout.NORTH);

        JPanel results = new JPanel(new GridLayout(1, 3, 8, 8));
        results.setOpaque(false);
        totalLabel = infoLabelBox("Total: -");
        averageLabel = infoLabelBox("Average: -");
        gradeLabel = infoLabelBox("Grade: -");
        results.add(totalLabel);
        results.add(averageLabel);
        results.add(gradeLabel);
        bottom.add(results, BorderLayout.CENTER);

        mainPanel.add(bottom, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> askSubjectCount());
    }

    private void askSubjectCount() {
        String input = JOptionPane.showInputDialog(this, "Enter number of subjects (1 - 20):", "5");
        if (input == null) return;
        try {
            int n = Integer.parseInt(input.trim());
            if (n < 1 || n > 20) {
                JOptionPane.showMessageDialog(this, "Please enter a value between 1 and 20.");
                return;
            }
            buildFields(n);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid integer.");
        }
    }

    private void buildFields(int n) {
        subjectCount = n;
        markFields.clear();
        inputPanel.removeAll();

        JLabel instructions = new JLabel("Enter marks for each subject (0 - 100):");
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        instructions.setBorder(new EmptyBorder(6, 6, 6, 6));
        inputPanel.add(instructions);

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setOpaque(false);
        for (int i = 1; i <= n; i++) {
            JLabel lbl = new JLabel("Subject " + i + ": ");
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            JTextField tf = new JTextField();
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            markFields.add(tf);
            grid.add(lbl);
            grid.add(tf);
        }
        inputPanel.add(grid);
        inputPanel.revalidate();
        inputPanel.repaint();
        calculateBtn.setEnabled(true);
        clearBtn.setEnabled(true);
        saveBtn.setEnabled(false);
        totalLabel.setText("Total: -");
        averageLabel.setText("Average: -");
        gradeLabel.setText("Grade: -");
    }

    private JLabel infoLabelBox(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(255, 255, 255, 180));
        lbl.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        return lbl;
    }

    private void stylePrimaryButton(JButton b) {
        b.setBackground(new Color(10, 140, 200));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void styleSecondaryButton(JButton b) {
        b.setBackground(new Color(230, 230, 230));
        b.setForeground(Color.DARK_GRAY);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private void calculate() {
        int total = 0;
        for (int i = 0; i < subjectCount; i++) {
            String t = markFields.get(i).getText().trim();
            if (t.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all marks.");
                return;
            }
            try {
                int m = Integer.parseInt(t);
                if (m < 0 || m > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100. Check subject " + (i + 1));
                    return;
                }
                total += m;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid integer marks for subject " + (i + 1));
                return;
            }
        }

        double avg = (double) total / subjectCount;
        String grade = calculateGrade(avg);

        gradeLabel.setText("Grade: " + grade);
        averageLabel.setText(String.format("Average: %.2f%%", avg));
        totalLabel.setText("Total: " + total + " / " + (subjectCount * 100));

        colorizeGradeLabel(grade);

        StringBuilder sb = new StringBuilder();
        sb.append("Total Marks: ").append(total).append("\n");
        sb.append(String.format("Average Percentage: %.2f%%\n", avg));
        sb.append("Grade: ").append(grade).append("\n\n");
        sb.append("Individual Marks:\n");
        for (int i = 0; i < subjectCount; i++) {
            sb.append(" Subject ").append(i + 1).append(": ").append(markFields.get(i).getText().trim()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Result Summary", JOptionPane.INFORMATION_MESSAGE);

        saveBtn.setEnabled(true);
    }

    private void colorizeGradeLabel(String grade) {
        switch (grade) {
            case "S":
                gradeLabel.setBackground(new Color(198, 239, 206));
                gradeLabel.setForeground(new Color(0, 97, 0));
                break;
            case "A":
                gradeLabel.setBackground(new Color(220, 240, 255));
                gradeLabel.setForeground(new Color(0, 80, 120));
                break;
            case "B":
                gradeLabel.setBackground(new Color(255, 242, 204));
                gradeLabel.setForeground(new Color(102, 60, 0));
                break;
            case "C":
                gradeLabel.setBackground(new Color(255, 230, 179));
                gradeLabel.setForeground(new Color(115, 54, 0));
                break;
            case "D":
                gradeLabel.setBackground(new Color(255, 218, 185));
                gradeLabel.setForeground(new Color(120, 40, 0));
                break;
            default: // Fail
                gradeLabel.setBackground(new Color(255, 204, 204));
                gradeLabel.setForeground(new Color(153, 0, 0));
                break;
        }
    }

    private String calculateGrade(double avg) {
        if (avg >= 90) return "S";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 50) return "C";
        if (avg >= 45) return "D";
        return "Fail";
    }

    private void clearInputs() {
        for (JTextField tf : markFields) tf.setText("");
        totalLabel.setText("Total: -");
        averageLabel.setText("Average: -");
        gradeLabel.setText("Grade: -");
        saveBtn.setEnabled(false);
    }

    private void saveCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save results as CSV");
        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(chooser.getSelectedFile() + ".csv")) {
            fw.append("Subject,Marks\n");
            int total = 0;
            for (int i = 0; i < subjectCount; i++) {
                String mark = markFields.get(i).getText().trim();
                fw.append("Subject ").append(String.valueOf(i + 1)).append(",").append(mark).append("\n");
                total += Integer.parseInt(mark);
            }
            double avg = (double) total / subjectCount;
            fw.append("\nTotal,").append(String.valueOf(total)).append("\n");
            fw.append("Average,").append(String.format("%.2f", avg)).append("\n");
            fw.append("Grade,").append(calculateGrade(avg)).append("\n");
            JOptionPane.showMessageDialog(this, "Saved successfully!");
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentGradeCalculator window = new StudentGradeCalculator();
            window.setVisible(true);
        });
    }
}
