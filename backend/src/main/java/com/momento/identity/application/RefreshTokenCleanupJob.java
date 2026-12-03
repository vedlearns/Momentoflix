package com.momento.identity.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.momento.identity.infrastructure.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

/**
 * Deletes refresh tokens that expired more than RETENTION ago.
 * Revoked-but-unexpired rows are intentionally kept: they power reuse detection.
 */
@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupJob {

	private static final Logger log = LoggerFactory.getLogger(RefreshTokenCleanupJob.class);
	private static final Duration RETENTION = Duration.ofDays(7); // small audit window after expiry

	private final RefreshTokenRepository repository;
	private final Clock clock;

	@Scheduled(cron = "${momento.security.cleanup.cron:0 0 3 * * *}", zone = "UTC")
	@Transactional
	public void purgeExpired() {
		Instant cutoff = clock.instant().minus(RETENTION);
		int deleted = repository.deleteExpiredBefore(cutoff);
		log.info("Refresh token cleanup removed {} rows older than {}", deleted, cutoff);
	}
}
