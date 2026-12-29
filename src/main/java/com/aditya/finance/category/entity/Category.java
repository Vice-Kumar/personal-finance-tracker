package com.aditya.finance.category.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import com.aditya.finance.user.entity.User;
import com.aditya.finance.transaction.enums.TransactionType;

@Getter
@Setter
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type; 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}