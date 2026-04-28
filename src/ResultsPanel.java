import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;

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

    public ResultsPanel() {
        super(new BorderLayout(8, 8));
        buildLayout();
    }

    private void buildLayout() {
        JTable resultTable = new JTable(resultTableModel);
        resultTable.setFillsViewportHeight(true);

        statsArea.setEditable(false);
        statsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        statsArea.setBorder(BorderFactory.createTitledBorder("Statistics"));

        add(new JScrollPane(resultTable), BorderLayout.NORTH);
        add(new JScrollPane(ganttChartPanel), BorderLayout.CENTER);
        add(new JScrollPane(statsArea), BorderLayout.SOUTH);
    }

    public void showResult(ScheduleResult result) {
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

        ganttChartPanel.setSegments(result.getGanttSegments());
        statsArea.setText(String.format(
                "Algorithm: %s%nAverage Waiting Time: %.2f%nAverage Turnaround Time: %.2f%nAverage Response Time: %.2f",
                result.getAlgorithmName(),
                result.getAverageWaitingTime(),
                result.getAverageTurnaroundTime(),
                result.getAverageResponseTime()
        ));
    }

    public void clear() {
        resultTableModel.setRowCount(0);
        ganttChartPanel.clear();
        statsArea.setText("");
    }
}
