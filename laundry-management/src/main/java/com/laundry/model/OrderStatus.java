package com.laundry.model;

/**
 * Tahapan status pesanan laundry, dari diterima sampai selesai diambil pelanggan.
 */
public enum OrderStatus {
    DITERIMA,
    DICUCI,
    DIKERINGKAN,
    DISETRIKA,
    SIAP_DIAMBIL,
    SELESAI,
    DIBATALKAN
}
