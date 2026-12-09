package mlstore.gui;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Panel yang lebarnya mengikuti viewport scroll pane, sehingga hanya bergulir ke bawah. */
final class PanelGulir extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;

    /** @param layout layout isi panel (boleh {@code null} lalu diatur belakangan) */
    PanelGulir(LayoutManager layout) {
        super(layout);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientation, int direction) {
        return Math.max(60, area.height - 40);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
