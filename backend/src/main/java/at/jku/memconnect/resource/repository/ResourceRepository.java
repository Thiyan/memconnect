package at.jku.memconnect.resource.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import at.jku.memconnect.resource.model.Resource;

public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    @Override
    @EntityGraph(attributePaths = {"category"})
    Page<Resource> findAll(Specification<Resource> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Optional<Resource> findWithCategoryById(Long id);

    List<Resource> findByEmergencyNumberTrueOrderBySortOrderAscNameAsc();

    /** [categoryId, count] for the category chips. */
    @Query("SELECT r.category.id, COUNT(r) FROM Resource r WHERE r.category IS NOT NULL GROUP BY r.category.id")
    List<Object[]> countByCategory();
}
