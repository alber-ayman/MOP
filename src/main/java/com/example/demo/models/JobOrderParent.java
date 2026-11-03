package com.example.demo.models;

import com.example.demo.DTO.ExitBandToJobOrderRequestDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class JobOrderParent {
    private List<ExitBandToJobOrderRequestDTO> bandsToJobOrderList = new ArrayList<>();
    private int flag;
    private String message;
}
