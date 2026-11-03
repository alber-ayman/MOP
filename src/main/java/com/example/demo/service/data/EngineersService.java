package com.example.demo.service.data;

import com.example.demo.models.Engineers;
import com.example.demo.repository.EngineersRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EngineersService {

    @Autowired
    EngineersRepository engineersRepository;

    @Transactional
    public ResponseEntity<List<String>> getAllEngineers() {
        return new ResponseEntity<>(engineersRepository.findAllEngineerNames(), HttpStatus.OK);
    }

    public Engineers getEngineerById(Long id){

        return engineersRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Engineers Not Found for ID: " + id));
    }

    public ResponseEntity<Engineers> addNewEngineer(Engineers engineer) {

        return new ResponseEntity<>(engineersRepository.save(engineer),HttpStatus.OK);
    }

    public ResponseEntity<Engineers> updateEngineers(Long id, Engineers updatedEngineers) {
        Engineers engineers = engineersRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("rawType Not Found for ID: " + id));

        engineers.setEngineerName(updatedEngineers.getEngineerName());

        engineersRepository.save(engineers);
        return new ResponseEntity<>(engineers,HttpStatus.OK);
    }

    public void deleteEngineer(Long id) {
        engineersRepository.deleteById(id);
    }
}
