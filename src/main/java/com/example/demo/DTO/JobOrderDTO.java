package com.example.demo.DTO;


public record JobOrderDTO(
        Long id, String jobOrderNumber, String installementArea, boolean approved, String fileId, Long projectProfileId,String statusName,byte[] image
) {}
