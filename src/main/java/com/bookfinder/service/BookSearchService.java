package com.bookfinder.service;

import com.bookfinder.client.GoogleBooksClient;
import com.bookfinder.client.OpenLibraryClient;
import com.bookfinder.entity.Book;
import com.bookfinder.entity.SearchRequest;
import com.bookfinder.entity.SearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookSearchService {

    private final GoogleBooksClient googleBooksClient;
    private final OpenLibraryClient openLibraryClient;

    public SearchResponse searchBooks(SearchRequest request) {
        log.info("Searching books with criteria: {}", request);

        List<Book> googleBooks = new ArrayList<>();
        List<Book> openLibraryBooks = new ArrayList<>();

        // call both APIs concurrently would be ideal but sequential is fine for now
        try {
            googleBooks = googleBooksClient.searchBooks(request);
            log.info("Google Books returned {} results", googleBooks.size());
        } catch (Exception e) {
            log.error("Google Books search failed: {}", e.getMessage());
        }

        try {
            openLibraryBooks = openLibraryClient.searchBooks(request);
            log.info("Open Library returned {} results", openLibraryBooks.size());
        } catch (Exception e) {
            log.error("Open Library search failed: {}", e.getMessage());
        }

        // merge both lists
        List<Book> allBooks = new ArrayList<>();
        allBooks.addAll(googleBooks);
        allBooks.addAll(openLibraryBooks);

        // remove duplicates by ISBN (if both APIs return same book)
        List<Book> deduplicated = deduplicateByIsbn(allBooks);

        // apply pagination on merged results
        List<Book> paginated = paginate(deduplicated, request.getPage(), request.getSize());

        return SearchResponse.builder()
                .books(paginated)
                .currentPage(request.getPage())
                .totalResults(deduplicated.size())
                .resultsPerPage(request.getSize())
                .source("BOTH")
                .build();
    }

    private List<Book> deduplicateByIsbn(List<Book> books) {
        List<Book> result = new ArrayList<>();
        List<String> seenIsbns = new ArrayList<>();

        for (Book book : books) {
            String isbn = book.getIsbn();
            // if no ISBN or ISBN not seen yet, keep the book
            if (isbn == null || isbn.isBlank() || !seenIsbns.contains(isbn)) {
                result.add(book);
                if (isbn != null && !isbn.isBlank()) {
                    seenIsbns.add(isbn);
                }
            }
        }
        return result;
    }

    private List<Book> paginate(List<Book> books, int page, int size) {
        int fromIndex = page * size;
        if (fromIndex >= books.size()) return new ArrayList<>();

        int toIndex = Math.min(fromIndex + size, books.size());
        return books.subList(fromIndex, toIndex);
    }

    public SearchResponse searchByTitle(String title, int page, int size) {
        SearchRequest request = new SearchRequest();
        request.setTitle(title);
        request.setPage(page);
        request.setSize(size);
        return searchBooks(request);
    }

    public SearchResponse searchByAuthor(String author, int page, int size) {
        SearchRequest request = new SearchRequest();
        request.setAuthor(author);
        request.setPage(page);
        request.setSize(size);
        return searchBooks(request);
    }

    public SearchResponse searchByIsbn(String isbn) {
        SearchRequest request = new SearchRequest();
        request.setIsbn(isbn);
        request.setPage(0);
        request.setSize(5);
        return searchBooks(request);
    }

    public SearchResponse searchByGenre(String genre, int page, int size) {
        SearchRequest request = new SearchRequest();
        request.setGenre(genre);
        request.setPage(page);
        request.setSize(size);
        return searchBooks(request);
    }
}