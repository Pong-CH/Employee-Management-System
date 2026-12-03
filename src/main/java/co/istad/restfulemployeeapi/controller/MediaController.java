package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medias")
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse createMedia(
            @Valid @RequestBody CreateMediaRequest request
    ) {
        return mediaService.createMedia(request);
    }

    @GetMapping
    public PageResponse<MediaResponse> getAllMedias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return mediaService.getAllMedias(page, size);
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(
            @PathVariable Long id
    ) {
        return mediaService.getMediaById(id);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMedia(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMediaRequest request
    ) {
        return mediaService.updateMedia(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedia(
            @PathVariable Long id
    ) {
        mediaService.deleteMedia(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse uploadSingle(
            @RequestPart("file") MultipartFile file
    ) {
        return mediaService.uploadSingle(file);
    }

    @PostMapping(
            value = "/multiple",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public List<MediaResponse> uploadMultiple(
            @RequestPart("file") List<MultipartFile> files
    ) {
        return mediaService.uploadMultiple(files);
    }

    @GetMapping("/file/{name}")
    public MediaResponse getMediaByName(
            @PathVariable String name
    ) {
        return mediaService.getMediaByName(name);
    }
}