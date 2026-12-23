package com.day32.books.repository;

import com.day32.books.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    // Derived query methods (Spring Data JPA generates SQL automatically)
    List<BookEntity> findByAuthorContainingIgnoreCase(String author);

    List<BookEntity> findByCategoryIgnoreCase(String category);

    List<BookEntity> findByAvailableTrue();

    boolean existsByIsbn(String isbn);

    // Custom JPQL @Query for flexible multi-criteria filtering
    @Query("""
            SELECT b FROM BookEntity b
            WHERE (:category IS NULL OR LOWER(b.category) = LOWER(:category))
              AND (:minYear IS NULL OR b.publishedYear >= :minYear)
              AND (:available IS NULL OR b.available = :available)
            ORDER BY b.publishedYear DESC, b.title ASC
            """)
    List<BookEntity> searchByFilters(
            @Param("category") String category,
            @Param("minYear") Integer minYear,
            @Param("available") Boolean available
    );
}
