import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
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
            Color.decode("#A2D2FF"),
            Color.decode("#CAFFBF"),
            Color.decode("#FFADAD"),
            Color.decode("#FFD6A5"),
            Color.decode("#FDFFB6"),
            Color.decode("#BDB2FF"),
            Color.decode("#FFC6FF"),
            Color.decode("#9BF6FF")
    };

    private final Map<Integer, Color> processColors = new HashMap<Integer, Color>();
    private List<GanttSegment> segments = new ArrayList<GanttSegment>();

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 240));
    }

    public void setSegments(List<GanttSegment> segments) {
        this.segments = new ArrayList<GanttSegment>(segments);
        ensureColorsForSegments();
        updatePreferredWidth();
        revalidate();
        repaint();
    }

    public void clear() {
        segments.clear();
        processColors.clear();
        updatePreferredWidth();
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

    private void updatePreferredWidth() {
        int totalDuration = 0;
        for (GanttSegment segment : segments) {
            totalDuration += Math.max(1, segment.getDuration());
        }
        int width = Math.max(800, 80 + totalDuration * 35);
        setPreferredSize(new Dimension(width, 240));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Gantt Chart", 20, 25);

            if (segments.isEmpty()) {
                g2.drawString("Run an algorithm to display the chart.", 20, 60);
                return;
            }

            int x = 30;
            int y = 65;
            int height = 55;
            int pixelsPerTimeUnit = 35;

            for (GanttSegment segment : segments) {
                int width = Math.max(45, segment.getDuration() * pixelsPerTimeUnit);

                g2.setColor(colorFor(segment));
                g2.fillRoundRect(x, y, width, height, 12, 12);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(x, y, width, height, 12, 12);

                drawCenteredText(g2, segment.getLabel(), x, y, width, height);

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(String.valueOf(segment.getStartTime()), x, y + height + 22);

                x += width;
            }

            GanttSegment last = segments.get(segments.size() - 1);
            g2.drawString(String.valueOf(last.getEndTime()), x, y + height + 22);
        } finally {
            g2.dispose();
        }
    }

    private Color colorFor(GanttSegment segment) {
        if (segment.getProcessId() == GanttSegment.IDLE_PROCESS_ID) {
            return Color.LIGHT_GRAY;
        }
        Color color = processColors.get(segment.getProcessId());
        return color == null ? Color.GRAY : color;
    }

    private void drawCenteredText(Graphics2D g2, String text, int x, int y, int width, int height) {
        FontMetrics metrics = g2.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(text)) / 2;
        int textY = y + ((height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.setColor(Color.BLACK);
        g2.drawString(text, textX, textY);
    }
}
