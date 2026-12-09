package com.canteen.repository;

import com.canteen.entity.Complaint;
import com.canteen.entity.ComplaintStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @EntityGraph(attributePaths = {"user"})
    List<Complaint> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<Complaint> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"user"})
    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    @Override
    @EntityGraph(attributePaths = {"user"})
    Optional<Complaint> findById(Long id);
}
