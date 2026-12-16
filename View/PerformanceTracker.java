// System.nanoTime() timer and Big-O complexity. 

package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class PerformanceTracker {

    private final JPanel badgePanel;
    private final JLabel perfLabel;

    private String nextRecordsAction = "Data showed";
    private String nextRecordsComplexity = "O(n log n)";
    private String nextRankingsAction = "Rankings data showed";
    private String nextEligibilityAction = "Eligibility data showed";

    public PerformanceTracker() {
        perfLabel = new JLabel("Loading data...");
        perfLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        perfLabel.setForeground(UITheme.NAVY_PRIMARY);

        badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgePanel.setBackground(new Color(239, 246, 255));
        badgePanel.setBorder(new CompoundBorder(
                new LineBorder(new Color(191, 219, 254), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        badgePanel.add(perfLabel);
    }

    public static long now() {
        return System.nanoTime();
    }

    public static String formatElapsed(long startNano) {
        long elapsedNano = System.nanoTime() - startNano;
        double seconds = elapsedNano / 1_000_000_000.0;
        double millis = elapsedNano / 1_000_000.0;
        return String.format("%.4f sec (%.2f ms)", seconds, millis);
    }

    public JPanel getBadgePanel() {
        return badgePanel;
    }

    public void setVisibleForTab(String activeTab) {
        badgePanel.setVisible("Records".equals(activeTab)
                || "Rankings".equals(activeTab)
                || "Eligibility".equals(activeTab));
    }

    public void recordProgramOpen(long programOpenStart) {
        badgePanel.setVisible(true);
        perfLabel.setText("Program opened & data showed in " + formatElapsed(programOpenStart)
                + "  |  Complexity: O(n log n)");
    }

    public void setNextRecordsOperation(String actionLabel, String complexity) {
        this.nextRecordsAction = actionLabel;
        this.nextRecordsComplexity = complexity;
    }

    public void updateRecordsMetric(String activeTab, long startNano) {
        if ("Records".equals(activeTab)) {
            perfLabel.setText(nextRecordsAction + " in " + formatElapsed(startNano)
                    + "  |  Complexity: " + nextRecordsComplexity);
        }
        nextRecordsAction = "Data showed";
        nextRecordsComplexity = "O(n log n)";
    }

    public void setNextRankingsOperation(String actionLabel) {
        this.nextRankingsAction = actionLabel;
    }

    public void updateRankingsMetric(String activeTab, long startNano) {
        if ("Rankings".equals(activeTab)) {
            perfLabel.setText(nextRankingsAction + " in " + formatElapsed(startNano)
                    + "  |  Complexity: O(n log n)");
        }
        nextRankingsAction = "Rankings data showed";
    }

    public void setNextEligibilityOperation(String actionLabel) {
        this.nextEligibilityAction = actionLabel;
    }

    public void updateEligibilityMetric(String activeTab, long startNano) {
        if ("Eligibility".equals(activeTab)) {
            perfLabel.setText(nextEligibilityAction + " in " + formatElapsed(startNano)
                    + "  |  Complexity: O(n)");
        }
        nextEligibilityAction = "Eligibility data showed";
    }
}
