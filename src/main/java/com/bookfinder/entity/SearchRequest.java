package com.bookfinder.entity;

import lombok.Data;

@Data
public class SearchRequest {

    private String title;
    private String author;
    private String genre;
    private String isbn;
    private int page = 0;      // default page 0
    private int size = 10;     // default 10 results per page
}