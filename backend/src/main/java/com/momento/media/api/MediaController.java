package com.momento.media.api;

import com.momento.media.api.request.CompleteUploadRequest;
import com.momento.media.api.request.InitiateUploadRequest;
import com.momento.media.api.request.MediaLibraryQuery;
import com.momento.media.api.response.*;
import com.momento.media.application.FavouriteService;
import com.momento.media.application.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
@Tag(
        name = "Media",
        description = "Media upload and management APIs"
)
public class MediaController {

    private final MediaService mediaService;
    private final FavouriteService favouriteService;

    @PostMapping("/upload/initiate")
    @Operation(summary = "Initiate a media upload")
    public ResponseEntity<UploadResponse> initiateUpload(
            Authentication authentication,
            @Valid @RequestBody InitiateUploadRequest request
    ) {
        return ResponseEntity.ok(
                mediaService.initiateUpload(
                        authentication.getName(),
                        request
                )
        );
    }

    @PostMapping("/upload/{mediaId}/complete")
    @Operation(summary = "Complete and verify a media upload")
    public ResponseEntity<MediaDetailsResponse> completeUpload(
            Authentication authentication,
            @PathVariable UUID mediaId,
            @Valid @RequestBody CompleteUploadRequest request
    ) {
        return ResponseEntity.ok(
                mediaService.completeUpload(
                        authentication.getName(),
                        mediaId,
                        request
                )
        );
    }

    @GetMapping
    @Operation(summary = "Get authenticated user's media library")
    public ResponseEntity<Page<MediaResponse>> getMediaLibrary(
            Authentication authentication,
            @ModelAttribute
            MediaLibraryQuery query,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                mediaService.getMediaLibrary(
                        authentication.getName(),
                        query,
                        pageable
                )
        );
    }

    @GetMapping("/{mediaId}")
    @Operation(summary = "Get media details")
    public ResponseEntity<MediaDetailsResponse> getMediaDetails(
            Authentication authentication,
            @PathVariable UUID mediaId
    ) {
        return ResponseEntity.ok(
                mediaService.getMediaDetails(
                        authentication.getName(),
                        mediaId
                )
        );
    }
    @GetMapping("/{mediaId}/download")
    @Operation(summary = "Generate a secure media download URL")
    public ResponseEntity<MediaDownloadResponse> downloadMediaUrl(
            Authentication authentication,
            @PathVariable UUID mediaId
    ){
        return ResponseEntity.ok(
                mediaService.generateDownloadUrl(
                        authentication.getName(),
                        mediaId
                )
        );
    }
    @DeleteMapping("/{mediaId}")
    @Operation(summary = "Delete user's media")
    public ResponseEntity<Void> deleteMedia(
            Authentication authentication,
            @PathVariable UUID mediaId
    ){
        mediaService.deleteMedia(authentication.getName(),mediaId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/recent")
    @Operation(summary = "Get recently uploaded media")
    public ResponseEntity<Page<MediaResponse>> getRecentlyUploaded(
            Authentication authentication,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ){
        return ResponseEntity.ok(mediaService.getRecentlyUploaded(
                authentication.getName(),
                pageable
        ));
    }
    @GetMapping("/favourites")
    @Operation(summary = "Get authenticated user's favourite media")
    public ResponseEntity<Page<FavouriteResponse>> getFavourites(
            Authentication authentication,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                favouriteService.getFavourites(
                        authentication.getName(),
                        pageable
                )
        );
    }

    @PostMapping("/{mediaId}/favourite")
    @Operation(summary = "Add media to favourites")
    public ResponseEntity<Void> addFavourite(
            Authentication authentication,
            @PathVariable UUID mediaId
    ) {
        favouriteService.addFavourite(authentication.getName(), mediaId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{mediaId}/favourite")
    @Operation(summary = "Remove media from favourites")
    public ResponseEntity<Void> removeFavourite(
            Authentication authentication,
            @PathVariable UUID mediaId
    ) {
        favouriteService.removeFavourite(authentication.getName(), mediaId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{mediaId}/favourite/status")
    @Operation(summary = "Check whether media is favourited")
    public ResponseEntity<Boolean> isFavourite(
            Authentication authentication,
            @PathVariable UUID mediaId
    ) {
        return ResponseEntity.ok(
                favouriteService.isFavourite(authentication.getName(), mediaId)
        );
    }

}
