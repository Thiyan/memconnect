package at.jku.memconnect.category.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByTypeOrderBySortOrderAscNameAsc(CategoryType type);

    Optional<Category> findByIdAndType(Long id, CategoryType type);
}
