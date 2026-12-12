
package com.momento.share.api.response;

import java.time.Instant;
import java.util.UUID;

import com.momento.share.domain.SharePermission;

public record PublicShareResponse(

        UUID id,

        UUID ownerId,

        UUID mediaItemId,

        UUID albumId,

        SharePermission permission,

        Instant expiresAt

) {
}
