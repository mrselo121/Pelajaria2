package com.example.data

import com.example.model.BankSoalItem
import com.example.model.FilterBankSoal
import com.example.model.PeranPenggunaSekolah
import com.example.model.TipeSoal

data class PenggunaBankSoal(
    val id: String,
    val nama: String,
    val peran: PeranPenggunaSekolah,
)

object BankSoalAccessPolicy {
    fun canView(@Suppress("UNUSED_PARAMETER") item: BankSoalItem, @Suppress("UNUSED_PARAMETER") user: PenggunaBankSoal): Boolean = true

    fun canCreate(user: PenggunaBankSoal): Boolean = user.id.isNotBlank()

    fun canEditOrDelete(item: BankSoalItem, user: PenggunaBankSoal): Boolean {
        if (user.id.isBlank()) return false
        return when (user.peran) {
            PeranPenggunaSekolah.ADMIN -> true
            PeranPenggunaSekolah.WALI_KELAS,
            PeranPenggunaSekolah.GURU_MAPEL,
            -> item.pembuatId == user.id
        }
    }
}

object BankSoalValidator {
    fun validate(item: BankSoalItem): String? {
        if (item.pertanyaan.isBlank()) {
            return "Pertanyaan soal tidak boleh kosong."
        }
        if (item.mapel.isBlank()) {
            return "Mata pelajaran harus dipilih."
        }
        if (item.babAtauTopik.isBlank()) {
            return "Bab atau topik materi tidak boleh kosong."
        }
        return when (item.tipeSoal) {
            TipeSoal.PILIHAN_GANDA -> {
                if (item.pilihan.size < 2 || item.pilihan.any { it.isBlank() }) {
                    "Pilihan ganda minimal memiliki 2 opsi jawaban yang terisi."
                } else if (item.kunciJawabanIndex !in item.pilihan.indices) {
                    "Kunci jawaban pilihan ganda harus dipilih."
                } else {
                    null
                }
            }

            TipeSoal.BENAR_SALAH -> {
                if (item.pilihan.size != 2) {
                    "Soal Benar / Salah harus memiliki 2 opsi (Benar dan Salah)."
                } else if (item.kunciJawabanIndex !in 0..1) {
                    "Pilih kunci jawaban Benar atau Salah."
                } else {
                    null
                }
            }

            TipeSoal.PILIHAN_GANDA_KOMPLEKS -> {
                if (item.pilihan.size < 2 || item.pilihan.any { it.isBlank() }) {
                    "Pilihan ganda kompleks minimal memiliki 2 opsi jawaban yang terisi."
                } else if (item.kunciJawabanIndices.isEmpty() || item.kunciJawabanIndices.any { it !in item.pilihan.indices }) {
                    "Pilih minimal satu kunci jawaban benar untuk pilihan ganda kompleks."
                } else {
                    null
                }
            }

            TipeSoal.ISIAN_SINGKAT -> {
                if (item.kunciJawabanTeks.isBlank()) {
                    "Kunci jawaban singkat tidak boleh kosong."
                } else {
                    null
                }
            }

            TipeSoal.URAIAN -> null
        }
    }

    fun normalizeForSave(item: BankSoalItem): BankSoalItem {
        return when (item.tipeSoal) {
            TipeSoal.BENAR_SALAH -> item.copy(
                pilihan = listOf("Benar", "Salah"),
                kunciJawabanIndex = item.kunciJawabanIndex.coerceIn(0, 1),
                kunciJawabanIndices = emptySet(),
                kunciJawabanTeks = "",
            )

            TipeSoal.PILIHAN_GANDA -> item.copy(
                pilihan = item.pilihan.map { it.trim() },
                kunciJawabanIndices = setOf(item.kunciJawabanIndex),
                kunciJawabanTeks = "",
            )

            TipeSoal.PILIHAN_GANDA_KOMPLEKS -> item.copy(
                pilihan = item.pilihan.map { it.trim() },
                kunciJawabanIndex = item.kunciJawabanIndices.minOrNull() ?: 0,
                kunciJawabanTeks = "",
            )

            TipeSoal.ISIAN_SINGKAT -> item.copy(
                pilihan = emptyList(),
                kunciJawabanIndex = 0,
                kunciJawabanIndices = emptySet(),
                kunciJawabanTeks = item.kunciJawabanTeks.trim(),
            )

            TipeSoal.URAIAN -> item.copy(
                pilihan = emptyList(),
                kunciJawabanIndex = 0,
                kunciJawabanIndices = emptySet(),
                kunciJawabanTeks = item.kunciJawabanTeks.trim(),
            )
        }
    }
}

interface BankSoalRepository {
    fun getAll(): List<BankSoalItem>
    fun filter(filter: FilterBankSoal): List<BankSoalItem>
    fun add(item: BankSoalItem, user: PenggunaBankSoal): Result<BankSoalItem>
    fun addBatch(items: List<BankSoalItem>, user: PenggunaBankSoal): Result<List<BankSoalItem>>
    fun update(item: BankSoalItem, user: PenggunaBankSoal): Result<BankSoalItem>
    fun delete(itemId: String, user: PenggunaBankSoal): Result<Unit>
}

class LocalBankSoalRepository(
    initialItems: List<BankSoalItem> = DummyData.bankSoalAwal,
) : BankSoalRepository {

    private val items = initialItems.toMutableList()

    override fun getAll(): List<BankSoalItem> =
        items.sortedByDescending { it.diperbaruiPadaMillis }

    override fun filter(filter: FilterBankSoal): List<BankSoalItem> {
        val q = filter.query.trim()
        return getAll().filter { item ->
            val matchesQuery = q.isBlank() ||
                item.pertanyaan.contains(q, ignoreCase = true) ||
                item.babAtauTopik.contains(q, ignoreCase = true) ||
                item.mapel.contains(q, ignoreCase = true) ||
                item.namaPembuat.contains(q, ignoreCase = true)
            val matchesKelas = filter.kelasTarget.isNullOrBlank() ||
                item.kelasTarget.equals(filter.kelasTarget, ignoreCase = true)
            val matchesMapel = filter.mapel.isNullOrBlank() ||
                item.mapel.equals(filter.mapel, ignoreCase = true)
            val matchesBab = filter.babAtauTopik.isNullOrBlank() ||
                item.babAtauTopik.equals(filter.babAtauTopik, ignoreCase = true)
            val matchesKesulitan = filter.tingkatKesulitan == null ||
                item.tingkatKesulitan == filter.tingkatKesulitan
            val matchesTipe = filter.tipeSoal == null ||
                item.tipeSoal == filter.tipeSoal

            matchesQuery && matchesKelas && matchesMapel && matchesBab && matchesKesulitan && matchesTipe
        }
    }

    override fun add(item: BankSoalItem, user: PenggunaBankSoal): Result<BankSoalItem> {
        if (!BankSoalAccessPolicy.canCreate(user)) {
            return Result.failure(SecurityException("Pengguna tidak memiliki izin menambah soal."))
        }
        val normalized = BankSoalValidator.normalizeForSave(
            item.copy(
                id = item.id.ifBlank { "bank-${System.currentTimeMillis()}-${items.size + 1}" },
                pembuatId = user.id,
                namaPembuat = user.nama,
                peranPembuat = user.peran,
            ),
        )
        BankSoalValidator.validate(normalized)?.let { errorMsg ->
            return Result.failure(IllegalArgumentException(errorMsg))
        }
        items.add(0, normalized)
        return Result.success(normalized)
    }

    override fun addBatch(items: List<BankSoalItem>, user: PenggunaBankSoal): Result<List<BankSoalItem>> {
        if (!BankSoalAccessPolicy.canCreate(user)) {
            return Result.failure(SecurityException("Pengguna tidak memiliki izin menyimpan soal."))
        }
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Tidak ada soal yang dipilih untuk disimpan."))
        }
        val baseTime = System.currentTimeMillis()
        val normalizedList = items.mapIndexed { idx, raw ->
            val normalized = BankSoalValidator.normalizeForSave(
                raw.copy(
                    id = raw.id.ifBlank { "bank-${baseTime}-${idx + 1}" },
                    pembuatId = user.id,
                    namaPembuat = user.nama,
                    peranPembuat = user.peran,
                    dibuatPadaMillis = baseTime + idx,
                    diperbaruiPadaMillis = baseTime + idx,
                ),
            )
            BankSoalValidator.validate(normalized)?.let { errorMsg ->
                return Result.failure(IllegalArgumentException("Soal ke-${idx + 1}: $errorMsg"))
            }
            normalized
        }
        this.items.addAll(0, normalizedList)
        return Result.success(normalizedList)
    }

    override fun update(item: BankSoalItem, user: PenggunaBankSoal): Result<BankSoalItem> {
        val index = items.indexOfFirst { it.id == item.id }
        if (index < 0) {
            return Result.failure(NoSuchElementException("Soal tidak ditemukan di Bank Soal."))
        }
        val existing = items[index]
        if (!BankSoalAccessPolicy.canEditOrDelete(existing, user)) {
            return Result.failure(SecurityException("Anda hanya dapat mengubah soal yang Anda buat sendiri."))
        }
        val normalized = BankSoalValidator.normalizeForSave(
            item.copy(
                pembuatId = existing.pembuatId,
                namaPembuat = existing.namaPembuat,
                peranPembuat = existing.peranPembuat,
                dibuatPadaMillis = existing.dibuatPadaMillis,
                diperbaruiPadaMillis = System.currentTimeMillis(),
            ),
        )
        BankSoalValidator.validate(normalized)?.let { errorMsg ->
            return Result.failure(IllegalArgumentException(errorMsg))
        }
        items[index] = normalized
        return Result.success(normalized)
    }

    override fun delete(itemId: String, user: PenggunaBankSoal): Result<Unit> {
        val existing = items.find { it.id == itemId }
            ?: return Result.failure(NoSuchElementException("Soal tidak ditemukan di Bank Soal."))
        if (!BankSoalAccessPolicy.canEditOrDelete(existing, user)) {
            return Result.failure(SecurityException("Anda tidak memiliki izin untuk menghapus soal milik guru lain."))
        }
        items.removeAll { it.id == itemId }
        return Result.success(Unit)
    }
}
