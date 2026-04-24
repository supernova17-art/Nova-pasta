package school.ui.responsive;

/**
 * Breakpoints de responsividade baseados na largura da janela.
 *
 * <p>A {@link school.ui.AppFrame} recalcula e notifica componentes {@link Responsive}.</p>
 */
public enum Breakpoint {
  COMPACT,
  REGULAR;

  public static Breakpoint fromWidth(int width) {
    return width < 980 ? COMPACT : REGULAR;
  }
}

