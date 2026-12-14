//! Pembagi tagihan patungan: makan bareng, ongkos, atau belanja bersama.
//!
//! Contoh:
//!   cargo run -- --total 240000 --orang 4
//!   cargo run -- --total 240000 --pajak 10 --tip 5 --nama Andi,Budi,Citra,Dewi
//!   cargo run -- --item "Andi:45000" --item "Budi:38000" --pajak 10

use std::env;
use std::process::ExitCode;

#[derive(Debug, PartialEq)]
struct Hasil {
    subtotal: i64,
    pajak: i64,
    tip: i64,
    total: i64,
    /// (nama, bayar) per orang; jumlahnya selalu sama dengan total.
    per_orang: Vec<(String, i64)>,
}

/// Bagi total rata ke n orang; sisa pembulatan dibebankan ke orang pertama
/// supaya jumlah semua bagian persis sama dengan total.
fn bagi_rata(total: i64, nama: &[String]) -> Vec<(String, i64)> {
    let n = nama.len() as i64;
    let dasar = total / n;
    let sisa = total - dasar * n;
    nama.iter()
        .enumerate()
        .map(|(i, nm)| (nm.clone(), dasar + if i == 0 { sisa } else { 0 }))
        .collect()
}

/// Bagi menurut pesanan masing-masing, pajak+tip dibagi proporsional.
/// Selisih pembulatan dikoreksi ke orang dengan tagihan terbesar.
fn bagi_per_item(items: &[(String, i64)], pajak_persen: f64, tip_persen: f64) -> Hasil {
    let subtotal: i64 = items.iter().map(|(_, v)| *v).sum();
    let pajak = (subtotal as f64 * pajak_persen / 100.0).round() as i64;
    let tip = (subtotal as f64 * tip_persen / 100.0).round() as i64;
    let total = subtotal + pajak + tip;

    let mut per_orang: Vec<(String, i64)> = items
        .iter()
        .map(|(nm, v)| {
            let bagian = if subtotal > 0 {
                (*v as f64 / subtotal as f64 * total as f64).round() as i64
            } else {
                0
            };
            (nm.clone(), bagian)
        })
        .collect();

    let selisih = total - per_orang.iter().map(|(_, v)| *v).sum::<i64>();
    if selisih != 0 {
        if let Some((idx, _)) = items.iter().enumerate().max_by_key(|(_, (_, v))| *v) {
            per_orang[idx].1 += selisih;
        }
    }

    Hasil { subtotal, pajak, tip, total, per_orang }
}

fn hitung_rata(subtotal: i64, pajak_persen: f64, tip_persen: f64, nama: &[String]) -> Hasil {
    let pajak = (subtotal as f64 * pajak_persen / 100.0).round() as i64;
    let tip = (subtotal as f64 * tip_persen / 100.0).round() as i64;
    let total = subtotal + pajak + tip;
    Hasil {
        subtotal,
        pajak,
        tip,
        total,
        per_orang: bagi_rata(total, nama),
    }
}

fn format_rupiah(n: i64) -> String {
    let digits = n.unsigned_abs().to_string();
    let mut hasil = String::new();
    for (i, c) in digits.chars().enumerate() {
        if i > 0 && (digits.len() - i) % 3 == 0 {
            hasil.push('.');
        }
        hasil.push(c);
    }
    if n < 0 {
        format!("-Rp{}", hasil)
    } else {
        format!("Rp{}", hasil)
    }
}

/// Terima "240000", "240.000", atau "Rp240.000".
fn parse_uang(s: &str) -> Result<i64, String> {
    let bersih = s
        .trim()
        .trim_start_matches("Rp")
        .trim()
        .replace('.', "")
        .replace(',', "");
    let v: i64 = bersih
        .parse()
        .map_err(|_| format!("nominal tidak valid: '{}'", s))?;
    if v < 0 {
        return Err("nominal tidak boleh negatif".to_string());
    }
    Ok(v)
}

fn parse_persen(s: &str, nama: &str) -> Result<f64, String> {
    let v: f64 = s
        .replace(',', ".")
        .parse()
        .map_err(|_| format!("{} tidak valid: '{}'", nama, s))?;
    if !(0.0..=100.0).contains(&v) {
        return Err(format!("{} harus antara 0 sampai 100", nama));
    }
    Ok(v)
}

fn parse_item(s: &str) -> Result<(String, i64), String> {
    let (nama, nominal) = s
        .rsplit_once(':')
        .ok_or_else(|| format!("format item salah: '{}' (pakai Nama:nominal)", s))?;
    let nama = nama.trim().to_string();
    if nama.is_empty() {
        return Err("nama pada item tidak boleh kosong".to_string());
    }
    Ok((nama, parse_uang(nominal)?))
}

fn tampilkan(h: &Hasil, pajak_persen: f64, tip_persen: f64) {
    println!("Subtotal : {}", format_rupiah(h.subtotal));
    if pajak_persen > 0.0 {
        println!("Pajak {}% : {}", pajak_persen, format_rupiah(h.pajak));
    }
    if tip_persen > 0.0 {
        println!("Tip {}%   : {}", tip_persen, format_rupiah(h.tip));
    }
    println!("TOTAL    : {}", format_rupiah(h.total));
    println!("----------------------------------------");
    for (nama, bayar) in &h.per_orang {
        println!("{:<15} bayar {}", nama, format_rupiah(*bayar));
    }
}

fn bantuan() {
    println!(
        "Pembagi Tagihan - patungan tanpa ribet\n\n\
         Cara pakai (pilih salah satu mode):\n  \
         1) Bagi rata : pembagi-tagihan --total 240000 --orang 4 [--pajak 10] [--tip 5]\n  \
         2) Pakai nama: pembagi-tagihan --total 240000 --nama Andi,Budi,Citra,Dewi --pajak 10\n  \
         3) Per pesanan: pembagi-tagihan --item \"Andi:45000\" --item \"Budi:38000\" --pajak 10\n\n\
         Catatan:\n  \
         - Nominal boleh ditulis 240000, 240.000, atau Rp240.000.\n  \
         - Pajak dan tip dihitung persen dari subtotal.\n  \
         - Mode per pesanan: pajak+tip dibagi proporsional sesuai pesanan masing-masing.\n  \
         - Jumlah bayaran semua orang selalu persis sama dengan total (sisa pembulatan diatur otomatis)."
    );
}

fn main() -> ExitCode {
    let args: Vec<String> = env::args().skip(1).collect();
    if args.is_empty() || args.iter().any(|a| a == "--help" || a == "-h" || a == "bantuan") {
        bantuan();
        return ExitCode::SUCCESS;
    }

    let mut total: Option<i64> = None;
    let mut orang: Option<usize> = None;
    let mut nama: Vec<String> = Vec::new();
    let mut items: Vec<(String, i64)> = Vec::new();
    let mut pajak = 0.0;
    let mut tip = 0.0;

    let mut i = 0;
    while i < args.len() {
        let ambil = |i: &mut usize| -> Result<String, String> {
            *i += 1;
            args.get(*i)
                .cloned()
                .ok_or_else(|| format!("nilai untuk {} belum diisi", args[*i - 1]))
        };
        let hasil: Result<(), String> = (|| {
            match args[i].as_str() {
                "--total" => total = Some(parse_uang(&ambil(&mut i)?)?),
                "--orang" => {
                    let v = ambil(&mut i)?;
                    orang = Some(
                        v.parse::<usize>()
                            .map_err(|_| format!("jumlah orang tidak valid: '{}'", v))
                            .and_then(|n| {
                                if n == 0 {
                                    Err("jumlah orang minimal 1".to_string())
                                } else {
                                    Ok(n)
                                }
                            })?,
                    );
                }
                "--nama" => {
                    nama = ambil(&mut i)?
                        .split(',')
                        .map(|s| s.trim().to_string())
                        .filter(|s| !s.is_empty())
                        .collect();
                }
                "--item" => items.push(parse_item(&ambil(&mut i)?)?),
                "--pajak" => pajak = parse_persen(&ambil(&mut i)?, "pajak")?,
                "--tip" => tip = parse_persen(&ambil(&mut i)?, "tip")?,
                lain => return Err(format!("opsi tidak dikenal: {}", lain)),
            }
            Ok(())
        })();
        if let Err(e) = hasil {
            eprintln!("Error: {}", e);
            return ExitCode::FAILURE;
        }
        i += 1;
    }

    let hasil = if !items.is_empty() {
        if total.is_some() {
            eprintln!("Error: pilih salah satu, --total atau --item, jangan keduanya.");
            return ExitCode::FAILURE;
        }
        bagi_per_item(&items, pajak, tip)
    } else if let Some(subtotal) = total {
        let daftar_nama = if !nama.is_empty() {
            nama
        } else if let Some(n) = orang {
            (1..=n).map(|k| format!("Orang {}", k)).collect()
        } else {
            eprintln!("Error: isi --orang atau --nama untuk membagi rata.");
            return ExitCode::FAILURE;
        };
        hitung_rata(subtotal, pajak, tip, &daftar_nama)
    } else {
        eprintln!("Error: isi --total (bagi rata) atau --item (per pesanan).");
        bantuan();
        return ExitCode::FAILURE;
    };

    tampilkan(&hasil, pajak, tip);
    ExitCode::SUCCESS
}

#[cfg(test)]
mod tests {
    use super::*;

    fn nama4() -> Vec<String> {
        vec!["Andi".into(), "Budi".into(), "Citra".into(), "Dewi".into()]
    }

    #[test]
    fn bagi_rata_tanpa_pajak() {
        let h = hitung_rata(240_000, 0.0, 0.0, &nama4());
        assert_eq!(h.total, 240_000);
        assert!(h.per_orang.iter().all(|(_, v)| *v == 60_000));
    }

    #[test]
    fn bagi_rata_dengan_pajak_dan_tip() {
        // 240.000 + pajak 10% (24.000) + tip 5% (12.000) = 276.000, per orang 69.000.
        let h = hitung_rata(240_000, 10.0, 5.0, &nama4());
        assert_eq!(h.pajak, 24_000);
        assert_eq!(h.tip, 12_000);
        assert_eq!(h.total, 276_000);
        assert!(h.per_orang.iter().all(|(_, v)| *v == 69_000));
    }

    #[test]
    fn sisa_pembulatan_tidak_hilang() {
        // 100.000 dibagi 3: 33.334 + 33.333 + 33.333 = 100.000 persis.
        let nama = vec!["A".into(), "B".into(), "C".into()];
        let h = hitung_rata(100_000, 0.0, 0.0, &nama);
        assert_eq!(h.per_orang.iter().map(|(_, v)| *v).sum::<i64>(), 100_000);
        assert_eq!(h.per_orang[0].1, 33_334);
    }

    #[test]
    fn per_item_proporsional() {
        // Andi 45.000, Budi 38.000, subtotal 83.000, pajak 10% = 8.300, total 91.300.
        // Andi: 45/83 x 91.300 = 49.500; Budi: 38/83 x 91.300 = 41.800.
        let items = vec![("Andi".to_string(), 45_000), ("Budi".to_string(), 38_000)];
        let h = bagi_per_item(&items, 10.0, 0.0);
        assert_eq!(h.total, 91_300);
        assert_eq!(h.per_orang[0].1, 49_500);
        assert_eq!(h.per_orang[1].1, 41_800);
        assert_eq!(h.per_orang.iter().map(|(_, v)| *v).sum::<i64>(), h.total);
    }

    #[test]
    fn parse_uang_berbagai_format() {
        assert_eq!(parse_uang("240000").unwrap(), 240_000);
        assert_eq!(parse_uang("240.000").unwrap(), 240_000);
        assert_eq!(parse_uang("Rp240.000").unwrap(), 240_000);
        assert!(parse_uang("abc").is_err());
        assert!(parse_uang("-5000").is_err());
    }

    #[test]
    fn parse_item_dan_format_rupiah() {
        assert_eq!(parse_item("Andi:45.000").unwrap(), ("Andi".to_string(), 45_000));
        assert!(parse_item("Andi").is_err());
        assert_eq!(format_rupiah(69_000), "Rp69.000");
        assert_eq!(format_rupiah(1_000_000), "Rp1.000.000");
    }
}
