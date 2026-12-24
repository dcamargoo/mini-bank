package com.github.mini_bank.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String documentId;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private BigDecimal balance = new BigDecimal("1000.00");

    @Column(nullable = false, updatable = false)
    private LocalDateTime signupDate;

    @PrePersist
    void prePersist(){
        this.signupDate = LocalDateTime.now();
    }

}


