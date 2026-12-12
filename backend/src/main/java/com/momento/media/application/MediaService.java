package com.momento.media.application;

import com.momento.media.api.request.CompleteUploadRequest;
import com.momento.media.api.request.InitiateUploadRequest;
import com.momento.media.api.request.MediaLibraryQuery;
import com.momento.media.api.response.MediaDetailsResponse;
import com.momento.media.api.response.MediaDownloadResponse;
import com.momento.media.api.response.UploadResponse;
import com.momento.media.api.response.MediaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface MediaService {
    UploadResponse initiateUpload(
            String authenticatedEmail,
            InitiateUploadRequest request
    );

    MediaDetailsResponse completeUpload(
            String authenticatedEmail,
            UUID mediaId,
            CompleteUploadRequest request
    );
    Page<MediaResponse> getMediaLibrary(
            String authenticatedEmail,
            MediaLibraryQuery query,
            Pageable pageable
    );
    MediaDetailsResponse getMediaDetails(
            String authenticatedEmail,
            UUID mediaId
    );
    MediaDownloadResponse generateDownloadUrl(
            String authenticatedEmail,
            UUID mediaId
    );
    Page<MediaResponse> getRecentlyUploaded(
            String authenticatedEmail,
            Pageable pageable
    );
    void deleteMedia(
            String authenticatedEmail,
            UUID mediaId
    );
}
