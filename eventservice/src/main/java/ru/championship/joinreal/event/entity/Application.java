package ru.championship.joinreal.event.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;

import java.time.Instant;

@Entity
@Table(name = "event_applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(name = "applicant_comment", columnDefinition = "TEXT")
    private String applicantComment;

    @Column(name = "organizer_comment", columnDefinition = "TEXT")
    private String organizerComment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}