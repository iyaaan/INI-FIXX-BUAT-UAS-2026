package com.laundry.startup;

import com.laundry.model.Customer;
import com.laundry.model.LaundryService;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

/**
 * Mengisi data awal (layanan laundry default + satu contoh pelanggan) saat aplikasi
 * pertama kali dijalankan, supaya website tidak kosong. Dilakukan lewat kode Java
 * (bukan import.sql) agar tidak bergantung pada nama sequence/id yang di-generate Hibernate.
 */
@Singleton
public class DataInitializer {

    @Transactional
    @ActivateRequestContext
    void onStart(@Observes StartupEvent event) {
        if (LaundryService.count() == 0) {
            seedService("Cuci Reguler", "Cuci + kering, tanpa setrika", "10000", 3);
            seedService("Cuci Setrika Reguler", "Cuci, kering, dan disetrika rapi", "12000", 3);
            seedService("Cuci Kilat / Express", "Selesai dalam 1 hari, cuci + setrika", "18000", 1);
            seedService("Setrika Saja", "Pakaian sudah bersih, hanya perlu disetrika", "7000", 1);
            seedService("Cuci Sepatu", "Cuci sepatu deep clean per pasang (harga dihitung sebagai 1 kg)", "25000", 2);
        }

        if (Customer.count() == 0) {
            Customer sample = new Customer();
            sample.name = "Pelanggan Contoh";
            sample.phone = "081234567890";
            sample.address = "Jl. Contoh No. 1, Bandung";
            sample.persist();
        }
    }

    private void seedService(String name, String description, String pricePerKg, int estimatedDays) {
        LaundryService service = new LaundryService();
        service.name = name;
        service.description = description;
        service.pricePerKg = new BigDecimal(pricePerKg);
        service.estimatedDays = estimatedDays;
        service.active = true;
        service.persist();
    }
}
