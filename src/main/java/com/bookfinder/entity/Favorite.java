package com.bookfinder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "favorites")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookId;
    private String title;
    private String isbn;
    private String publisher;
    private String publishedDate;
    private String genre;
    private String thumbnail;
    private String source;
    private Double averageRating;
    private Integer pageCount;

    @ElementCollection
    @CollectionTable(name = "favorite_authors",
            joinColumns = @JoinColumn(name = "favorite_id"))
    @Column(name = "author")
    private List<String> authors;

    @Column(length = 2000)
    private String description;

    private LocalDateTime savedAt;

    @PrePersist
    public void prePersist() {
        savedAt = LocalDateTime.now();
    }
}