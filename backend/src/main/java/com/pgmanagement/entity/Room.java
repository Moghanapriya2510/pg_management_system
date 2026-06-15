package com.pgmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Optimistic-lock guard: two concurrent room-approvals that both flip
     *  occupancy will collide here, so one rolls back instead of over-assigning. */
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pg_id", nullable = false)
    private PG pg;

    @Column(nullable = false)
    private String roomNumber;

    private Integer capacity;

    @Column(precision = 10, scale = 2)
    private BigDecimal rentAmount;

    @Builder.Default
    private Boolean isOccupied = false;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RoomType type = RoomType.SINGLE;

    // ── Matching attributes (used by Genetic Algorithm room-suggestion) ──
    /** Floor number, e.g. 1, 2, 3. Used in tenant preference matching. */
    @Builder.Default
    private Integer floor = 1;

    /** Whether the room has air conditioning. Used in tenant preference matching. */
    @Builder.Default
    private Boolean hasAc = false;

    /** Count of active RoomAssignments for this room. Populated by the service layer — not persisted. */
    @Transient
    private Integer currentOccupancy;

    public enum RoomType {
        SINGLE, DOUBLE, TRIPLE, DORMITORY
    }
}
