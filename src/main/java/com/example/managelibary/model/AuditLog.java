package com.example.managelibary.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action; // Ví dụ: LOGIN, CREATE_EMPLOYEE, UPDATE_EMPLOYEE, DELETE_EMPLOYEE
    private String username; // Người thực hiện hành động
    private LocalDateTime timestamp; // Thời gian thực hiện
    private String details; // Chi tiết hành động
}