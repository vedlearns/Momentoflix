
package com.momento.share.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.momento.share.api.request.CreateShareRequest;
import com.momento.share.api.request.UpdateShareRequest;
import com.momento.share.api.response.ShareDetailsResponse;
import com.momento.share.api.response.ShareResponse;
import com.momento.share.domain.Share;
import com.momento.share.domain.ShareType;
import com.momento.share.infrastructure.ShareRepository;

@Service
@Transactional
public class ShareServiceImpl implements ShareService {

    private final ShareRepository shareRepository;
    private final ShareTokenService tokenService;

    public ShareServiceImpl(
            ShareRepository shareRepository,
            ShareTokenService tokenService) {

        this.shareRepository = shareRepository;
        this.tokenService = tokenService;
    }

    // --------------------------------------------------
    // 1. CREATE SHARE
    // --------------------------------------------------

    @Override
    public ShareResponse createShare(
            UUID ownerId,
            CreateShareRequest request) {

        if (ownerId == null || request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner and request are required"
            );
        }

        if (request.shareType() == null ||
                request.permission() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Share type and permission are required"
            );
        }

        // Exactly one target must be provided.
        boolean hasMedia = request.mediaItemId() != null;
        boolean hasAlbum = request.albumId() != null;

        if (hasMedia == hasAlbum) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide exactly one of mediaItemId or albumId"
            );
        }

        if (request.expiresAt() != null &&
                !request.expiresAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiration must be in the future"
            );
        }

        Share share;
        String rawToken = null;

        if (request.shareType() == ShareType.USER) {

            if (request.recipientUserId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Recipient user ID is required"
                );
            }

            if (ownerId.equals(request.recipientUserId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "You cannot share content with yourself"
                );
            }

            share = Share.forUser(
                    ownerId,
                    request.recipientUserId(),
                    request.mediaItemId(),
                    request.albumId(),
                    request.permission(),
                    request.expiresAt()
            );

        } else if (request.shareType() == ShareType.LINK) {

            if (request.recipientUserId() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "LINK shares cannot have a recipient user ID"
                );
            }

            rawToken = tokenService.generateToken();

            String tokenHash = tokenService.hashToken(rawToken);

            share = Share.forLink(
                    ownerId,
                    request.mediaItemId(),
                    request.albumId(),
                    request.permission(),
                    tokenHash,
                    request.expiresAt()
            );

        } else {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported share type"
            );
        }

        Share savedShare = shareRepository.save(share);

        return toResponse(savedShare, rawToken);
    }


    // --------------------------------------------------
    // 2. GET MY SHARES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ShareResponse> getMyShares(UUID ownerId) {

        return shareRepository
                .findByOwnerIdAndRevokedAtIsNullOrderByCreatedAtDesc(
                        ownerId
                )
                .stream()
                .map(share -> toResponse(share, null))
                .toList();
    }


    // --------------------------------------------------
    // 3. GET RECEIVED SHARES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ShareResponse> getReceivedShares(UUID userId) {

        return shareRepository
                .findActiveSharedWithUser(
                        userId,
                        Instant.now(),
                        org.springframework.data.domain.PageRequest.of(0, 100)
                )
                .getContent()
                .stream()
                .map(share -> toResponse(share, null))
                .toList();
    }


    // --------------------------------------------------
    // 4. GET SHARE DETAILS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public ShareDetailsResponse getShareDetails(
            UUID shareId,
            UUID ownerId) {

        Share share = getOwnedShare(shareId, ownerId);

        return toDetailsResponse(share);
    }


    // --------------------------------------------------
    // 5. UPDATE SHARE
    // --------------------------------------------------

    @Override
    public ShareResponse updateShare(
            UUID shareId,
            UUID ownerId,
            UpdateShareRequest request) {

        if (request == null ||
                (request.permission() == null &&
                 request.expiresAt() == null)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one update field is required"
            );
        }

        Share share = getOwnedShare(shareId, ownerId);

        if (!share.isActive(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inactive shares cannot be updated"
            );
        }

        if (request.permission() != null) {
            share.updatePermission(request.permission());
        }

        if (request.expiresAt() != null) {
            share.updateExpiration(request.expiresAt());
        }

        return toResponse(shareRepository.save(share), null);
    }


    // --------------------------------------------------
    // 6. REVOKE SHARE
    // --------------------------------------------------

    @Override
    public void revokeShare(UUID shareId, UUID ownerId) {

        Share share = getOwnedShare(shareId, ownerId);

        share.revoke(Instant.now());

        shareRepository.save(share);
    }


    // --------------------------------------------------
    // PRIVATE HELPER METHODS
    // --------------------------------------------------

    private Share getOwnedShare(UUID shareId, UUID ownerId) {

        return shareRepository.findByIdAndOwnerId(
                shareId,
                ownerId
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Share not found"
                )
        );
    }

    private ShareResponse toResponse(
            Share share,
            String rawToken) {

        return new ShareResponse(
                share.getId(),
                share.getOwnerId(),
                share.getRecipientUserId(),
                share.getMediaItemId(),
                share.getAlbumId(),
                share.getShareType(),
                share.getPermission(),
                share.getExpiresAt(),
                share.getCreatedAt(),
                rawToken
        );
    }

    private ShareDetailsResponse toDetailsResponse(Share share) {

        return new ShareDetailsResponse(
                share.getId(),
                share.getOwnerId(),
                share.getRecipientUserId(),
                share.getMediaItemId(),
                share.getAlbumId(),
                share.getShareType(),
                share.getPermission(),
                share.getStatus(),
                share.getExpiresAt(),
                share.getRevokedAt(),
                share.getCreatedAt()
        );
    }
}
