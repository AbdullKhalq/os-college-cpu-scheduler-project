import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/**
 * Output side of the GUI.
 * It displays results produced by any Scheduler implementation.
 */
public class ResultsPanel extends JPanel {
    private final DefaultTableModel resultTableModel = new DefaultTableModel(
            new Object[]{"PID", "AT", "BT", "Pri", "CT", "TAT", "WT", "RT"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final GanttChartPanel ganttChartPanel = new GanttChartPanel();
    private final JTextArea statsArea = new JTextArea(5, 20);

    private final JButton nextStepButton = new JButton("Next Step");
    private final JButton restartStepsButton = new JButton("Restart Steps");
    private final JLabel stepLabel = new JLabel("Step: 0 / 0");

    private ScheduleResult currentResult;
    private int visibleSegmentCount = 0;

    public ResultsPanel() {
        super(new BorderLayout(8, 8));
        buildLayout();
        connectEvents();
        updateStepControls();
    }

    private void buildLayout() {
        JTable resultTable = new JTable(resultTableModel);
        resultTable.setFillsViewportHeight(true);

        statsArea.setEditable(false);
        statsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        statsArea.setBorder(BorderFactory.createTitledBorder("Statistics"));

        JPanel stepButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        stepButtonPanel.setBorder(BorderFactory.createTitledBorder("Gantt Chart Steps"));
        stepButtonPanel.add(nextStepButton);
        stepButtonPanel.add(restartStepsButton);
        stepButtonPanel.add(stepLabel);

        JPanel chartPanel = new JPanel(new BorderLayout(5, 5));
        chartPanel.add(stepButtonPanel, BorderLayout.NORTH);
        chartPanel.add(new JScrollPane(ganttChartPanel), BorderLayout.CENTER);

        JScrollPane processStatsScrollPane = new JScrollPane(resultTable);
        processStatsScrollPane.setBorder(BorderFactory.createTitledBorder("Process Statistics"));

        // Layout order:
        // 1. Gantt chart + step buttons at the top
        // 2. Process statistics table in the middle
        // 3. Overall statistics at the bottom
        add(chartPanel, BorderLayout.NORTH);
        add(processStatsScrollPane, BorderLayout.CENTER);
        add(new JScrollPane(statsArea), BorderLayout.SOUTH);
    }

    private void connectEvents() {
        nextStepButton.addActionListener(e -> showNextStep());
        restartStepsButton.addActionListener(e -> restartSteps());
    }

    public void showResult(ScheduleResult result) {
        currentResult = result;
        resultTableModel.setRowCount(0);

        for (ProcessResult processResult : result.getProcessResults()) {
            resultTableModel.addRow(new Object[]{
                    processResult.getPid(),
                    processResult.getArrivalTime(),
                    processResult.getBurstTime(),
                    processResult.getPriority(),
                    processResult.getCompletionTime(),
                    processResult.getTurnaroundTime(),
                    processResult.getWaitingTime(),
                    processResult.getResponseTime()
            });
        }

        // "Run All" should show the complete Gantt chart immediately.
        // The "Next Step" button can then restart from step 1 and reveal one segment per click.
        visibleSegmentCount = result.getGanttSegments().size();
        updateVisibleGanttSegments();

        statsArea.setText(String.format(
                "Algorithm: %s%nAverage Waiting Time: %.2f%nAverage Turnaround Time: %.2f%nAverage Response Time: %.2f",
                result.getAlgorithmName(),
                result.getAverageWaitingTime(),
                result.getAverageTurnaroundTime(),
                result.getAverageResponseTime()
        ));
    }

    private void showNextStep() {
        if (currentResult == null) {
            return;
        }

        int totalSegments = currentResult.getGanttSegments().size();
        if (totalSegments == 0) {
            return;
        }

        // If the full chart is currently displayed, start the step view from step 1.
        // Otherwise, reveal one more Gantt segment.
        if (visibleSegmentCount >= totalSegments) {
            visibleSegmentCount = 1;
        } else {
            visibleSegmentCount++;
        }

        updateVisibleGanttSegments();
    }

    private void restartSteps() {
        if (currentResult == null) {
            return;
        }

        if (currentResult.getGanttSegments().isEmpty()) {
            visibleSegmentCount = 0;
        } else {
            visibleSegmentCount = 1;
        }
        updateVisibleGanttSegments();
    }

    private void updateVisibleGanttSegments() {
        if (currentResult == null) {
            ganttChartPanel.clear();
            updateStepControls();
            return;
        }

        List<GanttSegment> allSegments = currentResult.getGanttSegments();
        List<GanttSegment> visibleSegments = allSegments.subList(0, visibleSegmentCount);
        ganttChartPanel.setSegments(visibleSegments);
        updateStepControls();
    }

    private void updateStepControls() {
        int totalSegments = 0;
        if (currentResult != null) {
            totalSegments = currentResult.getGanttSegments().size();
        }

        stepLabel.setText("Step: " + visibleSegmentCount + " / " + totalSegments);
        nextStepButton.setEnabled(currentResult != null && totalSegments > 0);
        restartStepsButton.setEnabled(currentResult != null && totalSegments > 0);
    }

    public void clear() {
        currentResult = null;
        visibleSegmentCount = 0;
        resultTableModel.setRowCount(0);
        ganttChartPanel.clear();
        statsArea.setText("");
        updateStepControls();
    }
}
