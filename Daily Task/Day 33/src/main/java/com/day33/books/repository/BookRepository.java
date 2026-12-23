package com.day33.books.repository;

import com.day33.books.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    /**
     * Fixes the N+1 problem when reading books together with their author names.
     */
    @Query("SELECT b FROM BookEntity b JOIN FETCH b.author ORDER BY b.id ASC")
    List<BookEntity> findAllWithAuthorFetchJoin();
}
