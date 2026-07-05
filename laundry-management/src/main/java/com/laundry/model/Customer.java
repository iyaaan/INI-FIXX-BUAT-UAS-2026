package com.laundry.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
public class Customer extends PanacheEntity {

    @NotBlank(message = "Nama pelanggan wajib diisi")
    @Column(nullable = false)
    public String name;

    @NotBlank(message = "Nomor telepon wajib diisi")
    @Column(nullable = false, length = 30)
    public String phone;

    @Column(length = 255)
    public String address;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    public Customer() {
        this.createdAt = LocalDateTime.now();
    }

    public static Customer findByPhone(String phone) {
        return find("phone", phone).firstResult();
    }
}
