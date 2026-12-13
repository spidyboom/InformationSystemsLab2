package ru.ifmo.se.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_history")
@NoArgsConstructor
public class ImportHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Getter @Setter
    private User user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Getter @Setter
    private ImportStatus status;

    @Column(name = "objects_count")
    @Getter @Setter
    private Integer objectsCount;

    @NotNull
    @Column(name = "started_at", nullable = false, updatable = false)
    @Getter @Setter
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    @Getter @Setter
    private LocalDateTime finishedAt;

    @PrePersist
    public void prePersist() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }
}