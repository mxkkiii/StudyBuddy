package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** A simple vertical bar chart (hours per subject). */
public class BarChart extends JComponent {
    private Map<String, Double> data = new LinkedHashMap<>();
    private String emptyText = "No data to show yet.";

    public BarChart() {
        setPreferredSize(new Dimension(400, 260));
        setOpaque(false);
    }

    public void setData(Map<String, Double> data, String emptyText) {
        this.data = new LinkedHashMap<>(data);
        this.emptyText = emptyText;
        repaint();
    }

    public Map<String, Double> getData() { return data; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int left = 44, right = 12, top = 16, bottom = 40;
        int w = getWidth() - left - right, h = getHeight() - top - bottom;
        double max = 0;
        for (double v : data.values()) max = Math.max(max, v);
        if (data.isEmpty() || max <= 0) {
            g2.setFont(Theme.font(13));
            g2.setColor(Theme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyText, (getWidth() - fm.stringWidth(emptyText)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }
        double top1 = niceMax(max);
        g2.setFont(Theme.font(11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + h - (int) Math.round(h * i / 4.0);
            g2.setColor(Theme.alpha(Theme.BORDER, i == 0 ? 255 : 160));
            g2.drawLine(left, y, left + w, y);
            g2.setColor(Theme.TEXT_SECONDARY);
            String label = trim(top1 * i / 4.0);
            g2.drawString(label, left - 8 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }
        int n = data.size(), slot = w / n, barW = Math.min(56, (int) (slot * 0.55)), i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int bh = (int) Math.round(h * e.getValue() / top1);
            int x = left + i * slot + (slot - barW) / 2, y = top + h - bh;
            if (bh > 0) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(x, y, barW, bh, 8, 8);
                g2.fillRect(x, y + Math.min(bh, 8) / 2, barW, bh - Math.min(bh, 8) / 2);
            }
            String value = trim(e.getValue()) + "h";
            g2.setColor(Theme.TEXT);
            g2.drawString(value, x + (barW - fm.stringWidth(value)) / 2, y - 6);
            g2.setColor(Theme.TEXT_SECONDARY);
            String name = ellipsize(e.getKey(), fm, slot - 8);
            g2.drawString(name, left + i * slot + (slot - fm.stringWidth(name)) / 2, top + h + 22);
            i++;
        }
        g2.dispose();
    }

    private static double niceMax(double max) {
        double[] steps = {1, 2, 4, 5, 8, 10, 20, 40, 50, 100, 200, 500};
        for (double s : steps) if (max <= s) return s;
        return Math.ceil(max / 100) * 100;
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    private static String ellipsize(String s, FontMetrics fm, int width) {
        if (fm.stringWidth(s) <= width) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > width) s = s.substring(0, s.length() - 1);
        return s + "…";
    }
}
