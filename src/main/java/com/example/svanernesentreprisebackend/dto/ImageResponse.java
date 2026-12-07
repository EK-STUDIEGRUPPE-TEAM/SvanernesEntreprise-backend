package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.Image;
import com.example.svanernesentreprisebackend.model.ImageType;

public record ImageResponse(

        Long id,
        String filePath,
        ImageType imageType,
        int sortOrder

) {

    public static ImageResponse from(Image i) {

        return new ImageResponse(
                i.getId(),
                i.getFilePath(),
                i.getType(),
                i.getSortOrder());
    }


}
