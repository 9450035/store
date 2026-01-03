package com.store.store.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = {"user"})
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String state; // استان

    @Column(nullable = false)
    private String city; // شهر

    @Column(nullable = false)
    private String street; // خیابان

    @Column(nullable = false)
    private String homeNumber; // پلاک

    @Column(nullable = false)
    private String postalCode; // کد پستی

    @Column
    private String description; // توضیحات اضافی (مثلاً: آپارتمان، واحد و...)

    @Column(nullable = false)
    private Boolean defaultAddress = false; // آدرس پیش‌فرض

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private boolean active = true;
}

