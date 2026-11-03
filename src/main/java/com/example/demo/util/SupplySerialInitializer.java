package com.example.demo.util;

import com.example.demo.models.SupplySerial;
import com.example.demo.repository.SupplySerialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SupplySerialInitializer implements CommandLineRunner {

    private final SupplySerialRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            SupplySerial serial = new SupplySerial();
            serial.setImportSerial(0);
            serial.setExportSerial(0);

            repository.save(serial);
        }
    }
}