package com.momento.share.application;

import java.util.List;
import java.util.UUID;

import com.momento.share.api.request.CreateShareRequest;
import com.momento.share.api.request.UpdateShareRequest;
import com.momento.share.api.response.ShareDetailsResponse;
import com.momento.share.api.response.ShareResponse;

public interface ShareService {

    // Create a USER or LINK share
    ShareResponse createShare(
            UUID ownerId,
            CreateShareRequest request
    );

    // Get shares created by the logged-in user
    List<ShareResponse> getMyShares(UUID ownerId);

    // Get shares received by the logged-in user
    List<ShareResponse> getReceivedShares(UUID userId);

    // Get details of one share
    ShareDetailsResponse getShareDetails(
            UUID shareId,
            UUID ownerId
    );

    // Update permission or expiration
    ShareResponse updateShare(
            UUID shareId,
            UUID ownerId,
            UpdateShareRequest request
    );

    // Revoke a share
    void revokeShare(
            UUID shareId,
            UUID ownerId
    );
}
