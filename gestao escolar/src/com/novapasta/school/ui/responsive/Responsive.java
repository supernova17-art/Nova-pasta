package com.novapasta.school.ui.responsive;

/**
 * Contrato para views/componentes que reagem a mudanças de {@link Breakpoint}.
 *
 * <p>Usado para ajustar layout conforme a janela.</p>
 */
public interface Responsive {
  void onBreakpoint(Breakpoint breakpoint);
}
