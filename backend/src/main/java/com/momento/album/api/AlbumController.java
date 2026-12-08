
package com.momento.album.api;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.momento.album.api.request.AddMediaToAlbumRequest;
import com.momento.album.api.request.CreateAlbumRequest;
import com.momento.album.api.request.UpdateAlbumCoverRequest;
import com.momento.album.api.request.UpdateAlbumRequest;
import com.momento.album.api.response.AlbumMediaResponse;
import com.momento.album.api.response.AlbumResponse;
import com.momento.album.application.AlbumService;

import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/albums")
@RequiredArgsConstructor
@Tag(name = "Album Management", description = "APIs for managing albums and their media")
public class AlbumController {

    private final AlbumService albumService;

    // Create album
    @PostMapping
    @Operation(summary = "Create album")
    public ResponseEntity<AlbumResponse> createAlbum(
            @Valid @RequestBody CreateAlbumRequest request,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        AlbumResponse response = albumService.createAlbum(ownerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all albums of logged-in user
    @GetMapping
    @Operation(summary = "Get user's albums")
    public ResponseEntity<Page<AlbumResponse>> getUserAlbums(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        return ResponseEntity.ok(
                albumService.getUserAlbums(ownerId, pageable)
        );
    }

    // Get album by ID
    @GetMapping("/{albumId}")
    @Operation(summary = "Get album details")
    public ResponseEntity<AlbumResponse> getAlbumById(
            @PathVariable UUID albumId,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        return ResponseEntity.ok(
                albumService.getAlbumById(ownerId, albumId)
        );
    }

    // Update album
    @PatchMapping("/{albumId}")
    @Operation(summary = "Update album name or description")
    public ResponseEntity<AlbumResponse> updateAlbum(
            @PathVariable UUID albumId,
            @Valid @RequestBody UpdateAlbumRequest request,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        return ResponseEntity.ok(
                albumService.updateAlbum(ownerId, albumId, request)
        );
    }

    // Delete album
    @DeleteMapping("/{albumId}")
    @Operation(summary = "Delete album")
    public ResponseEntity<Void> deleteAlbum(
            @PathVariable UUID albumId,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        albumService.deleteAlbum(ownerId, albumId);

        return ResponseEntity.noContent().build();
    }

    // Add media to album
    @PostMapping("/{albumId}/media")
    @Operation(summary = "Add media to album")
    public ResponseEntity<List<AlbumMediaResponse>> addMediaToAlbum(
            @PathVariable UUID albumId,
            @Valid @RequestBody AddMediaToAlbumRequest request,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        List<AlbumMediaResponse> response =
                albumService.addMediaToAlbum(ownerId, albumId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get album media
    @GetMapping("/{albumId}/media")
    @Operation(summary = "Get media in album")
    public ResponseEntity<Slice<AlbumMediaResponse>> getAlbumMedia(
            @PathVariable UUID albumId,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        return ResponseEntity.ok(
                albumService.getAlbumMedia(ownerId, albumId, pageable)
        );
    }

    // Remove media from album
    @DeleteMapping("/{albumId}/media/{mediaId}")
    @Operation(summary = "Remove media from album")
    public ResponseEntity<Void> removeMediaFromAlbum(
            @PathVariable UUID albumId,
            @PathVariable UUID mediaId,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        albumService.removeMediaFromAlbum(ownerId, albumId, mediaId);

        return ResponseEntity.noContent().build();
    }

    // Set album cover
    @PutMapping("/{albumId}/cover")
    @Operation(summary = "Set album cover")
    public ResponseEntity<Void> setAlbumCover(
            @PathVariable UUID albumId,
            @Valid @RequestBody UpdateAlbumCoverRequest request,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        albumService.setAlbumCover(ownerId, albumId, request);

        return ResponseEntity.ok().build();
    }

    // Remove album cover
    @DeleteMapping("/{albumId}/cover")
    @Operation(summary = "Remove album cover")
    public ResponseEntity<Void> removeAlbumCover(
            @PathVariable UUID albumId,
            Authentication authentication) {

        UUID ownerId = getCurrentUserId(authentication);

        albumService.removeAlbumCover(ownerId, albumId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Extracts the logged-in user's UUID from Spring Security.
     * This assumes Authentication.getPrincipal() contains the UUID
     * or its string representation.
     */
    private UUID getCurrentUserId(Authentication authentication) {

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new org.springframework.security.authentication
                    .AuthenticationCredentialsNotFoundException(
                            "User is not authenticated"
                    );
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UUID) {
            return (UUID) principal;
        }

        try {
            return UUID.fromString(principal.toString());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Authenticated principal does not contain a valid user UUID"
            );
        }
    }
}
