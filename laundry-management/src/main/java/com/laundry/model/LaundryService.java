package com.laundry.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Jenis layanan laundry yang ditawarkan, misalnya "Cuci Setrika Reguler",
 * "Cuci Kilat / Express", "Setrika Saja", dll. Harga dihitung per kilogram.
 */
@Entity
@Table(name = "laundry_services")
public class LaundryService extends PanacheEntity {

    @NotBlank(message = "Nama layanan wajib diisi")
    @Column(nullable = false)
    public String name;

    @Column(length = 255)
    public String description;

    @NotNull(message = "Harga per kg wajib diisi")
    @Positive(message = "Harga per kg harus lebih dari 0")
    @Column(name = "price_per_kg", nullable = false)
    public BigDecimal pricePerKg;

    @NotNull(message = "Estimasi hari pengerjaan wajib diisi")
    @Positive(message = "Estimasi hari harus lebih dari 0")
    @Column(name = "estimated_days", nullable = false)
    public Integer estimatedDays;

    @Column(nullable = false)
    public boolean active = true;
}
