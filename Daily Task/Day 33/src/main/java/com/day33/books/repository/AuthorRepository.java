package com.day33.books.repository;

import com.day33.books.entity.AuthorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<AuthorEntity, Long> {

    /**
     * Fixes the N+1 problem by loading all authors and their books in a single SQL query.
     */
    @Query("SELECT DISTINCT a FROM AuthorEntity a LEFT JOIN FETCH a.books ORDER BY a.id ASC")
    List<AuthorEntity> findAllWithBooksFetchJoin();
}
