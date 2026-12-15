# Pembagi Tagihan

CLI Rust berbahasa Indonesia untuk patungan tanpa ribet: makan bareng, ongkos, atau belanja bersama. Ada mode bagi rata dan mode per pesanan, lengkap dengan pajak dan tip. Tanpa dependensi eksternal, hanya standard library Rust.

## Cara pakai

Bagi rata:

```bash
cargo run -- --total 240000 --orang 4
```

Pakai nama, plus pajak restoran 10% dan tip 5%:

```bash
cargo run -- --total 240000 --nama Andi,Budi,Citra,Dewi --pajak 10 --tip 5
```

Hasilnya:

```
Subtotal : Rp240.000
Pajak 10% : Rp24.000
Tip 5%   : Rp12.000
TOTAL    : Rp276.000
----------------------------------------
Andi            bayar Rp69.000
Budi            bayar Rp69.000
Citra           bayar Rp69.000
Dewi            bayar Rp69.000
```

Per pesanan masing-masing (pajak dan tip dibagi proporsional sesuai pesanan):

```bash
cargo run -- --item "Andi:45000" --item "Budi:38000" --pajak 10
```

## Opsi

| Opsi | Keterangan |
|---|---|
| `--total nominal` | Total tagihan sebelum pajak/tip, untuk mode bagi rata |
| `--orang jumlah` | Jumlah orang untuk bagi rata |
| `--nama A,B,C` | Nama-nama orang, dipisah koma (pengganti `--orang`) |
| `--item "Nama:nominal"` | Pesanan satu orang, bisa diulang (mode per pesanan) |
| `--pajak persen` | Pajak persen dari subtotal, misalnya 10 untuk pajak restoran |
| `--tip persen` | Tip persen dari subtotal |
| `--help` | Tampilkan bantuan |

Nominal boleh ditulis `240000`, `240.000`, atau `Rp240.000`. Jumlah bayaran semua orang selalu persis sama dengan total, sisa pembulatan diatur otomatis.

## Tes

```bash
cargo test
```

6 unit test: bagi rata, pajak + tip, sisa pembulatan, pembagian proporsional per pesanan, dan parse nominal.

## Lisensi

MIT

## Versi Android

Pembagi Tagihan juga tersedia sebagai aplikasi Android. Unduh APK dari [GitHub Releases](https://github.com/indonlol123/pembagi-tagihan/releases/latest), lalu pasang berkas `pembagi-tagihan-v1.0.0.apk`. Kode sumber Android dan cara build ulang ada di folder [`android/`](android/).
