package com.bookfinder.controller;

import com.bookfinder.entity.Book;
import com.bookfinder.entity.Favorite;
import com.bookfinder.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    // GET /api/favorites
    @GetMapping
    public ResponseEntity<List<Favorite>> getAllFavorites() {
        return ResponseEntity.ok(favoriteService.getAllFavorites());
    }

    // POST /api/favorites
    @PostMapping
    public ResponseEntity<Favorite> saveFavorite(@RequestBody Book book) {
        Favorite saved = favoriteService.saveFavorite(book);
        return ResponseEntity.ok(saved);
    }

    // DELETE /api/favorites/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> removeFavorite(@PathVariable Long id) {
        favoriteService.removeFavorite(id);
        return ResponseEntity.ok(Map.of("message", "Favorite removed successfully"));
    }

    // GET /api/favorites/check/{bookId}
    @GetMapping("/check/{bookId}")
    public ResponseEntity<Map<String, Boolean>> isFavorite(@PathVariable String bookId) {
        boolean result = favoriteService.isFavorite(bookId);
        return ResponseEntity.ok(Map.of("isFavorite", result));
    }
}