package com.bookfinder.entity;




import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name="books")
public class Book {

    private String id;
    private String title;
    private List<String> authors;
    private String description;
    private String isbn;
    private String publisher;
    private String publishedDate;
    private String genre;
    private String thumbnail;
    private String source;
    private Double averageRating;
    private Integer pageCount;
}
