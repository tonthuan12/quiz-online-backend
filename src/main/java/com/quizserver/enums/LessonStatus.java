package com.quizserver.enums;

public enum LessonStatus {
    PENDING,    // Giảng viên tạo – chờ admin duyệt
    APPROVED,   // Admin duyệt
    REJECTED,    // Admin từ chối
    REQUEST_DELETE, // Giảng viên yêu cầu gỡ bài
    DELETED
    }
