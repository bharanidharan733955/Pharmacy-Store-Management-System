package com.day33.books.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class LoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Column(name = "borrower_name", nullable = false, length = 120)
    private String borrowerName;

    @Column(name = "borrowed_at", nullable = false, length = 40)
    private String borrowedAt;

    @Column(nullable = false, length = 25)
    private String status;

    protected LoanEntity() {
    }

    public LoanEntity(BookEntity book, String borrowerName, String borrowedAt, String status) {
        this.book = book;
        this.borrowerName = borrowerName;
        this.borrowedAt = borrowedAt;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public BookEntity getBook() {
        return book;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getBorrowedAt() {
        return borrowedAt;
    }

    public String getStatus() {
        return status;
    }
}
