package com.automation.email.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class DataGenerator {
    public static void main(String[] args) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Contacts");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Name");
        header.createCell(1).setCellValue("Email");
        header.createCell(2).setCellValue("Company");

        Object[][] data = {
                { "John Doe", "john.doe@example.com", "Acme Corp" },
                { "Jane Smith", "jane.smith@example.org", "Beta Ltd" },
                { "Bob Johnson", "bob.johnson@example.net", "Charlie Inc" }
        };

        int rowNum = 1;
        for (Object[] rowData : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue((String) rowData[0]);
            row.createCell(1).setCellValue((String) rowData[1]);
            row.createCell(2).setCellValue((String) rowData[2]);
        }

        try (FileOutputStream outputStream = new FileOutputStream("data/contacts.xlsx")) {
            workbook.write(outputStream);
        }
        System.out.println("Dummy Excel file created at data/contacts.xlsx");
    }
}
