package io.github.almondshin.errorguide.catalog;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ErrorCodeRepository extends JpaRepository<ErrorCode, Long> {

	Optional<ErrorCode> findByCode(String code);

	boolean existsByCode(String code);

	List<ErrorCode> findAllByOrderByCode();

	@Query("""
			select e from ErrorCode e
			where lower(e.code) like lower(concat('%', :keyword, '%')) escape '!'
			   or lower(e.title) like lower(concat('%', :keyword, '%')) escape '!'
			order by e.code""")
	List<ErrorCode> search(String keyword);

}
