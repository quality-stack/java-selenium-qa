package io.qualitystack.selenium.framework.data;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** Exercises workbook lookup, blank-cell, formula, and displayed-number behavior without a browser. */
public class ExcelUtilityTest
{
    private Path workbookPath;

    /** Creates a small workbook fixture for each test case. */
    @BeforeMethod
    public void createWorkbook() throws Exception
    {
        workbookPath = Files.createTempFile("excel-utility-test", ".xls");
        try (Workbook workbook = new HSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(workbookPath)) {
            Sheet sheet = workbook.createSheet("Data");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue("sample");

            Cell numericCell = row.createCell(1);
            numericCell.setCellValue(1234.5);
            CellStyle numericStyle = workbook.createCellStyle();
            numericStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
            numericCell.setCellStyle(numericStyle);

            Cell formulaCell = row.createCell(2);
            formulaCell.setCellFormula("2+3");
            row.createCell(3);
            workbook.write(outputStream);
        }
    }

    /** Removes the temporary workbook after a test completes. */
    @AfterMethod(alwaysRun = true)
    public void deleteWorkbook() throws Exception
    {
        if (workbookPath != null) {
            Files.deleteIfExists(workbookPath);
        }
    }

    /** Returns formula results and displayed numeric formatting. */
    @Test
    public void readsFormulaAndFormattedNumber()
    {
        ExcelUtility utility = new ExcelUtility(workbookPath.toString());

        Assert.assertEquals(utility.readData("Data", 0, 2), "5");
        Assert.assertEquals(utility.readData("Data", 0, 1), "1,234.50");
    }

    /** Confirms XLSX support remains available through the poi-ooxml dependency. */
    @Test
    public void readsXlsxWorkbook() throws Exception
    {
        Path xlsxPath = Files.createTempFile("excel-utility-test", ".xlsx");
        try {
            try (Workbook workbook = new XSSFWorkbook();
                 OutputStream outputStream = Files.newOutputStream(xlsxPath)) {
                workbook.createSheet("Data").createRow(0).createCell(0).setCellValue("xlsx sample");
                workbook.write(outputStream);
            }

            Assert.assertEquals(new ExcelUtility(xlsxPath.toString()).readData("Data", 0, 0), "xlsx sample");
        } finally {
            Files.deleteIfExists(xlsxPath);
        }
    }

    /** Treats blank cells, absent cells, and absent rows as empty strings. */
    @Test
    public void returnsEmptyStringForBlankOrMissingCells()
    {
        ExcelUtility utility = new ExcelUtility(workbookPath.toString());

        Assert.assertEquals(utility.readData("Data", 0, 3), "");
        Assert.assertEquals(utility.readData("Data", 0, 20), "");
        Assert.assertEquals(utility.readData("Data", 4, 0), "");
    }

    /** Fails with the missing sheet name when the requested sheet does not exist. */
    @Test
    public void reportsMissingSheet()
    {
        try {
            new ExcelUtility(workbookPath.toString()).readData("Unknown", 0, 0);
            Assert.fail("Expected a missing-sheet error");
        } catch (IllegalArgumentException exception) {
            Assert.assertTrue(exception.getMessage().contains("Unknown"));
        }
    }

    /** Fails with the workbook path when the requested file is missing. */
    @Test
    public void reportsMissingWorkbook()
    {
        Path missingPath = workbookPath.resolveSibling("missing-workbook.xls");
        try {
            new ExcelUtility(missingPath.toString()).readData("Data", 0, 0);
            Assert.fail("Expected a missing-workbook error");
        } catch (IllegalStateException exception) {
            Assert.assertTrue(exception.getMessage().contains(missingPath.toString()));
        }
    }
}
