
package com.momento.share.api.response;

import java.time.Instant;
import java.util.UUID;

import com.momento.share.domain.SharePermission;
import com.momento.share.domain.ShareStatus;
import com.momento.share.domain.ShareType;

public record ShareDetailsResponse(

        UUID id,

        UUID ownerId,

        UUID recipientUserId,

        UUID mediaItemId,

        UUID albumId,

        ShareType shareType,

        SharePermission permission,

        ShareStatus status,

        Instant expiresAt,

        Instant revokedAt,

        Instant createdAt

) {
}
