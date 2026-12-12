
package com.momento.share.application;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.momento.share.api.response.PublicShareResponse;
import com.momento.share.domain.Share;
import com.momento.share.infrastructure.ShareRepository;

@Service
@Transactional(readOnly = true)
public class ShareAccessService {

    private final ShareRepository shareRepository;
    private final ShareTokenService tokenService;

    public ShareAccessService(
            ShareRepository shareRepository,
            ShareTokenService tokenService) {

        this.shareRepository = shareRepository;
        this.tokenService = tokenService;
    }

    // --------------------------------------------------
    // 1. PUBLIC LINK ACCESS
    // --------------------------------------------------

    public PublicShareResponse accessPublicShare(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Share link is invalid or unavailable"
            );
        }

        String tokenHash = tokenService.hashToken(rawToken);

        Share share = shareRepository.findActiveByTokenHash(
                tokenHash,
                Instant.now()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Share link is invalid or unavailable"
                )
        );

        return new PublicShareResponse(
                share.getId(),
                share.getOwnerId(),
                share.getMediaItemId(),
                share.getAlbumId(),
                share.getPermission(),
                share.getExpiresAt()
        );
    }


    // --------------------------------------------------
    // 2. REGISTERED USER MEDIA ACCESS
    // --------------------------------------------------

    public boolean canUserAccessMedia(
            UUID userId,
            UUID mediaItemId) {

        if (userId == null || mediaItemId == null) {
            return false;
        }

        return shareRepository.hasActiveAccessToMedia(
                userId,
                mediaItemId,
                Instant.now()
        );
    }


    // --------------------------------------------------
    // 3. REGISTERED USER DOWNLOAD ACCESS
    // --------------------------------------------------

    public boolean canUserDownloadMedia(
            UUID userId,
            UUID mediaItemId) {

        if (userId == null || mediaItemId == null) {
            return false;
        }

        return shareRepository.hasActiveDownloadAccessToMedia(
                userId,
                mediaItemId,
                Instant.now()
        );
    }
}
