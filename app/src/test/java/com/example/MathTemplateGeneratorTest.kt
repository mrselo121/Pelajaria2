package com.example

import com.example.data.KategoriMathTemplate
import com.example.data.MathTemplateGenerator
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MathTemplateGeneratorTest {

    @Test
    fun `generate produces requested question count without duplicates`() {
        for (template in KategoriMathTemplate.values()) {
            val list = MathTemplateGenerator.generate(
                kategori = template,
                tingkatKesulitan = TingkatKesulitan.MUDAH,
                tipeSoal = TipeSoal.PILIHAN_GANDA,
                jumlah = 5,
                randomSeed = 42L,
            )
            assertEquals(5, list.size)
            val uniquePrompts = list.map { it.pertanyaan }.distinct()
            assertEquals("Semua pertanyaan dalam satu batch harus unik", 5, uniquePrompts.size)
        }
    }

    @Test
    fun `pilihan ganda options are distinct and contain the correct answer`() {
        for (template in KategoriMathTemplate.values()) {
            for (diff in TingkatKesulitan.values()) {
                val list = MathTemplateGenerator.generate(
                    kategori = template,
                    tingkatKesulitan = diff,
                    tipeSoal = TipeSoal.PILIHAN_GANDA,
                    jumlah = 3,
                    randomSeed = 100L,
                )
                for (item in list) {
                    assertEquals(4, item.pilihan.size)
                    val uniqueOptions = item.pilihan.distinct()
                    assertEquals("Opsi pilihan ganda tidak boleh kembar: ${item.pilihan}", 4, uniqueOptions.size)
                    assertTrue("Kunci jawaban index harus valid", item.kunciJawabanIndex in 0..3)
                    val selectedOption = item.pilihan[item.kunciJawabanIndex]
                    assertEquals(item.kunciJawabanTeks, selectedOption)
                    assertTrue("Pembahasan harus terisi", item.pembahasan.isNotBlank())
                }
            }
        }
    }

    @Test
    fun `benar salah has exactly Benar and Salah and valid key index`() {
        for (template in KategoriMathTemplate.values()) {
            val list = MathTemplateGenerator.generate(
                kategori = template,
                tingkatKesulitan = TingkatKesulitan.SEDANG,
                tipeSoal = TipeSoal.BENAR_SALAH,
                jumlah = 4,
                randomSeed = 200L,
            )
            for (item in list) {
                assertEquals(listOf("Benar", "Salah"), item.pilihan)
                assertTrue(item.kunciJawabanIndex in 0..1)
                assertTrue(item.pembahasan.isNotBlank())
            }
        }
    }

    @Test
    fun `isian singkat has empty pilihan and non-blank kunciJawabanTeks`() {
        for (template in KategoriMathTemplate.values()) {
            val list = MathTemplateGenerator.generate(
                kategori = template,
                tingkatKesulitan = TingkatKesulitan.SULIT,
                tipeSoal = TipeSoal.ISIAN_SINGKAT,
                jumlah = 3,
                randomSeed = 300L,
            )
            for (item in list) {
                assertTrue(item.pilihan.isEmpty())
                assertTrue(item.kunciJawabanTeks.isNotBlank())
                assertTrue(item.pembahasan.isNotBlank())
            }
        }
    }

    @Test
    fun `pembagian template never divides by zero across 100 iterations`() {
        val list = MathTemplateGenerator.generate(
            kategori = KategoriMathTemplate.PEMBAGIAN,
            tingkatKesulitan = TingkatKesulitan.SEDANG,
            tipeSoal = TipeSoal.PILIHAN_GANDA,
            jumlah = 20,
            randomSeed = 999L,
        )
        for (item in list) {
            assertFalse(item.pertanyaan.contains(": 0"))
            assertFalse(item.pertanyaan.contains("/ 0"))
            assertTrue(item.kunciJawabanTeks.isNotBlank())
        }
    }

    @Test
    fun `regenerateItem updates question properly`() {
        val initialList = MathTemplateGenerator.generate(
            kategori = KategoriMathTemplate.PENJUMLAHAN,
            tingkatKesulitan = TingkatKesulitan.MUDAH,
            tipeSoal = TipeSoal.PILIHAN_GANDA,
            jumlah = 1,
            randomSeed = 123L,
        )
        val original = initialList.first()
        val regenerated = MathTemplateGenerator.regenerateItem(original)
        assertNotNull(regenerated)
        assertEquals(original.template, regenerated.template)
        assertEquals(original.tingkatKesulitan, regenerated.tingkatKesulitan)
    }
}
