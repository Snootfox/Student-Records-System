package View;

import Controller.AddToFile;
import Controller.DeleteFile;
import Controller.DisplayFile;
import Controller.EditFile;
import Controller.RankingController;
import Controller.RecordController;
import Controller.ScholarshipController;
import Model.Student;
import View.UITheme.PlaceholderTextField;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class view {

    public static final Color NAVY_PRIMARY   = UITheme.NAVY_PRIMARY;
    public static final Color NAVY_DARK      = UITheme.NAVY_DARK;
    public static final Color ACCENT_BLUE    = UITheme.ACCENT_BLUE;
    public static final Color BG_CANVAS      = UITheme.BG_CANVAS;
    public static final Color CARD_BG        = UITheme.CARD_BG;
    public static final Color BORDER_SUBTLE  = UITheme.BORDER_SUBTLE;
    public static final Color TEXT_PRIMARY   = UITheme.TEXT_PRIMARY;
    public static final Color TEXT_MUTED     = UITheme.TEXT_MUTED;
    public static final Color EMERALD_BG     = UITheme.EMERALD_BG;
    public static final Color EMERALD_TEXT   = UITheme.EMERALD_TEXT;
    public static final Color CRIMSON_BG     = UITheme.CRIMSON_BG;
    public static final Color CRIMSON_TEXT   = UITheme.CRIMSON_TEXT;
    public static final Color GOLD_BG        = UITheme.GOLD_BG;
    public static final Color GOLD_TEXT      = UITheme.GOLD_TEXT;

    public static JLabel createFieldLabel(String text) {
        return UITheme.createFieldLabel(text);
    }

    public static void styleTextField(JTextField field) {
        UITheme.styleTextField(field);
    }

    public static void styleComboBox(JComboBox<String> box) {
        UITheme.styleComboBox(box);
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        UITheme.styleCheckBox(checkBox);
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        return UITheme.createStyledButton(text, bg, fg);
    }

    private final JFrame mainFrame = new JFrame("Student Records System");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);
    private final PerformanceTracker perfTracker = new PerformanceTracker();

    // Navigation Buttons
    private JButton btnRecords;
    private JButton btnRankings;
    private JButton btnEligibility;
    private String activeTab = "Records";

    // KPI Summary Value Labels & Status Bar
    private JLabel kpiTotalValue;
    private JLabel kpiAvgGwaValue;
    private JLabel kpiHonorCountValue;
    private JLabel kpiDisplayedValue;
    private JLabel statusLabel;
    private boolean isResettingFilters = false;

    // Tab Refresh Callbacks
    private Runnable refreshRecordsAction;
    private Runnable refreshRankingsAction;
    private Runnable refreshEligibilityAction;

    public view() {
        final long programOpenStart = PerformanceTracker.now();

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        mainFrame.setTitle("Student Records and Scholarship Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1180, 760);
        mainFrame.setMinimumSize(new Dimension(1040, 680));
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.getContentPane().setBackground(UITheme.BG_CANVAS);

        // Top Header + Navigation Container
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(buildHeaderBanner(), BorderLayout.NORTH);
        topContainer.add(buildNavBar(), BorderLayout.CENTER);

        // Center Wrapper: KPI Cards + Active Card View
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setBackground(UITheme.BG_CANVAS);
        centerWrapper.setBorder(new EmptyBorder(12, 18, 14, 18));
        centerWrapper.add(buildKpiStrip(), BorderLayout.NORTH);

        mainContentPanel.setOpaque(false);
        mainContentPanel.add(recordsPanel(), "Records");
        mainContentPanel.add(rankingsPanel(), "Rankings");
        mainContentPanel.add(eligibilityPanel(), "Eligibility");
        centerWrapper.add(mainContentPanel, BorderLayout.CENTER);

        mainFrame.add(topContainer, BorderLayout.NORTH);
        mainFrame.add(centerWrapper, BorderLayout.CENTER);
        mainFrame.add(createStatusBar(), BorderLayout.SOUTH);

        switchTab("Records");
        mainFrame.setVisible(true);

        perfTracker.recordProgramOpen(programOpenStart);
    }

    private JPanel buildHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_PRIMARY);
        header.setBorder(new EmptyBorder(12, 22, 12, 22));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel titleLabel = new JLabel("Student Records System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Student Records and Scholarship Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(203, 213, 225));

        titleGroup.add(titleLabel);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(subtitleLabel);

        JLabel roleBadge = new JLabel("  ADMINISTRATOR PORTAL  ");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleBadge.setForeground(Color.WHITE);
        roleBadge.setOpaque(true);
        roleBadge.setBackground(UITheme.NAVY_DARK);
        roleBadge.setBorder(new CompoundBorder(
                new LineBorder(new Color(71, 85, 105), 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        JPanel rightBadgeWrap = new JPanel(new GridBagLayout());
        rightBadgeWrap.setOpaque(false);
        rightBadgeWrap.add(roleBadge);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(rightBadgeWrap, BorderLayout.EAST);
        return header;
    }

    private JPanel buildNavBar() {
        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(UITheme.CARD_BG);
        navPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SUBTLE));

        JPanel leftTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        leftTabs.setOpaque(false);

        btnRecords = UITheme.createNavButton("Student Records");
        btnRankings = UITheme.createNavButton("Overall Rankings");
        btnEligibility = UITheme.createNavButton("Scholarship Eligibility");

        btnRecords.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Tab loaded & data showed", "O(n log n)");
            switchTab("Records");
        });
        btnRankings.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Tab loaded & rankings showed");
            switchTab("Rankings");
        });
        btnEligibility.addActionListener(e -> {
            perfTracker.setNextEligibilityOperation("Tab loaded & eligibility data showed");
            switchTab("Eligibility");
        });

        leftTabs.add(Box.createHorizontalStrut(8));
        leftTabs.add(btnRecords);
        leftTabs.add(btnRankings);
        leftTabs.add(btnEligibility);

        JPanel rightPerfWrap = new JPanel(new GridBagLayout());
        rightPerfWrap.setOpaque(false);
        rightPerfWrap.setBorder(new EmptyBorder(0, 0, 0, 22));
        rightPerfWrap.add(perfTracker.getBadgePanel());

        navPanel.add(leftTabs, BorderLayout.WEST);
        navPanel.add(rightPerfWrap, BorderLayout.EAST);
        return navPanel;
    }

    private void switchTab(String tabName) {
        activeTab = tabName;
        cardLayout.show(mainContentPanel, tabName);

        UITheme.styleNavState(btnRecords, "Records".equals(activeTab));
        UITheme.styleNavState(btnRankings, "Rankings".equals(activeTab));
        UITheme.styleNavState(btnEligibility, "Eligibility".equals(activeTab));
        perfTracker.setVisibleForTab(tabName);

        if ("Records".equals(tabName) && refreshRecordsAction != null) {
            refreshRecordsAction.run();
        } else if ("Rankings".equals(tabName) && refreshRankingsAction != null) {
            refreshRankingsAction.run();
        } else if ("Eligibility".equals(tabName) && refreshEligibilityAction != null) {
            refreshEligibilityAction.run();
        }
    }

    private JPanel buildKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 14, 0));
        strip.setOpaque(false);

        kpiTotalValue = new JLabel("0");
        kpiAvgGwaValue = new JLabel("0.00");
        kpiHonorCountValue = new JLabel("0");
        kpiDisplayedValue = new JLabel("0");

        strip.add(createKpiCard("TOTAL STUDENT RECORDS", kpiTotalValue, "Stored in database", UITheme.NAVY_PRIMARY));
        strip.add(createKpiCard("OVERALL AVERAGE GWA", kpiAvgGwaValue, "1.00 (Highest) – 4.00 (Lowest)", UITheme.ACCENT_BLUE));
        strip.add(createKpiCard("HONOR SCREENING POOL", kpiHonorCountValue, "Students with GWA <= 1.75", UITheme.EMERALD_TEXT));
        strip.add(createKpiCard("RECORDS IN CURRENT VIEW", kpiDisplayedValue, "Matching active criteria", UITheme.TEXT_PRIMARY));

        return strip;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String caption, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 3));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        JLabel captionLbl = new JLabel(caption);
        captionLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        captionLbl.setForeground(UITheme.TEXT_MUTED);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLbl, BorderLayout.SOUTH);
        return card;
    }

    // TOP KPI SUMMARY CARDS
    private void updateKpiMetrics(int displayedRows) {
        List<Student> allStudents = DisplayFile.loadStudents();
        int total = allStudents.size();
        double sum = 0;
        int honorPool = 0;

        for (Student s : allStudents) {
            sum += s.getGrade();
            if (s.getGrade() <= 1.75) {
                honorPool++;
            }
        }

        double avg = total > 0 ? (sum / total) : 0.0;
        kpiTotalValue.setText(total + (total == 1 ? " Student" : " Students"));
        kpiAvgGwaValue.setText(String.format("%.2f", avg));
        kpiHonorCountValue.setText(honorPool + " Qualified");
        kpiDisplayedValue.setText(displayedRows + (displayedRows == 1 ? " Record" : " Records"));
        setStatus("Showing " + displayedRows + (displayedRows == 1 ? " record" : " records") + " in " + activeTab + " view");
    }

    // TAB 1: STUDENT RECORDS
    private JPanel recordsPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = UITheme.createSidebarCard();
        GridBagConstraints gbc = UITheme.createSidebarGbc();

        UITheme.addSectionHeader(sidebar, gbc, 0, "SEARCH & FILTER RECORDS");

        gbc.gridy = 1;
        sidebar.add(UITheme.createFieldLabel("Search by ID or Name:"), gbc);

        PlaceholderTextField searchField = new PlaceholderTextField("e.g. 548201 or Anya");
        UITheme.styleTextField(searchField);
        gbc.gridy = 2;
        sidebar.add(searchField, gbc);

        gbc.gridy = 3;
        sidebar.add(UITheme.createFieldLabel("Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        UITheme.styleComboBox(programBox);
        gbc.gridy = 4;
        sidebar.add(programBox, gbc);

        gbc.gridy = 5;
        sidebar.add(UITheme.createFieldLabel("Year Level:"), gbc);

        JComboBox<String> yearBox = new JComboBox<>(new String[]{
                "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
        UITheme.styleComboBox(yearBox);
        gbc.gridy = 6;
        sidebar.add(yearBox, gbc);

        gbc.gridy = 7;
        sidebar.add(UITheme.createFieldLabel("GWA Bounds (Min / Max):"), gbc);

        JPanel minMaxPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        minMaxPanel.setOpaque(false);
        PlaceholderTextField minimum = new PlaceholderTextField("Min (1.00)");
        PlaceholderTextField maximum = new PlaceholderTextField("Max (4.00)");
        UITheme.styleTextField(minimum);
        UITheme.styleTextField(maximum);
        minMaxPanel.add(minimum);
        minMaxPanel.add(maximum);
        gbc.gridy = 8;
        sidebar.add(minMaxPanel, gbc);

        gbc.gridy = 9;
        sidebar.add(UITheme.createFieldLabel("Grade Bracket:"), gbc);

        JComboBox<String> rangeBox = new JComboBox<>(new String[]{
                "Grade Range", "1.00 - 1.50", "1.50 - 2.00", "2.00 - 2.50", "2.50 - 3.00", "3.00 - 3.50", "3.50 - 4.00"
        });
        UITheme.styleComboBox(rangeBox);
        gbc.gridy = 10;
        sidebar.add(rangeBox, gbc);

        gbc.gridy = 11;
        sidebar.add(UITheme.createFieldLabel("Sort Results By:"), gbc);

        JPanel sortBox = new JPanel(new GridLayout(1, 2, 6, 0));
        sortBox.setOpaque(false);
        JCheckBox gwa = new JCheckBox("GWA", true);
        JCheckBox name = new JCheckBox("Name");
        UITheme.styleCheckBox(gwa);
        UITheme.styleCheckBox(name);
        ButtonGroup sortGroup = new ButtonGroup();
        sortGroup.add(gwa);
        sortGroup.add(name);
        sortBox.add(gwa);
        sortBox.add(name);
        gbc.gridy = 12;
        sidebar.add(sortBox, gbc);

        JButton resetFilterBtn = UITheme.createStyledButton("Reset Filters", new Color(226, 232, 240), UITheme.TEXT_PRIMARY);
        gbc.gridy = 13;
        sidebar.add(resetFilterBtn, gbc);

        gbc.gridy = 14;
        gbc.weighty = 1.0;
        sidebar.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0.0;

        UITheme.addSectionHeader(sidebar, gbc, 15, "RECORD MANAGEMENT");

        JButton addRecordBtn = UITheme.createStyledButton("+ Add New Student", UITheme.NAVY_PRIMARY, Color.WHITE);
        gbc.gridy = 16;
        sidebar.add(addRecordBtn, gbc);

        JPanel editDelRow = new JPanel(new GridLayout(1, 2, 8, 0));
        editDelRow.setOpaque(false);
        JButton editRecordBtn = UITheme.createStyledButton("Edit", UITheme.ACCENT_BLUE, Color.WHITE);
        JButton deleteRecordBtn = UITheme.createStyledButton("Delete", UITheme.CRIMSON_TEXT, Color.WHITE);
        editDelRow.add(editRecordBtn);
        editDelRow.add(deleteRecordBtn);
        gbc.gridy = 17;
        sidebar.add(editDelRow, gbc);

        JButton exportRecordsBtn = UITheme.createStyledButton("Export Records", UITheme.EMERALD_TEXT, Color.WHITE);
        gbc.gridy = 18;
        sidebar.add(exportRecordsBtn, gbc);

        // Table Setup
        String[] columns = {"Student ID", "Student Name", "Year Level", "Program", "GWA", "Grade Range"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = UITheme.createStyledTable(model);
        UITheme.configureStandardColumnAlignment(table, new int[]{0, 2, 3, 4, 5});

        // [live GUI search by ID or Name]
        JTextField emptySearchProxy = new JTextField("");

        refreshRecordsAction = () -> {
            if (isResettingFilters) return;
            long startNano = PerformanceTracker.now();

            RecordController.refreshAndDisplay(model, emptySearchProxy, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);

            String query = searchField.getText().trim().toLowerCase();
            if (!query.isEmpty()) {
                for (int r = model.getRowCount() - 1; r >= 0; r--) {
                    String rowId = String.valueOf(model.getValueAt(r, 0)).toLowerCase();
                    String rowName = String.valueOf(model.getValueAt(r, 1)).toLowerCase();
                    if (!rowId.contains(query) && !rowName.contains(query)) {
                        model.removeRow(r);
                    }
                }
            }

            if ("Records".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
            perfTracker.updateRecordsMetric(activeTab, startNano);
        };

        // CRUD & Export Listeners
        addRecordBtn.addActionListener(e -> {
            AddToFile.showInputWindow(model);
            perfTracker.setNextRecordsOperation("Student added & data showed", "O(n log n)");
            refreshRecordsAction.run();
        });
        editRecordBtn.addActionListener(e -> {
            EditFile.showEditWindow(model, table.getSelectedRow());
            perfTracker.setNextRecordsOperation("Student edited & data showed", "O(n log n)");
            refreshRecordsAction.run();
        });
        deleteRecordBtn.addActionListener(e -> {
            DeleteFile.deleteRow(model, table.getSelectedRow());
            perfTracker.setNextRecordsOperation("Student deleted & data showed", "O(n log n)");
            refreshRecordsAction.run();
        });
        exportRecordsBtn.addActionListener(e ->
                ReportExporter.exportTableToFile(mainFrame, table, "Student_Records_Report",
                        "MASTER STUDENT RECORDS REPORT", this::setStatus)
        );

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    EditFile.showEditWindow(model, table.getSelectedRow());
                    perfTracker.setNextRecordsOperation("Student edited & data showed", "O(n log n)");
                    refreshRecordsAction.run();
                }
            }
        });

        // Instant Live Search (ID or Name) on every keystroke
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void triggerLiveSearch() {
                String q = searchField.getText().trim();
                perfTracker.setNextRecordsOperation(q.isEmpty() ? "All records showed" : "Search results showed", "O(n)");
                refreshRecordsAction.run();
            }
            public void insertUpdate(DocumentEvent e) { triggerLiveSearch(); }
            public void removeUpdate(DocumentEvent e) { triggerLiveSearch(); }
            public void changedUpdate(DocumentEvent e) { triggerLiveSearch(); }
        });

        // Filter & Sort Listeners
        programBox.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Filtered data showed", "O(n)");
            refreshRecordsAction.run();
        });
        yearBox.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Filtered data showed", "O(n)");
            refreshRecordsAction.run();
        });
        minimum.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Filtered data showed", "O(n)");
            refreshRecordsAction.run();
        });
        maximum.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Filtered data showed", "O(n)");
            refreshRecordsAction.run();
        });
        rangeBox.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Filtered data showed", "O(n)");
            refreshRecordsAction.run();
        });
        gwa.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Data sorted by GWA", "O(n log n)");
            refreshRecordsAction.run();
        });
        name.addActionListener(e -> {
            perfTracker.setNextRecordsOperation("Data sorted by Name", "O(n log n)");
            refreshRecordsAction.run();
        });

        resetFilterBtn.addActionListener(e -> {
            isResettingFilters = true;
            searchField.setText("");
            programBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            minimum.setText("");
            maximum.setText("");
            rangeBox.setSelectedIndex(0);
            gwa.setSelected(true);
            isResettingFilters = false;

            perfTracker.setNextRecordsOperation("Filters reset & data showed", "O(n log n)");
            refreshRecordsAction.run();
        });

        perfTracker.setNextRecordsOperation("Initial data loaded & showed", "O(n log n)");
        refreshRecordsAction.run();

        JScrollPane scrollPane = UITheme.wrapTableInCard(table, "Master Student Directory (Double-click a row to edit)");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    // TAB 2: OVERALL RANKINGS
    private JPanel rankingsPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = UITheme.createSidebarCard();
        GridBagConstraints gbc = UITheme.createSidebarGbc();

        UITheme.addSectionHeader(sidebar, gbc, 0, "RANKING CRITERIA");

        gbc.gridy = 1;
        sidebar.add(UITheme.createFieldLabel("Filter by Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        UITheme.styleComboBox(programBox);
        gbc.gridy = 2;
        sidebar.add(programBox, gbc);

        gbc.gridy = 3;
        sidebar.add(UITheme.createFieldLabel("Filter by Year Level:"), gbc);

        JComboBox<String> yearBox = new JComboBox<>(new String[]{
                "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
        UITheme.styleComboBox(yearBox);
        gbc.gridy = 4;
        sidebar.add(yearBox, gbc);

        gbc.gridy = 5;
        sidebar.add(UITheme.createFieldLabel("GWA Range (Min / Max):"), gbc);

        JPanel minMaxPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        minMaxPanel.setOpaque(false);
        PlaceholderTextField minimum = new PlaceholderTextField("Min (1.00)");
        PlaceholderTextField maximum = new PlaceholderTextField("Max (4.00)");
        UITheme.styleTextField(minimum);
        UITheme.styleTextField(maximum);
        minMaxPanel.add(minimum);
        minMaxPanel.add(maximum);
        gbc.gridy = 6;
        sidebar.add(minMaxPanel, gbc);

        gbc.gridy = 7;
        sidebar.add(UITheme.createFieldLabel("Ranking Order:"), gbc);

        JPanel orderBox = new JPanel(new GridLayout(2, 1, 4, 4));
        orderBox.setOpaque(false);
        JCheckBox gwaHigh = new JCheckBox("Highest GWA First (1.00 → 4.00)", true);
        JCheckBox gwaLow = new JCheckBox("Lowest GWA First (4.00 → 1.00)");
        UITheme.styleCheckBox(gwaHigh);
        UITheme.styleCheckBox(gwaLow);

        ButtonGroup orderGroup = new ButtonGroup();
        orderGroup.add(gwaHigh);
        orderGroup.add(gwaLow);
        orderBox.add(gwaHigh);
        orderBox.add(gwaLow);
        gbc.gridy = 8;
        sidebar.add(orderBox, gbc);

        gbc.gridy = 9;
        gbc.weighty = 1.0;
        sidebar.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0.0;

        UITheme.addSectionHeader(sidebar, gbc, 10, "ACTIONS & EXPORT");

        JButton resetBtn = UITheme.createStyledButton("Reset Criteria", new Color(226, 232, 240), UITheme.TEXT_PRIMARY);
        gbc.gridy = 11;
        sidebar.add(resetBtn, gbc);

        JButton exportBtn = UITheme.createStyledButton("Export Ranking List", UITheme.EMERALD_TEXT, Color.WHITE);
        gbc.gridy = 12;
        sidebar.add(exportBtn, gbc);

        String[] columns = {"Rank", "Student ID", "Student Name", "Year Level", "Program", "GWA"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = UITheme.createStyledTable(model);
        UITheme.configureStandardColumnAlignment(table, new int[]{0, 1, 3, 4, 5});
        UITheme.applyRankBadgeRenderer(table, 0);

        refreshRankingsAction = () -> {
            long startNano = PerformanceTracker.now();
            RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow);
            if ("Rankings".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
            perfTracker.updateRankingsMetric(activeTab, startNano);
        };

        programBox.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Rankings filtered & showed");
            refreshRankingsAction.run();
        });
        yearBox.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Rankings filtered & showed");
            refreshRankingsAction.run();
        });
        gwaHigh.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Ranked highest GWA first");
            refreshRankingsAction.run();
        });
        gwaLow.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Ranked lowest GWA first");
            refreshRankingsAction.run();
        });
        minimum.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Rankings filtered & showed");
            refreshRankingsAction.run();
        });
        maximum.addActionListener(e -> {
            perfTracker.setNextRankingsOperation("Rankings filtered & showed");
            refreshRankingsAction.run();
        });

        resetBtn.addActionListener(e -> {
            programBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            minimum.setText("");
            maximum.setText("");
            gwaHigh.setSelected(true);
            perfTracker.setNextRankingsOperation("Criteria reset & rankings showed");
            refreshRankingsAction.run();
        });

        exportBtn.addActionListener(e ->
                ReportExporter.exportTableToFile(mainFrame, table, "Student_Rankings_Report",
                        "STUDENT ACADEMIC RANKING REPORT", this::setStatus)
        );

        perfTracker.setNextRankingsOperation("Initial rankings showed");
        refreshRankingsAction.run();

        JScrollPane scrollPane = UITheme.wrapTableInCard(table, "Academic Standing Leaderboard (Priority Queue Ranked)");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    // TAB 3: SCHOLARSHIP ELIGIBILITY
    private JPanel eligibilityPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = UITheme.createSidebarCard();
        GridBagConstraints gbc = UITheme.createSidebarGbc();

        UITheme.addSectionHeader(sidebar, gbc, 0, "SCHOLARSHIP SCREENING");

        gbc.gridy = 1;
        sidebar.add(UITheme.createFieldLabel("Scholarship Category:"), gbc);

        JComboBox<String> scholarBox = new JComboBox<>(new String[]{
                "Honor Society Cat. A", "Honor Society Cat. B", "College Scholarship"
        });
        UITheme.styleComboBox(scholarBox);
        gbc.gridy = 2;
        sidebar.add(scholarBox, gbc);

        gbc.gridy = 3;
        sidebar.add(UITheme.createFieldLabel("Required Max GWA Cutoff:"), gbc);

        JComboBox<String> maxGWAbox = new JComboBox<>(new String[]{
                "1.50", "1.75", "2.00"
        });
        UITheme.styleComboBox(maxGWAbox);
        gbc.gridy = 4;
        sidebar.add(maxGWAbox, gbc);

        gbc.gridy = 5;
        sidebar.add(UITheme.createFieldLabel("Target Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        UITheme.styleComboBox(programBox);
        gbc.gridy = 6;
        sidebar.add(programBox, gbc);

       JTextArea policyHint = new JTextArea(
        "Screening Rule: Students with a GWA equal to or lower (better) than the cutoff are marked Eligible."
        );
        policyHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        policyHint.setForeground(UITheme.TEXT_MUTED);
        policyHint.setLineWrap(true);
        policyHint.setWrapStyleWord(true);
        policyHint.setEditable(false);
        policyHint.setFocusable(false);
        policyHint.setOpaque(false);

        gbc.gridy = 7;
        sidebar.add(policyHint, gbc);

        gbc.gridy = 8;
        gbc.weighty = 1.0;
        sidebar.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0.0;

        UITheme.addSectionHeader(sidebar, gbc, 9, "ACTIONS & EXPORT");

        JButton checkBtn = UITheme.createStyledButton("Run Eligibility Check", UITheme.NAVY_PRIMARY, Color.WHITE);
        gbc.gridy = 10;
        sidebar.add(checkBtn, gbc);

        JButton printBtn = UITheme.createStyledButton("Export Screening List", UITheme.EMERALD_TEXT, Color.WHITE);
        gbc.gridy = 11;
        sidebar.add(printBtn, gbc);

        String[] columns = {"Student ID", "Student Name", "Program", "GWA", "Eligibility Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = UITheme.createStyledTable(model);
        UITheme.configureStandardColumnAlignment(table, new int[]{0, 2, 3, 4});
        UITheme.applyEligibilityStatusRenderer(table, 4);

        refreshEligibilityAction = () -> {
            long startNano = PerformanceTracker.now();
            ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox);
            if ("Eligibility".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
            perfTracker.updateEligibilityMetric(activeTab, startNano);
        };

        scholarBox.addActionListener(e -> {
            String selected = (String) scholarBox.getSelectedItem();
            if ("Honor Society Cat. A".equals(selected)) {
                maxGWAbox.setSelectedItem("1.50");
            } else if ("Honor Society Cat. B".equals(selected)) {
                maxGWAbox.setSelectedItem("1.75");
            } else if ("College Scholarship".equals(selected)) {
                maxGWAbox.setSelectedItem("2.00");
            }
            perfTracker.setNextEligibilityOperation("Category screened & showed");
            refreshEligibilityAction.run();
        });

        maxGWAbox.addActionListener(e -> {
            perfTracker.setNextEligibilityOperation("Cutoff screened & showed");
            refreshEligibilityAction.run();
        });
        programBox.addActionListener(e -> {
            perfTracker.setNextEligibilityOperation("Program screened & showed");
            refreshEligibilityAction.run();
        });
        checkBtn.addActionListener(e -> {
            perfTracker.setNextEligibilityOperation("Eligibility check showed");
            refreshEligibilityAction.run();
        });

        printBtn.addActionListener(e -> {
            String category = (String) scholarBox.getSelectedItem();
            ReportExporter.exportTableToFile(mainFrame, table, "Scholarship_Eligibility_Report",
                    "SCHOLARSHIP ELIGIBILITY SCREENING — " + category.toUpperCase(), this::setStatus);
        });

        perfTracker.setNextEligibilityOperation("Initial eligibility data showed");
        refreshEligibilityAction.run();

        JScrollPane scrollPane = UITheme.wrapTableInCard(table, "Scholarship Qualification Evaluation Results");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    // STATUS BAR
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UITheme.CARD_BG);
        statusBar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SUBTLE),
                new EmptyBorder(6, 20, 6, 20)
        ));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel systemTag = new JLabel("Student Record & Scholarship Management System");
        systemTag.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        systemTag.setForeground(UITheme.TEXT_MUTED);

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(systemTag, BorderLayout.EAST);
        return statusBar;
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
}
