package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.Reference;

import java.util.List;


public record ReferenceResponse(
        Long id,
        String title,
        String description,
        String city,
        int year,
        String jobTypeTitle,
        Long jobTypeId,
        List<ImageResponse> images,
        boolean visible

) {

    //Bygger dto response ud fra Reference tabellen i databasen.
    public static ReferenceResponse from(Reference r) {

        return new ReferenceResponse(
                r.getId(),
                r.getTitle(),
                r.getDescription(),
                r.getCity(),
                r.getYear(),
                r.getJobType().getTitle(),
                r.getJobType().getId(),
                r.getImages().stream().map(ImageResponse::from).toList(),
                r.isVisible()


        );

    }

}
