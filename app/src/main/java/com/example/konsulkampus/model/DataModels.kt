package com.example.konsulkampus.model

data class RiwayatKonsultasi(
    val id: String,
    val judul: String,
    val tanggal: String,
    val waktu: String,
    val dosen: String,
    val deskripsiMasalah: String,
    val tanggapanDosen: String,
    val isSelesai: Boolean
)

data class WaktuBooking(
    val waktu: String
)

val databaseWaktuBooking = listOf(
    WaktuBooking("08.00 - 09.00"),
    WaktuBooking("09.00 - 10.00"),
    WaktuBooking("10.00 - 11.00"),
    WaktuBooking("13.00 - 14.00"),
    WaktuBooking("14.00 - 15.00"),
    WaktuBooking("15.00 - 16.00")
)

val databaseRiwayat = listOf(
    RiwayatKonsultasi(
        id = "1",
        judul = "Konsultasi KRS",
        tanggal = "20 April 2026",
        waktu = "09.00 - 10.00",
        dosen = "Dr. Ahmad Pratama, M.Kom.",
        deskripsiMasalah = "Mahasiswa mengalami kebingungan dalam memilih mata kuliah yang sesuai dengan semester berjalan dan prasyarat mata kuliah.",
        tanggapanDosen = "Mahasiswa disarankan mengambil mata kuliah wajib terlebih dahulu dan menyesuaikan jumlah SKS dengan kemampuan akademik.",
        isSelesai = true
    ),
    RiwayatKonsultasi(
        id = "2",
        judul = "Konsultasi Nilai",
        tanggal = "22 April 2026",
        waktu = "10.00 - 11.00",
        dosen = "Dr. Ahmad Pratama, M.Kom.",
        deskripsiMasalah = "Mahasiswa ingin menanyakan penurunan nilai pada beberapa mata kuliah dan meminta arahan untuk memperbaiki performa akademik.",
        tanggapanDosen = "Mahasiswa diminta membuat jadwal belajar rutin dan mengikuti konsultasi lanjutan jika mengalami kesulitan pada mata kuliah tertentu.",
        isSelesai = true
    ),
    RiwayatKonsultasi(
        id = "3",
        judul = "Konsultasi Jadwal Kuliah",
        tanggal = "25 April 2026",
        waktu = "13.00 - 14.00",
        dosen = "Dr. Ahmad Pratama, M.Kom.",
        deskripsiMasalah = "Mahasiswa memiliki bentrok jadwal kuliah dan membutuhkan bantuan untuk menentukan mata kuliah yang harus diprioritaskan.",
        tanggapanDosen = "Mahasiswa disarankan memilih kelas lain yang tersedia atau menghubungi admin prodi untuk penyesuaian jadwal.",
        isSelesai = false
    )
)