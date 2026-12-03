package co.istad.restfulemployeeapi.dto.media;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record MediaResponse(

        Long id,

        String fileName,

        String contentType,

        Long size,

        String url,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}

