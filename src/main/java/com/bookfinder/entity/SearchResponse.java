package com.bookfinder.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchResponse {

    private List<Book> books;
    private int currentPage;
    private int totalResults;
    private int resultsPerPage;
    private String source;

}
