package com.example.managelibary.model;


import jakarta.persistence.*;
import lombok.Data;
import java.util.Set;

@Entity
@Data
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String filePath; // Đường dẫn ảnh nhân viên
    private String fileHash; // SHA-256 của file
    private boolean enabled;
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> roles;
}