package com.example.demo.service.report;

import com.aspose.cells.*;
import com.aspose.cells.Color;
import com.aspose.cells.Font;
import com.aspose.cells.Picture;
import com.example.demo.models.Band;
import com.example.demo.repository.ExitJobOrderRepository;
import com.example.demo.repository.BandsRepository;
import com.example.demo.repository.BandsToJobOrderRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFPrintSetup;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

@Service
public class RestQuantityForRaws {

    @Autowired
    BandsRepository bandsRepository;

    @Autowired
    BandsToJobOrderRepository bandsToJobOrderRepository;

    @Autowired
    ExitJobOrderRepository exitJobOrderRepository;

    public InputStreamResource buildReport(Long id) {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("rest quantity");
            sheet.setRightToLeft(false);

            XSSFPrintSetup printSetup = (XSSFPrintSetup) sheet.getPrintSetup();
            printSetup.setLandscape(true);

//            Font font = workbook.createFont();
//            font.setBold(true);
            // Header
            Row firstRow = sheet.createRow(0);

            CellStyle cellStyle = workbook.createCellStyle();
//            cellStyle.setFont(font);
            cellStyle.setAlignment(HorizontalAlignment.CENTER);

            int widthInCharacters = 12;
            sheet.setColumnWidth(0, widthInCharacters * 256);
            sheet.setColumnWidth(1, widthInCharacters * 256);
            sheet.setColumnWidth(2, widthInCharacters * 256);
            sheet.setColumnWidth(3, widthInCharacters * 256);
            sheet.setColumnWidth(4, widthInCharacters * 256);
            sheet.setColumnWidth(5, widthInCharacters * 256);
            sheet.setColumnWidth(6, widthInCharacters * 256);
            sheet.setColumnWidth(7, widthInCharacters * 256);
            sheet.setColumnWidth(8, widthInCharacters * 256);
            sheet.setColumnWidth(9, widthInCharacters * 256);
            sheet.setColumnWidth(10, widthInCharacters * 256);
            sheet.setColumnWidth(11, widthInCharacters * 256);
            sheet.setColumnWidth(12, widthInCharacters * 256);
            sheet.setColumnWidth(13, widthInCharacters * 256);
            sheet.setColumnWidth(14, widthInCharacters * 256);
            sheet.setColumnWidth(15, widthInCharacters * 256);
            sheet.setColumnWidth(16, widthInCharacters * 256);

            Cell firstRow01 = firstRow.createCell(0);
            Cell firstRow1 = firstRow.createCell(1);
            Cell firstRow2 = firstRow.createCell(2);
            Cell firstRow3 = firstRow.createCell(3);
            Cell firstRow4 = firstRow.createCell(4);
            Cell firstRow5 = firstRow.createCell(5);
            Cell firstRow6 = firstRow.createCell(6);
            Cell firstRow7 = firstRow.createCell(7);
            Cell firstRow8 = firstRow.createCell(8);
            Cell firstRow9 = firstRow.createCell(9);
            Cell firstRow10 = firstRow.createCell(10);
            Cell firstRow11 = firstRow.createCell(11);
            Cell firstRow12 = firstRow.createCell(12);
            Cell firstRow13 = firstRow.createCell(13);
            Cell firstRow14 = firstRow.createCell(14);
            Cell firstRow15 = firstRow.createCell(15);
            Cell firstRow16 = firstRow.createCell(16);
            Cell firstRow17 = firstRow.createCell(17);

            firstRow.createCell(0).setCellValue("Project Name");
            firstRow01.setCellStyle(cellStyle);
            firstRow.createCell(1).setCellValue("Project Code");
            firstRow1.setCellStyle(cellStyle);
            firstRow.createCell(2).setCellValue("Engineer Name");
            firstRow2.setCellStyle(cellStyle);
            firstRow.createCell(3).setCellValue("Pand Code");
            firstRow3.setCellStyle(cellStyle);
            firstRow.createCell(4).setCellValue("Description");
            firstRow4.setCellStyle(cellStyle);

            firstRow.createCell(5).setCellValue("Material");
            firstRow8.setCellStyle(cellStyle);
            firstRow.createCell(6).setCellValue("Material used");
            firstRow9.setCellStyle(cellStyle);
            firstRow.createCell(7).setCellValue("Finishing");
            firstRow10.setCellStyle(cellStyle);
            firstRow.createCell(8).setCellValue("Thickness");
            firstRow11.setCellStyle(cellStyle);
            firstRow.createCell(9).setCellValue("Height");
            firstRow12.setCellStyle(cellStyle);
            firstRow.createCell(10).setCellValue("Width");
            firstRow13.setCellStyle(cellStyle);

            firstRow.createCell(11).setCellValue("Unit");
            firstRow6.setCellStyle(cellStyle);

            firstRow.createCell(12).setCellValue("Quantity");
            firstRow14.setCellStyle(cellStyle);

            firstRow.createCell(13).setCellValue("Rest Quantity");
            firstRow5.setCellStyle(cellStyle);

            firstRow.createCell(14).setCellValue("Total Job Orders");
            firstRow15.setCellStyle(cellStyle);

            firstRow.createCell(15).setCellValue("Total permit");
            firstRow16.setCellStyle(cellStyle);

            firstRow.createCell(16).setCellValue("Rest In Job Order");
            firstRow17.setCellStyle(cellStyle);

            int rowIdx = 1;


            List<String> rawTypes = bandsRepository.getRawsBandByProjectId(id);


            for (int k = 0; k < rawTypes.size(); k++) {

                List<Band> bands = bandsRepository.getBandByRawType(id, rawTypes.get(k));

                double result1 = 0.0;
                double result2 = 0.0;
                double result3 = 0.0;
                double result4 = 0.0;
                double result5 = 0.0;

                for (Band band : bands) {

                    Row row = sheet.createRow(rowIdx);
                    Cell cellRawType = row.createCell(0);
                    cellRawType.setCellValue(band.getProjectName());
                    cellRawType.setCellStyle(cellStyle);

                    Cell projectCode = row.createCell(1);
                    projectCode.setCellValue(band.getProjectCode());
                    projectCode.setCellStyle(cellStyle);

                    Cell engName = row.createCell(2);
                    engName.setCellValue(band.getEngineerName());
                    engName.setCellStyle(cellStyle);

                    Cell pandCode = row.createCell(3);
                    pandCode.setCellValue(band.getBandCode());
                    pandCode.setCellStyle(cellStyle);

                    Cell discription = row.createCell(4);
                    discription.setCellValue(band.getDescription());
                    discription.setCellStyle(cellStyle);

                    Cell rawType = row.createCell(5);
                    rawType.setCellValue(band.getRawType());
                    rawType.setCellStyle(cellStyle);

                    Cell rawUsed = row.createCell(6);
                    rawUsed.setCellValue(band.getRawUsed());
                    rawUsed.setCellStyle(cellStyle);

                    Cell finishType = row.createCell(7);
                    finishType.setCellValue(band.getFinishType());
                    finishType.setCellStyle(cellStyle);

                    Cell thickness = row.createCell(8);
                    thickness.setCellValue(band.getThickness());
                    thickness.setCellStyle(cellStyle);

                    Cell height = row.createCell(9);
                    height.setCellValue(band.getHeight());
                    height.setCellStyle(cellStyle);

                    Cell width = row.createCell(10);
                    width.setCellValue(band.getWidth());
                    width.setCellStyle(cellStyle);

                    Cell unit = row.createCell(11);
                    unit.setCellValue(band.getUnit());
                    unit.setCellStyle(cellStyle);

                    Cell mainQuantity = row.createCell(12);
                    mainQuantity.setCellValue(band.getMainQuantity());
                    mainQuantity.setCellStyle(cellStyle);

                    result1 += band.getMainQuantity();

                    Cell restQuantity = row.createCell(13);
                    restQuantity.setCellValue(band.getRestQuantity());
                    restQuantity.setCellStyle(cellStyle);

                    result2 += band.getRestQuantity();

                    Double restTotalAmount = bandsToJobOrderRepository.sumMainTotalByRawTypeAndThickness(band.getProjectProfile().getId(), band.getBandCode(), band.getRawType(), band.getThickness());

                    if (restTotalAmount == null) {
                        restTotalAmount = 0.0;
                    }

                    Cell totalQuantity = row.createCell(15);
                    totalQuantity.setCellValue(restTotalAmount);
                    totalQuantity.setCellStyle(cellStyle);

                    result3 += restTotalAmount;

                    Double totalAmount = exitJobOrderRepository.sumTotalByRawTypeAndThickness(band.getProjectCode(), band.getBandCode(), band.getRawType(), band.getThickness());

                    if (totalAmount == null) {
                        totalAmount = 0.0;
                    }

                    Cell finalProducted = row.createCell(16);
                    finalProducted.setCellValue(totalAmount);
                    finalProducted.setCellStyle(cellStyle);

                    result4 += totalAmount;


                    Cell restInJobOrder = row.createCell(17);
                    restInJobOrder.setCellValue(restTotalAmount - totalAmount);
                    restInJobOrder.setCellStyle(cellStyle);

                    result5 += (restTotalAmount - totalAmount);

                    rowIdx++;

                }

                Row rowResult = sheet.createRow(rowIdx);

                Cell totalMainQuantity = rowResult.createCell(13);
                totalMainQuantity.setCellValue(result1);
                totalMainQuantity.setCellStyle(cellStyle);

                Cell totalRestQuantity = rowResult.createCell(14);
                totalRestQuantity.setCellValue(result2);
                totalRestQuantity.setCellStyle(cellStyle);

                Cell totalQuantity = rowResult.createCell(15);
                totalQuantity.setCellValue(result3);
                totalQuantity.setCellStyle(cellStyle);

                Cell totalFinalProducted = rowResult.createCell(16);
                totalFinalProducted.setCellValue(result4);
                totalFinalProducted.setCellStyle(cellStyle);

                Cell totalRestInJobOrder = rowResult.createCell(17);
                totalRestInJobOrder.setCellValue(result5);
                totalRestInJobOrder.setCellStyle(cellStyle);

                rowIdx += 2;
            }

            System.out.println("////////////////////////////");
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);
            sheet.autoSizeColumn(4);
            sheet.autoSizeColumn(5);
            sheet.autoSizeColumn(6);
            sheet.autoSizeColumn(7);
            sheet.autoSizeColumn(8);
            sheet.autoSizeColumn(9);
            sheet.autoSizeColumn(10);
            sheet.autoSizeColumn(11);
            sheet.autoSizeColumn(12);
            sheet.autoSizeColumn(13);
            sheet.autoSizeColumn(14);
            sheet.autoSizeColumn(15);
            sheet.autoSizeColumn(16);
            sheet.autoSizeColumn(17);

            ByteArrayOutputStream fileOut = new ByteArrayOutputStream();
            workbook.write(fileOut);
            workbook.close();

            return new InputStreamResource(
                    new ByteArrayInputStream(fileOut.toByteArray()));

        } catch (Exception e) {
            System.out.println("catch");
        }
        return null;
    }

    public InputStreamResource getPdf(Long id) throws Exception {

        com.aspose.cells.Workbook workbook = new com.aspose.cells.Workbook();
        WorksheetCollection worksheets = workbook.getWorksheets();
        Worksheet sheet = worksheets.get(0);
        sheet.setDisplayRightToLeft(false);

        PageSetup pageSetup = sheet.getPageSetup();
        pageSetup.setOrientation(PageOrientationType.LANDSCAPE);
        pageSetup.setFooter(1, "Page &P of &N");
        pageSetup.setFitToPagesWide(1); // Fit to 1 page width
        pageSetup.setFitToPagesTall(0); // Set to 0 for automatic height

        pageSetup.setTopMargin(1);
        pageSetup.setBottomMargin(1);
        pageSetup.setLeftMargin(1);
        pageSetup.setRightMargin(1);

        Style tableHeaderStyle = sheet.getCells().get("C1").getStyle();
        tableHeaderStyle.setHorizontalAlignment(TextAlignmentType.CENTER);
        tableHeaderStyle.setVerticalAlignment(TextAlignmentType.CENTER);
//        tableHeaderStyle.getFont().setItalic(true);
        tableHeaderStyle.getFont().setSize(12);
        tableHeaderStyle.getFont().setBold(false);
        tableHeaderStyle.setBorder(BorderType.TOP_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
        tableHeaderStyle.setBorder(BorderType.BOTTOM_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
        tableHeaderStyle.setBorder(BorderType.LEFT_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
        tableHeaderStyle.setBorder(BorderType.RIGHT_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());

//        Style tableHeaderStyle2 = sheet.getCells().get("C1").getStyle();
//        tableHeaderStyle2.setHorizontalAlignment(TextAlignmentType.CENTER);
//        tableHeaderStyle2.setVerticalAlignment(TextAlignmentType.CENTER);
//        tableHeaderStyle2.getFont().setItalic(true);
//        tableHeaderStyle2.getFont().setSize(9);
//        tableHeaderStyle2.getFont().setBold(false);
//        tableHeaderStyle2.setBorder(BorderType.TOP_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
//        tableHeaderStyle2.setBorder(BorderType.BOTTOM_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
//        tableHeaderStyle2.setBorder(BorderType.LEFT_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());
//        tableHeaderStyle2.setBorder(BorderType.RIGHT_BORDER, CellBorderType.THIN, com.aspose.cells.Color.getBlack());

        Style discriptionDataStyle = sheet.getCells().get("F3").getStyle();
        discriptionDataStyle.setHorizontalAlignment(TextAlignmentType.CENTER);
        discriptionDataStyle.setVerticalAlignment(TextAlignmentType.CENTER);
        discriptionDataStyle.getFont().setSize(11);


        Style shadowStyle = workbook.createStyle();
        shadowStyle.setPattern(BackgroundType.SOLID);
        shadowStyle.setForegroundColor(Color.getDarkGray());
        shadowStyle.setHorizontalAlignment(TextAlignmentType.CENTER);
        shadowStyle.getFont().setSize(11);

        sheet.getCells().get("A5").putValue("Pand Code");
        sheet.getCells().get("A5").setStyle(tableHeaderStyle);

        sheet.getCells().get("B5").putValue("Description");
        sheet.getCells().get("B5").setStyle(tableHeaderStyle);

        sheet.getCells().get("C5").putValue("Material");
        sheet.getCells().get("C5").setStyle(tableHeaderStyle);

//        sheet.getCells().get("D5").putValue("Material used");
//        sheet.getCells().get("D5").setStyle(tableHeaderStyle);

        sheet.getCells().get("D5").putValue("Finishing");
        sheet.getCells().get("D5").setStyle(tableHeaderStyle);

        sheet.getCells().get("E5").putValue("Thickness");
        sheet.getCells().get("E5").setStyle(tableHeaderStyle);

//        sheet.getCells().get("F5").putValue("Height");
//        sheet.getCells().get("F5").setStyle(tableHeaderStyle);
//
//        sheet.getCells().get("G5").putValue("Width");
//        sheet.getCells().get("G5").setStyle(tableHeaderStyle);

        sheet.getCells().get("F5").putValue("Unit");
        sheet.getCells().get("F5").setStyle(tableHeaderStyle);

        sheet.getCells().get("G5").putValue("Quantity");
        sheet.getCells().get("G5").setStyle(tableHeaderStyle);

        sheet.getCells().get("H5").putValue("Rest Quantity");
        sheet.getCells().get("H5").setStyle(tableHeaderStyle);

        sheet.getCells().get("I5").putValue("Total Work Order");
        sheet.getCells().get("I5").setStyle(tableHeaderStyle);

        sheet.getCells().get("J5").putValue("Total Permit");
        sheet.getCells().get("J5").setStyle(tableHeaderStyle);

        sheet.getCells().get("K5").putValue("Rest In Work Order");
        sheet.getCells().get("K5").setStyle(tableHeaderStyle);

        InputStream imageStream = new ClassPathResource("static/ORYX.jpeg").getInputStream();

        // Add the image to the worksheet (X, Y coordinates in pixels)
        // Place the image inside the merged cells (A1:C5)
        int pictureIndex = sheet.getPictures().add(0, 8, imageStream);

        // Get the added picture
        Picture picture = sheet.getPictures().get(pictureIndex);

        // Optionally, set the picture to fit within the merged area
        picture.setPlacement(PlacementType.MOVE);
        picture.setWidthScale(80); // Scale the image to fit width
        picture.setHeightScale(40);

        Cells cells = sheet.getCells();
        cells.merge(1, 4, 2, 4);

        // Assign a value to the merged cell
//        cells.get(3, 4).setValue("اجمالى الكميات بالوحدات");
//        sheet.getCells().get("E3").setStyle(titleStyle);

        com.aspose.cells.Cell mergedCell = cells.get(1, 4);
        mergedCell.setValue("Rest Quantity By Material");

        // Modify the style to set font size to 16
        Style style = mergedCell.getStyle();
        Font font = style.getFont();
        font.setSize(20);
        mergedCell.setStyle(style);

        int rowIdx = 7;


        List<String> rawTypes = bandsRepository.getRawsBandByProjectId(id);

        for (String rawType : rawTypes) {

            List<Band> bands = bandsRepository.getBandByRawType(id, rawType);

            Double result1 = 0.0;
            Double result2 = 0.0;
            Double result3 = 0.0;
            Double result4 = 0.0;
            Double result5 = 0.0;

            for (int i = 0; i < bands.size(); i++) {

                if (i == 0) {
                    sheet.getCells().get("A1").putValue("Project Name");
                    sheet.getCells().get("A1").setStyle(discriptionDataStyle);

                    sheet.getCells().get("B1").putValue(bands.getFirst().getProjectName());
                    sheet.getCells().get("B1").setStyle(discriptionDataStyle);

                    sheet.getCells().get("A3").putValue("Project Code");
                    sheet.getCells().get("A3").setStyle(discriptionDataStyle);

                    sheet.getCells().get("B3").putValue(bands.getFirst().getProjectCode());
                    sheet.getCells().get("B3").setStyle(discriptionDataStyle);

                    sheet.getCells().get("D1").putValue("Engineer Name");
                    sheet.getCells().get("D1").setStyle(discriptionDataStyle);

                    sheet.getCells().get("F1").putValue(bands.getFirst().getEngineerName());
                    sheet.getCells().get("F1").setStyle(discriptionDataStyle);
                }

                sheet.getCells().get("A" + rowIdx).putValue(bands.get(i).getBandCode());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("A" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("A" + rowIdx).setStyle(discriptionDataStyle);
                }

                sheet.getCells().get("B" + rowIdx).putValue(bands.get(i).getDescription());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("B" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("B" + rowIdx).setStyle(discriptionDataStyle);
                }


                sheet.getCells().get("C" + rowIdx).putValue(bands.get(i).getRawType());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("C" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("C" + rowIdx).setStyle(discriptionDataStyle);
                }

//                sheet.getCells().get("D" + rowIdx).putValue(pands.get(i).getRawUsed());
//                if (rowIdx % 2 != 0) {
//                    sheet.getCells().get("D" + rowIdx).setStyle(shadowStyle);
//                } else {
//                    sheet.getCells().get("D" + rowIdx).setStyle(discriptionDataStyle);
//                }

                sheet.getCells().get("D" + rowIdx).putValue(bands.get(i).getFinishType());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("D" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("D" + rowIdx).setStyle(discriptionDataStyle);
                }

                sheet.getCells().get("E" + rowIdx).putValue(bands.get(i).getThickness());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("E" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("E" + rowIdx).setStyle(discriptionDataStyle);
                }


//                sheet.getCells().get("F" + rowIdx).putValue(pands.get(i).getHeight());
//                if (rowIdx % 2 != 0) {
//                    sheet.getCells().get("F" + rowIdx).setStyle(shadowStyle);
//                } else {
//                    sheet.getCells().get("F" + rowIdx).setStyle(discriptionDataStyle);
//                }
//
//                sheet.getCells().get("G" + rowIdx).putValue(pands.get(i).getWidth());
//                if (rowIdx % 2 != 0) {
//                    sheet.getCells().get("G" + rowIdx).setStyle(shadowStyle);
//                } else {
//                    sheet.getCells().get("G" + rowIdx).setStyle(discriptionDataStyle);
//                }

                sheet.getCells().get("F" + rowIdx).putValue(bands.get(i).getUnit());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("F" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("F" + rowIdx).setStyle(discriptionDataStyle);
                }

                sheet.getCells().get("G" + rowIdx).putValue(bands.get(i).getTotalQuantity());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("G" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("G" + rowIdx).setStyle(discriptionDataStyle);
                }

                result1 += bands.get(i).getTotalQuantity();

                sheet.getCells().get("H" + rowIdx).putValue(bands.get(i).getRestQuantity());
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("H" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("H" + rowIdx).setStyle(discriptionDataStyle);
                }

                result2 += bands.get(i).getRestQuantity();

                Double restTotalAmount = bandsToJobOrderRepository.sumMainTotalByRawTypeAndThickness(bands.get(i).getProjectProfile().getId(), bands.get(i).getBandCode(), bands.get(i).getRawType(), bands.get(i).getThickness());

                if (restTotalAmount == null) {
                    restTotalAmount = 0.0;
                }

                sheet.getCells().get("I" + rowIdx).putValue(restTotalAmount);
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("I" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("I" + rowIdx).setStyle(discriptionDataStyle);
                }

                result3 += restTotalAmount;

                Double totalAmount = exitJobOrderRepository.sumTotalByRawTypeAndThickness(bands.get(i).getProjectCode(), bands.get(i).getBandCode(), bands.get(i).getRawType(), bands.get(i).getThickness());

                if (totalAmount == null) {
                    totalAmount = 0.0;
                }

                sheet.getCells().get("J" + rowIdx).putValue(totalAmount);
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("J" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("J" + rowIdx).setStyle(discriptionDataStyle);
                }

                result4 += totalAmount;

                sheet.getCells().get("K" + rowIdx).putValue(restTotalAmount - totalAmount);
                if (rowIdx % 2 != 0) {
                    sheet.getCells().get("K" + rowIdx).setStyle(shadowStyle);
                } else {
                    sheet.getCells().get("K" + rowIdx).setStyle(discriptionDataStyle);
                }

                result5 += (restTotalAmount - totalAmount);

                rowIdx++;

            }

            sheet.getCells().get("G" + rowIdx).putValue(result1);
            if (rowIdx % 2 != 0) {
                sheet.getCells().get("G" + rowIdx).setStyle(shadowStyle);
            } else {
                sheet.getCells().get("G" + rowIdx).setStyle(discriptionDataStyle);
            }
            sheet.getCells().get("H" + rowIdx).putValue(result2);
            if (rowIdx % 2 != 0) {
                sheet.getCells().get("H" + rowIdx).setStyle(shadowStyle);
            } else {
                sheet.getCells().get("H" + rowIdx).setStyle(discriptionDataStyle);
            }
            sheet.getCells().get("I" + rowIdx).putValue(result3);
            if (rowIdx % 2 != 0) {
                sheet.getCells().get("I" + rowIdx).setStyle(shadowStyle);
            } else {
                sheet.getCells().get("I" + rowIdx).setStyle(discriptionDataStyle);
            }
            sheet.getCells().get("J" + rowIdx).putValue(result4);
            if (rowIdx % 2 != 0) {
                sheet.getCells().get("J" + rowIdx).setStyle(shadowStyle);
            } else {
                sheet.getCells().get("J" + rowIdx).setStyle(discriptionDataStyle);
            }
            sheet.getCells().get("K" + rowIdx).putValue(result5);
            if (rowIdx % 2 != 0) {
                sheet.getCells().get("K" + rowIdx).setStyle(shadowStyle);
            } else {
                sheet.getCells().get("K" + rowIdx).setStyle(discriptionDataStyle);
            }

            rowIdx += 2;
        }

        for (int i = 4; i < rowIdx; i++) {
            sheet.getCells().setRowHeight(i, 18);
        }

        //////////////////////////////////////////////////////////////////////
        // Adjust column widths to fit content
        sheet.autoFitColumns();


        ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
        workbook.save(pdfOutputStream, SaveFormat.PDF); // Save as PDF

        // 4. Return the PDF as a response
        ByteArrayInputStream pdfInputStream = new ByteArrayInputStream(pdfOutputStream.toByteArray());

        return new InputStreamResource(pdfInputStream);
    }

    public InputStreamResource getReport(Long id, int fileFlag) throws Exception {
        if(fileFlag == 1){
            return getPdf( id);
        }else{
            return buildReport( id);
        }
    }
}