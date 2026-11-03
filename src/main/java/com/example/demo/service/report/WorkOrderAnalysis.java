package com.example.demo.service.report;

import com.aspose.cells.*;
import com.aspose.cells.Cell;
import com.aspose.cells.Color;
import com.aspose.cells.Picture;
import com.aspose.cells.Workbook;
import com.example.demo.models.ExitJobOrder;
import com.example.demo.models.JobOrder;
import com.example.demo.models.BandsToJobOrder;
import com.example.demo.models.ProjectProfile;
import com.example.demo.repository.ExitJobOrderRepository;
import com.example.demo.repository.JobOrderRepository;
import com.example.demo.repository.BandsToJobOrderRepository;
import com.example.demo.repository.ProjectProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkOrderAnalysis {

    private final ExitJobOrderRepository exitJobOrderRepository;

    private final ProjectProfileRepository projectProfileRepository;

    private final BandsToJobOrderRepository bandsToJobOrderRepository;

    private final JobOrderRepository jobOrderRepository;

    public InputStreamResource getExcel(
            Long id,
            String fromDate,
            String toDate,
            String status) throws Exception {

        org.apache.poi.ss.usermodel.Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Work Orders Analysis");

        createExcelContent(
                workbook,
                sheet,
                id,
                fromDate,
                toDate,
                status
        );

        for (int i = 0; i <= 8; i++) {
            sheet.autoSizeColumn(i);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return new InputStreamResource(
                new ByteArrayInputStream(out.toByteArray()));
    }

    private void createExcelContent(
            org.apache.poi.ss.usermodel.Workbook workbook,
            Sheet sheet,
            Long id,
            String fromDate,
            String toDate,
            String status) throws Exception {


        CellStyle headerStyle =
                createHeaderStyle(workbook);

        CellStyle dataStyle =
                createDataStyle(workbook);


        CellStyle alternateStyle =
                createAlternateRowStyle(workbook);

        addLogo(workbook, sheet);

        createTitle(sheet, workbook);

        createHeader(
                sheet,
                headerStyle,
                Objects.equals(status, "1")
        );


        DateTimeFormatter inputFormatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd");

        DateTimeFormatter outputFormatter =
                DateTimeFormatter.ofPattern("dd.MM.yy");

        String from = LocalDate
                .parse(fromDate, inputFormatter)
                .format(outputFormatter);

        String to = LocalDate
                .parse(toDate, inputFormatter)
                .format(outputFormatter);


        int row = 7;

        double totalSqm = 0;
        double totalExitSqm = 0;
        double totalDelivered = 0;

        List<JobOrder> jobOrders;

        if (id == 0) {
            if (Objects.equals(status, "0")) {
                jobOrders = jobOrderRepository.findByAllProjectProfileIdByDate(from, to);
            } else {
                jobOrders = jobOrderRepository.findByAllProjectAndDateAndPercentageStatus(from, to, Integer.parseInt(status));
            }
        } else {
            if (Objects.equals(status, "0")) {
                jobOrders = jobOrderRepository.findByProjectProfileIdByDate(id, from, to);
            } else {
                jobOrders = jobOrderRepository.findByProjectAndDateAndPercentageStatus(id, from, to, Integer.parseInt(status));
            }
        }

        for (JobOrder jobOrder : jobOrders) {

            List<BandsToJobOrder> bands =
                    bandsToJobOrderRepository.findByJobOrder_JobOrderNumber(jobOrder.getJobOrderNumber());

            List<ExitJobOrder> exits =
                    exitJobOrderRepository.findByJobOrderId(jobOrder.getJobOrderNumber());

            double sqm = getTotalInSquareMeter(bands);
            double exitSqm = getExitTotalInSquareMeter(exits);

            double delivered =
                    Optional.ofNullable(jobOrder.getTotalDelivered()).orElse(0.0);

            totalSqm += sqm;
            totalExitSqm += exitSqm;
            totalDelivered += delivered;

            writeJobOrderRow(
                    sheet,
                    row,
                    jobOrder,
                    sqm,
                    exitSqm,
                    delivered,
                    dataStyle,
                    alternateStyle,
                    Objects.equals(status, "1")
            );

            row++;
        }

        writeTotalsRow(
                sheet,
                row + 1,
                totalSqm,
                totalExitSqm,
                totalDelivered,
                dataStyle,
                Objects.equals(status, "1")
        );

    }

    private CellStyle createHeaderStyle(org.apache.poi.ss.usermodel.Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);

        style.setFont(font);

        return style;
    }

    private CellStyle createDataStyle(org.apache.poi.ss.usermodel.Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 11);

        style.setFont(font);

        return style;
    }

    private CellStyle createAlternateRowStyle(org.apache.poi.ss.usermodel.Workbook workbook) {

        CellStyle style = createDataStyle(workbook);

        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        return style;
    }

    private void createTitle(Sheet sheet, org.apache.poi.ss.usermodel.Workbook workbook) {

        Row row = sheet.createRow(2);

        org.apache.poi.ss.usermodel.Cell cell = row.createCell(2);
        cell.setCellValue("Work Orders Analysis");

        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);

        cell.setCellStyle(style);

        sheet.addMergedRegion(
                new CellRangeAddress(
                        2, 3,
                        2, 4
                ));
    }

    private void addLogo(
            org.apache.poi.ss.usermodel.Workbook workbook,
            Sheet sheet) throws Exception {

        InputStream is =
                new ClassPathResource("static/ORYX.jpeg")
                        .getInputStream();

        byte[] bytes = is.readAllBytes();

        int pictureIdx =
                workbook.addPicture(
                        bytes,
                        org.apache.poi.ss.usermodel.Workbook.PICTURE_TYPE_JPEG);

        Drawing<?> drawing =
                sheet.createDrawingPatriarch();

        CreationHelper helper =
                workbook.getCreationHelper();

        ClientAnchor anchor =
                helper.createClientAnchor();

        anchor.setCol1(0);
        anchor.setRow1(0);

        org.apache.poi.ss.usermodel.Picture picture =
                drawing.createPicture(anchor, pictureIdx);

        picture.resize(0.6);
    }

    private void createHeader(
            Sheet sheet,
            CellStyle style,
            boolean showPercentage) {

        Row row =
                sheet.createRow(5);

        String[] headers = {
                "Project Name",
                "Project Code",
                "Engineer Name",
                "Work Order",
                "M²",
                "Permitted in M²"
        };

        for (int i = 0; i < headers.length; i++) {

            org.apache.poi.ss.usermodel.Cell cell =
                    row.createCell(i + 2);

            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }

        if (showPercentage) {

            org.apache.poi.ss.usermodel.Cell cell =
                    row.createCell(8);

            cell.setCellValue("Permitted %");
            cell.setCellStyle(style);
        }
    }

    private void writeJobOrderRow(
            Sheet sheet,
            int rowIndex,
            JobOrder job,
            double sqm,
            double exitSqm,
            double delivered,
            CellStyle normalStyle,
            CellStyle alternateStyle,
            boolean showPercentage) {

        CellStyle style =
                rowIndex % 2 == 0
                        ? normalStyle
                        : alternateStyle;

        Row row =
                sheet.createRow(rowIndex);

        createCell(row, 2, job.getProjectName(), style);
        createCell(row, 3, job.getProjectCode(), style);
        createCell(row, 4, job.getEngineerName(), style);
        createCell(row, 5, job.getJobOrderNumber(), style);

        createCell(row, 6, round(sqm), style);
        createCell(row, 7, round(exitSqm), style);

        if (showPercentage) {

            createCell(
                    row,
                    8,
                    String.format("%.2f %%", delivered),
                    style
            );
        }
    }

    private void createCell(
            Row row,
            int column,
            Object value,
            CellStyle style) {

        org.apache.poi.ss.usermodel.Cell cell =
                row.createCell(column);

        if (value instanceof Number) {
            cell.setCellValue(
                    ((Number) value).doubleValue());
        } else {
            cell.setCellValue(
                    String.valueOf(value));
        }

        cell.setCellStyle(style);
    }

    private void writeTotalsRow(
            Sheet sheet,
            int rowIndex,
            double totalSqm,
            double totalExitSqm,
            double totalDelivered,
            CellStyle style,
            boolean showPercentage) {

        Row row =
                sheet.createRow(rowIndex);

        createCell(row, 6, round(totalSqm), style);
        createCell(row, 7, round(totalExitSqm), style);

        if (showPercentage) {

            createCell(
                    row,
                    8,
                    String.format("%.2f %%", totalDelivered),
                    style
            );
        }
    }

    public InputStreamResource getPdf(Long id, String fromDate, String toDate, String status) throws Exception {

        Workbook workbook = new Workbook();
        Worksheet sheet = workbook.getWorksheets().get(0);
        sheet.setDisplayRightToLeft(false);

        configurePage(sheet);

        Style headerStyle = createHeaderStyle(sheet);
        Style dataStyle = createDataStyle(sheet);
        Style alternateStyle = createAlternateRowStyle(workbook);

        createLabels(sheet, id, fromDate,  toDate,  status);
        addLogo(sheet);
        createTitle(sheet);
        createHeader(sheet, headerStyle, Objects.equals(status, "1"));

        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yy");

        String from = LocalDate.parse(fromDate, inputFormatter).format(outputFormatter);
        String to = LocalDate.parse(toDate, inputFormatter).format(outputFormatter);

        List<JobOrder> jobOrders;

        if (id == 0) {
            if (Objects.equals(status, "0")) {
                jobOrders = jobOrderRepository.findByAllProjectProfileIdByDate(from, to);
            } else {
                jobOrders = jobOrderRepository.findByAllProjectAndDateAndPercentageStatus(from, to, Integer.parseInt(status));
            }
        } else {
            if (Objects.equals(status, "0")) {
                jobOrders = jobOrderRepository.findByProjectProfileIdByDate(id, from, to);
            } else {
                jobOrders = jobOrderRepository.findByProjectAndDateAndPercentageStatus(id, from, to, Integer.parseInt(status));
            }
        }
        int row = 7;

        double totalSqm = 0;
        double totalExitSqm = 0;
        double totalDelivered = 0;

        for (JobOrder jobOrder : jobOrders) {

            List<BandsToJobOrder> bands =
                    bandsToJobOrderRepository.findByJobOrder_JobOrderNumber(jobOrder.getJobOrderNumber());

            List<ExitJobOrder> exits =
                    exitJobOrderRepository.findByJobOrderId(jobOrder.getJobOrderNumber());

            double sqm = getTotalInSquareMeter(bands);
            double exitSqm = getExitTotalInSquareMeter(exits);

            double delivered =
                    Optional.ofNullable(jobOrder.getTotalDelivered()).orElse(0.0);

            totalSqm += sqm;
            totalExitSqm += exitSqm;
            totalDelivered += delivered;

            writeJobOrderRow(
                    sheet,
                    row,
                    jobOrder,
                    sqm,
                    exitSqm,
                    delivered,
                    dataStyle,
                    alternateStyle,
                    Objects.equals(status, "1")
            );

            row++;
        }

        writeTotalsRow(
                sheet,
                row + 1,
                totalSqm,
                totalExitSqm,
                totalDelivered,
                dataStyle,
                Objects.equals(status, "1")
        );

        for (int i = 4; i <= row + 1; i++) {
            sheet.getCells().setRowHeight(i, 18);
        }

        sheet.autoFitColumns();


        ByteArrayOutputStream out = new ByteArrayOutputStream();

        workbook.save(out, SaveFormat.PDF);


        return new InputStreamResource(
                new ByteArrayInputStream(out.toByteArray()));

    }

    private void createLabels(Worksheet sheet, long id, String fromDate, String toDate, String status) {

        Cells cells = sheet.getCells();

        Style labelStyle = cells.getStyle();

        labelStyle.getFont().setName("Arial");
        labelStyle.getFont().setBold(true);
        labelStyle.getFont().setSize(10);

        labelStyle.setHorizontalAlignment(TextAlignmentType.LEFT);
        labelStyle.setVerticalAlignment(TextAlignmentType.CENTER);
        String projectProfile;
        if(id ==0){
            projectProfile = "All Projects";
        }else{
            Optional<ProjectProfile> profile = projectProfileRepository.findById(id);
            projectProfile = profile.get().getProjectName();
        }

        switch (status) {
            case "0" -> status = "All";
            case "1" -> status = "%";
            case "2" -> status = "Under Fabrication";
            case null, default -> status = "Closed";
        }

        cells.get("B1").putValue("Project: " + projectProfile);
        cells.get("B1").setStyle(labelStyle);

//        cells.get("C1").putValue(projectProfile);
//        cells.get("C1").setStyle(labelStyle);

        cells.get("C1").putValue("Status: " + status );
        cells.get("C1").setStyle(labelStyle);

        cells.get("D1").putValue("From: " + fromDate);
        cells.get("D1").setStyle(labelStyle);

//        cells.get("C3").putValue(fromDate);
//        cells.get("C3").setStyle(labelStyle);

        cells.get("E1").putValue("To: " + toDate);
        cells.get("E1").setStyle(labelStyle);

//        cells.get("G3").putValue(toDate);
//        cells.get("G3").setStyle(labelStyle);

    }

    private void configurePage(Worksheet sheet) {

        PageSetup pageSetup = sheet.getPageSetup();

        pageSetup.setOrientation(PageOrientationType.LANDSCAPE);

        pageSetup.setFitToPagesWide(1);
        pageSetup.setFitToPagesTall(0);

        pageSetup.setFooter(1, "&B&12Page &P of &N");

        pageSetup.setTopMargin(1);
        pageSetup.setBottomMargin(1);
        pageSetup.setLeftMargin(1);
        pageSetup.setRightMargin(1);
    }

    private Style createHeaderStyle(Worksheet sheet) {

        Style style = sheet.getCells().get("A1").getStyle();

        style.setHorizontalAlignment(TextAlignmentType.CENTER);
        style.setVerticalAlignment(TextAlignmentType.CENTER);

        style.getFont().setBold(true);
        style.getFont().setSize(12);

        style.setBorder(BorderType.TOP_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.BOTTOM_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.LEFT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.RIGHT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        return style;
    }

    private Style createDataStyle(Worksheet sheet) {

        Style style = sheet.getCells().get("A1").getStyle();

        style.setHorizontalAlignment(TextAlignmentType.CENTER);
        style.setVerticalAlignment(TextAlignmentType.CENTER);

        style.getFont().setSize(11);

        style.setBorder(BorderType.TOP_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.BOTTOM_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.LEFT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.RIGHT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        return style;
    }

    private Style createAlternateRowStyle(Workbook workbook) {

        Style style = workbook.createStyle();

        style.setPattern(BackgroundType.SOLID);
        style.setForegroundColor(Color.getLightGray());

        style.setHorizontalAlignment(TextAlignmentType.CENTER);
        style.setVerticalAlignment(TextAlignmentType.CENTER);

        style.getFont().setSize(11);

        style.setBorder(BorderType.TOP_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.BOTTOM_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.LEFT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        style.setBorder(BorderType.RIGHT_BORDER,
                CellBorderType.THIN,
                Color.getBlack());

        return style;
    }

    private void addLogo(Worksheet sheet) throws Exception {

        InputStream imageStream =
                new ClassPathResource("static/ORYX.jpeg").getInputStream();

        int pictureIndex =
                sheet.getPictures().add(0, 7, imageStream);

        Picture picture =
                sheet.getPictures().get(pictureIndex);

        picture.setPlacement(PlacementType.MOVE);

        picture.setWidthScale(60);
        picture.setHeightScale(40);
    }

    private void createTitle(Worksheet sheet) {

        Cells cells = sheet.getCells();

        cells.merge(2, 2, 2, 3);

        Cell cell = cells.get(2, 2);

        cell.putValue("Work Orders Analysis");

        Style style = cell.getStyle();

        style.getFont().setBold(true);
        style.getFont().setSize(16);

        style.setHorizontalAlignment(TextAlignmentType.CENTER);

        cell.setStyle(style);
    }

    private void createHeader(
            Worksheet sheet,
            Style style,
            boolean showPercentage) {

        String[] headers = {
                "Project Name",
                "Project Code",
                "Engineer Name",
                "Work Order",
                "M²",
                "Permitted in M²"
        };

        for (int i = 0; i < headers.length; i++) {

            Cell cell = sheet.getCells().get(5, i + 2);

            cell.putValue(headers[i]);

            cell.setStyle(style);
        }

        if (showPercentage) {

            Cell cell = sheet.getCells().get(5, 8);

            cell.putValue("Permitted %");

            cell.setStyle(style);
        }
    }

    private void writeJobOrderRow(
            Worksheet sheet,
            int row,
            JobOrder job,
            double sqm,
            double exitSqm,
            double delivered,
            Style normalStyle,
            Style alternateStyle,
            boolean showPercentage) {

        Style style = (row % 2 == 0) ? normalStyle : alternateStyle;

        Cells cells = sheet.getCells();

        writeCell(cells, row, 2, job.getProjectName(), style);
        writeCell(cells, row, 3, job.getProjectCode(), style);
        writeCell(cells, row, 4, job.getEngineerName(), style);
        writeCell(cells, row, 5, job.getJobOrderNumber(), style);

        writeCell(cells, row, 6, round(sqm), style);
        writeCell(cells, row, 7, round(exitSqm), style);

        if (showPercentage) {
            writeCell(cells, row, 8,
                    String.format("%.2f %%", delivered),
                    style);
        }
    }

    private void writeTotalsRow(
            Worksheet sheet,
            int row,
            double totalSqm,
            double totalExitSqm,
            double totalDelivered,
            Style style,
            boolean showPercentage) {

        Cells cells = sheet.getCells();

        writeCell(cells, row, 6, round(totalSqm), style);
        writeCell(cells, row, 7, round(totalExitSqm), style);

        if (showPercentage) {
            writeCell(
                    cells,
                    row,
                    8,
                    String.format("%.2f %%", totalDelivered),
                    style
            );
        }
    }

    private void writeCell(
            Cells cells,
            int row,
            int column,
            Object value,
            Style style) {

        Cell cell = cells.get(row, column);

        cell.putValue(value);

        cell.setStyle(style);
    }

    private double round(double value) {

        return BigDecimal
                .valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private double getExitTotalInSquareMeter(
            List<ExitJobOrder> list) {

        if (list == null || list.isEmpty())
            return 0;

        return list.stream()

                .mapToDouble(item ->

                        item.getQuantity()

                                * Double.parseDouble(item.getHeight())

                                * Double.parseDouble(item.getWidth())

                                / 10000

                ).sum();
    }

    private double getTotalInSquareMeter(List<BandsToJobOrder> list) {

        if (list == null || list.isEmpty())
            return 0;

        return list.stream()

                .mapToDouble(item ->

                        item.getMainQuantity()

                                * item.getRepetition()

                                * Double.parseDouble(item.getHeight())

                                * Double.parseDouble(item.getWidth())

                                / 10000

                ).sum();
    }

    public InputStreamResource getReport(Long id, String fromDate, String toDate, String status, int fileFlag) throws Exception {

        if(fileFlag == 1){
           return getPdf( id,  fromDate,  toDate,  status);
        }else{
           return getExcel( id,  fromDate,  toDate,  status);
        }
    }
}
