package com.momento.media.application;

import com.momento.common.exception.ResourceNotFoundException;
import com.momento.identity.domain.entity.User;
import com.momento.identity.domain.repository.UserRepository;
import com.momento.media.api.request.CompleteUploadRequest;
import com.momento.media.api.request.InitiateUploadRequest;
import com.momento.media.api.request.MediaLibraryQuery;
import com.momento.media.api.response.MediaDetailsResponse;
import com.momento.media.api.response.MediaDownloadResponse;
import com.momento.media.api.response.MediaResponse;
import com.momento.media.api.response.UploadResponse;
import com.momento.media.domain.MediaItem;
import com.momento.media.domain.MediaStatus;
import com.momento.media.domain.MediaType;
import com.momento.media.infrastructure.MediaItemRepository;
import com.momento.media.infrastructure.S3StorageService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private static final long MAX_FILE_SIZE = 524_288_000L;

    private final UserRepository userRepository;
    private final MediaItemRepository mediaItemRepository;
    private final S3StorageService storageService;

    @Override
    @Transactional
    public UploadResponse initiateUpload(
            String authenticatedEmail,
            InitiateUploadRequest request
    ) {
        User user = findUser(authenticatedEmail);

        validateFile(request);

        String s3Key = buildS3Key(
                user.getId(),
                request.fileName()
        );

        MediaItem mediaItem = new MediaItem(
                user,
                request.fileName(),
                request.contentType(),
                request.mediaType(),
                request.fileSize(),
                s3Key
        );

        MediaItem savedMedia = mediaItemRepository.save(mediaItem);

        String uploadUrl = storageService.generateUploadUrl(
                s3Key,
                request.contentType(),
                request.fileSize()
        );

        return new UploadResponse(
                savedMedia.getId(),
                uploadUrl,
                savedMedia.getStatus(),
                Instant.now().plusSeconds(900)
        );
    }

    @Override
    @Transactional
    public MediaDetailsResponse completeUpload(
            String authenticatedEmail,
            UUID mediaId,
            CompleteUploadRequest request
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = mediaItemRepository
                .findByIdAndUser_Id(mediaId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found"
                ));

        if (mediaItem.getStatus() == MediaStatus.READY) {
            return toDetailsResponse(mediaItem);
        }

        if (!storageService.objectExists(mediaItem.getS3Key())) {
            throw new IllegalStateException(
                    "Uploaded file was not found in S3"
            );
        }

        long actualFileSize =
                storageService.getObjectSize(mediaItem.getS3Key());

        if (actualFileSize != mediaItem.getFileSize()) {
            throw new IllegalStateException(
                    "Uploaded file size does not match expected size"
            );
        }

        mediaItem.setStatus(MediaStatus.READY);

        MediaItem savedMedia = mediaItemRepository.save(mediaItem);

        return toDetailsResponse(savedMedia);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MediaResponse> getMediaLibrary(
            String authenticatedEmail,
            MediaLibraryQuery query,
            Pageable pageable
    ) {
        User user = findUser(authenticatedEmail);

        Specification<MediaItem> specification =
                buildMediaLibrarySpecification(
                        user.getId(),
                        query
                );

        return mediaItemRepository
                .findAll(specification, pageable)
                .map(this::toMediaResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaDetailsResponse getMediaDetails(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = mediaItemRepository
                .findByIdAndUser_Id(mediaId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found"
                ));

        return toDetailsResponse(mediaItem);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<MediaResponse> getRecentlyUploaded(
            String authenticatedEmail,
            Pageable pageable
    ){
        User user = findUser(authenticatedEmail);
        return mediaItemRepository.findByUser_IdAndStatus(
                user.getId(),
                MediaStatus.READY,
                pageable
        ).map(this::toMediaResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaDownloadResponse generateDownloadUrl(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = mediaItemRepository
                .findByIdAndUser_Id(mediaId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found"
                ));

        if (mediaItem.getStatus() != MediaStatus.READY) {
            throw new IllegalStateException(
                    "Media is not ready for download"
            );
        }

        String downloadUrl = storageService.generateDownloadUrl(
                mediaItem.getS3Key()
        );

        return new MediaDownloadResponse(
                downloadUrl,
                Instant.now().plusSeconds(600)
        );
    }

    @Override
    @Transactional
    public void deleteMedia(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = mediaItemRepository
                .findByIdAndUser_Id(mediaId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found"
                ));

        storageService.deleteObject(mediaItem.getS3Key());
        mediaItemRepository.delete(mediaItem);
    }

    private Specification<MediaItem> buildMediaLibrarySpecification(
            UUID userId,
            MediaLibraryQuery query
    ) {
        return (root, criteriaQuery, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Sirf authenticated user ka media
            predicates.add(
                    criteriaBuilder.equal(
                            root.get("user").get("id"),
                            userId
                    )
            );

            // Sirf successfully uploaded media
            predicates.add(
                    criteriaBuilder.equal(
                            root.get("status"),
                            MediaStatus.READY
                    )
            );

            // Filename search
            if (query.search() != null
                    && !query.search().isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.get("fileName")
                                ),
                                "%"
                                        + query.search()
                                        .trim()
                                        .toLowerCase()
                                        + "%"
                        )
                );
            }

            // IMAGE ya VIDEO filter
            if (query.mediaType() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("mediaType"),
                                query.mediaType()
                        )
                );
            }

            // Starting upload date
            if (query.fromDate() != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.<java.time.LocalDateTime>
                                        get("createdAt"),
                                query.fromDate()
                        )
                );
            }

            // Ending upload date
            if (query.toDate() != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.<java.time.LocalDateTime>
                                        get("createdAt"),
                                query.toDate()
                        )
                );
            }

            // Minimum file size
            if (query.minSize() != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.<Long>get("fileSize"),
                                query.minSize()
                        )
                );
            }

            // Maximum file size
            if (query.maxSize() != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.<Long>get("fileSize"),
                                query.maxSize()
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    private User findUser(String authenticatedEmail) {
        return userRepository
                .findByEmailIgnoreCase(
                        authenticatedEmail.trim()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));
    }

    private void validateFile(InitiateUploadRequest request) {
        if (request.fileSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 500 MB"
            );
        }

        String contentType =
                request.contentType().toLowerCase();

        boolean validImage =
                request.mediaType() == MediaType.IMAGE
                        && contentType.startsWith("image/");

        boolean validVideo =
                request.mediaType() == MediaType.VIDEO
                        && contentType.startsWith("video/");

        if (!validImage && !validVideo) {
            throw new IllegalArgumentException(
                    "Content type does not match media type"
            );
        }
    }

    private String buildS3Key(
            UUID userId,
            String fileName
    ) {
        String safeFileName = fileName.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        return "media/"
                + userId
                + "/"
                + UUID.randomUUID()
                + "-"
                + safeFileName;
    }

    private MediaDetailsResponse toDetailsResponse(
            MediaItem mediaItem
    ) {
        return new MediaDetailsResponse(
                mediaItem.getId(),
                mediaItem.getFileName(),
                mediaItem.getContentType(),
                mediaItem.getMediaType(),
                mediaItem.getFileSize(),
                mediaItem.getStatus(),
                mediaItem.getS3Key(),
                mediaItem.getCreatedAt(),
                mediaItem.getUpdatedAt()
        );
    }

    private MediaResponse toMediaResponse(
            MediaItem mediaItem
    ) {
        return new MediaResponse(
                mediaItem.getId(),
                mediaItem.getFileName(),
                mediaItem.getContentType(),
                mediaItem.getMediaType(),
                mediaItem.getFileSize(),
                mediaItem.getStatus(),
                mediaItem.getCreatedAt()
        );
    }
}