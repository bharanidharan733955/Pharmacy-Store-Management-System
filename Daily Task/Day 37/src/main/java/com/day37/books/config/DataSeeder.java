package com.day37.books.config;

import com.day37.books.entity.Book;
import com.day37.books.entity.UserAccount;
import com.day37.books.repository.BookRepository;
import com.day37.books.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(UserAccountRepository userRepo,
                               BookRepository bookRepo,
                               PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                userRepo.saveAll(List.of(
                        new UserAccount("user", encoder.encode("user123"), "USER"),
                        new UserAccount("admin", encoder.encode("admin123"), "ADMIN")
                ));
            }
            if (bookRepo.count() == 0) {
                bookRepo.saveAll(List.of(
                        new Book("Effective Java", "Joshua Bloch"),
                        new Book("Clean Code", "Robert C. Martin")
                ));
            }
        };
    }
}
