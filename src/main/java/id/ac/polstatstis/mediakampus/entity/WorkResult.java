package id.ac.polstatstis.mediakampus.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;

    @ManyToOne
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @Column(nullable = false)
    private String fileUrl; // link file (bisa nanti diganti jadi upload file beneran)

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @Column(columnDefinition = "TEXT")
    private String notes; // catatan anggota / keterangan
}
