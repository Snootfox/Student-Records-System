package Controller;

import Model.Student;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ScholarshipController {

    public static void refreshAndDisplay(DefaultTableModel model, 
                                         JComboBox<String> scholarBox, 
                                         JComboBox<String> maxGWAbox, 
                                         JComboBox<String> programBox) {
        
        // Obtain field information
        String scholarshipType = (String) scholarBox.getSelectedItem();
        double maxGwaLimit = Double.parseDouble((String) maxGWAbox.getSelectedItem());
        String targetProgram = (String) programBox.getSelectedItem();

        // Process and Display
        checkEligibility(model, scholarshipType, maxGwaLimit, targetProgram);
    }

    // Scholarship Eligibility Screening
    public static void checkEligibility(DefaultTableModel model, String scholarshipType, 
                                        double maxGwaLimit, String targetProgram) {
        
        model.setRowCount(0); // Clear existing table data
        List<Student> students = DisplayFile.loadStudents();
        
        for (Student s : students) {
            // Apply Program Filter
            if (targetProgram != null && !targetProgram.equals("All Programs") && !s.getProgram().equals(targetProgram)) {
                continue;
            }
            
            // Check GWA Eligibility
            boolean isEligible = s.getGrade() <= maxGwaLimit;
            String status = isEligible ? "Eligible" : "Not Eligible";
            
            // Add to table
            model.addRow(new Object[]{
                    s.getID(),
                    s.getName(),
                    s.getProgram(),
                    String.format("%.2f", s.getGrade()),
                    status
            });
        }
    }
}
