package com.bookfinder.repository;

import com.bookfinder.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // check if a book is already saved
    boolean existsByBookId(String bookId);

    // find by bookId
    Optional<Favorite> findByBookId(String bookId);

    // delete by bookId
    void deleteByBookId(String bookId);
}