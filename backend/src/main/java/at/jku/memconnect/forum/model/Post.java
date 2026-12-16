package at.jku.memconnect.forum.model;

import java.util.ArrayList;
import java.util.List;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A forum discussion ("Start a Discussion or Question"). */
@Entity
@Table(name = "post")
@Getter
@Setter
@NoArgsConstructor
public class Post extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /** "Topic / Headline". */
    @Column(nullable = false, length = 200)
    private String title;

    /** "Topic Details". */
    @Column(nullable = false, length = 10000) // TEXT in PostgreSQL
    private String body;

    @Column(name = "attachment_url", length = 500)
    private String attachmentUrl;

    @OneToMany(mappedBy = "post", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Comment> comments = new ArrayList<>();
}
