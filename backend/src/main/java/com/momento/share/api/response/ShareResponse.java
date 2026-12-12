package com.momento.share.api.response;
import java.time.Instant;
import java.util.UUID;

import com.momento.share.domain.SharePermission;
import com.momento.share.domain.ShareType;

public record ShareResponse(

        UUID id,

        UUID ownerId,

        UUID recipientUserId,

        UUID mediaItemId,

        UUID albumId,

        ShareType shareType,

        SharePermission permission,

        Instant expiresAt,

        Instant createdAt,

        String shareToken

) {
}
