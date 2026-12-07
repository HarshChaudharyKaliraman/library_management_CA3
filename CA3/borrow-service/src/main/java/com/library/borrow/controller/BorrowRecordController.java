package com.library.borrow.controller;

import com.library.borrow.dto.BorrowRecordDTO;
import com.library.borrow.dto.BorrowRequestDTO;
import com.library.borrow.service.BorrowRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/borrow")
public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;

    public BorrowRecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @PostMapping
    public ResponseEntity<?> borrowBook(@RequestBody BorrowRequestDTO request) {
        try {
            BorrowRecordDTO created = borrowRecordService.borrowBook(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/return/{id}")
    public ResponseEntity<?> returnBook(@PathVariable Long id) {
        try {
            BorrowRecordDTO updated = borrowRecordService.returnBook(id);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<BorrowRecordDTO>> getAllRecords() {
        return ResponseEntity.ok(borrowRecordService.getAllRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowRecordDTO> getRecordById(@PathVariable Long id) {
        return borrowRecordService.getRecordById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowRecordDTO>> getRecordsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowRecordService.getRecordsByUserId(userId));
    }
}
