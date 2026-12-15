# Pembagi Tagihan untuk Android

Versi Android dari `pembagi-tagihan`. Antarmukanya mengikuti pola aplikasi Android yang sudah mapan: ringkasan penting di atas, daftar yang mudah dipindai, satu aksi utama yang jelas, dan empty state yang memberi langkah berikutnya. Warna aksen solid, tanpa gradasi dekoratif.

## Unduh

APK tersedia di halaman Releases repo ini dengan nama `pembagi-tagihan-v1.0.0.apk`.

Android mungkin meminta izin memasang aplikasi dari browser atau pengelola berkas. Periksa nama aplikasi dan sumber unduhan sebelum melanjutkan.

## Build ulang

Butuh JDK 17 dan Android SDK dengan platform Android 35 serta build-tools.

```bash
export JAVA_HOME=/path/ke/jdk-17
export ANDROID_HOME=/path/ke/android-sdk
./android/build-apk.sh
```

Tanpa keystore rilis, script membuat debug keystore lokal di `android/.signing`. Folder itu tidak ikut Git.
