package com.example.demo.controllers;

import com.example.demo.service.report.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")

@RestController
@RequestMapping("/api/reports")
@Slf4j
public class ReportsController {

    @Autowired
    RestQuantityInPandsService restQuantityInPandsService;
    @Autowired
    RestQuantityForJobOrders restQuantityForJobOrders;

    @Autowired
    RestQuantityForRaws restQuantityForRaws;

    @Autowired
    QualityForJobOrder qualityForJobOrder;

    @Autowired
    WorkOrderAnalysis workOrdersAnalysis;

    @GetMapping("/downloadPDF/{id}/{flag}/{fileFlag}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InputStreamResource> downLoadPdf(
                                                           @PathVariable(value = "id") Long id,
                                                           @PathVariable(value = "flag") int flag,
                                                           @PathVariable(value = "fileFlag") int fileFlag,
                                                           @RequestParam(required = false) String fromDate,
                                                           @RequestParam(required = false) String toDate,
                                                           @RequestParam(required = false) String status) {
        try {
            InputStreamResource pdfBytes ;
            if (flag == 1) {
                 pdfBytes = restQuantityInPandsService.getReport(id,fileFlag);
            } else if (flag == 2) {
                pdfBytes = restQuantityForJobOrders.getReport(id,fileFlag);
            } else if (flag == 3) {
                pdfBytes = restQuantityForRaws.getReport(id,fileFlag);
            } else if (flag == 4){
                pdfBytes = qualityForJobOrder.getReport(id,fileFlag);
            }else{
                pdfBytes = workOrdersAnalysis.getReport(id, fromDate, toDate, status,fileFlag);
            }

            if(fileFlag == 0){
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=WorkOrdersAnalysis.xlsx")
                        .contentType(MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                        .body(pdfBytes);
            }else{
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(pdfBytes);
            }

        } catch (Exception e) {
            log.error("downLoadPdf Exception: {} ", e.getMessage());
            return null;
        }
    }
}
