package ru.university.equiprent.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.AxisCrosses;
import org.apache.poi.xddf.usermodel.chart.AxisPosition;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.LegendPosition;
import org.apache.poi.xddf.usermodel.chart.MarkerStyle;
import org.apache.poi.xddf.usermodel.chart.XDDFCategoryAxis;
import org.apache.poi.xddf.usermodel.chart.XDDFChartLegend;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFLineChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFValueAxis;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.config.StorageProperties;
import ru.university.equiprent.dto.ChartPointDto;
import ru.university.equiprent.dto.SensorChartResponse;
import ru.university.equiprent.exception.InvalidRequestException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.SensorRepository;
import ru.university.equiprent.service.BusService;
import ru.university.equiprent.service.SensorChartService;

/**
 * Экспорт отчётов по датчикам:
 * XLSX — лист "Сводка" и по листу на каждый тип датчика с графиком (значение и цель режима);
 * CSV  — сырые показания одного датчика.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryReportService {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final SensorChartService chartService;
    private final SensorRepository sensorRepository;
    private final BusService busService;
    private final StorageProperties storageProperties;

    @Transactional(readOnly = true)
    public byte[] generateXlsx(Long busId, LocalDateTime from, LocalDateTime to, int bucketMinutes) {
        Bus bus = busService.getEntity(busId);
        log.info("Формирование XLSX по автобусу {} за период {} — {}", busId, from, to);

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Styles styles = new Styles(workbook);

            XSSFSheet summary = workbook.createSheet("Сводка");
            Row title = summary.createRow(0);
            cell(title, 0, "Автобус " + bus.getId() + ": " + bus.getModel()
                    + (bus.getLocation() != null ? ", " + bus.getLocation() : ""), styles.title);
            Row modeRow = summary.createRow(1);
            cell(modeRow, 0, "Режим: " + (bus.getMode() != null ? bus.getMode().getModeType() : "не назначен"), styles.text);
            header(summary, styles, 3, "Датчик", "Ед.", "Мин", "Макс", "Среднее", "Цель режима", "Точек");

            int rowIndex = 4;
            for (SensorType type : SensorType.values()) {
                SensorChartResponse chart = chartService.chart(busId, type, from, to, bucketMinutes);
                Row row = summary.createRow(rowIndex++);
                cell(row, 0, type.name(), styles.text);
                cell(row, 1, chart.unit(), styles.text);
                cell(row, 2, chart.min(), styles.number);
                cell(row, 3, chart.max(), styles.number);
                cell(row, 4, chart.avg(), styles.number);
                cell(row, 5, chart.target(), styles.number);
                cell(row, 6, chart.points().size(), styles.number);
                createSensorSheet(workbook, styles, chart);
            }
            int[] widths = { 14, 8, 10, 10, 10, 14, 8 };
            for (int i = 0; i < widths.length; i++) {
                summary.setColumnWidth(i, widths[i] * 256);
            }

            workbook.write(out);
            log.info("XLSX по автобусу {} сформирован, {} байт", busId, out.size());
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сформировать XLSX", e);
        }
    }

    @Transactional(readOnly = true)
    public byte[] generateCsv(Long busId, SensorType type, LocalDateTime from, LocalDateTime to) {
        busService.getEntity(busId);
        LocalDateTime periodTo = to != null ? to : LocalDateTime.now();
        LocalDateTime periodFrom = from != null ? from : periodTo.minusHours(24);
        List<Sensor> records = sensorRepository.findByBusIdAndTypeAndTimestampBetweenOrderByTimestampAsc(
                busId, type, periodFrom, periodTo);

        StringBuilder sb = new StringBuilder("﻿"); // BOM, чтобы Excel открыл кириллицу
        sb.append("ID;BusId;SensorType;Value;Timestamp\n");
        for (Sensor s : records) {
            sb.append(s.getId()).append(';')
                    .append(busId).append(';')
                    .append(s.getType()).append(';')
                    .append(s.getValue()).append(';')
                    .append(s.getTimestamp().format(DATE_TIME)).append('\n');
        }
        log.info("CSV {} автобуса {}: {} строк", type, busId, records.size());
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // ===== Хранение асинхронно сформированных отчётов =====

    public void saveToFile(String reportId, byte[] content) {
        try {
            Path dir = reportsDir();
            Files.createDirectories(dir);
            Files.write(dir.resolve(reportId + ".xlsx"), content);
            log.info("Отчёт {} сохранён в {}", reportId, dir.toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить отчёт " + reportId, e);
        }
    }

    public byte[] loadFromFile(String reportId) {
        if (!reportId.matches("[0-9a-fA-F-]{36}")) {
            throw new InvalidRequestException("Некорректный ID отчёта");
        }
        Path file = reportsDir().resolve(reportId + ".xlsx");
        if (!Files.exists(file)) {
            throw new ResourceNotFoundException("Отчёт " + reportId + " не найден или ещё формируется");
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать отчёт " + reportId, e);
        }
    }

    private Path reportsDir() {
        return Paths.get(storageProperties.getRootDir(), "reports");
    }

    // ===== Лист с графиком по одному датчику =====

    private void createSensorSheet(XSSFWorkbook workbook, Styles styles, SensorChartResponse chart) {
        XSSFSheet sheet = workbook.createSheet(chart.type().name());
        Row title = sheet.createRow(0);
        cell(title, 0, chart.type() + ", " + chart.unit() + " (среднее за " + chart.bucketMinutes() + " мин)", styles.title);
        header(sheet, styles, 2, "Время", "Значение", "Цель");
        sheet.setColumnWidth(0, 18 * 256);
        sheet.setColumnWidth(1, 12 * 256);
        sheet.setColumnWidth(2, 12 * 256);

        List<ChartPointDto> points = chart.points();
        if (points.isEmpty()) {
            cell(sheet.createRow(3), 0, "Нет показаний за период", styles.text);
            return;
        }
        int rowIndex = 3;
        for (ChartPointDto point : points) {
            Row row = sheet.createRow(rowIndex++);
            cell(row, 0, point.timestamp().format(DATE_TIME), styles.text);
            cell(row, 1, point.value(), styles.number);
            cell(row, 2, chart.target(), styles.number);
        }

        int firstRow = 3;
        int lastRow = 3 + points.size() - 1;
        XDDFDataSource<String> times = XDDFDataSourcesFactory.fromStringCellRange(sheet,
                new CellRangeAddress(firstRow, lastRow, 0, 0));
        XDDFNumericalDataSource<Double> values = XDDFDataSourcesFactory.fromNumericCellRange(sheet,
                new CellRangeAddress(firstRow, lastRow, 1, 1));

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFChart xssfChart = drawing.createChart(drawing.createAnchor(0, 0, 0, 0, 4, 1, 16, 22));
        xssfChart.setTitleText(chart.type() + ", " + chart.unit());
        xssfChart.setTitleOverlay(false);
        XDDFChartLegend legend = xssfChart.getOrAddLegend();
        legend.setPosition(LegendPosition.BOTTOM);

        XDDFCategoryAxis bottomAxis = xssfChart.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis leftAxis = xssfChart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setCrosses(AxisCrosses.AUTO_ZERO);

        XDDFLineChartData data = (XDDFLineChartData) xssfChart.createData(ChartTypes.LINE, bottomAxis, leftAxis);
        XDDFLineChartData.Series valueSeries = (XDDFLineChartData.Series) data.addSeries(times, values);
        valueSeries.setTitle("Значение", null);
        valueSeries.setSmooth(false);
        valueSeries.setMarkerStyle(MarkerStyle.CIRCLE);
        if (chart.target() != null) {
            XDDFNumericalDataSource<Double> targets = XDDFDataSourcesFactory.fromNumericCellRange(sheet,
                    new CellRangeAddress(firstRow, lastRow, 2, 2));
            XDDFLineChartData.Series targetSeries = (XDDFLineChartData.Series) data.addSeries(times, targets);
            targetSeries.setTitle("Цель режима", null);
            targetSeries.setSmooth(false);
            targetSeries.setMarkerStyle(MarkerStyle.NONE);
        }
        xssfChart.plot(data);
    }

    // ===== Вспомогательные методы =====

    private void header(XSSFSheet sheet, Styles styles, int rowIndex, String... headers) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < headers.length; i++) {
            cell(row, i, headers[i], styles.header);
        }
    }

    private void cell(Row row, int column, Object value, XSSFCellStyle style) {
        Cell cell = row.createCell(column);
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else if (value != null) {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }

    private static class Styles {
        final XSSFCellStyle title;
        final XSSFCellStyle header;
        final XSSFCellStyle text;
        final XSSFCellStyle number;

        Styles(XSSFWorkbook workbook) {
            XSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            title = workbook.createCellStyle();
            title.setFont(titleFont);

            XSSFFont boldFont = workbook.createFont();
            boldFont.setBold(true);
            header = bordered(workbook);
            header.setFont(boldFont);
            header.setFillForegroundColor(new XSSFColor(new byte[] { (byte) 0xDD, (byte) 0xEB, (byte) 0xF7 },
                    new DefaultIndexedColorMap()));
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setAlignment(HorizontalAlignment.CENTER);

            text = bordered(workbook);
            number = bordered(workbook);
            number.setDataFormat(workbook.createDataFormat().getFormat("0.0"));
        }

        private static XSSFCellStyle bordered(XSSFWorkbook workbook) {
            XSSFCellStyle style = workbook.createCellStyle();
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            return style;
        }
    }
}
