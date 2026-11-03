package com.example.demo.controllers;

import com.example.demo.DTO.MaterialIssueRequestDto;
import com.example.demo.models.JobOrder;
import com.example.demo.models.MaterialIssueRequest;
import com.example.demo.repository.JobOrderRepository;
import com.example.demo.repository.MaterialIssueRequestReporitory;
import com.example.demo.service.MaterialIssuerService;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")

@RestController
@RequestMapping("/api/file")
public class MaterialIssuerController {

    MaterialIssuerService materialIssuerService;

    MaterialIssueRequestReporitory materialIssueRequestReporitory;

    JobOrderRepository jobOrderRepository;

    public MaterialIssuerController(MaterialIssuerService materialIssuerService, MaterialIssueRequestReporitory materialIssueRequestReporitory,JobOrderRepository jobOrderRepository) {
        this.materialIssuerService = materialIssuerService;
        this.materialIssueRequestReporitory = materialIssueRequestReporitory;
        this.jobOrderRepository = jobOrderRepository;
    }

    @PostMapping("/exportMaterialIssuer")
    public ResponseEntity<byte[]> export(
            @RequestBody MaterialIssueRequestDto dto)
            throws Exception {

        byte[] pdf = materialIssuerService.export(dto);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=material-request.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/exportSalesMaterialIssuer")
    public ResponseEntity<byte[]> generateExcelToPdf(@RequestParam(name = "jobOrderNumber") String id) throws Exception {
        // 1. Create an Excel workbook in memory
        byte[] pdf = materialIssuerService.exportToSales(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=converted.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/getSalesMaterialIssuer")
    public ResponseEntity<List<MaterialIssueRequest>> getSalesMaterialIssuer(@RequestParam(name = "jobOrderNumber") String jobOrderNumber) {

        return new ResponseEntity<>(materialIssueRequestReporitory.findAllByWorkOrderNo(jobOrderNumber), HttpStatus.OK);
    }

    @GetMapping("/getOpenMaterialIssuer")
    public ResponseEntity<List<MaterialIssueRequest>> getOpenMaterialIssuer() {
        return new ResponseEntity<>(materialIssueRequestReporitory.findByStoreManagerTrue(), HttpStatus.OK);
    }

    @GetMapping("/getOpenGeneralManagerMaterialIssuer")
    public ResponseEntity<List<MaterialIssueRequest>> getOpenGeneralManagerMaterialIssuer() {
        return new ResponseEntity<>(materialIssueRequestReporitory.findByGeneralManagerTrue(), HttpStatus.OK);
    }

    @PostMapping("/finishMaterialIssuer")
    public ResponseEntity<?> finishMaterialIssuer(@RequestParam(name = "jobOrderNumber") String jobOrderNumber) {
        return new ResponseEntity<>(materialIssueRequestReporitory.updateStoreManagerByWorkOrderNo(jobOrderNumber), HttpStatus.OK);
    }

    @PostMapping("/generalManagerMaterialIssuerApproval")
    public ResponseEntity<?> generalManagerApproval(@RequestParam(name = "jobOrderNumber") String jobOrderNumber) {
        return new ResponseEntity<>(materialIssueRequestReporitory.generalManagerApproval(jobOrderNumber), HttpStatus.OK);
    }
}
