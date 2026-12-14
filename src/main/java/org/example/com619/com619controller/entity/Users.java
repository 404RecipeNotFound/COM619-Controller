package org.example.com619.com619controller.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

/** Application user entity and Spring Security user-details implementation. */
@Data
@NoArgsConstructor
@Entity
@Table(name = "users", schema = "recipe")
public class Users implements UserDetails {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Stable public identifier generated when this entity is created. */
    @Setter(AccessLevel.NONE)
    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    /** Email address used as the user's login name. */
    @Column(nullable = false, unique = true)
    private String email;

    /** BCrypt password hash; excluded from JSON responses. */
    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String password;

    // Optional (UK GDPR data minimisation): users don't have to give us their name.
    /** Optional given name. */
    @Column(name = "first_name", nullable = true)
    private String firstName;

    /** Optional family name. */
    @Column(name = "surname", nullable = true)
    private String surname;

    /**
     * Optional profile picture as PNG bytes. Stored as bytea, not a Postgres large object (see
     * migration 015): large objects can only be read inside a transaction, and Users is loaded
     * outside one in several places.
     */
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "profile_picture_thumbnail", nullable = true)
    private byte[] profilePictureThumbnail;

    /** Timestamp set when the user is created. */
    // When the user agreed to each policy. Null for accounts created before consent was required.
    @Column(name = "privacy_policy_accepted_at", nullable = true)
    private LocalDateTime privacyPolicyAcceptedAt;

    @Column(name = "terms_of_service_accepted_at", nullable = true)
    private LocalDateTime termsOfServiceAcceptedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Supplies a UUID when one has not been set before persistence. */
    @PrePersist
    private void ensureDefaults() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }

    /**
     * Returns the authorities granted to the user. Cannot return <code>null</code>.
     *
     * @return the authorities, sorted by natural key (never <code>null</code>)
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    /**
     * Returns the username used to authenticate the user. Cannot return
     * <code>null</code>.
     *
     * @return the username (never <code>null</code>)
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Indicates whether the user's account has expired. An expired account cannot be
     * authenticated.
     *
     * @return <code>true</code> if the user's account is valid (ie non-expired),
     * <code>false</code> if no longer valid (ie expired)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;    }

    /**
     * Indicates whether the user is locked or unlocked. A locked user cannot be
     * authenticated.
     *
     * @return <code>true</code> if the user is not locked, <code>false</code> otherwise
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;    }

    /**
     * Indicates whether the user's credentials (password) has expired. Expired
     * credentials prevent authentication.
     *
     * @return <code>true</code> if the user's credentials are valid (ie non-expired),
     * <code>false</code> if no longer valid (ie expired)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;    }

    /**
     * Indicates whether the user is enabled or disabled. A disabled user cannot be
     * authenticated.
     *
     * @return <code>true</code> if the user is enabled, <code>false</code> otherwise
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
