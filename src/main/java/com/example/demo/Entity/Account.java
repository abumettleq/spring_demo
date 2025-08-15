package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "account")
@Setter
@Getter
public class Account
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "isActive")
    Integer isActive = 0;

    @Column(name = "hasFilledInfo")
    Integer hasFilledInfo = 0;

    public Account(int id, String email, String password, Integer isActive, Integer hasFilledInfo) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.isActive = isActive;
        this.hasFilledInfo = hasFilledInfo;
    }

    public Account()
    {

    }
}
