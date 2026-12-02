package main.View;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

import main.Controller.AddToFile;
import main.Controller.DeleteFile;
import main.Controller.EditFile;
import main.Controller.RankingController;
import main.Controller.RecordController;
import main.Controller.ScholarshipController;

public class view extends JFrame{
	
	private final JFrame mainFrame = new JFrame("Student Record Management System");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);

	
	public view() {
        mainFrame.setTitle("Student Records System");
        mainFrame.setResizable(false);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1050, 700);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout());

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        navPanel.setBackground(new Color(230, 230, 230));

        JButton btnRecords = new JButton("Student Records");
        JButton btnRankings = new JButton("Rankings");
        JButton btnEligibility = new JButton("Scholarship Eligibility");

        navPanel.add(btnRecords);
        navPanel.add(btnRankings);
        navPanel.add(btnEligibility);

        mainContentPanel.add(recordsPanel(), "Records");
        mainContentPanel.add(rankingsPanel(), "Rankings");
        mainContentPanel.add(eligibilityPanel(), "Eligibility");

        btnRecords.addActionListener(e -> cardLayout.show(mainContentPanel, "Records"));
        btnRankings.addActionListener(e -> cardLayout.show(mainContentPanel, "Rankings"));
        btnEligibility.addActionListener(e -> cardLayout.show(mainContentPanel, "Eligibility"));

        mainFrame.add(navPanel, BorderLayout.NORTH);
        mainFrame.add(mainContentPanel, BorderLayout.CENTER);

        cardLayout.show(mainContentPanel, "Records");

        mainFrame.setVisible(true);
    }

	private JPanel recordsPanel() {
		JPanel main = new JPanel(new BorderLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10,5,5,10);
		
		JPanel functions = new JPanel(new GridBagLayout());
		functions.setPreferredSize(new Dimension(200,0));
		
		JLabel title = new JLabel("Settings and Information");
		functions.add(title, gbc);
		
		JLabel searchText = new JLabel("Search by ID:");
		gbc.gridy = 1;
		functions.add(searchText, gbc);
		
		JTextField searchField = new JTextField(50);
		gbc.gridwidth = GridBagConstraints.REMAINDER;
		gbc.gridy = 2;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		searchField.setForeground(Color.GRAY);
		searchField.setText("Enter ID...");
		functions.add(searchField, gbc);
		
		JLabel filterText = new JLabel("Filter by:");
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.weightx = 1.0;
		functions.add(filterText, gbc);
		
		// Program Filter
		JComboBox<String> programBox = new JComboBox<>(new String[]{
            "All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
        });
		programBox.setToolTipText("Program Filter");
		gbc.gridy = 4;
		gbc.gridwidth = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(programBox, gbc);
		
		// NEW: Year Level Filter
		JComboBox<String> yearBox = new JComboBox<>(new String[]{
            "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
		yearBox.setToolTipText("Year Level Filter");
		gbc.gridy = 5;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(yearBox, gbc);

		// Shifted below Year Level
		JPanel minMaxPanel = new JPanel(new GridLayout(1,2,5,0));
		JTextField minimum = new JTextField(5);
		JTextField maximum = new JTextField(5);
		minimum.setToolTipText("Min GWA");
		maximum.setToolTipText("Max GWA");
		minMaxPanel.add(minimum);
		minMaxPanel.add(maximum);
		gbc.gridy = 6;
		functions.add(minMaxPanel, gbc);
		
		// Shifted below Min/Max
		JComboBox<String> rangeBox = new JComboBox<>(new String[] {
			"Grade Range", "1.00 - 1.50", "1.50 - 2.00", "2.00 - 2.50", "2.50 - 3.00", "3.00 - 3.50", "3.50 - 4.00"
		});
		rangeBox.setToolTipText("Grade Range Filter");
		gbc.gridy = 7;
		gbc.gridwidth = 2;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(rangeBox, gbc);
		
		JLabel sortText = new JLabel("Sort by:");
		gbc.gridx = 0;
		gbc.gridy = 8;
		gbc.weightx = 1.0;
		functions.add(sortText, gbc);
		
		JPanel sortBox = new JPanel(new GridLayout(2, 1, 10, 0));
		JCheckBox gwa = new JCheckBox("GWA", true);
		JCheckBox name = new JCheckBox("Name");
		
		ButtonGroup sortGroup = new ButtonGroup();
		sortGroup.add(gwa);
		sortGroup.add(name);
		
		sortBox.add(gwa);
		sortBox.add(name);
		gbc.gridy = 9;
		functions.add(sortBox, gbc);
		
		JButton addRecordBtn = new JButton("Add Record");
		gbc.gridy = 10;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(addRecordBtn, gbc);
		
		JButton editRecordBtn = new JButton("Edit Record");
		gbc.gridy = 11;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(editRecordBtn, gbc);
		
		JButton deleteRecordBtn = new JButton("Delete Record");
		gbc.gridy = 12;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(deleteRecordBtn, gbc);
		
		String[] columns = {"Student ID", "Name", "Year Level", "Program", "GWA", "Grade Range"};
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        JTableHeader header = table.getTableHeader();
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		JScrollPane scrollPane = new JScrollPane(table);
		
		// CRUD Actions 
		addRecordBtn.addActionListener(e -> {
            AddToFile.showInputWindow(model);
            RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
        });
        editRecordBtn.addActionListener(e -> {
            EditFile.showEditWindow(model, table.getSelectedRow());
            RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
        });
        deleteRecordBtn.addActionListener(e -> {
            DeleteFile.deleteRow(model, table.getSelectedRow());
            RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
        });

        // Search, Filter & Sort Actions
        searchField.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        programBox.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        yearBox.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        
        gwa.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        name.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        
        minimum.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        maximum.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));
        rangeBox.addActionListener(e -> RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name));

        // Handle Placeholder behavior for the Search Field
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("Enter ID...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setText("Enter ID...");
                    RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
                }
            }
        });

        // Initial load
        RecordController.refreshAndDisplay(model, searchField, programBox, yearBox, minimum, maximum, rangeBox, gwa, name);
		
		main.add(scrollPane, BorderLayout.CENTER);
		main.add(functions, BorderLayout.WEST);
		return main;
	}
	
    private JPanel rankingsPanel() {
        JPanel main = new JPanel(new BorderLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 5, 10);

        JPanel functions = new JPanel(new GridBagLayout());
        functions.setPreferredSize(new Dimension(200, 0));

        JLabel title = new JLabel("Settings and Information");
        functions.add(title, gbc);

        JLabel filterText = new JLabel("Filter by:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        functions.add(filterText, gbc);

        JComboBox<String> programBox = new JComboBox<>(new String[]{"All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"});
        programBox.setToolTipText("Program");
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        functions.add(programBox, gbc);

        JComboBox<String> yearBox = new JComboBox<>(new String[]{
            "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"
        });
        yearBox.setToolTipText("Year Level Filter");
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        functions.add(yearBox, gbc);

        JPanel minMaxPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        JTextField minimum = new JTextField(5);
        JTextField maximum = new JTextField(5);
        minMaxPanel.add(minimum);
        minMaxPanel.add(maximum);
        gbc.gridy = 4;
        functions.add(minMaxPanel, gbc);

        JLabel orderText = new JLabel("Order by:");
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridwidth = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        functions.add(orderText, gbc);

        JPanel orderBox = new JPanel(new GridLayout(2, 1, 10, 0));
        JCheckBox gwaHigh = new JCheckBox("Highest GWA First", true);
        JCheckBox gwaLow = new JCheckBox("Lowest GWA First");
       
        ButtonGroup orderGroup = new ButtonGroup();
        orderGroup.add(gwaHigh);
        orderGroup.add(gwaLow);
        
        orderBox.add(gwaHigh);
        orderBox.add(gwaLow);
        gbc.gridy = 6;
        functions.add(orderBox, gbc);

        JButton resetBtn = new JButton("Reset");
        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        functions.add(resetBtn, gbc);

        JButton exportBtn = new JButton("Export List");
        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        functions.add(exportBtn, gbc);

        String[] columns = {"Rank", "Student ID", "Name", "Year Level", "Program", "GWA"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        JTableHeader header = table.getTableHeader();
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        JScrollPane scrollPane = new JScrollPane(table);

        programBox.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));
        yearBox.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));
        gwaHigh.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));
        gwaLow.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));
        
        minimum.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));
        maximum.addActionListener(e -> RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow));

        resetBtn.addActionListener(e -> {
            programBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            minimum.setText("");
            maximum.setText("");
            gwaHigh.setSelected(true);
            RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow); 
        });

        RankingController.refreshAndDisplay(model, programBox, yearBox, minimum, maximum, gwaHigh, gwaLow);

        main.add(scrollPane, BorderLayout.CENTER);
        main.add(functions, BorderLayout.WEST);
        return main;
    }
	
	
	private JPanel eligibilityPanel() {
		JPanel main = new JPanel(new BorderLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10,5,5,10);
		
		JPanel functions = new JPanel(new GridBagLayout());
		functions.setPreferredSize(new Dimension(200,0));
		
		JLabel scholarText = new JLabel("Scholarship type:");
		functions.add(scholarText, gbc);
		
		JComboBox<String> scholarBox = new JComboBox<>(new String[]{
			"Honor Society Cat. A", "Honor Society Cat. B", "College Scholarship"
		});
		gbc.gridy = 2;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(scholarBox, gbc);
		
		JLabel maxGWAText = new JLabel("Maximum GWA:");
		gbc.gridy = 3;
		functions.add(maxGWAText, gbc);
		
		JComboBox<String> maxGWAbox = new JComboBox<>(new String[]{
			"1.50", "1.75", "2.00"
		});
		gbc.gridy = 4;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(maxGWAbox, gbc);
		
		JLabel programText = new JLabel("Program:");
		gbc.gridy = 5;
		functions.add(programText, gbc);
		
		JComboBox<String> programBox = new JComboBox<>(new String[]{
			"All Programs", "BSIT", "BSCS", "BSIS", "BSECE", "BSCE"
		});
		gbc.gridy = 6;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(programBox, gbc);
		
		JButton checkBtn = new JButton("Check Eligibility");
		gbc.gridy = 7;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(checkBtn, gbc);
		
		JButton printBtn = new JButton("Print/Export");
		gbc.gridy = 8;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		functions.add(printBtn, gbc);
		
		String[] columns = {"Student ID", "Name", "Program", "GWA", "Eligibility"};
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        JTableHeader header = table.getTableHeader();
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		JScrollPane scrollPane = new JScrollPane(table);

		// Auto-update Max GWA when Scholarship type changes
		scholarBox.addActionListener(e -> {
			String selected = (String) scholarBox.getSelectedItem();
			if ("Honor Society Cat. A".equals(selected)) {
				maxGWAbox.setSelectedItem("1.50");
			} else if ("Honor Society Cat. B".equals(selected)) {
				maxGWAbox.setSelectedItem("1.75");
			} else if ("College Scholarship".equals(selected)) {
				maxGWAbox.setSelectedItem("2.00");
			}
            ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox);
		});

        // Auto-refresh when Max GWA or Program changes
        maxGWAbox.addActionListener(e -> ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox));
        programBox.addActionListener(e -> ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox));

		checkBtn.addActionListener(e -> ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox));
		printBtn.addActionListener(e -> {
			JOptionPane.showMessageDialog(mainFrame, 
				"Export feature requires a file chooser. Data is currently displayed on screen.", 
				"Export Info", JOptionPane.INFORMATION_MESSAGE);
		});

        ScholarshipController.refreshAndDisplay(model, scholarBox, maxGWAbox, programBox);
		
		main.add(scrollPane, BorderLayout.CENTER);
		main.add(functions, BorderLayout.WEST);
		return main;
	}
	
}
