package com.example.demo.service.store;

import com.example.demo.models.Suppliers;
import com.example.demo.models.Supply;
import com.example.demo.models.SupplyDetails;
import com.example.demo.repository.SupplierRepository;
import com.example.demo.repository.SupplyRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class SuppliesService {

    @Autowired
    SupplyRepository supplyRepository;

    @Autowired
    SupplierRepository supplierRepository;

    @Autowired
    SupplySerialService supplySerialService;

    public ResponseEntity<List<Supply>> getAllSupplies() {
        List<Supply> supplies = supplyRepository.findAll();
        return new ResponseEntity<>(supplies, HttpStatus.OK);
    }

    public Optional<Supply> getSupplyById(Long id) {
        return supplyRepository.findAllById(id);
    }

    public ResponseEntity<Supply> addNewSupply(Supply supply, HttpServletRequest request) {
        Date dNow = new Date();
        SimpleDateFormat ft =
                new SimpleDateFormat("hh:mm:ss a");
        DateFormat formatter1 = new SimpleDateFormat("dd.MM.yy");
        GregorianCalendar calendar = new GregorianCalendar();
        Suppliers suppliers = supplierRepository.getBySupplierName(supply.getSupplierName());
        int nextSerial = Optional.of(
                        supplySerialService.getMaxImportSerial())
                .orElse(0) + 1;
        supply.setSupplyNumber(String.valueOf(nextSerial )
                .concat("/").concat(String.valueOf(calendar.get(Calendar.YEAR))));
        supply.setSupplierCode(suppliers.getSupplierCode());
        supply.setData(formatter1.format(dNow));
        supply.setTime(ft.format(dNow));
        supply.setPurchaseManager(true);
        supplySerialService.increaseImportSerial();
        return new ResponseEntity<>(supplyRepository.save(supply), HttpStatus.OK);
    }

    public ResponseEntity<List<Supply>> getPendingSupplies() {
        try{
            List<Supply> pendingSupplies = supplyRepository.findByPurchaseManagerTrue();

            return new ResponseEntity<>(pendingSupplies, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(null, HttpStatus.OK);
        }
    }

    public ResponseEntity<Integer> finishSupply(String id) {
        int value =  supplyRepository.updatePurchaseManagerBySupplyNumber(id);
        return new ResponseEntity<>(value, HttpStatus.OK);
    }


    public Supply getSupplyBySupplyNumber(String supplyNumber) {
        return  supplyRepository.getAllBySupplyNumber(supplyNumber);
    }
}
