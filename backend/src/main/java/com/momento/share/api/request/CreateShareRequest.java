package com.momento.share.api.request;

import java.time.Instant;
import java.util.UUID;

import com.momento.share.domain.SharePermission;
import com.momento.share.domain.ShareType;

public record CreateShareRequest(

        UUID recipientUserId,

        UUID mediaItemId,

        UUID albumId,

        ShareType shareType,

        SharePermission permission,

        Instant expiresAt

) {
}
