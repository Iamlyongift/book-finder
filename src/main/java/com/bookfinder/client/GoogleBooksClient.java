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
public class GoogleBooksClient {

    private final RestTemplate restTemplate;

    @Value("${google.books.api.url}")
    private String baseUrl;

    @Value("${google.books.api.key}")
    private String apiKey;

    public List<Book> searchBooks(SearchRequest request) {
        try {
            String query = buildQuery(request);
            int startIndex = request.getPage() * request.getSize();

            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/volumes")
                    .queryParam("q", query)
                    .queryParam("startIndex", startIndex)
                    .queryParam("maxResults", request.getSize())
                    .queryParam("key", apiKey)
                    .toUriString();

            log.info("Calling Google Books API: {}", url);

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return parseResponse(response);

        } catch (Exception e) {
            log.error("Error calling Google Books API: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private String buildQuery(SearchRequest request) {
        StringBuilder query = new StringBuilder();

        if (request.getTitle() != null && !request.getTitle().isBlank())
            query.append("intitle:").append(request.getTitle()).append(" ");

        if (request.getAuthor() != null && !request.getAuthor().isBlank())
            query.append("inauthor:").append(request.getAuthor()).append(" ");

        if (request.getIsbn() != null && !request.getIsbn().isBlank())
            query.append("isbn:").append(request.getIsbn()).append(" ");

        if (request.getGenre() != null && !request.getGenre().isBlank())
            query.append("subject:").append(request.getGenre()).append(" ");

        // fallback if nothing is provided
        if (query.isEmpty()) query.append("books");

        return query.toString().trim();
    }

    @SuppressWarnings("unchecked")
    private List<Book> parseResponse(Map<String, Object> response) {
        List<Book> books = new ArrayList<>();

        if (response == null || !response.containsKey("items")) return books;

        List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");

        for (Map<String, Object> item : items) {
            try {
                Map<String, Object> volumeInfo = (Map<String, Object>) item.get("volumeInfo");
                Map<String, Object> imageLinks = (Map<String, Object>) volumeInfo.getOrDefault("imageLinks", Map.of());
                List<Map<String, Object>> industryIdentifiers = (List<Map<String, Object>>) volumeInfo.getOrDefault("industryIdentifiers", List.of());
                String isbn = extractIsbn(industryIdentifiers);

                Book book = Book.builder()
                        .id("google_" + item.get("id"))
                        .title((String) volumeInfo.getOrDefault("title", "Unknown Title"))
                        .authors((List<String>) volumeInfo.getOrDefault("authors", List.of("Unknown Author")))
                        .description((String) volumeInfo.getOrDefault("description", ""))
                        .publisher((String) volumeInfo.getOrDefault("publisher", ""))
                        .publishedDate((String) volumeInfo.getOrDefault("publishedDate", ""))
                        .genre(extractGenre(volumeInfo))
                        .thumbnail((String) imageLinks.getOrDefault("thumbnail", ""))
                        .isbn(isbn)
                        .averageRating(volumeInfo.get("averageRating") != null ?
                                ((Number) volumeInfo.get("averageRating")).doubleValue() : null)
                        .pageCount(volumeInfo.get("pageCount") != null ?
                                ((Number) volumeInfo.get("pageCount")).intValue() : null)
                        .source("GOOGLE")
                        .build();

                books.add(book);
            } catch (Exception e) {
                log.warn("Error parsing Google Books item: {}", e.getMessage());
            }
        }
        return books;
    }

    @SuppressWarnings("unchecked")
    private String extractIsbn(Object identifiers) {
        if (!(identifiers instanceof List)) return "";
        List<Map<String, String>> list = (List<Map<String, String>>) identifiers;
        return list.stream()
                .filter(i -> "ISBN_13".equals(i.get("type")))
                .map(i -> i.get("identifier"))
                .findFirst()
                .orElse("");
    }

    @SuppressWarnings("unchecked")
    private String extractGenre(Map<String, Object> volumeInfo) {
        List<String> categories = (List<String>) volumeInfo.get("categories");
        if (categories != null && !categories.isEmpty()) return categories.get(0);
        return "";
    }
}