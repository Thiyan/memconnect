package at.jku.memconnect.forum.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.repository.CategoryRepository;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.exception.BadRequestException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.forum.dto.AuthorDto;
import at.jku.memconnect.forum.dto.CategorySummary;
import at.jku.memconnect.forum.dto.CommentRequest;
import at.jku.memconnect.forum.dto.CommentResponse;
import at.jku.memconnect.forum.dto.ForumCategoryResponse;
import at.jku.memconnect.forum.dto.PostDetail;
import at.jku.memconnect.forum.dto.PostRequest;
import at.jku.memconnect.forum.dto.PostSummary;
import at.jku.memconnect.forum.model.Comment;
import at.jku.memconnect.forum.model.Post;
import at.jku.memconnect.forum.repository.CommentRepository;
import at.jku.memconnect.forum.repository.PostRepository;
import at.jku.memconnect.forum.repository.PostSpecifications;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ForumService {

    private static final int MAX_PAGE_SIZE = 50;

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUser currentUser;

    // ---------- posts ----------

    @Transactional(readOnly = true)
    public PageResponse<PostSummary> listPosts(Long categoryId, String query, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Post> spec = Specification.allOf(
                PostSpecifications.inCategory(categoryId), PostSpecifications.matches(query));
        Page<Post> posts = postRepository.findAll(spec, pageable);

        List<Long> ids = posts.getContent().stream().map(Post::getId).toList();
        Map<Long, Long> replyCounts = ids.isEmpty() ? Map.of()
                : commentRepository.countByPostIds(ids).stream()
                        .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));

        Viewer viewer = viewer();
        List<PostSummary> content = posts.getContent().stream()
                .map(p -> new PostSummary(p.getId(), p.getTitle(), p.getBody(), CategorySummary.from(p.getCategory()),
                        AuthorDto.from(p.getAuthor()), p.getAttachmentUrl(), replyCounts.getOrDefault(p.getId(), 0L),
                        p.getCreatedAt(), p.getUpdatedAt(), viewer.isOwner(p.getAuthor()), viewer.canDelete(p.getAuthor())))
                .toList();
        return PageResponse.of(posts, content);
    }

    @Transactional(readOnly = true)
    public PostDetail getPost(Long id) {
        return toDetail(findPost(id));
    }

    @Transactional
    public PostDetail createPost(PostRequest req) {
        Post post = new Post();
        post.setAuthor(currentUser.get());
        apply(post, req);
        return toDetail(postRepository.save(post));
    }

    @Transactional
    public PostDetail updatePost(Long id, PostRequest req) {
        Post post = findPost(id);
        if (!viewer().isOwner(post.getAuthor())) {
            throw new AccessDeniedException("You can only edit your own posts");
        }
        apply(post, req);
        return toDetail(postRepository.saveAndFlush(post));
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = findPost(id);
        if (!viewer().canDelete(post.getAuthor())) {
            throw new AccessDeniedException("You can only delete your own posts");
        }
        postRepository.delete(post);
    }

    // ---------- comments ----------

    @Transactional
    public CommentResponse addComment(Long postId, CommentRequest req) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new NotFoundException("Post", postId));
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(currentUser.get());
        comment.setBody(req.body().trim());
        return toResponse(commentRepository.save(comment), viewer());
    }

    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentRepository.findWithAuthorById(id)
                .orElseThrow(() -> new NotFoundException("Reply", id));
        if (!viewer().canDelete(comment.getAuthor())) {
            throw new AccessDeniedException("You can only delete your own replies");
        }
        commentRepository.delete(comment);
    }

    // ---------- categories ----------

    @Transactional(readOnly = true)
    public List<ForumCategoryResponse> listCategories() {
        Map<Long, Long> counts = postRepository.countByCategory().stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
        return categoryRepository.findByTypeOrderBySortOrderAscNameAsc(CategoryType.FORUM).stream()
                .map(c -> new ForumCategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getColor(),
                        counts.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    // ---------- helpers ----------

    private Post findPost(Long id) {
        return postRepository.findWithAuthorById(id).orElseThrow(() -> new NotFoundException("Post", id));
    }

    private void apply(Post post, PostRequest req) {
        post.setTitle(req.title().trim());
        post.setBody(req.body().trim());
        post.setAttachmentUrl(StringUtils.hasText(req.attachmentUrl()) ? req.attachmentUrl().trim() : null);
        post.setCategory(req.categoryId() == null ? null : forumCategory(req.categoryId()));
    }

    private Category forumCategory(Long id) {
        return categoryRepository.findByIdAndType(id, CategoryType.FORUM)
                .orElseThrow(() -> new BadRequestException("Select a valid forum category."));
    }

    private PostDetail toDetail(Post p) {
        Viewer viewer = viewer();
        List<CommentResponse> comments = p.getId() == null ? List.of()
                : commentRepository.findByPostIdOrderByCreatedAtAsc(p.getId()).stream()
                        .map(c -> toResponse(c, viewer))
                        .toList();
        return new PostDetail(p.getId(), p.getTitle(), p.getBody(), CategorySummary.from(p.getCategory()),
                AuthorDto.from(p.getAuthor()), p.getAttachmentUrl(), p.getCreatedAt(), p.getUpdatedAt(),
                viewer.isOwner(p.getAuthor()), viewer.canDelete(p.getAuthor()), comments);
    }

    private CommentResponse toResponse(Comment c, Viewer viewer) {
        return new CommentResponse(c.getId(), c.getPost().getId(), AuthorDto.from(c.getAuthor()), c.getBody(),
                c.getCreatedAt(), viewer.canDelete(c.getAuthor()));
    }

    private Viewer viewer() {
        return currentUser.isSignedIn() ? new Viewer(currentUser.id(), currentUser.isAdmin()) : new Viewer(null, false);
    }

    /** Who is looking: decides the edit/delete flags. Anonymous visitors have id null. */
    private record Viewer(Long id, boolean admin) {

        boolean isOwner(User author) {
            return id != null && id.equals(author.getId());
        }

        boolean canDelete(User author) {
            return admin || isOwner(author);
        }
    }
}
