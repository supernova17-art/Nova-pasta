package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.service.report.StudentReport;
import com.novapasta.school.service.report.StudentReportRow;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Diálogo para mostrar métricas agregadas do aluno (médias e totais). */
public final class StudentMetricDialog extends JDialog {
  public enum Metric {
    AVERAGE,
    WEIGHTED_AVERAGE,
    PASSED,
    FAILED,
    GRADED,
    ALL_DISCIPLINES
  }

  private static final DateTimeFormatter DF =
      DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());

  public StudentMetricDialog(Window owner, StudentReport report, Metric metric) {
    super(owner, title(metric), ModalityType.APPLICATION_MODAL);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JLabel headline = new JLabel(title(metric));
    headline.setFont(headline.getFont().deriveFont(Font.BOLD, 16f));
    JLabel sub = new JLabel(subtitle(report, metric));
    sub.setForeground(Palette.textMuted());

    JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.add(headline);
    header.add(Box.createVerticalStrut(4));
    header.add(sub);

    JTable table = new JTable(modelFor(report, metric));
    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    table.setAutoCreateRowSorter(true);
    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createEmptyBorder());

    RoundedPanel surface = new RoundedPanel(18, Palette.surface(), Palette.border());
    surface.setLayout(new BorderLayout(0, 12));
    surface.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    surface.add(header, BorderLayout.NORTH);
    surface.add(scroll, BorderLayout.CENTER);

    JButton close = new ModernButton("Fechar", ModernButton.Variant.GHOST);
    close.addActionListener(e -> dispose());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actions.setOpaque(false);
    actions.add(close);

    JPanel main = new JPanel(new BorderLayout());
    main.setBackground(Palette.appBackground());
    main.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    main.add(surface, BorderLayout.CENTER);
    main.add(actions, BorderLayout.SOUTH);

    setContentPane(main);
    setSize(860, 560);
    setLocationRelativeTo(owner);
  }

  private static String title(Metric metric) {
    return switch (metric) {
      case AVERAGE -> "Media (Detalhe)";
      case WEIGHTED_AVERAGE -> "Media Ponderada (Detalhe)";
      case PASSED -> "Aprovacoes (Detalhe)";
      case FAILED -> "Reprovacoes (Detalhe)";
      case GRADED -> "Notas (Detalhe)";
      case ALL_DISCIPLINES -> "Disciplinas (Detalhe)";
    };
  }

  private static String subtitle(StudentReport report, Metric metric) {
    return switch (metric) {
      case AVERAGE -> report.average() == null ? "Sem notas." : String.format("Media: %.2f", report.average());
      case WEIGHTED_AVERAGE ->
          report.weightedAverage() == null ? "Sem dados ponderados." : String.format("Media ponderada: %.2f", report.weightedAverage());
      case PASSED -> "Aprovacoes: " + report.passedCourses();
      case FAILED -> "Reprovacoes: " + Math.max(0, report.gradedCourses() - report.passedCourses());
      case GRADED -> "Notas: " + report.gradedCourses();
      case ALL_DISCIPLINES -> "Disciplinas: " + report.totalCourses();
    };
  }

  private static AbstractTableModel modelFor(StudentReport report, Metric metric) {
    return switch (metric) {
      case AVERAGE -> new AverageModel(report.rows());
      case WEIGHTED_AVERAGE -> new WeightedAverageModel(report.rows());
      case PASSED -> new ResultModel(report.rows(), true);
      case FAILED -> new ResultModel(report.rows(), false);
      case GRADED -> new BoletimModel(report.rows(), true);
      case ALL_DISCIPLINES -> new BoletimModel(report.rows(), false);
    };
  }

  private static final class AverageModel extends AbstractTableModel {
    private final List<StudentReportRow> rows = new ArrayList<>();
    private static final String[] COLS = {"Disciplina", "Nota", "Estado", "Data"};

    AverageModel(List<StudentReportRow> input) {
      if (input != null) {
        for (StudentReportRow r : input) {
          if (r.grade() != null) rows.add(r);
        }
      }
    }

    @Override
    public int getRowCount() {
      return rows.size();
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
      StudentReportRow r = rows.get(rowIndex);
      return switch (columnIndex) {
        case 0 -> r.courseName();
        case 1 -> String.format("%.2f", r.grade());
        case 2 -> r.status().name();
        case 3 -> DF.format(r.date());
        default -> "";
      };
    }
  }

  private static final class WeightedAverageModel extends AbstractTableModel {
    private final List<StudentReportRow> rows = new ArrayList<>();
    private static final String[] COLS = {"Disciplina", "Carga (h)", "Nota", "Nota*Carga", "Data"};

    WeightedAverageModel(List<StudentReportRow> input) {
      if (input != null) {
        for (StudentReportRow r : input) {
          if (r.grade() != null && r.workloadHours() > 0) rows.add(r);
        }
      }
    }

    @Override
    public int getRowCount() {
      return rows.size();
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
      StudentReportRow r = rows.get(rowIndex);
      return switch (columnIndex) {
        case 0 -> r.courseName();
        case 1 -> r.workloadHours();
        case 2 -> String.format("%.2f", r.grade());
        case 3 -> String.format("%.2f", r.grade() * r.workloadHours());
        case 4 -> DF.format(r.date());
        default -> "";
      };
    }
  }

  private static final class ResultModel extends AbstractTableModel {
    private final List<StudentReportRow> rows = new ArrayList<>();
    private static final String[] COLS = {"Disciplina", "Nota", "Resultado", "Estado", "Data"};
    private final boolean passed;

    ResultModel(List<StudentReportRow> input, boolean passed) {
      this.passed = passed;
      if (input != null) {
        for (StudentReportRow r : input) {
          if (r.grade() == null) continue;
          boolean ok = r.grade() >= 10.0;
          if (passed == ok) rows.add(r);
        }
      }
    }

    @Override
    public int getRowCount() {
      return rows.size();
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
      StudentReportRow r = rows.get(rowIndex);
      return switch (columnIndex) {
        case 0 -> r.courseName();
        case 1 -> String.format("%.2f", r.grade());
        case 2 -> passed ? "Aprovado" : "Reprovado";
        case 3 -> r.status().name();
        case 4 -> DF.format(r.date());
        default -> "";
      };
    }
  }

  private static final class BoletimModel extends AbstractTableModel {
    private final List<StudentReportRow> rows = new ArrayList<>();
    private static final String[] COLS = {"Disciplina", "Carga (h)", "Nota", "Resultado", "Estado", "Data"};

    BoletimModel(List<StudentReportRow> input, boolean onlyGraded) {
      if (input != null) {
        for (StudentReportRow r : input) {
          if (onlyGraded && r.grade() == null) continue;
          rows.add(r);
        }
      }
    }

    @Override
    public int getRowCount() {
      return rows.size();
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
      StudentReportRow r = rows.get(rowIndex);
      String result = "";
      if (r.grade() != null) result = r.grade() >= 10.0 ? "Aprovado" : "Reprovado";
      return switch (columnIndex) {
        case 0 -> r.courseName();
        case 1 -> r.workloadHours() <= 0 ? "" : r.workloadHours();
        case 2 -> r.grade() == null ? "" : String.format("%.2f", r.grade());
        case 3 -> result;
        case 4 -> r.status().name();
        case 5 -> DF.format(r.date());
        default -> "";
      };
    }
  }
}
