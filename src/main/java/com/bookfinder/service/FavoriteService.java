package com.bookfinder.service;

import com.bookfinder.entity.Book;
import com.bookfinder.entity.Favorite;
import com.bookfinder.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    // get all favorites
    public List<Favorite> getAllFavorites() {
        return favoriteRepository.findAll();
    }

    // save a book as favorite
    public Favorite saveFavorite(Book book) {
        // check if already saved
        if (favoriteRepository.existsByBookId(book.getId())) {
            log.info("Book {} is already in favorites", book.getId());
            return favoriteRepository.findByBookId(book.getId()).orElseThrow();
        }

        Favorite favorite = Favorite.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .authors(book.getAuthors())
                .description(book.getDescription())
                .isbn(book.getIsbn())
                .publisher(book.getPublisher())
                .publishedDate(book.getPublishedDate())
                .genre(book.getGenre())
                .thumbnail(book.getThumbnail())
                .source(book.getSource())
                .averageRating(book.getAverageRating())
                .pageCount(book.getPageCount())
                .build();

        Favorite saved = favoriteRepository.save(favorite);
        log.info("Saved book {} to favorites", book.getId());
        return saved;
    }

    // remove a favorite by id
    @Transactional
    public void removeFavorite(Long id) {
        favoriteRepository.deleteById(id);
        log.info("Removed favorite with id {}", id);
    }

    // remove a favorite by bookId
    @Transactional
    public void removeFavoriteByBookId(String bookId) {
        favoriteRepository.deleteByBookId(bookId);
        log.info("Removed favorite with bookId {}", bookId);
    }

    // check if a book is already a favorite
    public boolean isFavorite(String bookId) {
        return favoriteRepository.existsByBookId(bookId);
    }
}