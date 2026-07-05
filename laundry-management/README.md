# Bersih Laundry — Sistem Manajemen Laundry

Website manajemen laundry sederhana, dibangun dengan **Quarkus** (Java) di backend dan
HTML/CSS/JavaScript polos di frontend (disajikan langsung oleh Quarkus, tanpa build step tambahan).

## Fitur

- **Dashboard** — ringkasan jumlah pelanggan, total pesanan, pesanan yang sedang diproses, dan pendapatan yang sudah lunas.
- **Pelanggan** — tambah, ubah, cari, dan hapus data pelanggan.
- **Layanan** — atur jenis layanan laundry (Cuci Reguler, Cuci Setrika, Express, dll) beserta harga per kg dan estimasi hari pengerjaan.
- **Pesanan** — buat pesanan baru (harga otomatis dihitung dari berat × harga layanan), ubah status pesanan (Diterima → Dicuci → Dikeringkan → Disetrika → Siap Diambil → Selesai), tandai lunas, dan hapus pesanan.

## Teknologi

- **Java 21** + **Quarkus 3.37** (RESTEasy Reactive/`quarkus-rest`, Hibernate ORM with Panache, Hibernate Validator, SmallRye OpenAPI)
- **H2** (database file lokal, jalan otomatis tanpa perlu instalasi database eksternal — cocok untuk development/demo)
- Frontend: HTML + CSS + vanilla JavaScript (fetch API), disajikan sebagai static resource Quarkus di `src/main/resources/META-INF/resources`

## Menjalankan aplikasi (mode development)

```shell script
./mvnw quarkus:dev
```

Lalu buka **http://localhost:8080** di browser — halaman utama (dashboard) akan langsung tampil.

- Swagger UI (dokumentasi REST API): http://localhost:8080/q/swagger-ui/
- Quarkus Dev UI: http://localhost:8080/q/dev/

Saat pertama kali dijalankan, aplikasi otomatis mengisi beberapa data contoh (5 jenis layanan + 1 pelanggan contoh) agar tidak kosong — lihat `com.laundry.startup.DataInitializer`.

## Struktur proyek

```
src/main/java/com/laundry/
├── model/            # Entity JPA/Panache: Customer, LaundryService, LaundryOrder, OrderStatus
├── dto/              # Request/response DTO untuk REST API
├── resource/         # REST endpoints (CustomerResource, LaundryServiceResource, OrderResource, DashboardResource)
├── exception/        # Exception mapper agar error API rapi dalam JSON
└── startup/          # Seed data awal saat aplikasi start

src/main/resources/
├── application.properties
├── import.sql
└── META-INF/resources/   # Halaman web statis: index.html, pesanan.html, pelanggan.html, layanan.html, css/, js/
```

## REST API singkat

| Method | Endpoint                       | Keterangan                         |
|--------|---------------------------------|-------------------------------------|
| GET    | /api/customers                  | Daftar pelanggan (`?q=` untuk cari) |
| POST   | /api/customers                  | Tambah pelanggan                    |
| PUT    | /api/customers/{id}              | Ubah pelanggan                      |
| DELETE | /api/customers/{id}              | Hapus pelanggan                     |
| GET    | /api/services                   | Daftar layanan (`?activeOnly=true`) |
| POST   | /api/services                   | Tambah layanan                      |
| PUT    | /api/services/{id}               | Ubah layanan                        |
| DELETE | /api/services/{id}               | Hapus layanan                       |
| GET    | /api/orders                     | Daftar pesanan (`?status=`)         |
| POST   | /api/orders                     | Buat pesanan baru                   |
| PATCH  | /api/orders/{id}/status          | Ubah status pesanan                 |
| PATCH  | /api/orders/{id}/paid            | Tandai pesanan lunas                |
| DELETE | /api/orders/{id}                 | Hapus pesanan                       |
| GET    | /api/dashboard/summary           | Ringkasan statistik dashboard       |

## Packaging

```shell script
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

## Catatan

Database H2 disimpan sebagai file di folder `data/` (dibuat otomatis, relatif terhadap direktori kerja saat aplikasi dijalankan). Untuk penggunaan produksi sebenarnya, sebaiknya diganti ke PostgreSQL/MySQL dengan mengubah `quarkus.datasource.*` di `application.properties` dan menambahkan dependency JDBC driver yang sesuai di `pom.xml`.
