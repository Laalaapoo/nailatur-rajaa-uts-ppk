package id.ac.polstatstis.mediakampus.repository;

import id.ac.polstatstis.mediakampus.entity.Assignment;
import id.ac.polstatstis.mediakampus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByAnggota(User anggota);
}
