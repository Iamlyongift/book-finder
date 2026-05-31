package com.bookfinder.client;

import com.bookfinder.entity.Book;
import com.bookfinder.entity.SearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenLibraryClient {

    private final RestTemplate restTemplate;

    @Value("${open.library.api.url}")
    private String baseUrl;

    public List<Book> searchBooks(SearchRequest request) {
        try {
            String url = buildUrl(request);
            log.info("Calling Open Library API: {}", url);

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return parseResponse(response);

        } catch (Exception e) {
            log.error("Error calling Open Library API: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private String buildUrl(SearchRequest request) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/search.json");

        if (request.getTitle() != null && !request.getTitle().isBlank())
            builder.queryParam("title", request.getTitle());

        if (request.getAuthor() != null && !request.getAuthor().isBlank())
            builder.queryParam("author", request.getAuthor());

        if (request.getIsbn() != null && !request.getIsbn().isBlank())
            builder.queryParam("isbn", request.getIsbn());

        if (request.getGenre() != null && !request.getGenre().isBlank())
            builder.queryParam("subject", request.getGenre());

        // pagination
        builder.queryParam("page", request.getPage() + 1); // Open Library pages start at 1
        builder.queryParam("limit", request.getSize());

        return builder.toUriString();
    }

    @SuppressWarnings("unchecked")
    private List<Book> parseResponse(Map<String, Object> response) {
        List<Book> books = new ArrayList<>();

        if (response == null || !response.containsKey("docs")) return books;

        List<Map<String, Object>> docs = (List<Map<String, Object>>) response.get("docs");

        for (Map<String, Object> doc : docs) {
            try {
                String coverId = doc.get("cover_i") != null
                        ? doc.get("cover_i").toString() : null;

                String thumbnail = coverId != null
                        ? "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg"
                        : "";

                String isbn = extractIsbn(doc);

                Book book = Book.builder()
                        .id("ol_" + doc.getOrDefault("key", ""))
                        .title((String) doc.getOrDefault("title", "Unknown Title"))
                        .authors(extractAuthors(doc))
                        .description("")
                        .publisher(extractFirstString(doc, "publisher"))
                        .publishedDate(doc.get("first_publish_year") != null
                                ? doc.get("first_publish_year").toString() : "")
                        .genre(extractFirstString(doc, "subject"))
                        .thumbnail(thumbnail)
                        .isbn(isbn)
                        .averageRating(null)
                        .pageCount(doc.get("number_of_pages_median") != null
                                ? ((Number) doc.get("number_of_pages_median")).intValue() : null)
                        .source("OPEN_LIBRARY")
                        .build();

                books.add(book);
            } catch (Exception e) {
                log.warn("Error parsing Open Library item: {}", e.getMessage());
            }
        }
        return books;
    }

    @SuppressWarnings("unchecked")
    private List<String> extractAuthors(Map<String, Object> doc) {
        Object authors = doc.get("author_name");
        if (authors instanceof List) return (List<String>) authors;
        return List.of("Unknown Author");
    }

    @SuppressWarnings("unchecked")
    private String extractFirstString(Map<String, Object> doc, String key) {
        Object value = doc.get(key);
        if (value instanceof List) {
            List<Object> list = (List<Object>) value;
            if (!list.isEmpty()) return list.get(0).toString();
        }
        return "";
    }

    @SuppressWarnings("unchecked")
    private String extractIsbn(Map<String, Object> doc) {
        Object isbns = doc.get("isbn");
        if (isbns instanceof List) {
            List<Object> list = (List<Object>) isbns;
            if (!list.isEmpty()) return list.get(0).toString();
        }
        return "";
    }
}