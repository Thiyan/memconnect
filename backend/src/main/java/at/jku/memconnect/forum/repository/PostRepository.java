package at.jku.memconnect.forum.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import at.jku.memconnect.forum.model.Post;

public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    /** Used for search and filters (see PostSpecifications); loads author and category in one query. */
    @Override
    @EntityGraph(attributePaths = {"author", "category"})
    Page<Post> findAll(Specification<Post> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    Optional<Post> findWithAuthorById(Long id);

    /** [categoryId, postCount] for the "Forum Categories" sidebar. */
    @Query("SELECT p.category.id, COUNT(p) FROM Post p WHERE p.category IS NOT NULL GROUP BY p.category.id")
    List<Object[]> countByCategory();
}
