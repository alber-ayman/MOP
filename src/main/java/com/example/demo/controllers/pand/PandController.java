package com.example.demo.controllers.pand;

import com.example.demo.DTO.BandRequestDto;
import com.example.demo.models.Band;
import com.example.demo.models.FileDB;
import com.example.demo.payload.CheckLimitResponse;
import com.example.demo.repository.BandsRepository;
import com.example.demo.repository.FileDBRepository;
import com.example.demo.service.FileStorageService;
import com.example.demo.service.pand.BandsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@Slf4j
@RequestMapping("/api/pands")
public class PandController {

    @Autowired
    BandsService bandsService;

    @Autowired
    BandsRepository bandsRepository;

    @Autowired
    private FileDBRepository fileDBRepository;

    @Autowired
    private FileStorageService storageService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
//    @Cacheable
    public ResponseEntity<List<Band>> getAllPands() throws SQLException {
        try {
            return bandsService.getAllBands();
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/byId/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
//    @Cacheable
    public ResponseEntity<Band> getPandById(@PathVariable("id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            Optional<Band> pand = bandsService.getBandById(id);

            return new ResponseEntity<>(pand.get(), HttpStatus.OK);
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/checkLimit")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
//    @Cacheable
    public ResponseEntity<CheckLimitResponse> checkLimit() throws ResourceNotFoundException, SQLException {
        try {
            CheckLimitResponse pandLimit = bandsService.checkLimit();

            return new ResponseEntity<>(pandLimit, HttpStatus.OK);
        } catch (Exception e) {

            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/projectId/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<List<Band>> getPandsByProjectId(@PathVariable("id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            List<Band> band = bandsService.getBandByProjectId(id);

            return new ResponseEntity<>(band, HttpStatus.OK);
        } catch (Exception e) {

            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/byCode/{pandCode}/{projectId}")
    @PreAuthorize("hasRole('USER') or hasRole('Viewer') or hasRole('ADMIN')")
    public ResponseEntity<Band> getPandByPandCode(@PathVariable("pandCode") String pandCode, @PathVariable("projectId") Long projectId) throws ResourceNotFoundException, SQLException {
        try {
            Band pands = bandsService.getBandByBandCode(pandCode, projectId);

            return new ResponseEntity<>(pands, HttpStatus.OK);
        } catch (Exception e) {

            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/save")  // Creating New Pand
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BandRequestDto> savePand(
            @RequestBody BandRequestDto band,
            HttpServletRequest request ) throws SQLException {
        try {
            return bandsService.addNewPand(band,request);
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>(band, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BandRequestDto> updatePand(@PathVariable(value = "id") Long id, @RequestBody BandRequestDto band, HttpServletRequest request ) throws ResourceNotFoundException, SQLException {
        try {
            return bandsService.updatePand(id, band,request);
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>(band, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateDelete(@PathVariable(value = "id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            bandsService.deletePand(id);
            return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);


        } catch (Exception e) {
            return new ResponseEntity<>("Exception", HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/upload/{id}")
    public ResponseEntity<CheckLimitResponse> handleFileUpload(@RequestParam("file") MultipartFile file, @PathVariable(value = "id") Long id) {
        try {
            FileDB fileEntity = new FileDB();
            fileEntity.setName(file.getOriginalFilename());
            fileEntity.setData(file.getBytes());
            fileEntity.setPandId(id);

            fileDBRepository.save(fileEntity);
            String message = "File uploaded successfully with ID: " + fileEntity.getId();
            Optional<Band> pand = bandsService.getBandById(id);
            pand.get().setFileId(fileEntity.getId());
            bandsRepository.save(pand.get());
            int flag = 1;
            CheckLimitResponse messageResponse = new CheckLimitResponse(message, flag);

            return new ResponseEntity<>(messageResponse, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e.getMessage());
            String message = "File upload failed";
            int flag = 0;
            CheckLimitResponse messageResponse = new CheckLimitResponse(message, flag);
            return new ResponseEntity<>(messageResponse, HttpStatus.EXPECTATION_FAILED);
        }
    }

    @GetMapping("/downloadFolder/{pandId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable(value = "pandId") Long fileId) {
        try {
            FileDB fileEntity = fileDBRepository.findByPandId(fileId);
            if (fileEntity == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileEntity.getName() + "\"")
                    .body(fileEntity.getData());
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }

    @DeleteMapping("/deleteFile/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteFileByJobOrderId(@PathVariable(value = "id") Long id) throws ResourceNotFoundException, SQLException {
        try {
            storageService.deleteFileByPand(id);
            Optional<Band> pand = bandsService.getBandById(id);
            pand.get().setFileId(null);
            pand.get().setFileDB(null);
            bandsRepository.save(pand.get());
            return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);


        } catch (Exception e) {
            return new ResponseEntity<>("Exception", HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/generate/PDFFile/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InputStreamResource> generateExcelToPdf(HttpServletResponse response, @PathVariable(value = "id") Long id) throws Exception {
        try {
            InputStreamResource pdfBytes = bandsService.getPdf(id);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }

    @GetMapping("/pandDetails/{pandCode}/{projectId}")
    public ResponseEntity<InputStreamResource> getPandDetailsForEachJobOrder(HttpServletResponse response, @PathVariable(value = "pandCode") String id
            , @PathVariable(value = "projectId") Long projectId) {
        try {
            InputStreamResource pdfBytes = bandsService.getPandDetailsForEachJobOrder(id, projectId);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }

    @PostMapping(path = "/uploadImage/{id}", consumes = "multipart/form-data")
    public ResponseEntity<String> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("description") String description,
            @PathVariable("id") Long id) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("No file selected");
        }

        try {
            Optional<Band> pand = bandsRepository.findById(id);
            pand.get().setImageDescription(description);
            pand.get().setImage(file.getBytes());

            bandsRepository.save(pand.get());
            return ResponseEntity.ok("Image saved to DB successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error saving image: " + e.getMessage());
        }
    }

    @GetMapping("/pandImage/{pandCode}/{projectId}")
    public ResponseEntity<InputStreamResource> getPandDetailsWithImage(HttpServletResponse response, @PathVariable(value = "pandCode") Long id
            , @PathVariable(value = "projectId") Long projectId) {
        try {
            InputStreamResource pdfBytes = bandsService.getBandImage(id, projectId);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=converted.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }

    @GetMapping("/pandImage/delete/{pandCode}")
    public ResponseEntity<String> deletePandImage(HttpServletResponse response, @PathVariable(value = "pandCode") Long id
            ) {
        try {
            String message = bandsService.deletePandImage(id);

            return ResponseEntity.ok(message);
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }


}
