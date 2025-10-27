package id.ac.polstatstis.mediakampus.repository;

import id.ac.polstatstis.mediakampus.entity.WorkResult;
import id.ac.polstatstis.mediakampus.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkResultRepository extends JpaRepository<WorkResult, Long> {
    List<WorkResult> findByAssignment(Assignment assignment);
}
