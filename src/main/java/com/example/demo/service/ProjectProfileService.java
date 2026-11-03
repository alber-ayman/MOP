package com.example.demo.service;

import com.example.demo.models.Band;
import com.example.demo.models.Engineers;
import com.example.demo.models.ProjectProfile;
import com.example.demo.models.User;
import com.example.demo.payload.login.response.MessageResponse;
import com.example.demo.repository.*;
import com.example.demo.util.UserUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectProfileService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectProfileService.class);

    private final ProjectProfileRepository projectProfileRepository;

    private final BandsRepository bandsRepository;

    private final ExitJobOrderRepository exitJobOrderRepository;

    private final BandsToJobOrderRepository bandsToJobOrderRepository;

    private final JobOrderRepository jobOrderRepository;

    private final EngineersRepository engineersRepository;

    private final UserUtil userUtil;

    private final UserService userService;

    @Transactional
    public ResponseEntity<List<ProjectProfile>> getAllProjectProfiles(HttpServletRequest request) {
        try {

            String username = userUtil.getUser(request);

            User user = userService.getUserByName(username);

            if(user == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            List<ProjectProfile> projectProfiles ;

            if (user.isManager() || user.isDataEntry() || user.isAllAuth()) {

                projectProfiles = projectProfileRepository.findAll();

            }else{
                projectProfiles = projectProfileRepository.findByEngineer_EngineerName(user.getUserName());
            }
            if (projectProfiles.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(calculateAnalysis(projectProfiles), HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error while processing getAllProjectProfiles ",e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private List<ProjectProfile> calculateAnalysis(List<ProjectProfile> projectProfiles) {
        DecimalFormat df = new DecimalFormat("#.###");
        for (ProjectProfile projectProfile : projectProfiles) {

            Double usedMaterial = Optional.ofNullable(
                            bandsRepository.sumUsedMaterial(projectProfile.getId())
                    )
                    .map(value -> Double.parseDouble(df.format(value)))
                    .orElse(0.0);

            projectProfile.setUsedMaterial(usedMaterial);
            double totalWorkOrder = bandsToJobOrderRepository
                    .sumTotalWorkOrderByProject(projectProfile.getId());

            double totalWorkOrderExit = exitJobOrderRepository
                    .sumQuantityByProject(projectProfile.getId());

            double permittedWorkOrder = 0.0;

            if (totalWorkOrder != 0) {
                permittedWorkOrder = (totalWorkOrderExit * 100.0) / totalWorkOrder;
            }

            projectProfile.setPermittedWorkOrder(
                    Math.round(permittedWorkOrder * 1000.0) / 1000.0
            );
        }

        return projectProfiles;
    }

    public ProjectProfile getProjectProfileById(Long id) {
        ProjectProfile projectProfile = projectProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("project Not Found for ID: " + id));
        List<Band> bands = bandsRepository.findByProjectProfile(projectProfile);
        if (!bands.isEmpty()) {
            projectProfile.setBands(bands);
        }
        return projectProfile;
    }

    public ProjectProfile getProjectProfileByName(String name) {
        ProjectProfile projectProfile = projectProfileRepository.findByProjectName(name)
                .orElseThrow(() -> new ResourceNotFoundException("project Not Found for : " + name));
        List<Band> bands = bandsRepository.findByProjectProfile(projectProfile);
        if (!bands.isEmpty()) {
            projectProfile.setBands(bands);
        }
        return projectProfile;
    }

    @Transactional
    public ResponseEntity<ProjectProfile> addProjectProfile(
            ProjectProfile projectProfile , HttpServletRequest request) {
        try {
            Optional<ProjectProfile> existProjectProfile = projectProfileRepository.findByProjectName(projectProfile.getProjectName());

            Engineers engineer = engineersRepository.findByEngineerName(projectProfile.getEngineerName());
            if(existProjectProfile.isPresent()) {
                logger.error("Error while processing addProjectProfile projectName already exists");
                return new ResponseEntity<>(projectProfile, HttpStatus.BAD_REQUEST);
            }

            LocalDateTime myDateObj = LocalDateTime.now();
            DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDate = myDateObj.format(myFormatObj);
            projectProfile.setCreatedBy(request.getUserPrincipal().getName());
            projectProfile.setCreatedDate(formattedDate);
            projectProfile.setEngineer(engineer);
            projectProfileRepository.save(projectProfile);

            return new ResponseEntity<>(projectProfile, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing addProjectProfile",e);
            return new ResponseEntity<>(projectProfile, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<ProjectProfile> updateProjectProfile(Long id, ProjectProfile updatedProject) throws ResourceNotFoundException {
        try {
            Optional<ProjectProfile> project = projectProfileRepository.findById(id);

            if(project.isEmpty()) {
                return new ResponseEntity<>(updatedProject, HttpStatus.BAD_REQUEST);
            }

            project.get().setProjectCode(updatedProject.getProjectCode());
            project.get().setProjectName(updatedProject.getProjectName());
            project.get().setAddress(updatedProject.getAddress());

            project.get().setEngineerName(updatedProject.getEngineerName());

            project.get().setCreatedBy(updatedProject.getCreatedBy());
            project.get().setCreatedDate(updatedProject.getCreatedDate());
            project.get().setEmail(updatedProject.getEmail());
            project.get().setContractor(updatedProject.getContractor());
            project.get().setMobile(updatedProject.getMobile());
            project.get().setStartDate(updatedProject.getStartDate());

            projectProfileRepository.save(project.get());
            return new ResponseEntity<>(project.get(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing getAllProjectProfiles ",e);
            return new ResponseEntity<>(updatedProject, HttpStatus.EXPECTATION_FAILED);
        }
    }


    @Transactional
    public ResponseEntity<?> deleteProjectProfile(Long id) {
        try {

            ProjectProfile projectProfile = getProjectProfileById(id);
            exitJobOrderRepository.deleteByProjectProfileId(id);

            jobOrderRepository.deleteByProjectProfileId(id);

            bandsToJobOrderRepository.deleteByProjectProfileId(id);

            bandsRepository.deleteByProjectProfile(projectProfile);

            projectProfileRepository.deleteById(id);

            return new ResponseEntity<>(new MessageResponse("Project has successfully Deleted ", 0), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing deleteProjectProfile ",e);
            return new ResponseEntity<>("Not Deleted", HttpStatus.EXPECTATION_FAILED);

        }
    }
}
