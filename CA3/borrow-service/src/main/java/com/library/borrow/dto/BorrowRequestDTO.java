package com.library.borrow.dto;

public class BorrowRequestDTO {

    private Long bookId;
    private Long userId;

    public BorrowRequestDTO() {
    }

    public BorrowRequestDTO(Long bookId, Long userId) {
        this.bookId = bookId;
        this.userId = userId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
