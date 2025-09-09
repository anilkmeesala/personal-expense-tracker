package com.expensetracker.services;

import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service class for exporting expenses to Excel.
 */
public class ExportService {

    private static final Logger logger = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ExpenseService expenseService;

    public ExportService() {
        this.expenseService = new ExpenseService();
    }

    /**
     * Export expenses to Excel file.
     * @param user the user
     * @param expenses list of expenses to export
     * @param filePath path to save the Excel file
     * @throws Exception if export fails
     */
    public void exportToExcel(User user, List<Expense> expenses, String filePath) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Expenses");

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Create data style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);

            // Create currency style
            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.cloneStyleFrom(dataStyle);
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("$#,##0.00"));

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Title", "Amount", "Category", "Date", "Location", "Description", "Status"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            int rowNum = 1;
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (Expense expense : expenses) {
                Row row = sheet.createRow(rowNum++);

                // Title
                row.createCell(0).setCellValue(expense.getTitle() != null ? expense.getTitle() : "");

                // Amount
                Cell amountCell = row.createCell(1);
                BigDecimal amount = expense.getAmount();
                if (amount != null) {
                    amountCell.setCellValue(amount.doubleValue());
                    totalAmount = totalAmount.add(amount);
                } else {
                    amountCell.setCellValue(0.0);
                }
                amountCell.setCellStyle(currencyStyle);

                // Category
                String categoryName = expense.getCategory() != null ? expense.getCategory().getName() : "No Category";
                row.createCell(2).setCellValue(categoryName);

                // Date
                LocalDate date = expense.getDate();
                row.createCell(3).setCellValue(date != null ? date.format(DATE_FORMATTER) : "");

                // Location
                row.createCell(4).setCellValue(expense.getLocation() != null ? expense.getLocation() : "");

                // Description
                row.createCell(5).setCellValue(expense.getDescription() != null ? expense.getDescription() : "");

                // Status
                row.createCell(6).setCellValue(expense.isPaid() ? "Paid" : "Unpaid");

                // Apply data style to all cells
                for (int i = 0; i < headers.length; i++) {
                    if (i != 1) { // Skip amount cell as it has currency style
                        Cell cell = row.getCell(i);
                        if (cell != null) {
                            cell.setCellStyle(dataStyle);
                        }
                    }
                }
            }

            // Add total row
            Row totalRow = sheet.createRow(rowNum);
            totalRow.createCell(0).setCellValue("TOTAL");
            Cell totalAmountCell = totalRow.createCell(1);
            totalAmountCell.setCellValue(totalAmount.doubleValue());
            totalAmountCell.setCellStyle(currencyStyle);

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            logger.info("Expenses exported to Excel successfully: {}", filePath);

        } catch (IOException e) {
            logger.error("Failed to export expenses to Excel", e);
            throw new Exception("Failed to export expenses to Excel: " + e.getMessage(), e);
        }
    }

    /**
     * Export all expenses for a user to Excel.
     * @param user the user
     * @param filePath path to save the Excel file
     * @throws Exception if export fails
     */
    public void exportAllExpenses(User user, String filePath) throws Exception {
        List<Expense> expenses = expenseService.getAllExpenses(user);
        exportToExcel(user, expenses, filePath);
    }

    /**
     * Export expenses by date range to Excel.
     * @param user the user
     * @param startDate start date
     * @param endDate end date
     * @param filePath path to save the Excel file
     * @throws Exception if export fails
     */
    public void exportExpensesByDateRange(User user, LocalDate startDate, LocalDate endDate, String filePath) throws Exception {
        List<Expense> expenses = expenseService.getExpensesByDateRange(user, startDate, endDate);
        exportToExcel(user, expenses, filePath);
    }

    /**
     * Export expenses by category to Excel.
     * @param user the user
     * @param categoryId category ID
     * @param filePath path to save the Excel file
     * @throws Exception if export fails
     */
    public void exportExpensesByCategory(User user, Long categoryId, String filePath) throws Exception {
        List<Expense> expenses = expenseService.getExpensesByCategory(user, categoryId);
        exportToExcel(user, expenses, filePath);
    }
}