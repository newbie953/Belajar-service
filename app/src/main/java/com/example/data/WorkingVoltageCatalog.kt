package com.example.data

import com.example.model.BlockWorkingVoltageSpec
import com.example.model.WorkingVoltageCategory
import com.example.model.WorkingVoltagePillar

object WorkingVoltageCatalog {

    val fourPillars: List<WorkingVoltagePillar> = listOf(
        WorkingVoltagePillar(
            code = "1. VIN / VCC",
            title = "Tegangan Suplai Utama (Input Daya)",
            summary = "Tegangan tenaga utama yang wajib masuk ke pin input sebuah IC/blok sebelum IC tersebut dapat bekerja atau menghasilkan tegangan output.",
            phoneExample = "VPH_PWR / VSYS (3.7V–4.2V) ke PMIC, Backlight, Audio PA, RF PA; VBUS (5V/9V) ke IC Charger.",
        ),
        WorkingVoltagePillar(
            code = "2. EN / CTRL",
            title = "Tegangan Perintah Aktif (Enable)",
            summary = "Sinyal logika pemicu (biasanya 1.8V atau 2.8V dari CPU/PMIC) untuk 'menghidupkan' IC atau regulator. Walau VIN hadir, tanpa sinyal EN IC tetap tidur/mati.",
            phoneExample = "BL_EN (1.8V) untuk menyalakan lampu backlight LCD; LCD_EN/BIAS_EN; PA_EN untuk mengaktifkan amplifier audio.",
        ),
        WorkingVoltagePillar(
            code = "3. CLK / XTAL",
            title = "Sinyal Clock / Detak Sinkronisasi",
            summary = "Denyut frekuensi stabil agar CPU, PMIC, memori UFS, dan IC sinyal bekerja serempak membaca instruksi.",
            phoneExample = "Clock 32.768 kHz (RTC) & 19.2/26 MHz (Osilator Utama) ke PMIC/CPU/RF; MCLK 24 MHz ke Kamera.",
        ),
        WorkingVoltagePillar(
            code = "4. RST / I2C",
            title = "Sinyal Reset, Feedback & Data I2C",
            summary = "Tegangan pelepas reset (1.8V) dan jalur komunikasi data (SDA/SCL 1.8V) untuk memastikan CPU mengenali blok/sensor serta mengunci status kerja normal.",
            phoneExample = "PON_RESET_N (1.8V), PS_HOLD (1.8V), serta jalur I2C SDA/SCL (1.8V) ke IC Charger, Touch, & Kamera.",
        ),
    )

    val diagnosticOrderTips: List<String> = listOf(
        "1. Pastikan bebas short dulu (uji Mode Dioda/Ohm tanpa baterai) pada jalur input VIN & output blok.",
        "2. Ukur VIN/VCC masuk saat baterai/charger/tombol aktif — pastikan tidak 0V atau drop.",
        "3. Jika VIN normal tapi output 0V, cek pin EN (Enable 1.8V), Reset (1.8V), atau komunikasi I2C dari CPU.",
        "4. Jika VIN & EN hadir namun output tetap tidak keluar, cek komponen pendukung (koil/dioda/kapasitor) atau IC utama rusak.",
    )

    val blockSpecs: List<BlockWorkingVoltageSpec> = listOf(
        BlockWorkingVoltageSpec(
            id = "wv_pmic_cpu",
            blockName = "Blok Utama PMIC & CPU (Syarat HP Menyala)",
            category = WorkingVoltageCategory.DAYA_BOOT,
            requiredRails = "VPH_PWR / VSYS (3.7V–4.2V) masuk ke pin input PMIC; lalu keluar Buck VCORE (0.75V–1.15V), VDRAM (1.1V), & LDO VIO (1.8V).",
            enableAndClock = "PWR_KEY (1.8V/3.8V turun ke 0V saat ditekan) + Kristal 32.768 kHz & 19.2/26 MHz + PON_RESET_N (1.8V) -> dibalas PS_HOLD (1.8V).",
            expectedOutput = "Semua koil Buck & kapasitor LDO mengeluarkan tegangan presisi, PS_HOLD terkunci di 1.8V sehingga HP tetap hidup saat tombol dilepas.",
            howToCheck = "Ukur VPH_PWR di kapasitor sekitar PMIC, tekan power lalu ukur tegangan pada koil-koil Buck di sekitar PMIC dan titik uji PS_HOLD (1.8V).",
            missingSymptom = "Jika VPH_PWR hilang -> HP mati total. Jika VIO 1.8V atau VCORE hilang -> arus gantung rendah (0.03A–0.08A). Jika PS_HOLD hilang -> arus langsung turun ke 0A saat tombol dilepas.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_charger",
            blockName = "Blok IC Charger & Jalur Pengisian Baterai",
            category = WorkingVoltageCategory.DAYA_BOOT,
            requiredRails = "VBUS USB (5.0V normal / 9V–12V Fast Charge) melewati IC OVP + VBAT baterai (3.4V–4.2V).",
            enableAndClock = "Pin BAT_ID & Thermistor NTC normal (~0.6V–1.8V, suhu 25°C–35°C) + Komunikasi I2C SDA/SCL (1.8V) & USB D+/D- / CC1-CC2.",
            expectedOutput = "Tegangan VPH_PWR/VSYS (3.8V–4.2V) stabil dan arus pengisian mengalir ke baterai 1.0A–2.5A+ (terpantau di USB Tester).",
            howToCheck = "Ukur VBUS 5V sebelum & sesudah IC OVP, ukur koil L_CHG, serta pastikan tegangan pin NTC & I2C 1.8V hadir.",
            missingSymptom = "Jika VBUS terhenti di IC OVP -> tidak ada reaksi cas. Jika NTC/BAT_ID hilang -> muncul peringatan suhu baterai terlalu panas/dingin atau tidak mengisi (fake charging).",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_storage_ram",
            blockName = "Blok Memori Penyimpanan (UFS / eMMC) & RAM",
            category = WorkingVoltageCategory.DAYA_BOOT,
            requiredRails = "VCC Core (2.5V–2.95V) + VCCQ/VCCQ2 I/O (1.2V / 1.8V); pada RAM LPDDR: VDD1 (1.8V), VDD2 (1.1V), VDDQ (0.6V/1.1V).",
            enableAndClock = "Clock Bus UFS/eMMC + Sinyal Reset RST_N (1.8V) dari CPU/PMIC.",
            expectedOutput = "CPU berhasil membaca partisi Bootloader & sistem Android hingga tampil logo dan masuk menu utama.",
            howToCheck = "Ukur kapasitor jalur VCC (2.8V–2.95V) & VCCQ (1.2V/1.8V) di dekat IC UFS/eMMC saat proses booting atau saat dicolok ke PC.",
            missingSymptom = "Jika VCC atau VCCQ hilang -> HP mati total (sering terbaca port 9008/BROM di PC) atau berhenti stuck di logo/bootloop.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_lcd_backlight",
            blockName = "Blok Layar LCD IPS & Lampu Backlight",
            category = WorkingVoltageCategory.LAYAR_TOUCH,
            requiredRails = "VIO (1.8V), VSP / AVDD (+5.0V s/d +5.5V), VSN / AVEE (-5.0V s/d -5.5V), dan VPH_PWR (3.8V–4.2V) masuk ke IC Backlight.",
            enableAndClock = "LCD_RST (1.8V), Sinyal Bias ENP/ENN (1.8V), serta Backlight Enable BL_EN (1.8V) & PWM/CABC dari CPU/LCD.",
            expectedOutput = "Tampilan gambar muncul (berkat VSP/VSN ±5.5V) dan lampu latar menyala terang (LED_A naik ke 16V–24V).",
            howToCheck = "Cek tegangan di soket FPC LCD saat HP menyala (pakai senter jika gelap): ukur VIO 1.8V, VSP +5.5V, VSN -5.5V, dan kaki Anoda LED_A (16V–24V).",
            missingSymptom = "Jika LED_A hanya 3.8V (sama dengan baterai, tidak boost ke ~20V) -> lampu LCD gelap (no backlight) meski gambar samar terlihat. Jika VSP/VSN hilang -> layar gelap tanpa gambar sama sekali.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_amoled",
            blockName = "Blok Layar AMOLED / OLED",
            category = WorkingVoltageCategory.LAYAR_TOUCH,
            requiredRails = "VIO (1.8V), VCI (3.0V), ELVDD (+4.6V), dan ELVSS (-2.4V s/d -4.9V sesuai kecerahan layar).",
            enableAndClock = "OLED_RST (1.8V), Sinyal SWIRE (pengatur ELVDD/ELVSS dari layar ke IC Display), TE (1.8V), & jalur data MIPI DSI.",
            expectedOutput = "Panel AMOLED menyala tajam dengan kontras penuh tanpa kedip atau garis.",
            howToCheck = "Pastikan soket AMOLED terpasang dulu (karena SWIRE aktif saat panel terdeteksi), lalu ukur VIO 1.8V, VCI 3.0V, ELVDD +4.6V, & ELVSS negatif.",
            missingSymptom = "Jika salah satu dari ELVDD (+4.6V), ELVSS (-), atau VCI (3.0V) hilang -> layar AMOLED tetap hitam total meskipun mesin bergetar/berdering normal.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_touchscreen",
            blockName = "Blok Touchscreen (Layar Sentuh)",
            category = WorkingVoltageCategory.LAYAR_TOUCH,
            requiredRails = "VIO (1.8V logika) dan AVDD_TP / VTOUCH (2.8V–3.3V tegangan sensor sentuh).",
            enableAndClock = "TOUCH_RST (1.8V), pin Interrupt TOUCH_INT (1.8V), dan jalur komunikasi I2C SDA/SCL (1.8V).",
            expectedOutput = "Controller sentuh merespons setiap sentuhan jari melalui jalur I2C ke CPU.",
            howToCheck = "Ukur pin VIO (1.8V), AVDD (2.8V–3.3V), SDA, SCL, dan RST (1.8V) pada soket FPC layar/touchscreen saat layar menyala.",
            missingSymptom = "Jika 1.8V, 2.8V, atau salah satu jalur I2C SDA/SCL/RST putus -> layar tampil normal tetapi sentuhan mati total (tidak bisa disentuh).",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_rf_signal",
            blockName = "Blok Jaringan Sinyal (Transceiver WTR/MT & RF PA)",
            category = WorkingVoltageCategory.SINYAL_AUDIO_CAM,
            requiredRails = "VPH_PWR & VPA_APT (0.8V–4.2V) ke IC RF PA; VREG_RF1 (1.0V) & VREG_RF2 (1.8V) ke IC Transceiver (WTR/SDR).",
            enableAndClock = "Clock 19.2/26 MHz (dari Kristal/PMIC ke Transceiver) + Jalur Kontrol RFFE_CLK & RFFE_DATA (1.8V).",
            expectedOutput = "IMEI terbaca, baseband aktif, dan bar sinyal 4G/5G muncul stabil tanpa 'No Service' atau 'Hanya Panggilan Darurat'.",
            howToCheck = "Cek IMEI (*#06#), lalu ukur VREG 1.0V & 1.8V di sekitar IC Transceiver serta VPH_PWR & RFFE (1.8V) ke IC PA/Switch Antena.",
            missingSymptom = "Jika VREG 1.0V/1.8V ke Transceiver hilang -> Baseband Unknown / IMEI hilang. Jika VPA/RFFE atau PA rusak -> IMEI ada tapi sinyal silang / No Service.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_audio",
            blockName = "Blok Audio Codec & IC Amplifier Speaker (Audio PA)",
            category = WorkingVoltageCategory.SINYAL_AUDIO_CAM,
            requiredRails = "VPH_PWR (3.7V–4.2V) sebagai tenaga suara besar ke IC Audio PA + VIO (1.8V) & VDD_AUDIO (1.8V/2.8V).",
            enableAndClock = "PA_EN / RESET (1.8V), jalur data audio digital I2S (BCLK/WS/DOUT) atau I2C kontrol volume (1.8V).",
            expectedOutput = "Speaker musik/dering, earpiece telepon, dan mikrofon berfungsi jernih tanpa suara pecah.",
            howToCheck = "Ukur VPH_PWR pada kapasitor input IC Audio PA, VIO 1.8V, dan pastikan kedua kaki jalur speaker terbaca normal (6Ω–8Ω, tidak OL/putus).",
            missingSymptom = "Jika VPH_PWR atau PA_EN hilang -> HP normal tapi tidak keluar suara dering/musik sama sekali.",
        ),
        BlockWorkingVoltageSpec(
            id = "wv_camera",
            blockName = "Blok Modul Kamera (Belakang & Depan)",
            category = WorkingVoltageCategory.SINYAL_AUDIO_CAM,
            requiredRails = "DOVDD/IOVDD (1.8V), AVDD (2.8V untuk sensor analog), DVDD (1.05V–1.2V untuk inti digital), dan AFVDD (2.8V motor fokus).",
            enableAndClock = "CAM_MCLK (Clock 24 MHz), CAM_RST (1.8V), & I2C SDA/SCL (1.8V) saat aplikasi kamera dibuka.",
            expectedOutput = "LDO kamera aktif menyuplai 4 rel tegangan, sensor merespons I2C, dan gambar kamera tampil tajam.",
            howToCheck = "Buka aplikasi kamera lalu ukur tegangan AVDD 2.8V, DOVDD 1.8V, DVDD 1.2V, serta jalur I2C pada kapasitor dekat soket kamera.",
            missingSymptom = "Jika salah satu dari AVDD 2.8V, DVDD 1.2V, DOVDD 1.8V, atau I2C hilang -> muncul pesan 'Kamera Error / Gagal Terhubung' atau layar kamera hitam.",
        ),
    )
}
