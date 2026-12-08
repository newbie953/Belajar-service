package com.example.data

import com.example.model.SchematicNetCategory
import com.example.model.SchematicNetCodeSpec
import com.example.model.SchematicReadingRule
import com.example.model.SchematicTraceQuestion

object SchematicReadingCatalog {
    val readingRules: List<SchematicReadingRule> = listOf(
        SchematicReadingRule(
            id = "rule_designator_value",
            stepNumber = 1,
            badge = "ATURAN 1 • IDENTITAS",
            title = "Membedakan Kode Posisi (Designator) & Nilai Komponen",
            schematicSyntaxExample = "R105  |  10K  |  5%  |  0402   •   C204  |  10uF  |  6.3V  |  0603",
            explanation = "Huruf + angka seperti R105 atau C204 adalah alamat komponen di peta PCB (Layout/Bitmap), bukan nilai hambatan/kapasitansi. Nilai aslinya tertulis di samping simbol seperti 10K (10.000 Ω) atau 10uF 6.3V, sedangkan angka 0201/0402/0603 menunjukkan ukuran fisik bodi SMD.",
            technicianTrap = "Jangan mencari komponen di mesin memakai angka '10K'! Cari alamat 'R105' pada bitmap/layout PCB terlebih dahulu, baru ganti dengan nilai 10K yang sama.",
        ),
        SchematicReadingRule(
            id = "rule_junction_dot",
            stepNumber = 2,
            badge = "ATURAN 2 • SAMBUNGAN",
            title = "Titik Dot Sambungan (Junction) vs Garis Bersilangan",
            schematicSyntaxExample = "Garis silang + Titik Dot (●) = TERSAMBUNG  |  Tanpa Titik Dot (┼) = HANYA LEWAT",
            explanation = "Dalam gambar skematik resmi, dua jalur tembaga sering digambar saling berpotongan. Jika di persimpangan terdapat titik hitam/warna (Junction Dot), kedua jalur tersambung secara elektrik. Jika TIDAK ada titik dot, jalur tersebut terpisah sama sekali (seperti kabel bersilang di layer PCB berbeda).",
            technicianTrap = "Teknisi pemula sering mengira dua garis bersilang tanpa dot itu short/terhubung sehingga salah menjumper jalur daya ke jalur data.",
        ),
        SchematicReadingRule(
            id = "rule_net_labels",
            stepNumber = 3,
            badge = "ATURAN 3 • NAMA JALUR",
            title = "Membaca Nama Jalur (Net Label) & Akhiran _N / Active Low",
            schematicSyntaxExample = "VREG_L11_1P8 (1.8V)  •  I2C3_SDA  •  PON_RESET_N (Aktif saat 0V / Low)",
            explanation = "Setiap kabel di skematik diberi nama (Net Name). Angka seperti 1P8 berarti 1.8 Volt (huruf P = titik desimal, jadi 2P95 = 2.95V). Akhiran _N, _L, atau garis di atas nama menandakan Active Low (bekerja/terpicu saat tegangan ditarik ke 0V/GND).",
            technicianTrap = "Jangan langsung mengira jalur RST_N atau PWR_KEY_N yang bertegangan 1.8V itu sedang aktif; justru saat tombol ditekan ia turun ke 0V untuk memicu perintah.",
        ),
        SchematicReadingRule(
            id = "rule_offpage_arrows",
            stepNumber = 4,
            badge = "ATURAN 4 • LINTAS HALAMAN",
            title = "Mengikuti Tanda Panah Pindah Halaman (Off-Page Connector)",
            schematicSyntaxExample = "VPH_PWR  ──▶ [HAL. 12: PMIC / CHARGER]   &   ◀── DISP_TE [HAL. 28: LCD]",
            explanation = "Skematik HP Android terdiri dari 30–60 halaman PDF. Karena tidak mungkin menarik garis kabel antar-halaman, desainer memakai ikon panah/flag bertuliskan nama net dan nomor halaman tujuan (misal [12B4]). Cari nama net yang sama persis untuk menelusuri ujung jalur berikutnya.",
            technicianTrap = "Gunakan fitur Search/Find nama net persisnya (misal VREG_L14A_1P8) di skematik agar tidak tersesat saat menelusuri jalur antar blok IC.",
        ),
        SchematicReadingRule(
            id = "rule_polarity_pin1",
            stepNumber = 5,
            badge = "ATURAN 5 • PIN 1 & KUTUB",
            title = "Menentukan Pin 1 IC, Katoda Dioda & Polaritas Komponen",
            schematicSyntaxExample = "IC BGA: A1 / B2 / C3 (Matriks Huruf-Angka)  •  Dioda: Anoda (▷|) Katoda",
            explanation = "Pada simbol IC di skematik, tiap kaki punya nomor pin (1, 2, 3...) atau koordinat BGA (A1, A2, B1...). Tanda titik/segitiga kecil di sudut bodi fisik IC menandai Pin 1 / A1. Pada simbol dioda (▷|), sisi segitiga adalah Anoda (+) dan sisi garis tegak adalah Katoda (-).",
            technicianTrap = "Memasang dioda lampu LCD atau IC berbalik arah dari titik Pin 1/Katoda akan langsung membuat short atau merusak IC saat baterai dipasang.",
        ),
        SchematicReadingRule(
            id = "rule_series_shunt_dnp",
            stepNumber = 6,
            badge = "ATURAN 6 • SERI, SHUNT & DNP",
            title = "Komponen Seri vs Paralel ke GND serta Tanda NC / DNP",
            schematicSyntaxExample = "Seri (Putus = Mati)  |  Shunt ke ⏚ GND (Bocor = Short)  |  DNP / NC (Kosong Pabrik)",
            explanation = "Komponen yang kaki-1 dan kaki-2 sama-sama berada di jalur sinyal adalah terpasang SERI (contoh R-Sense, Fuse, Koil). Komponen yang satu kakinya ke jalur utama dan kaki satunya ke simbol Ground (⏚) adalah PARALEL/SHUNT (contoh Kapasitor filter & Dioda ESD). Tulisan DNP (Do Not Populate) / NC berarti komponen memang tidak dipasang pabrik.",
            technicianTrap = "Jangan panik melihat pad timah kosong di papan mesin! Cek di skematik terlebih dahulu apakah komponen tersebut bertuliskan DNP/NC agar tidak buang waktu mencari komponen yang memang sengaja dikosongkan pabrik.",
        ),
    )

    val netAbbreviations: List<SchematicNetCodeSpec> = listOf(
        SchematicNetCodeSpec(
            code = "VBUS_USB_IN / VCHG",
            meaning = "Tegangan masuk dari konektor charger USB-C",
            category = SchematicNetCategory.POWER,
            typicalVoltage = "5.0V (Normal) / 9V–12V (Fast Charge)",
            readingTip = "Selalu dicek dari soket USB, Fuse, Dioda TVS, hingga pin input IC OVP & IC Charger.",
        ),
        SchematicNetCodeSpec(
            code = "VBAT / VBATT",
            meaning = "Jalur utama dari sel positif baterai ke IC Charger",
            category = SchematicNetCategory.POWER,
            typicalVoltage = "3.7V – 4.35V DC",
            readingTip = "Jika jalur ini terukur 0Ω ke GND di konektor J_BAT, cek R-Sense dan jalur IC Charger.",
        ),
        SchematicNetCodeSpec(
            code = "VPH_PWR / VSYS / VBAT_SYS",
            meaning = "Rel daya primer sistem hasil olahan IC Charger / Power Path",
            category = SchematicNetCategory.POWER,
            typicalVoltage = "3.7V – 4.2V (Standby tanpa tekan power)",
            readingTip = "Menyuplai PMIC, IC Lampu, Audio PA, dan RF PA. Short di sini bikin PSU langsung over-current sebelum power ditekan.",
        ),
        SchematicNetCodeSpec(
            code = "VREG_S1..S8 / VBUCK / VCORE",
            meaning = "Tegangan Buck Converter berarus besar dari IC PMIC",
            category = SchematicNetCategory.POWER,
            typicalVoltage = "0.75V – 1.35V (CPU, GPU, Modem, DRAM)",
            readingTip = "Ciri khas di skematik selalu melewati koil besar (L) sebelum menuju beban SoC/RAM.",
        ),
        SchematicNetCodeSpec(
            code = "VREG_L1..L24 / VLDO_1P8 / VIO",
            meaning = "Tegangan LDO stabil berarus kecil untuk logika & sensor",
            category = SchematicNetCategory.POWER,
            typicalVoltage = "1.2V / 1.8V / 2.8V / 3.0V (P = titik desimal)",
            readingTip = "Contoh penulisan VREG_L11_1P8 artinya LDO nomor 11 bernilai 1.8 Volt.",
        ),
        SchematicNetCodeSpec(
            code = "EN / _EN / PWR_EN",
            meaning = "Sinyal Enable (Perintah Nyala) dari CPU/PMIC ke IC lain",
            category = SchematicNetCategory.CONTROL,
            typicalVoltage = "1.8V (Aktif High) saat fitur bekerja",
            readingTip = "Jika tegangan VIN hadir tapi output IC tetap 0V, wajib cek kaki EN di skematik.",
        ),
        SchematicNetCodeSpec(
            code = "RST_N / PON_RESET_N",
            meaning = "Sinyal Reset sistem (Active Low, normal tinggi setelah stabil)",
            category = SchematicNetCategory.CONTROL,
            typicalVoltage = "1.8V saat normal berjalan",
            readingTip = "PMIC melepaskan reset (naik ke 1.8V) setelah semua tegangan Buck & LDO sehat.",
        ),
        SchematicNetCodeSpec(
            code = "PS_HOLD",
            meaning = "Power Supply Hold — sinyal pengunci dari CPU kembali ke PMIC",
            category = SchematicNetCategory.CONTROL,
            typicalVoltage = "1.8V terkunci setelah tombol power dilepas",
            readingTip = "Jika arus drop ke 0A begitu tombol power dilepas, jalur PS_HOLD atau komunikasi CPU-PMIC bermasalah.",
        ),
        SchematicNetCodeSpec(
            code = "I2C_SDA & I2C_SCL",
            meaning = "Jalur komunikasi serial 2-kabel (Data & Clock) antar IC",
            category = SchematicNetCategory.DATA_BUS,
            typicalVoltage = "1.8V (Wajib punya Resistor Pull-Up ke VIO 1.8V)",
            readingTip = "Dipakai touchscreen, sensor, kamera, dan IC Charger. Putus 1 resistor pull-up bikin sentuh/charger gagal terbaca.",
        ),
        SchematicNetCodeSpec(
            code = "MIPI_DSI / MIPI_CSI",
            meaning = "Jalur data berkecepatan tinggi diferensial (Layar DSI / Kamera CSI)",
            category = SchematicNetCategory.DATA_BUS,
            typicalVoltage = "Nilai Dioda ~0.35V–0.55V identik antar pasangan +/-",
            readingTip = "Selalu melewati filter EMI (EMIF/FL) di dekat soket LCD atau kamera.",
        ),
        SchematicNetCodeSpec(
            code = "CLK / XO_CLK / SLEEP_CLK",
            meaning = "Sinyal detak osilator (19.2MHz/26MHz & 32.768kHz)",
            category = SchematicNetCategory.CONTROL,
            typicalVoltage = "0.8V–0.9V RMS (Frekuensi MHz/kHz)",
            readingTip = "Tanpa detak clock dari kristal (Y/X), CPU dan IC RF tidak bisa sinkron dan HP mati total.",
        ),
        SchematicNetCodeSpec(
            code = "NC / DNP / NU",
            meaning = "No Connect (Pin tak terpakai) / Do Not Populate (Tak dipasang)",
            category = SchematicNetCategory.SPECIAL,
            typicalVoltage = "Tidak ada jalur / pad kosong",
            readingTip = "Penting agar teknisi tahu komponen kosong di PCB memang bukan hilang/terlepas.",
        ),
    )

    val tracePracticeQuestions: List<SchematicTraceQuestion> = listOf(
        SchematicTraceQuestion(
            id = "sq_1",
            prompt = "Pada gambar cuplikan skematik di atas, kabel biru (I2C_SDA) melintasi jalur VBUS_5V tanpa titik dot hitam. Apa artinya?",
            options = listOf(
                "Kedua jalur tersambung langsung dan tegangannya sama 5V",
                "Kedua jalur TIDAK terhubung (hanya bersilangan di gambar)",
                "Jalur I2C_SDA sedang short ke ground",
            ),
            correctIndex = 1,
            explanation = "Persimpangan garis tanpa titik dot (Junction Dot) berarti kedua jalur terpisah secara elektrik. Hanya persimpangan bertitik dot (●) seperti pada kaki atas kapasitor C102 yang terhubung ke jalur.",
        ),
        SchematicTraceQuestion(
            id = "sq_2",
            prompt = "Di skematik tertulis label net 'VREG_L14A_2P8' dan komponen 'C204 10uF 6.3V 0402'. Berapa tegangan kerja rel tersebut?",
            options = listOf(
                "6.3 Volt sesuai tulisan di C204",
                "2.8 Volt (huruf P pada 2P8 berarti tanda desimal 2.8V)",
                "14 Volt sesuai angka L14A",
            ),
            correctIndex = 1,
            explanation = "Angka '2P8' pada nama net selalu memakai huruf P sebagai pengganti titik koma desimal, sehingga tegangannya 2.8 Volt. Angka 6.3V pada C204 adalah batas maksimal tegangan kapasitor, bukan tegangan jalur.",
        ),
        SchematicTraceQuestion(
            id = "sq_3",
            prompt = "Jika pada sebuah kapasitor di skematik tertulis keterangan 'DNP' atau 'NC' dan di papan mesin aslinya pad timahnya memang kosong, tindakan apa yang benar?",
            options = listOf(
                "Tidak perlu dipasang karena DNP (Do Not Populate) memang sengaja dikosongkan pabrik",
                "Harus langsung dijumper dengan kawat timah agar nyambung",
                "Harus dipasang kapasitor 10uF secara paksa",
            ),
            correctIndex = 0,
            explanation = "DNP (Do Not Populate) atau NC berarti varian mesin tersebut memang tidak memasang komponen di alamat itu sejak dari pabrik. Mengjumper pad kapasitor paralel ke GND justru akan menyebabkan short total!",
        ),
        SchematicTraceQuestion(
            id = "sq_4",
            prompt = "Kaki pin 1 pada C102 terhubung ke jalur VBUS_5V lewat titik dot, sedangkan kaki pin 2 terhubung ke simbol Ground (⏚). Bagaimana posisi C102 pada rangkaian?",
            options = listOf(
                "Terpasang SERI — jika C102 diangkat jalur langsung putus",
                "Terpasang PARALEL (Shunt) ke Ground — jika bocor menyebabkan jalur short ke GND",
                "Tidak terhubung ke rangkaian mana pun",
            ),
            correctIndex = 1,
            explanation = "Komponen dengan satu kaki ke jalur utama dan satu kaki ke Ground (⏚) terpasang secara PARALEL (Shunt). Jika kapasitor ini rusak/bocor, jalur VBUS_5V akan short ke Ground.",
        ),
    )
}
