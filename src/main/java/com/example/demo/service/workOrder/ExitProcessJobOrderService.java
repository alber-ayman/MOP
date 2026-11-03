package com.example.demo.service.workOrder;

import com.example.demo.DTO.BandToJobOrderRequestDTO;
import com.example.demo.DTO.ExitBandToJobOrderRequestDTO;
import com.example.demo.models.*;
import com.example.demo.repository.ExitJobOrderRepository;
import com.example.demo.repository.ExitProcessJobOrderRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ExitProcessJobOrderService {

    @Autowired
    ExitProcessJobOrderRepository exitProcessJobOrderRepository;

    @Autowired
    ExitJobOrderRepository exitJobOrderRepository;


    @Transactional
    public ResponseEntity<List<ExitProcessJobOrder>> saveExitProcessJobOrder(JobOrderParent exitJobOrders, String unifiedSerial) {
        try {
            double total;

            exitProcessJobOrderRepository.deleteAll();
            System.out.println("starting saveExitProcessJobOrder");
            List<ExitProcessJobOrder> exitProcessJobOrders = new ArrayList<>();
            for (int i = 0; i < exitJobOrders.getBandsToJobOrderList().size(); i++) {
                ExitProcessJobOrder exitJobOrder ;
                exitJobOrder = mappingJobOrder(exitJobOrders.getBandsToJobOrderList().get(i));

                if (exitJobOrders.getBandsToJobOrderList().get(i).getUnit().equals("M2")) {
                    total = (Double.parseDouble(String.valueOf(exitJobOrders.getBandsToJobOrderList().get(i).getHeight())) * Double.parseDouble(String.valueOf(exitJobOrders.getBandsToJobOrderList().get(i).getWidth())) * exitJobOrders.getBandsToJobOrderList().get(i).getQuantity()) / 10000;
                } else if (exitJobOrders.getBandsToJobOrderList().get(i).getUnit().equals("LM")) {
                    total = (Double.parseDouble(String.valueOf(exitJobOrders.getBandsToJobOrderList().get(i).getHeight())) * exitJobOrders.getBandsToJobOrderList().get(i).getQuantity()) / 100;
                } else {
                    total = exitJobOrders.getBandsToJobOrderList().get(i).getQuantity();
                }

                exitJobOrder.setSerialNumber(exitJobOrderRepository.findLastSerialNumber());
                exitJobOrder.setTotal(total);
                exitJobOrder.setUnifiedSerial(unifiedSerial);
                System.out.println("unifiedSerial: " + unifiedSerial);
                exitProcessJobOrderRepository.save(exitJobOrder);
                exitProcessJobOrders.add(exitJobOrder);
            }
            System.out.println("ending saveExitProcessJobOrder");
            return new ResponseEntity<>(exitProcessJobOrders, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }


    }

    public ExitProcessJobOrder mappingJobOrder(ExitBandToJobOrderRequestDTO updatedJobOrder) {

        ExitProcessJobOrder jobOrder = new ExitProcessJobOrder();

        jobOrder.setJobOrderId(String.valueOf(updatedJobOrder.getJobOrderId()));
        jobOrder.setUnifiedSerial(updatedJobOrder.getUnifiedSerial());
        jobOrder.setProjectProfileId((updatedJobOrder.getProjectProfileId()));
        jobOrder.setProjectCode(updatedJobOrder.getProjectCode());
        jobOrder.setProjectName(updatedJobOrder.getProjectName());
        jobOrder.setEngineerName(updatedJobOrder.getEngineerName());
        jobOrder.setJobOrderType(updatedJobOrder.getJobOrderType());
        jobOrder.setInstallationArea(updatedJobOrder.getInstallationArea());
        jobOrder.setUniqueId(updatedJobOrder.getUniqueId());
        jobOrder.setBandCode(updatedJobOrder.getBandCode());
        jobOrder.setDescription(updatedJobOrder.getDescription());
        jobOrder.setManufacturing(String.valueOf(updatedJobOrder.getManufacturing()));
        jobOrder.setRawType(updatedJobOrder.getRawType());
        jobOrder.setRawUsed(updatedJobOrder.getRawUsed());
        jobOrder.setFinishType(updatedJobOrder.getFinishType());
        jobOrder.setThickness(String.valueOf(updatedJobOrder.getThickness()));
        jobOrder.setBlockNumber(updatedJobOrder.getBlockNumber());
        jobOrder.setFloor(updatedJobOrder.getFloor());
        jobOrder.setOfficerName(updatedJobOrder.getOfficerName());
        jobOrder.setHeight(String.valueOf(updatedJobOrder.getHeight()));
        jobOrder.setWidth(String.valueOf(updatedJobOrder.getWidth()));
        jobOrder.setQuantity(Double.valueOf(updatedJobOrder.getQuantity()));
        jobOrder.setRepetition(String.valueOf(updatedJobOrder.getRepetition()));
        jobOrder.setUnit(updatedJobOrder.getUnit());

        jobOrder.setAdditionalDescription(updatedJobOrder.getAdditionalDescription());

        return jobOrder;
    }
}
