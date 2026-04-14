package com.novapasta.school.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Grelha que distribui componentes em colunas conforme a largura disponível.
 *
 * <p>Usada no dashboard para cartões de estatísticas.</p>
 */
public final class ResponsiveGridPanel extends JPanel {
  private final int minTileWidth;
  private final GridLayout layout;

  public ResponsiveGridPanel(int minTileWidth, int hgap, int vgap) {
    this.minTileWidth = minTileWidth;
    this.layout = new GridLayout(0, 1, hgap, vgap);
    setLayout(layout);
    setOpaque(false);
    addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(ComponentEvent e) {
            updateColumns();
          }
        });
  }

  private void updateColumns() {
    int w = getWidth();
    if (w <= 0) return;
    int cols = Math.max(1, w / minTileWidth);
    if (layout.getColumns() != cols) {
      layout.setColumns(cols);
      revalidate();
      repaint();
    }
  }
}
