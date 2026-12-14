package io.qualitystack.selenium.framework.data;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/** Reads consistently formatted cell values from an Excel workbook. */
public class ExcelUtility
{
    /** Absolute or relative path to the workbook file. */
    private final String filepath;

    /** Creates a reader bound to the supplied workbook path. */
    public ExcelUtility(String filepath)
    {
        if (filepath == null || filepath.trim().isEmpty()) {
            throw new IllegalArgumentException("Workbook path must not be blank");
        }
        this.filepath = filepath.trim();
    }

    /**
     * Reads a cell using Excel's displayed formatting. Missing rows, cells, and blank cells return an empty string;
     * a missing sheet or workbook is treated as a configuration error.
     */
    public String readData(String sheetName, int rowIndex, int columnIndex)
    {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Sheet name must not be blank");
        }
        if (rowIndex < 0 || columnIndex < 0) {
            throw new IllegalArgumentException("Row and column indexes must not be negative");
        }

        File workbookFile = new File(filepath);
        if (!workbookFile.isFile()) {
            throw new IllegalStateException("Workbook does not exist or is not a file: " + filepath);
        }

        try (Workbook workbook = WorkbookFactory.create(workbookFile)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Workbook sheet was not found: " + sheetName);
            }

            Row selectedRow = sheet.getRow(rowIndex);
            Cell cell = selectedRow == null ? null : selectedRow.getCell(columnIndex);
            if (cell == null || cell.getCellType() == CellType.BLANK) {
                return "";
            }

            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            try {
                return formatter.formatCellValue(cell, evaluator);
            } catch (RuntimeException exception) {
                throw new IllegalStateException(
                        "Unable to read cell at sheet='" + sheetName + "', row=" + rowIndex + ", column=" + columnIndex,
                        exception);
            }
        } catch (IOException | EncryptedDocumentException exception) {
            throw new IllegalStateException("Unable to read Excel workbook: " + filepath, exception);
        }
    }
}
