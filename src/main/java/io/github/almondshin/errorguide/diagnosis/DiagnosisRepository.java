package io.github.almondshin.errorguide.diagnosis;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {

	Page<Diagnosis> findAllByOrderByIdDesc(Pageable pageable);

}
