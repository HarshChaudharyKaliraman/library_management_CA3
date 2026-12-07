package com.library.book.service;

import com.library.book.dto.BookDTO;
import com.library.book.entity.Book;
import com.library.book.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookDTO addBook(BookDTO dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setAvailableCopies(dto.getAvailableCopies());
        return toDTO(bookRepository.save(book));
    }

    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(this::toDTO).toList();
    }

    public Optional<BookDTO> getBookById(Long id) {
        return bookRepository.findById(id).map(this::toDTO);
    }

    public Optional<BookDTO> updateBook(Long id, BookDTO dto) {
        return bookRepository.findById(id).map(existing -> {
            existing.setTitle(dto.getTitle());
            existing.setAuthor(dto.getAuthor());
            existing.setIsbn(dto.getIsbn());
            existing.setAvailableCopies(dto.getAvailableCopies());
            return toDTO(bookRepository.save(existing));
        });
    }

    public boolean deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }

    public Optional<BookDTO> borrowOneCopy(Long id) {
        return bookRepository.findById(id).map(book -> {
            if (book.getAvailableCopies() <= 0) {
                throw new IllegalStateException("No copies available for book id: " + id);
            }
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            return toDTO(bookRepository.save(book));
        });
    }

    public Optional<BookDTO> returnOneCopy(Long id) {
        return bookRepository.findById(id).map(book -> {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            return toDTO(bookRepository.save(book));
        });
    }

    private BookDTO toDTO(Book book) {
        return new BookDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getAvailableCopies()
        );
    }
}
