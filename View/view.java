package View;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import Controller.AddToFile;
import Controller.DeleteFile;
import Controller.DisplayFile;
import Controller.EditFile;
import Controller.RankingController;
import Controller.RecordController;
import Controller.ScholarshipController;
import Model.Student;

public class view {

    // Color Palette
    public static final Color NAVY_PRIMARY   = new Color(30, 58, 95);
    public static final Color NAVY_DARK      = new Color(20, 40, 68);
    public static final Color ACCENT_BLUE    = new Color(37, 99, 235);
    public static final Color BG_CANVAS      = new Color(241, 245, 249);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER_SUBTLE  = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);
    public static final Color EMERALD_BG     = new Color(220, 252, 231);
    public static final Color EMERALD_TEXT   = new Color(21, 128, 61);
    public static final Color CRIMSON_BG     = new Color(254, 226, 226);
    public static final Color CRIMSON_TEXT   = new Color(185, 28, 28);
    public static final Color GOLD_BG        = new Color(254, 249, 195);
    public static final Color GOLD_TEXT      = new Color(161, 98, 7);

    private final JFrame mainFrame = new JFrame("Student Records System");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);

    // Navigation Buttons
    private JButton btnRecords;
    private JButton btnRankings;
    private JButton btnEligibility;
    private String activeTab = "Records";

    // KPI Summary Value Labels
    private JLabel kpiTotalValue;
    private JLabel kpiAvgGwaValue;
    private JLabel kpiHonorCountValue;
    private JLabel kpiDisplayedValue;

    // Tab Refresh Callbacks
    private Runnable refreshRecordsAction;
    private Runnable refreshRankingsAction;
    private Runnable refreshEligibilityAction;

    public view() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        mainFrame.setTitle("Student Records and Scholarship Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1160, 740);
        mainFrame.setMinimumSize(new Dimension(1020, 660));
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.getContentPane().setBackground(BG_CANVAS);

        // Top Header + Navigation Container
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(buildHeaderBanner(), BorderLayout.NORTH);
        topContainer.add(buildNavBar(), BorderLayout.CENTER);

        // Center Wrapper: KPI Cards + Active Card View
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 14));
        centerWrapper.setBackground(BG_CANVAS);
        centerWrapper.setBorder(new EmptyBorder(14, 18, 18, 18));
        centerWrapper.add(buildKpiStrip(), BorderLayout.NORTH);

        mainContentPanel.setOpaque(false);
        mainContentPanel.add(recordsPanel(), "Records");
        mainContentPanel.add(rankingsPanel(), "Rankings");
        mainContentPanel.add(eligibilityPanel(), "Eligibility");
        centerWrapper.add(mainContentPanel, BorderLayout.CENTER);

        mainFrame.add(topContainer, BorderLayout.NORTH);
        mainFrame.add(centerWrapper, BorderLayout.CENTER);

        switchTab("Records");
        mainFrame.setVisible(true);
    }

    private JPanel buildHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY_PRIMARY);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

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
        roleBadge.setBackground(NAVY_DARK);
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
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        navPanel.setBackground(CARD_BG);
        navPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));

        btnRecords = createNavButton("Student Records");
        btnRankings = createNavButton("Overall Rankings");
        btnEligibility = createNavButton("Scholarship Eligibility");

        btnRecords.addActionListener(e -> switchTab("Records"));
        btnRankings.addActionListener(e -> switchTab("Rankings"));
        btnEligibility.addActionListener(e -> switchTab("Eligibility"));

        navPanel.add(Box.createHorizontalStrut(8));
        navPanel.add(btnRecords);
        navPanel.add(btnRankings);
        navPanel.add(btnEligibility);
        return navPanel;
    }

    private void switchTab(String tabName) {
        activeTab = tabName;
        cardLayout.show(mainContentPanel, tabName);
        updateNavStyles();

        if ("Records".equals(tabName) && refreshRecordsAction != null) {
            refreshRecordsAction.run();
        } else if ("Rankings".equals(tabName) && refreshRankingsAction != null) {
            refreshRankingsAction.run();
        } else if ("Eligibility".equals(tabName) && refreshEligibilityAction != null) {
            refreshEligibilityAction.run();
        }
    }

    private void updateNavStyles() {
        styleNavState(btnRecords, "Records".equals(activeTab));
        styleNavState(btnRankings, "Rankings".equals(activeTab));
        styleNavState(btnEligibility, "Eligibility".equals(activeTab));
    }

    private void styleNavState(JButton btn, boolean isActive) {
        if (isActive) {
            btn.setBackground(NAVY_PRIMARY);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(241, 245, 249));
            btn.setForeground(TEXT_PRIMARY);
        }
        btn.repaint();
    }

    private JPanel buildKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 14, 0));
        strip.setOpaque(false);

        kpiTotalValue = new JLabel("0");
        kpiAvgGwaValue = new JLabel("0.00");
        kpiHonorCountValue = new JLabel("0");
        kpiDisplayedValue = new JLabel("0");

        strip.add(createKpiCard("TOTAL STUDENT RECORDS", kpiTotalValue, "Stored in database", NAVY_PRIMARY));
        strip.add(createKpiCard("OVERALL AVERAGE GWA", kpiAvgGwaValue, "1.00 (Highest) – 4.00 (Lowest)", ACCENT_BLUE));
        strip.add(createKpiCard("HONOR SCREENING POOL", kpiHonorCountValue, "Students with GWA <= 1.75", EMERALD_TEXT));
        strip.add(createKpiCard("RECORDS IN CURRENT VIEW", kpiDisplayedValue, "Matching active criteria", TEXT_PRIMARY));

        return strip;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String caption, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        JLabel captionLbl = new JLabel(caption);
        captionLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        captionLbl.setForeground(TEXT_MUTED);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLbl, BorderLayout.SOUTH);
        return card;
    }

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
    }

    // TAB 1: STUDENT RECORDS
    private JPanel recordsPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = createSidebarCard();
        GridBagConstraints gbc = createSidebarGbc();

        addSectionHeader(sidebar, gbc, 0, "SEARCH & FILTER RECORDS");

        gbc.gridy = 1;
        sidebar.add(createFieldLabel("Search Student ID (Exact):"), gbc);

        PlaceholderTextField searchField = new PlaceholderTextField("e.g. 202601 (Enter ID)");
        styleTextField(searchField);
        gbc.gridy = 2;
        sidebar.add(searchField, gbc);

        gbc.gridy = 3;
        sidebar.add(createFieldLabel("Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        styleComboBox(programBox);
        gbc.gridy = 4;
        sidebar.add(programBox, gbc);

        gbc.gridy = 5;
        sidebar.add(createFieldLabel("Year Level:"), gbc);

        JComboBox<String> yearBox = new JComboBox<>(new String[]{
                "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
        styleComboBox(yearBox);
        gbc.gridy = 6;
        sidebar.add(yearBox, gbc);

        gbc.gridy = 7;
        sidebar.add(createFieldLabel("GWA Bounds (Min / Max):"), gbc);

        JPanel minMaxPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        minMaxPanel.setOpaque(false);
        PlaceholderTextField minimum = new PlaceholderTextField("Min (1.00)");
        PlaceholderTextField maximum = new PlaceholderTextField("Max (4.00)");
        styleTextField(minimum);
        styleTextField(maximum);
        minMaxPanel.add(minimum);
        minMaxPanel.add(maximum);
        gbc.gridy = 8;
        sidebar.add(minMaxPanel, gbc);

        gbc.gridy = 9;
        sidebar.add(createFieldLabel("Grade Bracket:"), gbc);

        JComboBox<String> rangeBox = new JComboBox<>(new String[]{
                "Grade Range", "1.00 - 1.50", "1.50 - 2.00", "2.00 - 2.50", "2.50 - 3.00", "3.00 - 3.50", "3.50 - 4.00"
        });
        styleComboBox(rangeBox);
        gbc.gridy = 10;
        sidebar.add(rangeBox, gbc);

        gbc.gridy = 11;
        sidebar.add(createFieldLabel("Sort Results By:"), gbc);

        JPanel sortBox = new JPanel(new GridLayout(1, 2, 6, 0));
        sortBox.setOpaque(false);
        JCheckBox gwa = new JCheckBox("GWA", true);
        JCheckBox name = new JCheckBox("Name");
        styleCheckBox(gwa);
        styleCheckBox(name);
        ButtonGroup sortGroup = new ButtonGroup();
        sortGroup.add(gwa);
        sortGroup.add(name);
        sortBox.add(gwa);
        sortBox.add(name);
        gbc.gridy = 12;
        sidebar.add(sortBox, gbc);

        JButton resetFilterBtn = createStyledButton("Reset Filters", new Color(226, 232, 240), TEXT_PRIMARY);
        gbc.gridy = 13;
        sidebar.add(resetFilterBtn, gbc);

        // Push CRUD buttons toward bottom cleanly
        gbc.gridy = 14;
        gbc.weighty = 1.0;
        sidebar.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0.0;

        addSectionHeader(sidebar, gbc, 15, "RECORD MANAGEMENT");

        JButton addRecordBtn = createStyledButton("+ Add New Student", NAVY_PRIMARY, Color.WHITE);
        gbc.gridy = 16;
        sidebar.add(addRecordBtn, gbc);

        JPanel editDelRow = new JPanel(new GridLayout(1, 2, 8, 0));
        editDelRow.setOpaque(false);
        JButton editRecordBtn = createStyledButton("Edit", ACCENT_BLUE, Color.WHITE);
        JButton deleteRecordBtn = createStyledButton("Delete", CRIMSON_TEXT, Color.WHITE);
        editDelRow.add(editRecordBtn);
        editDelRow.add(deleteRecordBtn);
        gbc.gridy = 17;
        sidebar.add(editDelRow, gbc);

        // Table Setup
        String[] columns = {"Student ID", "Student Name", "Year Level", "Program", "GWA", "Grade Range"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = createStyledTable(model);
        configureStandardColumnAlignment(table, new int[]{0, 2, 3, 4, 5});

        refreshRecordsAction = () -> {
            RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
            if ("Records".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
        };

        // CRUD Listeners
        addRecordBtn.addActionListener(e -> {
            AddToFile.showInputWindow(model);
            refreshRecordsAction.run();
        });
        editRecordBtn.addActionListener(e -> {
            EditFile.showEditWindow(model, table.getSelectedRow());
            refreshRecordsAction.run();
        });
        deleteRecordBtn.addActionListener(e -> {
            DeleteFile.deleteRow(model, table.getSelectedRow());
            refreshRecordsAction.run();
        });

        // Double-click table row to edit
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    EditFile.showEditWindow(model, table.getSelectedRow());
                    refreshRecordsAction.run();
                }
            }
        });

        // Filter & Search Listeners
        searchField.addActionListener(e -> refreshRecordsAction.run());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshRecordsAction.run(); }
            public void removeUpdate(DocumentEvent e) { refreshRecordsAction.run(); }
            public void changedUpdate(DocumentEvent e) { refreshRecordsAction.run(); }
        });

        programBox.addActionListener(e -> refreshRecordsAction.run());
        yearBox.addActionListener(e -> refreshRecordsAction.run());
        gwa.addActionListener(e -> refreshRecordsAction.run());
        name.addActionListener(e -> refreshRecordsAction.run());
        minimum.addActionListener(e -> refreshRecordsAction.run());
        maximum.addActionListener(e -> refreshRecordsAction.run());
        rangeBox.addActionListener(e -> refreshRecordsAction.run());

        resetFilterBtn.addActionListener(e -> {
            searchField.setText("");
            programBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            minimum.setText("");
            maximum.setText("");
            rangeBox.setSelectedIndex(0);
            gwa.setSelected(true);
            refreshRecordsAction.run();
        });

        refreshRecordsAction.run();

        JScrollPane scrollPane = wrapTableInCard(table, "Master Student Directory (Double-click a row to edit)");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    // overall rankings 
    private JPanel rankingsPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = createSidebarCard();
        GridBagConstraints gbc = createSidebarGbc();

        addSectionHeader(sidebar, gbc, 0, "RANKING CRITERIA");

        gbc.gridy = 1;
        sidebar.add(createFieldLabel("Filter by Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        styleComboBox(programBox);
        gbc.gridy = 2;
        sidebar.add(programBox, gbc);

        gbc.gridy = 3;
        sidebar.add(createFieldLabel("Filter by Year Level:"), gbc);

        JComboBox<String> yearBox = new JComboBox<>(new String[]{
                "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
        styleComboBox(yearBox);
        gbc.gridy = 4;
        sidebar.add(yearBox, gbc);

        gbc.gridy = 5;
        sidebar.add(createFieldLabel("GWA Range (Min / Max):"), gbc);

        JPanel minMaxPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        minMaxPanel.setOpaque(false);
        PlaceholderTextField minimum = new PlaceholderTextField("Min (1.00)");
        PlaceholderTextField maximum = new PlaceholderTextField("Max (4.00)");
        styleTextField(minimum);
        styleTextField(maximum);
        minMaxPanel.add(minimum);
        minMaxPanel.add(maximum);
        gbc.gridy = 6;
        sidebar.add(minMaxPanel, gbc);

        gbc.gridy = 7;
        sidebar.add(createFieldLabel("Ranking Order:"), gbc);

        JPanel orderBox = new JPanel(new GridLayout(2, 1, 4, 4));
        orderBox.setOpaque(false);
        JCheckBox gwaHigh = new JCheckBox("Highest GWA First (1.00 → 4.00)", true);
        JCheckBox gwaLow = new JCheckBox("Lowest GWA First (4.00 → 1.00)");
        styleCheckBox(gwaHigh);
        styleCheckBox(gwaLow);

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

        addSectionHeader(sidebar, gbc, 10, "ACTIONS & EXPORT");

        JButton resetBtn = createStyledButton("Reset Criteria", new Color(226, 232, 240), TEXT_PRIMARY);
        gbc.gridy = 11;
        sidebar.add(resetBtn, gbc);

        JButton exportBtn = createStyledButton("Export Ranking List", EMERALD_TEXT, Color.WHITE);
        gbc.gridy = 12;
        sidebar.add(exportBtn, gbc);

        String[] columns = {"Rank", "Student ID", "Student Name", "Year Level", "Program", "GWA"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = createStyledTable(model);
        configureStandardColumnAlignment(table, new int[]{0, 1, 3, 4, 5});

        // Highlight Top 3 Rank Badges
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                int rankVal = Integer.parseInt(val.toString());
                lbl.setText("#" + rankVal);

                if (!isSel) {
                    if (rankVal <= 3) {
                        lbl.setBackground(GOLD_BG);
                        lbl.setForeground(GOLD_TEXT);
                    } else {
                        lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                }
                return lbl;
            }
        });

        refreshRankingsAction = () -> {
            RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow);
            if ("Rankings".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
        };

        programBox.addActionListener(e -> refreshRankingsAction.run());
        yearBox.addActionListener(e -> refreshRankingsAction.run());
        gwaHigh.addActionListener(e -> refreshRankingsAction.run());
        gwaLow.addActionListener(e -> refreshRankingsAction.run());
        minimum.addActionListener(e -> refreshRankingsAction.run());
        maximum.addActionListener(e -> refreshRankingsAction.run());

        resetBtn.addActionListener(e -> {
            programBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            minimum.setText("");
            maximum.setText("");
            gwaHigh.setSelected(true);
            refreshRankingsAction.run();
        });

        exportBtn.addActionListener(e ->
                exportTableToFile(table, "Student_Rankings_Report", "STUDENT ACADEMIC RANKING REPORT")
        );

        refreshRankingsAction.run();

        JScrollPane scrollPane = wrapTableInCard(table, "Academic Standing Leaderboard (Priority Queue Ranked)");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

  // SCHOLARSHIP ELIGIBILITY
    private JPanel eligibilityPanel() {
        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);

        JPanel sidebar = createSidebarCard();
        GridBagConstraints gbc = createSidebarGbc();

        addSectionHeader(sidebar, gbc, 0, "SCHOLARSHIP SCREENING");

        gbc.gridy = 1;
        sidebar.add(createFieldLabel("Scholarship Category:"), gbc);

        JComboBox<String> scholarBox = new JComboBox<>(new String[]{
                "Honor Society Cat. A", "Honor Society Cat. B", "College Scholarship"
        });
        styleComboBox(scholarBox);
        gbc.gridy = 2;
        sidebar.add(scholarBox, gbc);

        gbc.gridy = 3;
        sidebar.add(createFieldLabel("Required Max GWA Cutoff:"), gbc);

        JComboBox<String> maxGWAbox = new JComboBox<>(new String[]{
                "1.50", "1.75", "2.00"
        });
        styleComboBox(maxGWAbox);
        gbc.gridy = 4;
        sidebar.add(maxGWAbox, gbc);

        gbc.gridy = 5;
        sidebar.add(createFieldLabel("Target Program:"), gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{
                "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
        styleComboBox(programBox);
        gbc.gridy = 6;
        sidebar.add(programBox, gbc);

        // Info note for administrators
        JLabel policyHint = new JLabel("<html><body style='width:195px; color:#64748B; font-size:11px;'>"
                + "<b>Screening Rule:</b> Students with a GWA equal to or lower (better) than the cutoff are marked <b>Eligible</b>."
                + "</body></html>");
        gbc.gridy = 7;
        sidebar.add(policyHint, gbc);

        gbc.gridy = 8;
        gbc.weighty = 1.0;
        sidebar.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0.0;

        addSectionHeader(sidebar, gbc, 9, "ACTIONS & EXPORT");

        JButton checkBtn = createStyledButton("Run Eligibility Check", NAVY_PRIMARY, Color.WHITE);
        gbc.gridy = 10;
        sidebar.add(checkBtn, gbc);

        JButton printBtn = createStyledButton("Export Screening List", EMERALD_TEXT, Color.WHITE);
        gbc.gridy = 11;
        sidebar.add(printBtn, gbc);

        String[] columns = {"Student ID", "Student Name", "Program", "GWA", "Eligibility Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = createStyledTable(model);
        configureStandardColumnAlignment(table, new int[]{0, 2, 3, 4});

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String status = val != null ? val.toString() : "";

                if (!isSel) {
                    if ("Eligible".equalsIgnoreCase(status)) {
                        lbl.setBackground(EMERALD_BG);
                        lbl.setForeground(EMERALD_TEXT);
                    } else {
                        lbl.setBackground(CRIMSON_BG);
                        lbl.setForeground(CRIMSON_TEXT);
                    }
                }
                return lbl;
            }
        });

        refreshEligibilityAction = () -> {
            ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox);
            if ("Eligibility".equals(activeTab)) {
                updateKpiMetrics(model.getRowCount());
            }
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
            refreshEligibilityAction.run();
        });

        maxGWAbox.addActionListener(e -> refreshEligibilityAction.run());
        programBox.addActionListener(e -> refreshEligibilityAction.run());
        checkBtn.addActionListener(e -> refreshEligibilityAction.run());

        printBtn.addActionListener(e -> {
            String category = (String) scholarBox.getSelectedItem();
            exportTableToFile(table, "Scholarship_Eligibility_Report",
                    "SCHOLARSHIP ELIGIBILITY SCREENING — " + category.toUpperCase());
        });

        refreshEligibilityAction.run();

        JScrollPane scrollPane = wrapTableInCard(table, "Scholarship Qualification Evaluation Results");
        main.add(sidebar, BorderLayout.WEST);
        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    // READABLE REPORT
    private void exportTableToFile(JTable table, String defaultBaseName, String reportHeader) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(mainFrame,
                    "There are no records currently displayed to export.",
                    "Export Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Readable Student Report");
        chooser.setSelectedFile(new File(defaultBaseName + ".txt"));

        int choice = chooser.showSaveDialog(mainFrame);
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

            JOptionPane.showMessageDialog(mainFrame,
                    "Report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Failed to export file: " + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSidebarCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(265, 0));
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        return panel;
    }

    private GridBagConstraints createSidebarGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 0, 5, 0);
        return gbc;
    }

    private void addSectionHeader(JPanel panel, GridBagConstraints gbc, int row, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(NAVY_PRIMARY);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        gbc.gridy = row;
        gbc.insets = new Insets(row == 0 ? 0 : 8, 0, 6, 0);
        panel.add(lbl, gbc);
        gbc.insets = new Insets(3, 0, 5, 0);
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(100, 32));
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(4, 9, 4, 9)
        ));
    }

    public static void styleComboBox(JComboBox<String> box) {
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(TEXT_PRIMARY);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(100, 32));
    }

    private void styleCheckBox(JCheckBox cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cb.setForeground(TEXT_PRIMARY);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(NAVY_PRIMARY);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_SUBTLE));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        return table;
    }

    private void configureStandardColumnAlignment(JTable table, int[] centeredCols) {
        DefaultTableCellRenderer baseRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSel) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    lbl.setForeground(TEXT_PRIMARY);
                }
                boolean isCentered = false;
                for (int c : centeredCols) {
                    if (c == col) {
                        isCentered = true;
                        break;
                    }
                }
                lbl.setHorizontalAlignment(isCentered ? SwingConstants.CENTER : SwingConstants.LEFT);
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(baseRenderer);
        }
    }

    private JScrollPane wrapTableInCard(JTable table, String cardTitle) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));

        JLabel headerLbl = new JLabel(cardTitle);
        headerLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerLbl.setForeground(NAVY_PRIMARY);
        headerLbl.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(headerLbl, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        JScrollPane outerWrapper = new JScrollPane(card);
        outerWrapper.setBorder(BorderFactory.createEmptyBorder());
        return outerWrapper;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = bg;
                if (!isEnabled()) {
                    fill = new Color(203, 213, 225);
                } else if (getModel().isPressed()) {
                    fill = bg.darker();
                } else if (getModel().isRollover()) {
                    fill = brighten(bg, 0.10f);
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 12, 9, 12));
        return btn;
    }

    private static Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    public static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                Insets ins = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, ins.left + 2, y);
                g2.dispose();
            }
        }
    }
}
