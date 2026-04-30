import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws Gantt segments. It does not know which algorithm produced them.
 */
public class GanttChartPanel extends JPanel {
    private final Color[] colorPalette = {
            Color.decode("#A2D2FF"), // soft blue
            Color.decode("#CAFFBF"), // soft green
            Color.decode("#FFADAD"), // soft red
            Color.decode("#FFD6A5"), // soft orange
            Color.decode("#FDFFB6"), // soft yellow
            Color.decode("#BDB2FF"), // soft purple
            Color.decode("#FFC6FF"), // soft pink
            Color.decode("#9BF6FF"), // soft cyan
            Color.decode("#CDB4DB"), // lavender
            Color.decode("#BDE0FE"), // sky blue
            Color.decode("#A7C957"), // light olive
            Color.decode("#F4A261"), // warm orange
            Color.decode("#E5989B"), // rose
            Color.decode("#84DCC6"), // mint
            Color.decode("#C3F584"), // lime
            Color.decode("#DDBEA9"), // beige
            Color.decode("#FFCAD4"), // blush
            Color.decode("#D8E2DC"), // pale gray green
            Color.decode("#E2ECE9"), // pale mint gray
            Color.decode("#B5EAD7"), // aqua green
            Color.decode("#C7CEEA"), // periwinkle
            Color.decode("#FFDAC1"), // peach
            Color.decode("#E0BBE4"), // mauve
            Color.decode("#957DAD"), // soft violet
            Color.decode("#FEC8D8"), // candy pink
            Color.decode("#D291BC"), // dusty pink
            Color.decode("#FFDFD3"), // pale coral
            Color.decode("#A8E6CF"), // seafoam
            Color.decode("#DCEDC1"), // pale leaf
            Color.decode("#FFD3B6"), // apricot
            Color.decode("#FFAAA5"), // salmon
            Color.decode("#B8F2E6")  // turquoise
    };

    private final Map<Integer, Color> processColors = new HashMap<Integer, Color>();
    private List<GanttSegment> segments = new ArrayList<GanttSegment>();

    public GanttChartPanel() {
        setBackground(UIStyle.CARD_BACKGROUND);
        setPreferredSize(new Dimension(900, 260));
        setMinimumSize(new Dimension(420, 220));
    }

    public void setSegments(List<GanttSegment> segments) {
        this.segments = new ArrayList<GanttSegment>(segments);
        ensureColorsForSegments();
        updatePreferredSize();
        revalidate();
        repaint();
    }

    public void clear() {
        segments.clear();
        processColors.clear();
        updatePreferredSize();
        revalidate();
        repaint();
    }

    private void ensureColorsForSegments() {
        for (GanttSegment segment : segments) {
            int pid = segment.getProcessId();
            if (pid == GanttSegment.IDLE_PROCESS_ID) {
                continue;
            }
            if (!processColors.containsKey(pid)) {
                processColors.put(pid, colorPalette[processColors.size() % colorPalette.length]);
            }
        }
    }

    private void updatePreferredSize() {
        int totalDuration = 0;
        for (GanttSegment segment : segments) {
            totalDuration += Math.max(1, segment.getDuration());
        }

        int width = Math.max(900, 100 + totalDuration * pixelsPerTimeUnit());
        int height = Math.max(240, getHeight());
        setPreferredSize(new Dimension(width, height));
    }

    private int pixelsPerTimeUnit() {
        return 42;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            drawTitle(g2);

            if (segments.isEmpty()) {
                drawEmptyMessage(g2);
                return;
            }

            int x = 34;
            int chartTop = Math.max(80, getHeight() / 2 - 42);
            int segmentHeight = Math.max(58, Math.min(76, getHeight() / 4));

            for (GanttSegment segment : segments) {
                int width = Math.max(56, segment.getDuration() * pixelsPerTimeUnit());

                g2.setColor(colorFor(segment));
                g2.fillRoundRect(x, chartTop, width, segmentHeight, 18, 18);

                g2.setColor(Color.decode("#334155"));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(x, chartTop, width, segmentHeight, 18, 18);

                drawCenteredText(g2, segment.getLabel(), x, chartTop, width, segmentHeight);

                g2.setColor(UIStyle.MUTED_TEXT);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2.drawString(String.valueOf(segment.getStartTime()), x, chartTop + segmentHeight + 24);

                x += width;
            }

            GanttSegment last = segments.get(segments.size() - 1);
            g2.setColor(UIStyle.MUTED_TEXT);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g2.drawString(String.valueOf(last.getEndTime()), x, chartTop + segmentHeight + 24);
        } finally {
            g2.dispose();
        }
    }

    private void drawTitle(Graphics2D g2) {
        g2.setColor(UIStyle.TEXT);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 19));
        g2.drawString("Gantt Chart", 24, 30);

        g2.setColor(UIStyle.MUTED_TEXT);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g2.drawString("Scroll horizontally if the schedule is long.", 24, 52);
    }

    private void drawEmptyMessage(Graphics2D g2) {
        g2.setColor(UIStyle.MUTED_TEXT);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        g2.drawString("Run an algorithm to display the chart.", 24, 90);
    }

    private Color colorFor(GanttSegment segment) {
        if (segment.getProcessId() == GanttSegment.IDLE_PROCESS_ID) {
            return Color.decode("#CBD5E1");
        }
        Color color = processColors.get(segment.getProcessId());
        return color == null ? Color.decode("#94A3B8") : color;
    }

    private void drawCenteredText(Graphics2D g2, String text, int x, int y, int width, int height) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        FontMetrics metrics = g2.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(text)) / 2;
        int textY = y + ((height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.setColor(Color.decode("#0F172A"));
        g2.drawString(text, textX, textY);
    }
}
