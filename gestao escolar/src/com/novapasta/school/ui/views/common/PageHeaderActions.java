package com.novapasta.school.ui.views.common;

import javax.swing.*;
import java.awt.*;

/**
 * Helper para obter o painel de ações criado por {@link PageHeader}.
 *
 * <p>Centraliza a forma de localizar o componente pelo {@code name}.</p>
 */
public final class PageHeaderActions {
  private PageHeaderActions() {}

  public static JPanel get(JPanel header) {
    Component found = findByName(header, "pageHeaderActions");
    if (found instanceof JPanel p) return p;
    throw new IllegalStateException("PageHeader actions panel not found.");
  }

  private static Component findByName(Container root, String name) {
    if (root == null || name == null) return null;
    for (Component c : root.getComponents()) {
      if (name.equals(c.getName())) return c;
      if (c instanceof Container child) {
        Component hit = findByName(child, name);
        if (hit != null) return hit;
      }
    }
    return null;
  }
}
