package com.cpns.pematangantiu.data.questions

import kotlin.random.Random

/** Silogisme dan logika dasar: bentuk baku yang bisa dijawab tanpa coretan. */
internal object SyllogismGenerator {

    private data class Terms(val a: String, val b: String, val c: String)

    /** Pernyataan dengan bentuk positif dan negatifnya. */
    private data class Prop(val pos: String, val neg: String)
    private data class Chain(val p: Prop, val q: Prop, val r: Prop)

    private val TERMS = listOf(
        Terms("pegawai teladan", "pegawai disiplin", "pegawai yang datang tepat waktu"),
        Terms("siswa kelas unggulan", "siswa rajin", "siswa yang lulus ujian"),
        Terms("pelari maraton", "atlet", "orang yang berlatih setiap hari"),
        Terms("mahasiswa penerima beasiswa", "mahasiswa berprestasi", "mahasiswa yang aktif berorganisasi"),
        Terms("dokter puskesmas", "tenaga kesehatan", "orang yang bekerja di desa"),
        Terms("anggota paduan suara", "penyanyi", "orang yang pandai membaca not"),
        Terms("buku di rak itu", "buku pelajaran", "barang yang dijual di koperasi"),
        Terms("peserta pelatihan", "pegawai baru", "orang yang mendapat seragam"),
        Terms("petani di desa itu", "anggota koperasi", "warga yang menerima pupuk subsidi"),
        Terms("relawan bencana", "orang yang peduli", "orang yang suka menolong"),
    )

    private val CHAINS = listOf(
        Chain(
            Prop("Budi rajin belajar", "Budi tidak rajin belajar"),
            Prop("Budi lulus ujian", "Budi tidak lulus ujian"),
            Prop("Budi diterima bekerja", "Budi tidak diterima bekerja"),
        ),
        Chain(
            Prop("harga BBM naik", "harga BBM tidak naik"),
            Prop("ongkos transportasi naik", "ongkos transportasi tidak naik"),
            Prop("harga sayur naik", "harga sayur tidak naik"),
        ),
        Chain(
            Prop("lampu menyala", "lampu tidak menyala"),
            Prop("ruangan terang", "ruangan tidak terang"),
            Prop("siswa dapat membaca", "siswa tidak dapat membaca"),
        ),
        Chain(
            Prop("pegawai datang tepat waktu", "pegawai tidak datang tepat waktu"),
            Prop("pelayanan dimulai tepat waktu", "pelayanan tidak dimulai tepat waktu"),
            Prop("masyarakat merasa puas", "masyarakat tidak merasa puas"),
        ),
        Chain(
            Prop("hari hujan", "hari tidak hujan"),
            Prop("jalan licin", "jalan tidak licin"),
            Prop("pengendara berhati-hati", "pengendara tidak berhati-hati"),
        ),
        Chain(
            Prop("Rina berolahraga teratur", "Rina tidak berolahraga teratur"),
            Prop("Rina sehat", "Rina tidak sehat"),
            Prop("Rina dapat bekerja dengan baik", "Rina tidak dapat bekerja dengan baik"),
        ),
        Chain(
            Prop("Sinta menabung setiap bulan", "Sinta tidak menabung setiap bulan"),
            Prop("Sinta memiliki dana darurat", "Sinta tidak memiliki dana darurat"),
            Prop("Sinta tenang menghadapi masalah", "Sinta tidak tenang menghadapi masalah"),
        ),
        Chain(
            Prop("sungai meluap", "sungai tidak meluap"),
            Prop("desa itu banjir", "desa itu tidak banjir"),
            Prop("sekolah diliburkan", "sekolah tidak diliburkan"),
        ),
    )

    private const val NO_CONCLUSION = "Tidak dapat ditarik kesimpulan yang pasti"

    private fun s(x: String) = x.replaceFirstChar { it.uppercase() } + "."
    private fun all(x: String, y: String) = "Semua $x adalah $y"
    private fun some(x: String, y: String) = "Sebagian $x adalah $y"
    private fun someNot(x: String, y: String) = "Sebagian $x bukan $y"
    private fun none(x: String, y: String) = "Tidak ada $x yang merupakan $y"
    private fun ifThen(p: String, q: String) = "Jika $p, maka $q"

    private const val ASK = "Kesimpulan yang tepat adalah ..."

    private fun premises(vararg p: String) = p.joinToString("\n") { "• " + s(it) } + "\n\n" + ASK

    private val TEMPLATES: List<(Random, Terms, Chain) -> Question> = listOf(
        // Kategorik
        { r, t, _ ->
            q(r, "Semua A adalah B, semua B adalah C → semua A adalah C",
                premises(all(t.a, t.b), all(t.b, t.c)),
                all(t.a, t.c),
                listOf(all(t.c, t.a), someNot(t.a, t.c), none(t.a, t.c), all(t.b, t.a)),
                "Rantai \"semua\": A ⊂ B ⊂ C, jadi semua A pasti C. Kebalikannya (semua C adalah A) belum tentu benar.")
        },
        { r, t, _ ->
            q(r, "Semua A adalah B, sebagian C adalah A → sebagian C adalah B",
                premises(all(t.a, t.b), some(t.c, t.a)),
                some(t.c, t.b),
                listOf(all(t.c, t.b), all(t.b, t.c), none(t.c, t.b), someNot(t.b, t.a)),
                "C yang termasuk A pasti juga B, maka sebagian C adalah B. Kata \"sebagian\" di premis tetap \"sebagian\" di kesimpulan.")
        },
        { r, t, _ ->
            q(r, "Semua A adalah B, tidak ada B yang C → tidak ada A yang C",
                premises(all(t.a, t.b), none(t.b, t.c)),
                none(t.a, t.c),
                listOf(some(t.a, t.c), all(t.c, t.b), all(t.a, t.c), some(t.c, t.a)),
                "A berada di dalam B, sedangkan B dan C tidak beririsan. Maka A juga tidak beririsan dengan C.")
        },
        { r, t, _ ->
            q(r, "Tidak ada A yang B, sebagian C adalah A → sebagian C bukan B",
                premises(none(t.a, t.b), some(t.c, t.a)),
                someNot(t.c, t.b),
                listOf(none(t.c, t.b), all(t.c, t.b), some(t.c, t.b), all(t.b, t.c)),
                "C yang termasuk A pasti bukan B. Karena hanya sebagian C, kesimpulannya: sebagian C bukan B.")
        },
        { r, t, _ ->
            q(r, "Semua A adalah B, sebagian A adalah C → sebagian B adalah C",
                premises(all(t.a, t.b), some(t.a, t.c)),
                some(t.b, t.c),
                listOf(all(t.b, t.c), all(t.c, t.a), none(t.b, t.c), all(t.c, t.b)),
                "Ada A yang juga C, dan A itu pasti B. Jadi ada B yang C (sebagian B adalah C).")
        },
        // Ingkaran kuantor
        { r, t, _ ->
            q(r, "Ingkaran \"semua\" adalah \"sebagian ... bukan\"",
                "Ingkaran dari pernyataan \"${all(t.a, t.b)}\" adalah ...",
                someNot(t.a, t.b),
                listOf(none(t.a, t.b), some(t.a, t.b), all(t.b, t.a), "Semua ${t.a} bukan ${t.b}"),
                "Ingkaran \"semua A adalah B\" = \"sebagian (ada) A bukan B\". Bukan \"semua A bukan B\".")
        },
        // Kondisional
        { r, _, c ->
            q(r, "Modus ponens: p → q, p ∴ q",
                premises(ifThen(c.p.pos, c.q.pos), c.p.pos),
                s(c.q.pos).dropLast(1),
                listOf(s(c.q.neg).dropLast(1), s(c.p.neg).dropLast(1), ifThen(c.q.pos, c.p.pos), NO_CONCLUSION),
                "Modus ponens: jika p maka q, dan p terjadi, maka q terjadi.")
        },
        { r, _, c ->
            q(r, "Modus tollens: p → q, ~q ∴ ~p",
                premises(ifThen(c.p.pos, c.q.pos), c.q.neg),
                s(c.p.neg).dropLast(1),
                listOf(s(c.p.pos).dropLast(1), s(c.q.pos).dropLast(1), ifThen(c.p.neg, c.q.neg), NO_CONCLUSION),
                "Modus tollens: jika p maka q, dan q tidak terjadi, maka p juga tidak terjadi.")
        },
        { r, _, c ->
            q(r, "Silogisme hipotetis: p → q, q → r ∴ p → r",
                premises(ifThen(c.p.pos, c.q.pos), ifThen(c.q.pos, c.r.pos)),
                ifThen(c.p.pos, c.r.pos),
                listOf(ifThen(c.r.pos, c.p.pos), ifThen(c.p.neg, c.r.neg), ifThen(c.p.pos, c.r.neg), ifThen(c.q.pos, c.p.pos)),
                "Rantai implikasi: p → q dan q → r, maka p → r. Arah panah tidak boleh dibalik.")
        },
        { r, _, c ->
            q(r, "Silogisme disjungtif: p atau q, ~p ∴ q",
                premises("${c.p.pos} atau ${c.q.pos}", c.p.neg),
                s(c.q.pos).dropLast(1),
                listOf(s(c.q.neg).dropLast(1), s(c.p.pos).dropLast(1), "${s(c.p.pos).dropLast(1)} dan ${c.q.pos}", NO_CONCLUSION),
                "Jika salah satu dari dua pilihan gugur, pilihan lainnya pasti benar.")
        },
        { r, _, c ->
            q(r, "Kesalahan menegaskan konsekuen: p → q, q ∴ (tidak ada kesimpulan pasti)",
                premises(ifThen(c.p.pos, c.q.pos), c.q.pos),
                NO_CONCLUSION,
                listOf(s(c.p.pos).dropLast(1), s(c.p.neg).dropLast(1), s(c.q.neg).dropLast(1), ifThen(c.q.pos, c.p.pos)),
                "q bisa terjadi karena sebab lain, jadi p tidak bisa dipastikan. Ini jebakan yang sering keluar.")
        },
        { r, _, c ->
            q(r, "Kontraposisi: p → q ≡ ~q → ~p",
                "Pernyataan yang setara dengan \"${ifThen(c.p.pos, c.q.pos)}\" adalah ...",
                ifThen(c.q.neg, c.p.neg),
                listOf(ifThen(c.q.pos, c.p.pos), ifThen(c.p.neg, c.q.neg), ifThen(c.p.pos, c.q.neg), "${s(c.p.pos).dropLast(1)} dan ${c.q.neg}"),
                "Yang setara dengan p → q adalah kontraposisinya, ~q → ~p (juga ~p atau q). Konvers dan invers tidak setara.")
        },
        { r, _, c ->
            q(r, "Ingkaran implikasi: ~(p → q) ≡ p dan ~q",
                "Ingkaran dari \"${ifThen(c.p.pos, c.q.pos)}\" adalah ...",
                "${s(c.p.pos).dropLast(1)} dan ${c.q.neg}",
                listOf(ifThen(c.p.pos, c.q.neg), "${s(c.p.neg).dropLast(1)} dan ${c.q.pos}", ifThen(c.p.neg, c.q.neg), "${s(c.p.neg).dropLast(1)} atau ${c.q.pos}"),
                "Ingkaran p → q adalah \"p dan ~q\": sebabnya terjadi tetapi akibatnya tidak.")
        },
        { r, _, c ->
            q(r, "Implikasi sebagai disjungsi: p → q ≡ ~p atau q",
                "Pernyataan \"${ifThen(c.p.pos, c.q.pos)}\" setara dengan ...",
                "${s(c.p.neg).dropLast(1)} atau ${c.q.pos}",
                listOf("${s(c.p.pos).dropLast(1)} atau ${c.q.neg}", "${s(c.p.pos).dropLast(1)} dan ${c.q.pos}", "${s(c.p.neg).dropLast(1)} dan ${c.q.pos}", "${s(c.p.pos).dropLast(1)} atau ${c.q.pos}"),
                "p → q ≡ ~p ∨ q. Ganti \"jika\" dengan ingkaran sebabnya, lalu sambung \"atau\" dengan akibatnya.")
        },
    )

    private fun q(r: Random, concept: String, prompt: String, correct: String, wrong: List<String>, expl: String) =
        buildQuestion(
            r, Category.SILOGISME, concept, prompt,
            textOpt(fixCase(correct)), wrong.map { textOpt(fixCase(it)) }, expl,
        )

    private fun fixCase(x: String) = x.replaceFirstChar { it.uppercase() }

    fun generate(rng: Random, packageId: Int, count: Int): List<Question> {
        val templates = TEMPLATES.shuffled(rng).take(count)
        val terms = TERMS.shuffled(rng)
        val chains = CHAINS.shuffled(rng)
        return templates.mapIndexed { i, t ->
            t(rng, terms[(i + packageId) % terms.size], chains[(i + packageId) % chains.size])
        }
    }
}
