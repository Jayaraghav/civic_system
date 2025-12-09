package com.visioners.civic.ngo.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import com.visioners.civic.user.entity.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * NGO (Non-Governmental Organization) entity
 * NGOs can propose to take care of complaints within their geographical radius
 * and submit solutions for officer approval
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NGO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    /** Geographic location of NGO headquarters */
    @Column(columnDefinition = "geography(Point,4326)", nullable = false)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.GEOMETRY)
    private Point locationPoint;

    /** Radius in kilometers within which NGO can operate (default 20km) */
    @Column(nullable = false)
    @Builder.Default
    private Double operatingRadius = 20.0;

    /** User account associated with this NGO */
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private Users user;

    /** NGO is active and can propose solutions */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // -------------------- TIMESTAMPS -------------------- //

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
