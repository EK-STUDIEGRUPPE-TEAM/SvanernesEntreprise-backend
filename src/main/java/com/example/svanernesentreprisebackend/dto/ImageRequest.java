package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.ImageType;

public record ImageRequest(
        Long id,
        String filePath,
        ImageType imageType,
        int sortOrder)
{
}
