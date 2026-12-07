package com.library.borrow.service;

import com.library.borrow.dto.BookDTO;
import com.library.borrow.dto.BorrowRecordDTO;
import com.library.borrow.dto.BorrowRequestDTO;
import com.library.borrow.dto.UserDTO;
import com.library.borrow.entity.BorrowRecord;
import com.library.borrow.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowRecordService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final RestTemplate restTemplate;
    private final NotificationService notificationService;
    private final String bookServiceUrl;
    private final String userServiceUrl;

    public BorrowRecordService(
            BorrowRecordRepository borrowRecordRepository,
            RestTemplate restTemplate,
            NotificationService notificationService,
            @Value("${services.book.url:http://localhost:8081}") String bookServiceUrl,
            @Value("${services.user.url:http://localhost:8082}") String userServiceUrl) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.restTemplate = restTemplate;
        this.notificationService = notificationService;
        this.bookServiceUrl = bookServiceUrl;
        this.userServiceUrl = userServiceUrl;
    }

    public BorrowRecordDTO borrowBook(BorrowRequestDTO request) {
        // 1. Synchronous REST call: verify user exists in user-service
        UserDTO user = fetchUser(request.getUserId());

        // 2. Synchronous REST call: check book availability in book-service
        BookDTO book = fetchBook(request.getBookId());
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Book is out of stock: " + book.getTitle());
        }

        // 3. Synchronous REST call: decrease available copies in book-service
        restTemplate.put(bookServiceUrl + "/books/" + request.getBookId() + "/borrow", null);

        // 4. Save borrow record in borrow-service database
        BorrowRecord record = new BorrowRecord();
        record.setBookId(request.getBookId());
        record.setUserId(request.getUserId());
        record.setBorrowDate(LocalDate.now());
        record.setReturnDate(null);
        BorrowRecord saved = borrowRecordRepository.save(record);

        // 5. Asynchronous REST call: notify user without blocking the API response
        notificationService.sendNotification(
                user.getId(),
                "Hi " + user.getName() + ", you borrowed: " + book.getTitle()
        );

        return toDTO(saved);
    }

    public BorrowRecordDTO returnBook(Long recordId) {
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found: " + recordId));

        if (record.getReturnDate() != null) {
            throw new IllegalStateException("Book already returned for record: " + recordId);
        }

        // Synchronous REST call: increase available copies in book-service
        restTemplate.put(bookServiceUrl + "/books/" + record.getBookId() + "/return", null);

        record.setReturnDate(LocalDate.now());
        BorrowRecord updated = borrowRecordRepository.save(record);

        // Asynchronous REST call: send return confirmation
        notificationService.sendNotification(
                record.getUserId(),
                "Thank you for returning book ID " + record.getBookId()
        );

        return toDTO(updated);
    }

    public List<BorrowRecordDTO> getAllRecords() {
        return borrowRecordRepository.findAll().stream().map(this::toDTO).toList();
    }

    public Optional<BorrowRecordDTO> getRecordById(Long id) {
        return borrowRecordRepository.findById(id).map(this::toDTO);
    }

    public List<BorrowRecordDTO> getRecordsByUserId(Long userId) {
        return borrowRecordRepository.findByUserId(userId).stream().map(this::toDTO).toList();
    }

    private UserDTO fetchUser(Long userId) {
        try {
            UserDTO user = restTemplate.getForObject(userServiceUrl + "/users/" + userId, UserDTO.class);
            if (user == null) {
                throw new IllegalArgumentException("User not found: " + userId);
            }
            return user;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
    }

    private BookDTO fetchBook(Long bookId) {
        try {
            BookDTO book = restTemplate.getForObject(bookServiceUrl + "/books/" + bookId, BookDTO.class);
            if (book == null) {
                throw new IllegalArgumentException("Book not found: " + bookId);
            }
            return book;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalArgumentException("Book not found: " + bookId);
        }
    }

    private BorrowRecordDTO toDTO(BorrowRecord record) {
        return new BorrowRecordDTO(
                record.getId(),
                record.getBorrowDate(),
                record.getReturnDate(),
                record.getBookId(),
                record.getUserId()
        );
    }
}
