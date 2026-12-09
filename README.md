# ML Diamond Store

Aplikasi toko online **top up Diamond Mobile Legends** berbasis Java + Swing (GUI) untuk Projek UAS PBO.
Katalog dan harga mengacu pada web store top up Indonesia **Lapakgaming** (daftar harga per 8 Desember 2026).

## Cara menjalankan
Butuh **JDK 11 atau lebih baru**.

```bash
# Linux / Mac
./jalankan.sh
# Windows: klik dua kali jalankan.bat
# atau manual:
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out mlstore.Main file.txt
```
Jalankan dari folder yang berisi `file.txt` (file ini adalah "database" barang).

## Akun demo
| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Pelanggan | `user` | `user123` |
| Pelanggan | `budi` | `budi123` |

## Tampilan
Tema gelap-ungu ala game dengan aksen emas. Ikon diamond, tiket (Pass), dan kotak hadiah (Bundle) digambar langsung dengan Java2D, jadi tidak butuh file gambar.
- **Login** dua kolom dengan tombol akun demo (klik untuk mengisi otomatis)
- **Toko pelanggan**: banner, pencarian, filter kategori, katalog berupa kartu per kategori, dan keranjang di sisi kanan (tombol +/- dan hapus)
- **Admin**: kartu ringkasan (total barang, menunggu konfirmasi, transaksi diterima, pendapatan) dan tabel kelola barang/transaksi

Pratinjau ada di folder `screenshot/` (dirender di luar aplikasi; font di komputer kalian bisa sedikit berbeda).

## Alur aplikasi
1. Login (Admin / Pelanggan)
2. Pelanggan melihat katalog (cari + filter kategori) lalu memasukkan barang ke keranjang
3. Checkout: isi User ID & Zone ID Mobile Legends, pilih metode bayar (QRIS / Transfer Bank / COD)
4. Admin membuka tab **Transaksi Masuk**, lalu **Terima** atau **Tolak**
5. Saat diterima: stok berkurang, invoice tercetak (dialog + file di folder `invoice/`) dan masuk ke **Riwayat Belanja** pelanggan

Admin juga dapat **tambah / edit / hapus barang**; semua perubahan langsung tersimpan ke `file.txt`.

## Format `file.txt`
Satu baris = satu barang: `id|nama|kategori|deskripsi|harga|stok` (baris berawalan `#` = komentar).

## Pemetaan Class Diagram
| Class diagram | Implementasi |
|---|---|
| Main (akun, driverAkun, login) | `mlstore.Main` |
| Akun, Admin, Customer | `mlstore.model.*` (Akun abstract; Admin & Customer mewarisinya) |
| Driver (abstract), AdminDriver, CustomerDriver | `mlstore.driver.*` |
| Keranjang, Transaksi, Invoice, Barang, ListBarang | `mlstore.model.*` |
| Pembayaran (abstract), QRIS, Bank, COD | `mlstore.payment.*` |
| (tambahan) | `gui.*` (Swing: Login/Customer/Admin Frame + Panel, komponen kustom), `data.*` (repository file), `exception.*`, `util.Format` |

## Pemetaan kriteria penilaian source code
- **Inheritance**: Admin/Customer extends Akun; AdminDriver/CustomerDriver extends Driver; QRIS/Bank/COD extends Pembayaran
- **Abstraction**: abstract class `Akun`, `Driver`, `Pembayaran`
- **Interface**: `Cetakable` (diimplementasi `Invoice`), `BarangRepository` (diimplementasi `FileBarangRepository`)
- **Polymorphism**: `Pembayaran.hitungBiaya()` & `getNama()` berbeda tiap metode; `Akun.getPeran()`; `Driver.buatFrame()` (template method `jalankan()`)
- **Encapsulation**: semua atribut `private` + getter/setter, `Akun.cekPassword()` tidak membuka password
- **Collection**: `ArrayList`, `List`, `Map`/`LinkedHashMap`, `TreeSet`
- **Exception**: `TokoException` + `LoginGagalException`, `StokTidakCukupException`, `KeranjangKosongException`, `InputTidakValidException`, `DataBarangException`
- **Javadoc**: seluruh class dan method publik didokumentasikan; hasil generate ada di `docs/index.html`

## Asumsi
Biaya admin hanyalah asumsi proyek: QRIS 0,7%, Transfer Bank Rp1.500, COD/Gerai Rp2.500. Ini bukan data asli Lapakgaming.
Proyek ini hanya untuk tugas kuliah; tidak menjual diamond sungguhan.

## Anggota & GitHub
- Link GitHub: https://github.com/raymondv01/ml-diamond-store.git
- Anggota:
1. Raymond Vennmart (250810701100066)
2. Mustaqim (250810701100095)
3. Moula Zaki (250810701100083)
4. Zahir Muhtaram Gayoni (2508107011000116)
