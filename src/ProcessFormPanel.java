import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Input side of the GUI.
 * It reads user input and displays the process list, but it does not run algorithms.
 */
public class ProcessFormPanel extends JPanel {
    private final JTextField arrivalField = new JTextField();
    private final JTextField burstField = new JTextField();
    private final JTextField priorityField = new JTextField("0");
    private final JTextField quantumField = new JTextField("2");
    private final JComboBox<Scheduler> algorithmCombo;

    private final JButton addButton = new JButton("Add Process");
    private final JButton runButton = new JButton("Run All");
    private final JButton resetButton = new JButton("Reset");

    private final DefaultTableModel processTableModel = new DefaultTableModel(
            new Object[]{"PID", "AT", "BT", "Pri"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ProcessFormPanel(List<Scheduler> schedulers) {
        super(new BorderLayout(5, 10));
        algorithmCombo = new JComboBox<Scheduler>(schedulers.toArray(new Scheduler[0]));
        buildLayout();
        updateQuantumEnabledState();

        algorithmCombo.addActionListener(e -> updateQuantumEnabledState());
    }

    private void buildLayout() {
        setPreferredSize(new Dimension(360, 0));
        setBorder(BorderFactory.createTitledBorder(
                null,
                "Processes",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets.set(4, 4, 4, 4);

        addLabeledField(fieldsPanel, gbc, 0, "Arrival Time:", arrivalField);
        addLabeledField(fieldsPanel, gbc, 1, "Burst Time:", burstField);
        addLabeledField(fieldsPanel, gbc, 2, "Priority:", priorityField);
        addLabeledField(fieldsPanel, gbc, 3, "Quantum:", quantumField);
        addLabeledField(fieldsPanel, gbc, 4, "Algorithm:", algorithmCombo);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 6, 6));
        buttonsPanel.add(addButton);
        buttonsPanel.add(runButton);
        buttonsPanel.add(resetButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 10));
        topPanel.add(fieldsPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        JTable processTable = new JTable(processTableModel);
        processTable.setFillsViewportHeight(true);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(processTable), BorderLayout.CENTER);
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    public ProcessInput readProcessInput(int nextPid) {
        int arrival = parseInteger(arrivalField.getText(), "Arrival time");
        int burst = parseInteger(burstField.getText(), "Burst time");
        int priority = parseInteger(priorityField.getText(), "Priority");
        return new ProcessInput(nextPid, arrival, burst, priority);
    }

    public int readQuantum() {
        return parseInteger(quantumField.getText(), "Quantum");
    }

    private int parseInteger(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be an integer.");
        }
    }

    public Scheduler getSelectedScheduler() {
        return (Scheduler) algorithmCombo.getSelectedItem();
    }

    public JButton getAddButton() {
        return addButton;
    }

    public JButton getRunButton() {
        return runButton;
    }

    public JButton getResetButton() {
        return resetButton;
    }

    public void addProcessRow(ProcessInput input) {
        processTableModel.addRow(new Object[]{
                input.getPid(),
                input.getArrivalTime(),
                input.getBurstTime(),
                input.getPriority()
        });
    }

    public void clearProcessForm() {
        arrivalField.setText("");
        burstField.setText("");
        arrivalField.requestFocusInWindow();
    }

    public void clearProcessTable() {
        processTableModel.setRowCount(0);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void updateQuantumEnabledState() {
        Scheduler selected = getSelectedScheduler();
        boolean enabled = selected != null && selected.requiresQuantum();
        quantumField.setEnabled(enabled);
    }
}
