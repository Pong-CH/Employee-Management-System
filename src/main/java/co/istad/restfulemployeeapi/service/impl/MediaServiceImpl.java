package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.repository.MediaRepository;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;

    @Value("${media.location}")
    private String mediaLocation;

    @Value("${media.client-url}")
    private String clientUrl;

    @Value("${media.base-url}")
    private String baseUrl;

    private static final Set<String> ALLOW_TYPES =
            Set.of("image/jpeg", "image/png");

    private MediaResponse toResponse(Media media) {

        return MediaResponse.builder()
                .id(media.getId())
                .fileName(media.getFileName())
                .contentType(media.getContentType())
                .size(media.getSize())
                .url(media.getUrl())
                .createdAt(media.getCreatedAt())
                .updatedAt(media.getUpdatedAt())
                .build();
    }

    @Override
    public MediaResponse createMedia(CreateMediaRequest request) {

        Media media = new Media();

        media.setFileName(request.fileName());
        media.setContentType(request.contentType());
        media.setSize(request.size());
        media.setUrl(request.url());

        Media savedMedia = mediaRepository.save(media);

        return toResponse(savedMedia);
    }

    @Override
    public PageResponse<MediaResponse> getAllMedias(
            int page,
            int size
    ) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Media> mediaPage = mediaRepository.findAll(pageable);

        List<MediaResponse> content = mediaPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return PageResponse.<MediaResponse>builder()
                .content(content)
                .pageNumber(mediaPage.getNumber())
                .size(mediaPage.getSize())
                .totalElement(mediaPage.getTotalElements())
                .totalPages(mediaPage.getTotalPages())
                .build();
    }

    @Override
    public MediaResponse getMediaById(Long id) {

        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media not found with ID: " + id
                ));

        return toResponse(media);
    }

    @Override
    public MediaResponse updateMedia(
            Long id,
            UpdateMediaRequest request
    ) {

        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media not found with ID: " + id
                ));

        media.setFileName(request.fileName());
        media.setContentType(request.contentType());
        media.setSize(request.size());
        media.setUrl(request.url());

        Media updatedMedia = mediaRepository.save(media);

        return toResponse(updatedMedia);
    }

    @Override
    public void deleteMedia(Long id) {

        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media not found with ID: " + id
                ));

        mediaRepository.delete(media);
    }

    @Override
    public MediaResponse uploadSingle(MultipartFile file) {

        try {

            if (!ALLOW_TYPES.contains(file.getContentType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Accept only JPEG or PNG"
                );
            }

            String extension = StringUtils.getFilenameExtension(
                    file.getOriginalFilename()
            );

            String newName = UUID.randomUUID() + "." + extension;

            Path uploadPath = Path.of(mediaLocation)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            Path target = uploadPath.resolve(newName);

            Files.copy(
                    file.getInputStream(),
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );

            Media media = new Media();

            media.setFileName(newName);
            media.setContentType(Files.probeContentType(target));
            media.setSize(Files.size(target));
            media.setUrl(baseUrl + clientUrl + "/" + newName);

            Media savedMedia = mediaRepository.save(media);

            return toResponse(savedMedia);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload media"
            );
        }
    }

    @Override
    public MediaResponse getMediaByName(String name) {

        Path uploadPath = Path.of(mediaLocation)
                .toAbsolutePath()
                .normalize();

        Path target = uploadPath.resolve(name).normalize();

        if (!target.startsWith(uploadPath) ||
                !Files.isRegularFile(target)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Media file not found"
            );
        }

        Media media = mediaRepository.findAll()
                .stream()
                .filter(item -> item.getFileName().equals(name))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media record not found"
                ));

        return toResponse(media);

    }

    @Override
    public List<MediaResponse> uploadMultiple(
            List<MultipartFile> files
    ) {

        List<MediaResponse> responses = new ArrayList<>();

        for (MultipartFile file : files) {
            responses.add(uploadSingle(file));
        }

        return responses;
    }
}