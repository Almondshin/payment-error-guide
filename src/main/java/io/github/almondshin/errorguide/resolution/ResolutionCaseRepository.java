package io.github.almondshin.errorguide.resolution;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResolutionCaseRepository extends JpaRepository<ResolutionCase, Long> {

	List<ResolutionCase> findTop3ByErrorCodeOrderByIdDesc(String errorCode);

	Page<ResolutionCase> findAllByOrderByIdDesc(Pageable pageable);

	boolean existsByErrorCode(String errorCode);

}
