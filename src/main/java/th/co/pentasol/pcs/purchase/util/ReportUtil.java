package th.co.pentasol.pcs.purchase.util;

import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.*;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

@SuppressWarnings("ALL")
@Slf4j
public class ReportUtil {

    public static JRXlsxExporter exportXlsx(JasperPrint jasper, String[] sheetName, String freezeColumn, Integer freezeRow) throws Exception {
        JRXlsxExporter exporter = new JRXlsxExporter();

        SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
        config.setIgnorePageMargins(true);
        config.setWhitePageBackground(false);
        config.setDetectCellType(true);
        config.setSheetNames(sheetName);
        config.setRemoveEmptySpaceBetweenRows(true);
        if(!Objects.isNull(freezeColumn) && freezeColumn.trim().length() > 0) config.setFreezeColumn(freezeColumn);
        if(!Objects.isNull(freezeRow)    && freezeRow                    > 0) config.setFreezeRow(freezeRow);
        exporter.setConfiguration(config);
        exporter.setExporterInput(new SimpleExporterInput(jasper));

        return exporter;
    }

    public static JRCsvExporter exportCsv(JasperPrint jasper, String delimeter) throws Exception {
        JRCsvExporter exporter = new JRCsvExporter();

        SimpleCsvExporterConfiguration config = new SimpleCsvExporterConfiguration();
        //config.setWriteBOM(true);
        //config.setRecordDelimiter(delimeter);
        config.setFieldDelimiter(delimeter);
        exporter.setConfiguration(config);
        exporter.setExporterInput(new SimpleExporterInput(jasper));

        return exporter;
    }

    public static JRPdfExporter exportPdf(JasperPrint jasper, String filePath) throws Exception {
        JRPdfExporter exporter = new JRPdfExporter();

        SimplePdfReportConfiguration config = new SimplePdfReportConfiguration();
        config.setSizePageToContent(true);
        config.setForceLineBreakPolicy(false);

        exporter.setConfiguration(config);
        exporter.setExporterInput(new SimpleExporterInput(jasper));
        return exporter;
    }
}
