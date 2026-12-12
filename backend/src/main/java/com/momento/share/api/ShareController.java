
package com.momento.share.api;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.momento.share.api.request.CreateShareRequest;
import com.momento.share.api.request.UpdateShareRequest;
import com.momento.share.api.response.ShareDetailsResponse;
import com.momento.share.api.response.ShareResponse;
import com.momento.share.application.ShareService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/shares")
public class ShareController {

    private final ShareService shareService;

    public ShareController(ShareService shareService) {
        this.shareService = shareService;
    }

    // --------------------------------------------------
    // 1. CREATE SHARE
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<ShareResponse> createShare(
            @Valid @RequestBody CreateShareRequest request,
            Principal principal) {

        UUID ownerId = getCurrentUserId(principal);

        ShareResponse response =
                shareService.createShare(ownerId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // --------------------------------------------------
    // 2. GET MY SHARES
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<List<ShareResponse>> getMyShares(
            Principal principal) {

        UUID ownerId = getCurrentUserId(principal);

        return ResponseEntity.ok(
                shareService.getMyShares(ownerId)
        );
    }


    // --------------------------------------------------
    // 3. GET RECEIVED SHARES
    // --------------------------------------------------

    @GetMapping("/received")
    public ResponseEntity<List<ShareResponse>> getReceivedShares(
            Principal principal) {

        UUID userId = getCurrentUserId(principal);

        return ResponseEntity.ok(
                shareService.getReceivedShares(userId)
        );
    }


    // --------------------------------------------------
    // 4. GET SHARE DETAILS
    // --------------------------------------------------

    @GetMapping("/{shareId}")
    public ResponseEntity<ShareDetailsResponse> getShareDetails(
            @PathVariable UUID shareId,
            Principal principal) {

        UUID ownerId = getCurrentUserId(principal);

        return ResponseEntity.ok(
                shareService.getShareDetails(shareId, ownerId)
        );
    }


    // --------------------------------------------------
    // 5. UPDATE SHARE
    // --------------------------------------------------

    @PatchMapping("/{shareId}")
    public ResponseEntity<ShareResponse> updateShare(
            @PathVariable UUID shareId,
            @RequestBody UpdateShareRequest request,
            Principal principal) {

        UUID ownerId = getCurrentUserId(principal);

        return ResponseEntity.ok(
                shareService.updateShare(
                        shareId,
                        ownerId,
                        request
                )
        );
    }


    // --------------------------------------------------
    // 6. REVOKE SHARE
    // --------------------------------------------------

    @DeleteMapping("/{shareId}")
    public ResponseEntity<Void> revokeShare(
            @PathVariable UUID shareId,
            Principal principal) {

        UUID ownerId = getCurrentUserId(principal);

        shareService.revokeShare(shareId, ownerId);

        return ResponseEntity.noContent().build();
    }


    // --------------------------------------------------
    // AUTHENTICATED USER HELPER
    // --------------------------------------------------

    private UUID getCurrentUserId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        try {
            return UUID.fromString(principal.getName());

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated principal does not expose a UUID username"
            );
        }
    }
}
