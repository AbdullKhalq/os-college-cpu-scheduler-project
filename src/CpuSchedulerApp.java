import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * Main window.
 * This class wires the GUI to the Scheduler interface, but it does not implement algorithms.
 */
public class CpuSchedulerApp extends JFrame {
    private final List<ProcessInput> processes = new ArrayList<ProcessInput>();
    private final ProcessFormPanel formPanel;
    private final ResultsPanel resultsPanel = new ResultsPanel();

    private int nextPid = 1;

    public CpuSchedulerApp() {
        super("CPU Scheduler - Refactored OOP Version");
        formPanel = new ProcessFormPanel(SchedulerRegistry.getSchedulers());
        buildLayout();
        connectEvents();
    }

    private void buildLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(formPanel, BorderLayout.EAST);
        add(resultsPanel, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1100, 700));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    private void connectEvents() {
        formPanel.getAddButton().addActionListener(e -> addProcess());
        formPanel.getRunButton().addActionListener(e -> runSelectedScheduler());
        formPanel.getResetButton().addActionListener(e -> resetAll());
    }

    private void addProcess() {
        try {
            ProcessInput input = formPanel.readProcessInput(nextPid);
            processes.add(input);
            formPanel.addProcessRow(input);
            formPanel.clearProcessForm();
            nextPid++;
        } catch (IllegalArgumentException ex) {
            formPanel.showError(ex.getMessage());
        }
    }

    private void runSelectedScheduler() {
        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please add at least one process first.",
                    "No Processes",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Scheduler scheduler = formPanel.getSelectedScheduler();
            int quantum = formPanel.readQuantum();
            ScheduleResult result = scheduler.schedule(processes, quantum);
            resultsPanel.showResult(result);
        } catch (IllegalArgumentException ex) {
            formPanel.showError(ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unexpected error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetAll() {
        processes.clear();
        nextPid = 1;
        formPanel.clearProcessTable();
        resultsPanel.clear();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Keep default Swing look and feel if system look and feel is unavailable.
                }
                new CpuSchedulerApp().setVisible(true);
            }
        });
    }
}
