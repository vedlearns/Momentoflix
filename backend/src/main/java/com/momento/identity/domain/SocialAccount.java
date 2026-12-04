
package com.momento.identity.domain;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Represents a link between a Momento user and an external identity provider
 * such as Google or Apple.
 *
 * A single Momento user can have multiple social accounts linked to them.
 *
 * The provider's stable "sub" (subject) claim is used to identify the user
 * at the external provider. Unlike email, this identifier does not change
 * for the same provider account.
 *
 * The email is stored for reference only because it may change at the provider.
 */
@Entity
@Table(name = "social_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SocialAccount {

    /**
     * Unique identifier for this social account record in the Momento database.
     * Generated automatically by Hibernate as a UUID.
     *
     * This is NOT the Google or Apple user ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    /**
     * ID of the corresponding user in Momento's users table.
     *
     * This links the external social identity to an existing Momento user.
     */
    @Column(name = "user_id", nullable = false, columnDefinition = "uuid")
    private UUID userId;

    /**
     * Identifies the external authentication provider.
     *
     * Examples: GOOGLE, APPLE.
     * Stored as a string in the database rather than as an ordinal number.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    private AuthProvider provider;

    /**
     * The user's unique and stable identifier assigned by the external provider.
     *
     * This value comes from the "sub" (subject) claim of the verified ID token.
     *
     * For example, Google's ID token may contain:
     * "sub": "109876543210987654321"
     *
     * This identifier is used together with the provider to find the same
     * social account during future login attempts.
     *
     * It is NOT the ID token itself.
     */
    @Column(name = "provider_subject", nullable = false, length = 255)
    private String providerSubject;

    /**
     * Email address returned by the external provider.
     *
     * Stored for reference only. Email is not used as the primary identifier
     * for an existing social account because it can change.
     */
    @Column(name = "email", length = 320)
    private String email;

    /**
     * Timestamp indicating when this social account was linked to Momento.
     * Automatically populated by Hibernate when the record is created.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;


    public SocialAccount(UUID userId, AuthProvider provider, String providerSubject, String email) {
        this.userId = userId;
        this.provider = provider;
        this.providerSubject = providerSubject;
        this.email = email;
    }
}
