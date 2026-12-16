package at.jku.memconnect.article.model;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A Knowledge Base topic ("Explore Knowledge Base"). */
@Entity
@Table(name = "article")
@Getter
@Setter
@NoArgsConstructor
public class Article extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    /** Short description shown in the topic list. */
    @Column(length = 500)
    private String summary;

    @Column(nullable = false, length = 20000) // TEXT in PostgreSQL
    private String body;

    /** Link to the original source ("Read more"). */
    @Column(length = 300)
    private String source;

    @Column(length = 50)
    private String icon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    /** Reading order in the topic list (lower first). */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}
