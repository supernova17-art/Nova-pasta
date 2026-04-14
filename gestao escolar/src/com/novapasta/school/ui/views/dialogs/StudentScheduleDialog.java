package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.service.schedule.StudentScheduleRow;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Diálogo para visualizar o horário do aluno (tabela de sessões por curso). */
public final class StudentScheduleDialog extends JDialog {
  private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");
  private static final int SLOT_MINUTES = 30;
  private static final int ROW_HEIGHT = 58;
  private static final Dimension CELL_GAP = new Dimension(10, 10);

  public StudentScheduleDialog(Window owner, SchoolService service, Student student) {
    super(owner, "Calendario de aulas", ModalityType.APPLICATION_MODAL);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JLabel title = new JLabel("Calendario de aulas");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
    JLabel sub = new JLabel(student.fullName() + "  •  ID: " + student.id());
    sub.setForeground(Palette.textMuted());

    JPanel head = new JPanel();
    head.setOpaque(false);
    head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
    head.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
    head.add(title);
    head.add(Box.createVerticalStrut(4));
    head.add(sub);

    List<StudentScheduleRow> rows = service.buildStudentSchedule(student.id());

    JComponent body;
    if (rows.isEmpty()) {
      JLabel empty = new JLabel("Sem aulas no momento (sem matriculas ativas).");
      empty.setForeground(Palette.textMuted());
      empty.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
      body = empty;
    } else {
      JTable table = new JTable(new ScheduleTableModel(rows));
      // Grade com blocos de 30 minutos (parecido com horário escolar "normal").
      table.setRowHeight(ROW_HEIGHT);
      table.setFillsViewportHeight(true);
      // Mantem colunas "confortaveis" e permite scroll horizontal quando necessario.
      table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
      table.setCellSelectionEnabled(false);
      table.setRowSelectionAllowed(false);
      table.setColumnSelectionAllowed(false);
      table.setShowGrid(false);
      table.setIntercellSpacing(CELL_GAP);
      table.setRowMargin(CELL_GAP.height);
      table.setGridColor(Palette.border());
      table.setBackground(Palette.surface2());
      table.setDefaultRenderer(Object.class, new ScheduleCellRenderer());
      table.getTableHeader().setReorderingAllowed(false);
      table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
      table.getTableHeader().setPreferredSize(new Dimension(10, 48));
      try {
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        for (int i = 1; i <= 5; i++) {
          table.getColumnModel().getColumn(i).setPreferredWidth(240);
        }
      } catch (Exception ignored) {
      }

      JScrollPane scroll = new JScrollPane(table);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getVerticalScrollBar().setUnitIncrement(18);
      scroll.getHorizontalScrollBar().setUnitIncrement(18);

      RoundedPanel surface = new RoundedPanel(18, Palette.surface2(), Palette.border());
      surface.setLayout(new BorderLayout());
      surface.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
      surface.add(scroll, BorderLayout.CENTER);
      body = surface;
    }

    JButton close = new ModernButton("Fechar", ModernButton.Variant.GHOST);
    close.addActionListener(e -> dispose());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actions.setOpaque(false);
    actions.add(close);

    JPanel content = new JPanel(new BorderLayout());
    content.setOpaque(false);
    content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    content.add(head, BorderLayout.NORTH);
    content.add(body, BorderLayout.CENTER);
    content.add(actions, BorderLayout.SOUTH);

    RoundedPanel card = new RoundedPanel(22, Palette.surface(), Palette.border());
    card.setLayout(new BorderLayout());
    card.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    card.add(content, BorderLayout.CENTER);

    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Palette.appBackground());
    root.add(card);
    setContentPane(root);

    // Janela maior para o calendário ficar legível (colunas e blocos com texto).
    setMinimumSize(new Dimension(1260, 820));
    setSize(1460, 940);
    setLocationRelativeTo(owner);
  }

  private static final class ScheduleTableModel extends AbstractTableModel {
    private static final DayOfWeek[] DAYS = {
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    };
    // Cabeçalho (barra de cima) com os dias da semana.
    // Usamos nomes ASCII para evitar problemas de encoding em alguns ambientes/IDEs.
    private static final String[] COLS = {
      "Horas", "Segunda-feira", "Terca-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira"
    };

    private final List<LocalTime> times;
    private final Map<DayOfWeek, Map<LocalTime, Cell>> grid;

    private ScheduleTableModel(List<StudentScheduleRow> rows) {
      this.times = buildTimes();
      this.grid = buildGrid(rows, times);
    }

    private static boolean isWeekday(DayOfWeek d) {
      return d != null
          && d.getValue() >= DayOfWeek.MONDAY.getValue()
          && d.getValue() <= DayOfWeek.FRIDAY.getValue();
    }

    private static List<LocalTime> buildTimes() {
      List<LocalTime> t = new ArrayList<>();
      // Linhas do horário: blocos de 30 minutos (08:00–20:00).
      // Ex.: 08:00–08:30, 08:30–09:00, ... , 19:30–20:00
      LocalTime start = LocalTime.of(8, 0);
      LocalTime end = LocalTime.of(20, 0);
      for (LocalTime cur = start; cur.isBefore(end); cur = cur.plusMinutes(SLOT_MINUTES)) {
        t.add(cur);
      }
      return t;
    }

    private static Map<DayOfWeek, Map<LocalTime, Cell>> buildGrid(
        List<StudentScheduleRow> rows, List<LocalTime> times) {
      Map<DayOfWeek, Map<LocalTime, Cell>> g = new EnumMap<>(DayOfWeek.class);
      for (DayOfWeek d : DAYS) {
        Map<LocalTime, Cell> perTime = new java.util.HashMap<>();
        for (LocalTime t : times) perTime.put(t, Cell.empty());
        g.put(d, perTime);
      }

      if (rows == null || rows.isEmpty()) return g;

      // Para cada sessão, marca as linhas do intervalo [start, end).
      for (StudentScheduleRow r : rows) {
        if (!isWeekday(r.day())) continue;
        if (r.start() == null || r.end() == null) continue;
        if (!r.end().isAfter(r.start())) continue;

        Color base = colorForCourse(r.courseId());
        for (LocalTime slot : times) {
          LocalTime slotEnd = slot.plusMinutes(SLOT_MINUTES);
          boolean intersects = r.start().isBefore(slotEnd) && r.end().isAfter(slot);
          if (!intersects) continue;

          boolean isStartCell = slot.equals(r.start());
          Cell existing = g.get(r.day()).getOrDefault(slot, Cell.empty());
          Cell cell = merge(existing, r, base, isStartCell);
          g.get(r.day()).put(slot, cell);
        }
      }

      return g;
    }

    private static Cell merge(Cell existing, StudentScheduleRow r, Color base, boolean isStartCell) {
      // Se houver sobreposição (raro), empilha textos no mesmo slot.
      String courseName = r.courseName() == null ? "" : r.courseName();
      String courseHtml = "<b>" + toHtmlMultiline(wrapLines(courseName, 22, 3)) + "</b>";
      String timeHtml =
          "<font color='#6b7280'>"
              + HHMM.format(r.start())
              + "–"
              + HHMM.format(r.end())
              + "</font>";

      String label = isStartCell ? (courseHtml + "<br>" + timeHtml) : courseHtml;
      String tooltip = toTooltipHtml(List.of(courseName, HHMM.format(r.start()) + "–" + HHMM.format(r.end())));

      if (!existing.filled) {
        return Cell.filled(label, tooltip, base);
      }

      // Já existe algo: manter preenchido e acrescentar info (sempre visível).
      String nextText = existing.html;
      if (nextText == null || nextText.isBlank()) nextText = label;
      else nextText = nextText + "<br><br>" + label;

      String nextTip = existing.tooltip;
      if (nextTip == null || nextTip.isBlank()) nextTip = tooltip;
      else nextTip = "<html>" + unwrapTooltip(nextTip) + "<br><br>" + unwrapTooltip(tooltip) + "</html>";

      return Cell.filled(nextText, nextTip, existing.background != null ? existing.background : base);
    }

    @Override
    public int getRowCount() {
      return times.size();
    }

    @Override
    public int getColumnCount() {
      return COLS.length;
    }

    @Override
    public String getColumnName(int column) {
      return COLS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
      LocalTime t = times.get(rowIndex);
      if (columnIndex == 0) {
        // Coluna da hora mostra intervalo (ex.: 09:00–09:30).
        return HHMM.format(t) + " - " + HHMM.format(t.plusMinutes(SLOT_MINUTES));
      }

      DayOfWeek day = DAYS[columnIndex - 1];
      return grid.getOrDefault(day, Map.of()).getOrDefault(t, Cell.empty());
    }
  }

  private static final class ScheduleCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(
        JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
      super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
      setOpaque(true);
      setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

      if (column == 0) {
        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);
        setForeground(Palette.textMuted());
        setBackground(Palette.surface2());
        setFont(getFont().deriveFont(Font.BOLD));
        setText(value == null ? "" : value.toString());
        return this;
      }

      Cell cell = value instanceof Cell c ? c : Cell.empty();
      boolean filled = cell.filled;
      setHorizontalAlignment(filled ? SwingConstants.LEFT : SwingConstants.CENTER);
      setVerticalAlignment(filled ? SwingConstants.TOP : SwingConstants.CENTER);
      setForeground(Palette.textStrong());
      setFont(getFont().deriveFont(Font.PLAIN));
      setBackground(filled ? withAlpha(cell.background, 78) : Palette.surface());
      setText(cell.toHtml());
      setToolTipText(cell.tooltip == null || cell.tooltip.isBlank() ? null : cell.tooltip);
      return this;
    }
  }

  private static final class HeaderRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(
        JTable table,
        Object value,
        boolean isSelected,
        boolean hasFocus,
        int row,
        int column) {
      super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
      setHorizontalAlignment(SwingConstants.CENTER);
      setVerticalAlignment(SwingConstants.CENTER);
      setOpaque(true);
      setBackground(new Color(17, 24, 39));
      setForeground(Color.WHITE);
      setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
      setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
      return this;
    }
  }

  private static final class Cell {
    private static final Cell EMPTY = new Cell(false, "", null, null);

    final boolean filled;
    final String html; // HTML fragment (sem <html> quando vazio)
    final String tooltip; // Tooltip (HTML)
    final Color background;

    private Cell(boolean filled, String html, String tooltip, Color background) {
      this.filled = filled;
      this.html = html == null ? "" : html;
      this.tooltip = tooltip;
      this.background = background;
    }

    static Cell empty() {
      return EMPTY;
    }

    static Cell filled(String htmlFragment, String tooltip, Color background) {
      return new Cell(true, htmlFragment, tooltip, background);
    }

    String toHtml() {
      if (html == null || html.isBlank()) return "";
      // Força alguma largura interna para o texto não ficar colado nas bordas.
      return "<html><div>" + html + "</div></html>";
    }
  }

  private static List<String> wrapLines(String s, int maxLen, int maxLines) {
    if (s == null) return List.of();
    String text = s.trim();
    if (text.isEmpty()) return List.of();

    List<String> words = List.of(text.split("\\s+"));
    List<String> lines = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    for (String w : words) {
      if (cur.length() == 0) {
        cur.append(w);
        continue;
      }
      if (cur.length() + 1 + w.length() <= maxLen) {
        cur.append(' ').append(w);
      } else {
        lines.add(cur.toString());
        cur.setLength(0);
        cur.append(w);
        if (lines.size() >= maxLines - 1) break;
      }
    }
    if (cur.length() > 0 && lines.size() < maxLines) lines.add(cur.toString());

    // Se sobrou muito texto, adiciona "…" na última linha.
    String joined = String.join(" ", words);
    String shown = String.join(" ", lines);
    if (shown.length() < joined.length() && !lines.isEmpty()) {
      String last = lines.get(lines.size() - 1);
      if (last.length() >= 1) last = last.substring(0, Math.max(0, last.length() - 1)) + "…";
      lines.set(lines.size() - 1, last);
    }

    return lines;
  }

  private static String toHtmlMultiline(List<String> lines) {
    if (lines == null || lines.isEmpty()) return "";
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < lines.size(); i++) {
      if (i > 0) sb.append("<br>");
      sb.append(escapeHtml(lines.get(i)));
    }
    return sb.toString();
  }

  private static String toTooltipHtml(List<String> lines) {
    if (lines == null || lines.isEmpty()) return null;
    return "<html>" + toHtmlMultiline(lines) + "</html>";
  }

  private static String unwrapTooltip(String html) {
    if (html == null) return "";
    String s = html.trim();
    if (s.startsWith("<html>") && s.endsWith("</html>") && s.length() >= 13) {
      return s.substring(6, s.length() - 7);
    }
    return escapeHtml(s);
  }

  private static String escapeHtml(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private static Color withAlpha(Color c, int alpha) {
    if (c == null) return new Color(0, 0, 0, 0);
    int a = Math.max(0, Math.min(255, alpha));
    return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
  }

  private static Color colorForCourse(String courseId) {
    // Paleta suave para "blocos" do horário (cor estável por curso).
    Color[] palette = {
      new Color(59, 130, 246), // azul
      new Color(16, 185, 129), // verde
      new Color(236, 72, 153), // rosa
      new Color(251, 146, 60), // laranja
      new Color(139, 92, 246), // roxo
      new Color(20, 184, 166), // teal
      new Color(244, 63, 94) // vermelho
    };
    int h = courseId == null ? 0 : courseId.hashCode();
    int idx = Math.floorMod(h, palette.length);
    return palette[idx];
  }
}
