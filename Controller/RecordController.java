package Controller;

import Model.Student;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RecordController {

    public static void refreshAndDisplay(DefaultTableModel model, 
                                         JTextField searchField, 
                                         JComboBox<String> programBox, 
                                         JComboBox<String> yearBox,
                                         JTextField minimum, 
                                         JTextField maximum, 
                                         JComboBox<String> rangeBox, 
                                         JCheckBox gwa, 
                                         JCheckBox name) {
        
        String searchIdStr = searchField.getText().equals("Enter ID...") ? "" : searchField.getText().trim();
        String filterProgram = (String) programBox.getSelectedItem();
        String filterYear = (String) yearBox.getSelectedItem();
        String minGwaStr = minimum.getText();
        String maxGwaStr = maximum.getText();
        String rangeFilter = (String) rangeBox.getSelectedItem();
        
        String sortBy = null;
        if (gwa.isSelected()) sortBy = "GWA";
        else if (name.isSelected()) sortBy = "Name";

        filterAndDisplay(model, searchIdStr, filterProgram, filterYear, minGwaStr, maxGwaStr, rangeFilter, sortBy);
    }

    public static void filterAndDisplay(DefaultTableModel model, String searchIdStr, String filterProgram, String filterYear,
                                        String minGwaStr, String maxGwaStr, String rangeFilter, String sortBy) {
        
        List<Student> students = DisplayFile.loadStudents();
        double minGwa = -1, maxGwa = -1;
        try { if (!minGwaStr.isBlank()) minGwa = Double.parseDouble(minGwaStr.trim()); } catch (Exception ignored) {}
        try { if (!maxGwaStr.isBlank()) maxGwa = Double.parseDouble(maxGwaStr.trim()); } catch (Exception ignored) {}

        // filtering records (program, year, GWA, range)
        List<Student> filteredList = new ArrayList<>();
        for (Student s : students) {
            // Program Filter
            if (filterProgram != null && !filterProgram.equals("All Programs") && !s.getProgram().equals(filterProgram)) continue;
            
            // Year Level Filter
            if (filterYear != null && !filterYear.equals("All Years") && !s.getYear().equals(filterYear)) continue;
            
            // GWA Range Filters
            if (minGwa != -1 && s.getGrade() < minGwa) continue;
            if (maxGwa != -1 && s.getGrade() > maxGwa) continue;

            if (rangeFilter != null && !rangeFilter.isEmpty() && !rangeFilter.equals("Grade Range")) {
                double gwaVal = s.getGrade();
                boolean inRange = false;
                switch (rangeFilter) {
                    case "1.00 - 1.50": inRange = (gwaVal >= 1.00 && gwaVal <= 1.50); break;
                    case "1.50 - 2.00": inRange = (gwaVal > 1.50 && gwaVal <= 2.00); break;
                    case "2.00 - 2.50": inRange = (gwaVal > 2.00 && gwaVal <= 2.50); break;
                    case "2.50 - 3.00": inRange = (gwaVal > 2.50 && gwaVal <= 3.00); break;
                    case "3.00 - 3.50": inRange = (gwaVal > 3.00 && gwaVal <= 3.50); break;
                    case "3.50 - 4.00": inRange = (gwaVal > 3.50 && gwaVal <= 4.00); break;
                }
                if (!inRange) continue;
            }
            filteredList.add(s);
        }

        // Apply Binary Search (by ID)
        // exact ID search
        if (searchIdStr != null && !searchIdStr.isEmpty()) {
            try {
                int targetId = Integer.parseInt(searchIdStr);
                filteredList.sort((s1, s2) -> Integer.compare(s1.getID(), s2.getID()));
                Student found = binarySearch(filteredList, targetId);
                
                List<Student> resultList = new ArrayList<>();
                if (found != null) resultList.add(found);
                
                DisplayFile.populateTable(model, resultList);
                return; 
            } catch (NumberFormatException e) {}
        }

        // Apply Sorting
        // sorting records by GWA or Name
        if (sortBy != null) {
            switch (sortBy) {
                case "GWA": 
                    filteredList.sort(Comparator.comparingDouble(Student::getGrade)); 
                    break;
                case "Name": 
                    filteredList.sort((s1, s2) -> s1.getName().compareToIgnoreCase(s2.getName())); 
                    break;
            }
        }

        DisplayFile.populateTable(model, filteredList);
    }

    private static Student binarySearch(List<Student> sortedStudents, int targetId) {
        int left = 0, right = sortedStudents.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            int midId = sortedStudents.get(mid).getID();
            if (midId == targetId) return sortedStudents.get(mid);
            if (midId < targetId) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }
}
