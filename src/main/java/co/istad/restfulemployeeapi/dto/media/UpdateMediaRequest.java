package co.istad.restfulemployeeapi.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateMediaRequest(
        @NotBlank(message = "File name is required")
        String fileName,

        @NotBlank(message = "Content type is required")
        String contentType,

        @NotNull(message = "Size is required")
        @Positive(message = "Size must be greater than 0")
        Long size,

        @NotBlank(message = "URL is required")
        String url
) {
}
