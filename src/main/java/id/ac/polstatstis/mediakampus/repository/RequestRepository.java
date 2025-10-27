package id.ac.polstatstis.mediakampus.repository;

import id.ac.polstatstis.mediakampus.entity.Request;
import id.ac.polstatstis.mediakampus.entity.RequestStatus;
import id.ac.polstatstis.mediakampus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByPemohon(User pemohon);
    List<Request> findByStatus(RequestStatus status);
}
