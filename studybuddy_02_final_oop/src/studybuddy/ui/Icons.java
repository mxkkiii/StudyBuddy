package studybuddy.ui;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

/** Simple line icons drawn with Java2D (24 x 24 design grid), so no image files are needed. */
public final class Icons {
    private Icons() { }

    public enum Kind {
        LOGO, DASHBOARD, SUBJECTS, TASKS, SCHEDULE, SESSIONS, REPORTS, SIMULATOR, SETTINGS, BELL, PLUS, EDIT, TRASH,
        SEARCH, CHECK, FLAG, WARNING, CLOCK, ARROW_LEFT, ARROW_RIGHT, FOLDER, DOWNLOAD, PLAY, REFRESH, CLOSE, SAVE
    }

    public static Icon get(Kind kind, int size, Color color) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = Theme.smooth(g);
                paint(g2, kind, x, y, size, color);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    public static void paint(Graphics2D g, Kind kind, float x, float y, float size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        float k = size / 24f;
        g2.scale(k, k);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case LOGO:
                g2.fill(new RoundRectangle2D.Float(1, 1, 22, 22, 7, 7));
                g2.setColor(Theme.BG);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(poly(false, 7, 12.5f, 10.5f, 16, 17, 8));
                break;
            case DASHBOARD:
                g2.draw(new RoundRectangle2D.Float(3, 3, 7, 7, 2, 2)); g2.draw(new RoundRectangle2D.Float(14, 3, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(3, 14, 7, 7, 2, 2)); g2.draw(new RoundRectangle2D.Float(14, 14, 7, 7, 2, 2));
                break;
            case SUBJECTS:
                g2.draw(new RoundRectangle2D.Float(5, 3, 14, 18, 3, 3)); g2.draw(new Line2D.Float(9, 3, 9, 21));
                g2.draw(new Line2D.Float(12.5f, 8, 16, 8)); g2.draw(new Line2D.Float(12.5f, 12, 16, 12));
                break;
            case TASKS:
                g2.draw(new RoundRectangle2D.Float(4, 4, 16, 16, 4, 4)); g2.draw(poly(false, 8.5f, 12, 11, 14.5f, 15.5f, 9.5f));
                break;
            case SCHEDULE:
                g2.draw(new RoundRectangle2D.Float(3, 5, 18, 16, 3, 3)); g2.draw(new Line2D.Float(3, 10, 21, 10));
                g2.draw(new Line2D.Float(8, 3, 8, 7)); g2.draw(new Line2D.Float(16, 3, 16, 7));
                break;
            case SESSIONS: case CLOCK:
                g2.draw(new Ellipse2D.Float(3, 3, 18, 18)); g2.draw(poly(false, 12, 7, 12, 12, 15.5f, 14));
                break;
            case REPORTS:
                g2.draw(new Line2D.Float(6, 20, 6, 12)); g2.draw(new Line2D.Float(12, 20, 12, 5)); g2.draw(new Line2D.Float(18, 20, 18, 9));
                break;
            case SIMULATOR:
                g2.draw(new Ellipse2D.Float(3.5f, 3.5f, 5, 5)); g2.draw(new Ellipse2D.Float(3.5f, 15.5f, 5, 5)); g2.draw(new Ellipse2D.Float(15.5f, 5.5f, 5, 5));
                g2.draw(new Line2D.Float(6, 8.5f, 6, 15.5f));
                Path2D branch = new Path2D.Float(); branch.moveTo(18, 10.5f); branch.curveTo(18, 15, 6, 12.5f, 6, 15.5f); g2.draw(branch);
                break;
            case SETTINGS:
                g2.draw(new Line2D.Float(4, 6, 20, 6)); g2.draw(new Line2D.Float(4, 12, 20, 12)); g2.draw(new Line2D.Float(4, 18, 20, 18));
                g2.setColor(Theme.SIDEBAR); g2.fill(new Ellipse2D.Float(13, 3.5f, 5, 5)); g2.fill(new Ellipse2D.Float(6, 9.5f, 5, 5)); g2.fill(new Ellipse2D.Float(14, 15.5f, 5, 5));
                g2.setColor(color);
                g2.draw(new Ellipse2D.Float(13, 3.5f, 5, 5)); g2.draw(new Ellipse2D.Float(6, 9.5f, 5, 5)); g2.draw(new Ellipse2D.Float(14, 15.5f, 5, 5));
                break;
            case BELL:
                Path2D bell = new Path2D.Float(); bell.moveTo(5.5f, 17); bell.lineTo(6.5f, 15.5f);
                bell.curveTo(7.5f, 14, 7.5f, 12.5f, 7.5f, 10.5f); bell.curveTo(7.5f, 7.5f, 9.5f, 5.5f, 12, 5.5f);
                bell.curveTo(14.5f, 5.5f, 16.5f, 7.5f, 16.5f, 10.5f); bell.curveTo(16.5f, 12.5f, 16.5f, 14, 17.5f, 15.5f);
                bell.lineTo(18.5f, 17); bell.closePath(); g2.draw(bell);
                g2.draw(new Line2D.Float(12, 3, 12, 5.5f)); g2.draw(new Arc2D.Float(9.5f, 17.5f, 5, 4, 180, 180, Arc2D.OPEN));
                break;
            case PLUS:
                g2.draw(new Line2D.Float(12, 5, 12, 19)); g2.draw(new Line2D.Float(5, 12, 19, 12));
                break;
            case EDIT:
                g2.draw(poly(true, 4, 20, 5, 15, 16, 4, 20, 8, 9, 19)); g2.draw(new Line2D.Float(14, 6, 18, 10));
                break;
            case TRASH:
                g2.draw(new Line2D.Float(4, 7, 20, 7)); g2.draw(new RoundRectangle2D.Float(6, 7, 12, 14, 3, 3)); g2.draw(poly(false, 9, 7, 9, 4, 15, 4, 15, 7));
                g2.draw(new Line2D.Float(10, 11, 10, 17)); g2.draw(new Line2D.Float(14, 11, 14, 17));
                break;
            case SEARCH:
                g2.draw(new Ellipse2D.Float(4, 4, 11, 11)); g2.draw(new Line2D.Float(13, 13, 20, 20));
                break;
            case CHECK:
                g2.draw(poly(false, 5, 12.5f, 10, 17.5f, 19, 7));
                break;
            case FLAG:
                g2.draw(new Line2D.Float(6, 3, 6, 21)); g2.draw(poly(true, 6, 4, 18, 4, 15, 8, 18, 12, 6, 12));
                break;
            case WARNING:
                g2.draw(poly(true, 12, 3.5f, 21.5f, 20, 2.5f, 20)); g2.draw(new Line2D.Float(12, 9.5f, 12, 14)); g2.fill(new Ellipse2D.Float(11.1f, 16, 1.8f, 1.8f));
                break;
            case ARROW_LEFT:
                g2.draw(poly(false, 15, 5, 8, 12, 15, 19));
                break;
            case ARROW_RIGHT:
                g2.draw(poly(false, 9, 5, 16, 12, 9, 19));
                break;
            case FOLDER:
                g2.draw(poly(true, 3, 6.5f, 9.5f, 6.5f, 11.5f, 9, 21, 9, 21, 19, 3, 19));
                break;
            case DOWNLOAD:
                g2.draw(new Line2D.Float(12, 4, 12, 15)); g2.draw(poly(false, 7, 10.5f, 12, 15.5f, 17, 10.5f)); g2.draw(new Line2D.Float(5, 20, 19, 20));
                break;
            case PLAY:
                g2.fill(poly(true, 7, 4.5f, 19, 12, 7, 19.5f));
                break;
            case REFRESH:
                g2.draw(new Arc2D.Float(4.5f, 4.5f, 15, 15, 50, 270, Arc2D.OPEN)); g2.draw(poly(false, 17.5f, 3.5f, 18.5f, 7.5f, 14.5f, 8.5f));
                break;
            case CLOSE:
                g2.draw(new Line2D.Float(6, 6, 18, 18)); g2.draw(new Line2D.Float(18, 6, 6, 18));
                break;
            case SAVE:
                g2.draw(poly(true, 5, 4, 16, 4, 20, 8, 20, 20, 5, 20)); g2.draw(poly(false, 8, 4, 8, 9, 15, 9, 15, 4)); g2.draw(poly(false, 8, 20, 8, 14, 16, 14, 16, 20));
                break;
            default:
                break;
        }
        g2.dispose();
    }

    /** A polyline / polygon through the given x,y pairs. */
    private static Path2D poly(boolean closed, float... xy) {
        Path2D p = new Path2D.Float();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        if (closed) p.closePath();
        return p;
    }
}
