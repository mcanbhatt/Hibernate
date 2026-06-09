package com.epam.hibernate.entity.inheritance.tableperclass;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Book - TABLE_PER_CLASS subclass
 *
 * This will create a BOOK table with ALL fields (including parent fields)
 */
@Entity
@Table(name = "book")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Book extends ProductTablePerClass {

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(length = 100)
    private String author;

    @Column(length = 100)
    private String publisher;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(length = 50)
    private String genre;

    public Book(String name, Double price, LocalDate releaseDate, String description,
                String isbn, String author, String publisher, Integer pageCount, String genre) {
        super(name, price, releaseDate, description);
        this.isbn = isbn;
        this.author = author;
        this.publisher = publisher;
        this.pageCount = pageCount;
        this.genre = genre;
    }
}
