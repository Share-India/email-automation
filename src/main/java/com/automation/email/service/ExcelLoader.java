package com.automation.email.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelLoader {

    public List<Map<String, String>> loadContacts(String filePath) throws IOException {
        List<Map<String, String>> contacts = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            // Map column index to header name
            Map<Integer, String> headers = new HashMap<>();
            for (Cell cell : headerRow) {
                headers.put(cell.getColumnIndex(), cell.getStringCellValue().trim());
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> contact = new HashMap<>();
                for (Cell cell : row) {
                    Integer colIndex = cell.getColumnIndex();
                    String header = headers.get(colIndex);
                    
                    if (header != null) {
                        // Force string for all policy numbers etc
                        cell.setCellType(CellType.STRING);
                        contact.put(header, cell.getStringCellValue());
                    }
                }
                
                // Add mapped keys for the specific requirement
                // 'Customer Name', 'Email ID', 'Policy Number'
                String name = contact.get("Customer Name");
                String email = contact.get("Email ID");
                String policy = contact.get("Policy Number");
                
                if (name != null) contact.put("Name", name);
                if (email != null) contact.put("Email", email);
                if (policy != null) contact.put("Policy No", policy);

                contacts.add(contact);
            }
        }
        return contacts;
    }
}
