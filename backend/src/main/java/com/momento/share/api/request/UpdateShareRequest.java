
package com.momento.share.api.request;

import java.time.Instant;

import com.momento.share.domain.SharePermission;

public record UpdateShareRequest(

        SharePermission permission,

        Instant expiresAt

) {
}
