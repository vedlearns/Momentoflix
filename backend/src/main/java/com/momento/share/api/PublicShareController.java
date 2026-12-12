
package com.momento.share.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.momento.share.api.response.PublicShareResponse;
import com.momento.share.application.ShareAccessService;

@RestController
@RequestMapping("/api/v1/public/shares")
public class PublicShareController {

    private final ShareAccessService shareAccessService;

    public PublicShareController(
            ShareAccessService shareAccessService) {

        this.shareAccessService = shareAccessService;
    }

    // --------------------------------------------------
    // ACCESS PUBLIC SHARE
    // --------------------------------------------------

    @GetMapping("/{token}")
    public ResponseEntity<PublicShareResponse> accessPublicShare(
            @PathVariable String token) {

        PublicShareResponse response =
                shareAccessService.accessPublicShare(token);

        return ResponseEntity.ok(response);
    }
}
