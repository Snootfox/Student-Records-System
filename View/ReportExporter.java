// .txt and .csv export

package View;
import java.awt.Component;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;

public class ReportExporter {

    // REPORT EXPORTING
    public static void exportTableToFile(Component parent, JTable table, String defaultBaseName,
                                         String reportHeader, Consumer<String> onStatusUpdate) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent,
                    "There are no records currently displayed to export.",
                    "Export Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Readable Student Report");
        chooser.setSelectedFile(new File(defaultBaseName + ".txt"));

        int choice = chooser.showSaveDialog(parent);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        boolean isCsv = file.getName().toLowerCase().endsWith(".csv");

        try (FileWriter writer = new FileWriter(file)) {
            int cols = table.getColumnCount();
            int rows = table.getRowCount();

            if (isCsv) {
                for (int c = 0; c < cols; c++) {
                    writer.write(table.getColumnName(c) + (c < cols - 1 ? "," : "\n"));
                }
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        String val = String.valueOf(table.getValueAt(r, c)).replace(",", " ");
                        writer.write(val + (c < cols - 1 ? "," : "\n"));
                    }
                }
            } else {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                writer.write("================================================================================\n");
                writer.write("  " + reportHeader + "\n");
                writer.write("  Generated: " + timestamp + "   |   Total Records: " + rows + "\n");
                writer.write("================================================================================\n\n");

                for (int c = 0; c < cols; c++) {
                    writer.write(String.format("%-20s", table.getColumnName(c)));
                }
                writer.write("\n--------------------------------------------------------------------------------\n");

                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        writer.write(String.format("%-20s", String.valueOf(table.getValueAt(r, c))));
                    }
                    writer.write("\n");
                }
                writer.write("\n================================================================================\n");
            }

            if (onStatusUpdate != null) {
                onStatusUpdate.accept("Exported report to " + file.getName());
            }

            JOptionPane.showMessageDialog(parent,
                    "Report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Failed to export file: " + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

