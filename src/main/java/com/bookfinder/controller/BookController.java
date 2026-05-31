package com.bookfinder.controller;

import com.bookfinder.entity.SearchRequest;
import com.bookfinder.entity.SearchResponse;
import com.bookfinder.service.BookSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookSearchService bookSearchService;

    // Search by multiple criteria at once
    // GET /api/books/search?title=java&author=bloch&genre=tech&isbn=123&page=0&size=10
    @GetMapping("/search")
    public ResponseEntity<SearchResponse> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String isbn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        SearchRequest request = new SearchRequest();
        request.setTitle(title);
        request.setAuthor(author);
        request.setGenre(genre);
        request.setIsbn(isbn);
        request.setPage(page);
        request.setSize(size);

        SearchResponse response = bookSearchService.searchBooks(request);
        return ResponseEntity.ok(response);
    }

    // Search by title only
    // GET /api/books/title?q=clean+code&page=0&size=10
    @GetMapping("/title")
    public ResponseEntity<SearchResponse> searchByTitle(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(bookSearchService.searchByTitle(q, page, size));
    }

    // Search by author only
    // GET /api/books/author?q=robert+martin&page=0&size=10
    @GetMapping("/author")
    public ResponseEntity<SearchResponse> searchByAuthor(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(bookSearchService.searchByAuthor(q, page, size));
    }

    // Search by genre only
    // GET /api/books/genre?q=fantasy&page=0&size=10
    @GetMapping("/genre")
    public ResponseEntity<SearchResponse> searchByGenre(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(bookSearchService.searchByGenre(q, page, size));
    }

    // Search by ISBN only
    // GET /api/books/isbn?q=9780132350884
    @GetMapping("/isbn")
    public ResponseEntity<SearchResponse> searchByIsbn(@RequestParam String q) {
        return ResponseEntity.ok(bookSearchService.searchByIsbn(q));
    }
}