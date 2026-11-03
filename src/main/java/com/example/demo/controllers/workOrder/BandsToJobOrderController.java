package com.example.demo.controllers.workOrder;

import com.example.demo.DTO.BandToJobOrderRequestDTO;
import com.example.demo.DTO.MarbleItemRequestDto;
import com.example.demo.DTO.UnderFabricationAnalysisDTO;
import com.example.demo.models.*;
import com.example.demo.payload.CheckLimitResponse;
import com.example.demo.payload.excel.message.ResponseMessage;
import com.example.demo.service.ExcelFileService;
import com.example.demo.service.workOrder.BandsToJobOrderService;
import com.example.demo.service.workOrder.PreviewJobOrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;

//@CrossOrigin(origins = "http://192.168.1.249:4200")
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/pandsToJobOrder")
@Slf4j
public class BandsToJobOrderController {

    private static final Logger logger = LoggerFactory.getLogger(BandsToJobOrderController.class);

    @Autowired
    BandsToJobOrderService bandsToJobOrderService;

    @Autowired
    ExcelFileService excelFileService;

    @Autowired
    PreviewJobOrderService previewJobOrderService;

    @GetMapping("/all/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<BandsToJobOrder> getByJobOrder(@PathVariable("id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            BandsToJobOrder bandsToJobOrders = bandsToJobOrderService.getByJobOrderId(id);

            return new ResponseEntity<>(bandsToJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            log.error("getByJobOrder Exception: {} ", e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/jobOrder")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<List<BandsToJobOrder>> getByJobOrder(@RequestParam(name = "jobOrderNumber") String id) throws ResourceNotFoundException, SQLException {
        try {
            List<BandsToJobOrder> bandsToJobOrders = bandsToJobOrderService.getByJobOrderId(id);

            return new ResponseEntity<>(bandsToJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request getByJobOrder", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/jobOrder/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<List<BandsToJobOrder>> getByJobOrderId(@PathVariable(name = "id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            return bandsToJobOrderService.getAllByJobOrderId(id);
        } catch (Exception e) {
            logger.error("Error while processing request getByJobOrderId", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/jobOrder/noZeros")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<List<BandsToJobOrder>> getByJobOrderWzNoZeros(@RequestBody UnifiedSerial unifiedSerial) throws ResourceNotFoundException, SQLException {
        try {
            List<BandsToJobOrder> bandsToJobOrders = bandsToJobOrderService.getByJobOrderIdWzNoZeros(unifiedSerial);

            return new ResponseEntity<>(bandsToJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request getByJobOrderWzNoZeros", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/projectId/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<List<BandsToJobOrder>> getByProjectId(@PathVariable("id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            List <BandsToJobOrder> bandsToJobOrders = bandsToJobOrderService.getByProjectId(id);

            return new ResponseEntity<>(bandsToJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request getByProjectId", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/jobOrderAndPandId/{id}/{pandId}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<Optional<BandsToJobOrder>> getByJobOrderAndBandId(@PathVariable("id") String id, @PathVariable("pandId") String bandId) throws ResourceNotFoundException, SQLException {
        try {
            Optional<BandsToJobOrder> bandsToJobOrders = bandsToJobOrderService.getByJobOrderAndBandId(id,bandId);

            return new ResponseEntity<>(bandsToJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request getBy jobOrderAndPandaId", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping("/save/{flag}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> saveChildBand(
            @RequestBody BandToJobOrderRequestDTO bandsToJobOrder, @PathVariable(value = "flag") int flag, HttpServletRequest request) {
        try {
            BandsToJobOrder jobOrder= bandsToJobOrderService.saveChildBand(bandsToJobOrder,flag,request);

            return new ResponseEntity<>(jobOrder, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request saveChildBand", e);
            return new ResponseEntity<>(bandsToJobOrder, HttpStatus.EXPECTATION_FAILED);
        }
    }

    @PostMapping("/saveToPreview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PreviewJobOrder> saveToPreview(
            @RequestBody PreviewJobOrder bandsToJobOrder) {
        try {
            PreviewJobOrder jobOrder= previewJobOrderService.savePreviewBandToJobOrder(bandsToJobOrder);
            if(jobOrder.getFlag() == 1){
                return new ResponseEntity<>(jobOrder, HttpStatus.OK);
            }
            return new ResponseEntity<>(jobOrder, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request saveToPreview", e);
            return new ResponseEntity<>(bandsToJobOrder, HttpStatus.EXPECTATION_FAILED);
        }
    }

    @PostMapping("/preview/{flag}")
    public ResponseEntity<InputStreamResource> previewJobOrder(
            @RequestParam(value = "id") String projectId,
            @PathVariable(value = "flag") int flag
    ) throws Exception {
        // 1. Create an Excel workbook in memory
        InputStreamResource pdfBytes = bandsToJobOrderService.previewJobOrder(projectId, flag);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PutMapping("/update/{id}/{flag}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BandsToJobOrder> updateJobOrders(@PathVariable(value = "id") Long id, @RequestBody BandsToJobOrder jobOrder, @PathVariable(value = "flag") int flag, HttpServletRequest request) throws ResourceNotFoundException {
        try {
            return bandsToJobOrderService.updateJobOrder(id,jobOrder,request);
        } catch (Exception e) {
            logger.error("Error while processing request updateJobOrders", e);
            return new ResponseEntity<>(jobOrder, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseMessage> deleteBandsToWorkOrder(@PathVariable(value = "id") Long id,
                                                                  HttpServletRequest request) throws ResourceNotFoundException, SQLException {
        try {
            return bandsToJobOrderService.deleteBandToJobOrder(id,request);
        } catch (Exception e) {
            logger.error("Error while processing request deleteBandsToWorkOrder", e);
            return new ResponseEntity<>( null , HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/return/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CheckLimitResponse> returnJobOrders(@PathVariable(value = "id") String id,@RequestBody BandsToJobOrder jobOrderParent) throws ResourceNotFoundException {
        try {

            CheckLimitResponse checkLimitResponse = bandsToJobOrderService.returnJobOrder(id,jobOrderParent);
//            exitJobOrderService.checkQuantity();

            return new ResponseEntity<>(checkLimitResponse, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request returnJobOrders", e);
            CheckLimitResponse checkLimitResponse = new CheckLimitResponse();
            checkLimitResponse.setFlag(1);
            checkLimitResponse.setMessage("returned failed");
            return new ResponseEntity<>(checkLimitResponse, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/generate/jobOrdersFile")
    public ResponseEntity<InputStreamResource> generateExcelToPdf(@RequestParam(name = "jobOrderNumber") String id) throws Exception {
        // 1. Create an Excel workbook in memory
        InputStreamResource pdfBytes = bandsToJobOrderService.getPdf(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/generate/excelFile")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<InputStreamResource> exitJobOrder(
                                                            @RequestParam(name = "jobOrderNumber") String id) throws ResourceNotFoundException {
        try {
            ByteArrayInputStream excelFile = excelFileService.buildBandsToJobOrderExcel(id);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=data.xlsx");
            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(excelFile));
        } catch (Exception e) {
            return null;
        }
    }

    @PostMapping("/savePandToJobOrdersList")
    public ResponseEntity<?> save(@RequestBody MarbleItemRequestDto marbleItemRequestDto, HttpServletRequest request) throws SQLException {
        List<?> bandsToJobOrders = bandsToJobOrderService.saveListJobOrderBands(marbleItemRequestDto, request);
        return ResponseEntity.ok(bandsToJobOrders);
    }

    @GetMapping("/underFabricationAnalysis")
    public ResponseEntity<UnderFabricationAnalysisDTO> underFabricationAnalysis() throws ResourceNotFoundException, SQLException {
        try {
            UnderFabricationAnalysisDTO underFabricationAnalysis = bandsToJobOrderService.underFabricationAnalysis();

            return new ResponseEntity<>(underFabricationAnalysis, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing request getBy jobOrderAndPandaId", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
