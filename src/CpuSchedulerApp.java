import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.TableModelEvent;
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
    private boolean restoringProcessTableRow = false;

    public CpuSchedulerApp() {
        super("CPU Scheduler");
        formPanel = new ProcessFormPanel(SchedulerRegistry.getSchedulers());
        buildLayout();
        connectEvents();
    }

    private void buildLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UIStyle.APP_BACKGROUND);
        setLayout(new BorderLayout());

        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, resultsPanel, formPanel);
        mainSplitPane.setResizeWeight(0.90);
        mainSplitPane.setContinuousLayout(true);
        mainSplitPane.setDividerSize(10);
        mainSplitPane.setBorder(null);
        mainSplitPane.setOpaque(false);

        add(mainSplitPane, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1150, 720));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    private void connectEvents() {
        formPanel.getAddButton().addActionListener(e -> addProcess());
        formPanel.getRunButton().addActionListener(e -> runSelectedScheduler());
        formPanel.getResetButton().addActionListener(e -> resetAll());
        formPanel.addProcessTableModelListener(e -> updateProcessFromEditedTable(e));
    }

    private void addProcess() {
        try {
            ProcessInput input = formPanel.readProcessInput(nextPid);
            processes.add(input);
            formPanel.addProcessRow(input);
            formPanel.clearProcessForm();
            resultsPanel.clear();
            nextPid++;
        } catch (IllegalArgumentException ex) {
            formPanel.showError(ex.getMessage());
        }
    }

    private void updateProcessFromEditedTable(TableModelEvent event) {
        if (restoringProcessTableRow) {
            return;
        }

        if (event.getType() != TableModelEvent.UPDATE) {
            return;
        }

        int row = event.getFirstRow();
        int column = event.getColumn();

        // Ignore header/all-column updates and PID edits.
        if (row < 0 || column == TableModelEvent.ALL_COLUMNS || column == 0) {
            return;
        }

        try {
            ProcessInput updatedInput = formPanel.readProcessInputFromTableRow(row);
            int processIndex = findProcessIndexByPid(updatedInput.getPid());

            if (processIndex == -1) {
                throw new IllegalArgumentException("Could not find the edited process in the process list.");
            }

            processes.set(processIndex, updatedInput);
            resultsPanel.clear();
        } catch (IllegalArgumentException ex) {
            formPanel.showError(ex.getMessage());
            restoreProcessTableRow(row);
        }
    }

    private int findProcessIndexByPid(int pid) {
        for (int i = 0; i < processes.size(); i++) {
            if (processes.get(i).getPid() == pid) {
                return i;
            }
        }
        return -1;
    }

    private void restoreProcessTableRow(int row) {
        if (row < 0 || row >= processes.size()) {
            return;
        }

        try {
            int pid = formPanel.readProcessIdFromTableRow(row);
            int processIndex = findProcessIndexByPid(pid);
            if (processIndex != -1) {
                restoringProcessTableRow = true;
                formPanel.updateProcessRow(row, processes.get(processIndex));
            }
        } catch (RuntimeException ignored) {
            // PID is not editable, so this is a fallback only.
            if (row < processes.size()) {
                restoringProcessTableRow = true;
                formPanel.updateProcessRow(row, processes.get(row));
            }
        } finally {
            restoringProcessTableRow = false;
        }
    }

    private void runSelectedScheduler() {
        formPanel.stopProcessTableEditing();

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
        formPanel.stopProcessTableEditing();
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
                UIStyle.installGlobalDefaults();
                new CpuSchedulerApp().setVisible(true);
            }
        });
    }
}
