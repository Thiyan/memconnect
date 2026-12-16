package at.jku.memconnect.forum.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.forum.dto.CommentRequest;
import at.jku.memconnect.forum.dto.CommentResponse;
import at.jku.memconnect.forum.dto.ForumCategoryResponse;
import at.jku.memconnect.forum.dto.PostDetail;
import at.jku.memconnect.forum.dto.PostRequest;
import at.jku.memconnect.forum.dto.PostSummary;
import at.jku.memconnect.forum.service.ForumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Community Forum", description = "Discussions, replies and forum categories")
@RestController
@RequestMapping("/api/v1/forum")
@RequiredArgsConstructor
public class ForumController {

    private final ForumService forumService;

    @Operation(summary = "Recent discussions, filter by category, search by keyword (public)")
    @GetMapping("/posts")
    public PageResponse<PostSummary> listPosts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return forumService.listPosts(categoryId, query, page, size);
    }

    @Operation(summary = "One discussion with its replies (public)")
    @GetMapping("/posts/{id}")
    public PostDetail getPost(@PathVariable Long id) {
        return forumService.getPost(id);
    }

    @Operation(summary = "Start a discussion")
    @PostMapping("/posts")
    @ResponseStatus(HttpStatus.CREATED)
    public PostDetail createPost(@Valid @RequestBody PostRequest request) {
        return forumService.createPost(request);
    }

    @Operation(summary = "Edit your own discussion")
    @PutMapping("/posts/{id}")
    public PostDetail updatePost(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        return forumService.updatePost(id, request);
    }

    @Operation(summary = "Delete your own discussion (admins: any)")
    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable Long id) {
        forumService.deletePost(id);
    }

    @Operation(summary = "Reply to a discussion")
    @PostMapping("/posts/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return forumService.addComment(id, request);
    }

    @Operation(summary = "Delete your own reply (admins: any)")
    @DeleteMapping("/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id) {
        forumService.deleteComment(id);
    }

    @Operation(summary = "Forum categories with post counts (public)")
    @GetMapping("/categories")
    public List<ForumCategoryResponse> listCategories() {
        return forumService.listCategories();
    }
}
