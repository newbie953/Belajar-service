package com.example.data

import com.example.model.DetailedIcPinoutSpec
import com.example.model.IcPinRole
import com.example.model.IcPinSide
import com.example.model.IcPinSpec

object DetailedIcPinoutCatalog {

    val pinouts: List<DetailedIcPinoutSpec> = listOf(
        // 1. BLOCK CHARGER -> U_CHG & U_OVP
        DetailedIcPinoutSpec(
            blockId = "blk_charger",
            chipDesignator = "U_CHG",
            chipTitle = "Alur Kaki IC Charger Utama (Switching Power-Path)",
            summaryNote = "Kaki sisi kiri menerima VBUS 5V/9V dan kontrol I2C CPU, sedangkan kaki kanan memompa C_BOOT, mengayun Koil L_CHG, dan mengeluarkan VPH_PWR + VBAT.",
            pins = listOf(
                IcPinSpec("VBUS_IN", IcPinSide.LEFT, IcPinRole.POWER_IN, "C105 & Output U_OVP", "DC 5.0V / 9.0V • Dioda ~0.45V", "Kaki masuk utama tegangan adaptor dari jalur OVP."),
                IcPinSpec("PMID", IcPinSide.LEFT, IcPinRole.POWER_IN, "Cap Filter PMID (10µF)", "DC 5.0V / 9.0V • Dioda ~0.46V", "Penampung daya internal tepat setelah MOSFET input charger."),
                IcPinSpec("SDA / SCL", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Resistor Pull-Up 1.8V ➔ CPU", "DC 1.80V • Dioda ~0.45V", "Jalur perintah I2C agar CPU bisa mengatur ampere cas & fast charging."),
                IcPinSpec("CE / INT", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "CPU / PMIC", "0V (Enable) • INT ~1.8V", "Pin pengaktif fungsi charging dan pelapor status charger ke CPU."),
                IcPinSpec("GND / PGND", IcPinSide.LEFT, IcPinRole.GROUND, "Jalur Ground PCB", "0.0Ω ke Ground", "Referensi negatif sekaligus pembuang arus switching daya besar."),
                IcPinSpec("BTST", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Kapasitor C_BOOT (47nF)", "DC ~8.0V–9.0V saat cas", "Kaki pompa muatan agar sakelar internal IC Charger membuka penuh."),
                IcPinSpec("SW", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Koil L_CHG & C_BOOT", "Pulsa 3.8V–4.2V • Dioda ~0.38V", "Kaki keluaran pulsa switching menuju lilitan koil pengisian."),
                IcPinSpec("SYS / VPH_PWR", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_VPH ➔ PMIC, LCD, RF", "DC 3.7V–4.2V • Dioda ~0.38V", "Kaki pembagi daya primer utama menuju seluruh blok mesin HP."),
                IcPinSpec("VREGN", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Cap VREGN (4.7µF)", "DC ~4.8V–5.0V saat cas", "Regulator internal ~5V untuk menyuplai driver gerbang MOSFET charger."),
                IcPinSpec("BAT / VBAT", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "R_SNS (R010) ➔ J_BAT", "DC 3.7V–4.2V • Dioda ~0.42V", "Kaki penyalur arus pengisian ke baterai dan pembacaan volt sel."),
            ),
        ),
        DetailedIcPinoutSpec(
            blockId = "blk_charger",
            chipDesignator = "U_OVP",
            chipTitle = "Alur Kaki IC OVP (Over-Voltage Protection)",
            summaryNote = "IC gerbang pengaman sebelum IC Charger: menerima VBUS dari C102, memeriksa batas tegangan lewat pin OVLO, lalu meloloskan ke C105.",
            pins = listOf(
                IcPinSpec("VIN (A1/A2)", IcPinSide.LEFT, IcPinRole.POWER_IN, "C102 & D101 TVS", "DC 5.0V / 9.0V", "Kaki masukan VBUS dari konektor charger & fuse."),
                IcPinSpec("OVLO", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Resistor Pembagi ke GND", "DC ~0.9V–1.2V (Ambang)", "Sensor batas volt aman; jika melewati ambang OVP langsung memutus."),
                IcPinSpec("EN_N", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Resistor ke GND (0V)", "0.0V (Aktif)", "Pin pengaktif gerbang MOSFET OVP."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Kaki ground IC OVP."),
                IcPinSpec("VOUT (B1/B2)", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C105 ➔ Pin VBUS IC Charger", "DC 5.0V / 9.0V (Sama dgn VIN)", "Kaki keluaran tegangan aman menuju IC Charger Utama."),
                IcPinSpec("ACOK / FLAG", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Status ke IC Charger / PMIC", "1.8V / 0V indikator", "Melaporkan apakah tegangan adaptor dalam batas aman."),
            ),
        ),
        // 2. BLOCK PMIC -> U_PMIC
        DetailedIcPinoutSpec(
            blockId = "blk_pmic",
            chipDesignator = "U_PMIC",
            chipTitle = "Alur Kaki IC PMIC Utama (Power Management)",
            summaryNote = "Kaki masukan menerima VPH_PWR, pemicu tombol Power 0V, Kristal XTAL, dan PS_HOLD; kaki keluaran menyebar ke Koil Buck, LDO, Clock, dan PON_RESET_N.",
            pins = listOf(
                IcPinSpec("VIN / VSYS", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VIN_PMIC (VPH_PWR)", "DC 3.7V–4.2V • Dioda ~0.38V", "Masukan utama daya primer ke blok Buck dan LDO PMIC."),
                IcPinSpec("KYPD_PWR_N", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "R_PWR & Tombol Power", "1.8V/3.8V diam -> 0V ditekan", "Pin pemicu bangun dari tombol power."),
                IcPinSpec("XTAL_IN/OUT", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Kristal 32.768k / 19.2M", "DC ~0.6V–0.9V saat aktif", "Kaki osilator pembangkit detak jam sistem."),
                IcPinSpec("PS_HOLD", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Balik dari CPU (1.8V)", "DC 1.80V saat menyala", "Pin pengunci daya dari CPU agar PMIC tidak mati saat tombol dilepas."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Kaki ground utama PMIC."),
                IcPinSpec("SW_S1..S4", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Deretan Koil Buck L_BUCK", "DC 0.75V–1.15V / 1.1V / 2.0V", "Kaki switching Buck berarus besar untuk CPU, GPU & RAM."),
                IcPinSpec("VREG_VIO", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Cap C_LDO ➔ CPU & I2C", "DC 1.80V • Dioda ~0.35V", "Keluaran LDO 1.8V wajib untuk logika seluruh IC."),
                IcPinSpec("VREG_UFS", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Cap C_LDO ➔ VCC UFS 2.95V", "DC 2.85V–2.95V • Dioda ~0.42V", "Keluaran LDO khusus memori penyimpanan UFS/eMMC."),
                IcPinSpec("PON_RESET_N", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Pin Reset ke CPU/SoC", "DC 1.80V saat sequence siap", "Sinyal pelepas reset agar CPU mulai menjalankan BootROM."),
                IcPinSpec("CLK_OUT", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "CPU, Modem & WCN", "19.2 / 26 MHz & 32K", "Membagi sinyal detak jam keluar ke prosesor dan IC RF/Wi-Fi."),
            ),
        ),
        // 3. BLOCK CPU/SOC -> U_SOC
        DetailedIcPinoutSpec(
            blockId = "blk_cpu",
            chipDesignator = "U_SOC",
            chipTitle = "Alur Kaki IC SoC / CPU & GPU",
            summaryNote = "Kaki masukan CPU menerima tegangan Buck VCORE, VIO 1.8V, Reset & Clock dari PMIC; kaki keluaran mengunci PS_HOLD dan mengirim bus data ke RAM, UFS, Layar & RF.",
            pins = listOf(
                IcPinSpec("VDD_CORE", IcPinSide.LEFT, IcPinRole.POWER_IN, "L_VCORE & C_VCORE", "DC 0.75V–1.15V (15Ω–80Ω)", "Suplai tenaga utama inti prosesor dan grafis GPU."),
                IcPinSpec("VDD_VIO_1P8", IcPinSide.LEFT, IcPinRole.POWER_IN, "LDO PMIC & C_VIO", "DC 1.80V • Dioda ~0.35V", "Suplai tegangan logika pin I/O dan pull-up CPU."),
                IcPinSpec("RESIN_N", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "PON_RESET_N PMIC", "DC 1.80V saat normal", "Masukan reset; harus naik 1.8V agar CPU mulai booting."),
                IcPinSpec("CXO_IN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "XO_CLK dari PMIC", "19.2 / 26 MHz (~0.8V)", "Masukan detak clock utama prosesor."),
                IcPinSpec("VSS / GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Ratusan bola timah GND pembuang arus & panas CPU."),
                IcPinSpec("PS_HOLD", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "R_PS_HOLD ➔ IC PMIC", "DC 1.80V (Terkunci)", "Keluaran kunci daya balik ke PMIC saat boot sukses."),
                IcPinSpec("DDR_CA / DQ", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Bus ⇄ IC RAM LPDDR", "0.6V / 1.1V High-Speed", "Jalur pertukaran instruksi dan data memori kerja RAM."),
                IcPinSpec("UFS_TX / RX", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Bus ⇄ IC UFS/eMMC", "Dioda ~0.45V seragam", "Kaki pembacaan OS Android dan data dari storage."),
                IcPinSpec("MIPI_DSI/CSI", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "FL EMI ➔ LCD & Kamera", "Dioda ~0.40V–0.60V", "Jalur keluaran gambar layar & masukan sensor kamera."),
                IcPinSpec("I2C/I2S/RFFE", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Touch, Charger, Audio, RF", "Pull-Up 1.80V", "Kaki kendali periferal di seluruh papan PCB."),
            ),
        ),
        // 4. BLOCK RAM -> U_RAM
        DetailedIcPinoutSpec(
            blockId = "blk_ram",
            chipDesignator = "U_RAM",
            chipTitle = "Alur Kaki IC RAM LPDDR4X / LPDDR5",
            summaryNote = "Kaki kiri menyuplai 3 rel tegangan bertingkat (VDD1/VDD2/VDDQ) serta resistor kalibrasi ZQ; kaki kanan terhubung langsung ke bus data kecepatan tinggi CPU.",
            pins = listOf(
                IcPinSpec("VDD1", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VDD1 ➔ PMIC LDO", "DC 1.80V • Dioda ~0.35V", "Suplai logika inti dan pompa internal chip RAM."),
                IcPinSpec("VDD2", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VDD2 ➔ PMIC Buck", "DC 1.10V (20Ω–90Ω)", "Suplai utama array sel memori DRAM."),
                IcPinSpec("VDDQ", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VDDQ ➔ PMIC Buck", "DC 0.60V (LPDDR4X/5)", "Suplai driver sinyal I/O kecepatan tinggi ke CPU."),
                IcPinSpec("ZQ0 / ZQ1", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Resistor R_ZQ (240Ω) ke GND", "240Ω presisi (tanpa daya)", "Pin kalibrasi impedansi bus data RAM."),
                IcPinSpec("VSS", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Ground referensi sinyal kecepatan tinggi."),
                IcPinSpec("CK_t / CK_c", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Bus Clock ➔ CPU", "Sinyal diferensial 1.1V/0.6V", "Detak jam sinkronisasi baca-tulis CPU dan RAM."),
                IcPinSpec("CA0..CA5", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Bus Alamat ➔ CPU", "Sinyal kontrol 0.6V–1.1V", "Pin penerima perintah baris & kolom alamat memori."),
                IcPinSpec("DQ0..DQ15", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Bus Data ⇄ CPU", "Data dua arah", "Pin transfer data aktif OS & aplikasi."),
                IcPinSpec("DQS_t / DQS_c", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Data Strobe ⇄ CPU", "Pulsa sinkronisasi DQ", "Penanda waktu tangkap bit data pada jalur DQ."),
                IcPinSpec("RESET_N", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Pin Reset ➔ CPU", "1.1V / 1.8V aktif", "Mereset isi RAM saat HP baru dinyalakan."),
            ),
        ),
        // 5. BLOCK STORAGE UFS/eMMC -> U_UFS
        DetailedIcPinoutSpec(
            blockId = "blk_ufs",
            chipDesignator = "U_UFS",
            chipTitle = "Alur Kaki IC Storage UFS / eMMC",
            summaryNote = "Kaki kiri menerima VCC (2.95V) & VCCQ (1.2V/1.8V) serta REF_CLK; kaki kanan menyambungkan jalur data TX/RX (UFS) atau CMD/CLK/D0 (eMMC) ke CPU.",
            pins = listOf(
                IcPinSpec("VCC", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VCC ➔ PMIC LDO", "DC 2.80V–2.95V • Dioda ~0.42V", "Daya utama untuk menulis & membaca sel NAND Flash."),
                IcPinSpec("VCCQ", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VCCQ ➔ PMIC Buck/LDO", "DC 1.20V (UFS) / 1.8V (eMMC)", "Daya penggerak sinyal data I/O ke prosesor."),
                IcPinSpec("VCCQ2", IcPinSide.LEFT, IcPinRole.POWER_IN, "PMIC LDO 1.8V", "DC 1.80V • Dioda ~0.38V", "Suplai kontroler internal antarmuka UFS."),
                IcPinSpec("REF_CLK", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "R_CLK ➔ CPU / PMIC", "19.2 / 26 MHz", "Referensi clock sinkronisasi transfer data flash."),
                IcPinSpec("VSS", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Referensi ground chip storage."),
                IcPinSpec("RST_N", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "R_RST ➔ CPU", "DC 1.2V / 1.8V", "Sinyal inisialisasi awal penyimpanan saat boot."),
                IcPinSpec("DIN_t / DIN_c", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Jalur TX CPU ➔ UFS", "Dioda ~0.40V–0.60V", "Jalur masuk perintah & data tulis dari CPU ke UFS."),
                IcPinSpec("DOUT_t / DOUT_c", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Jalur RX UFS ➔ CPU", "Dioda ~0.40V–0.60V", "Jalur kirim firmware OS & data dari UFS ke CPU."),
                IcPinSpec("CMD / CLK / D0", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Resistor Seri ➔ CPU (eMMC)", "Dioda ~0.42V–0.58V", "Kaki utama komunikasi paralel pada HP berbasis eMMC."),
            ),
        ),
        // 6. BLOCK LCD & BACKLIGHT -> U_BL & U_BIAS
        DetailedIcPinoutSpec(
            blockId = "blk_display",
            chipDesignator = "U_BL",
            chipTitle = "Alur Kaki IC Driver Backlight LCD",
            summaryNote = "Menaikkan VPH_PWR (4V) lewat kaki SW ke Koil L_BL & Dioda Schottky D_BL hingga menghasilkan 16V–24V (LED_A) dan menerima arus balik LED_K1/K2.",
            pins = listOf(
                IcPinSpec("VIN", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_BL_IN (VPH_PWR)", "DC 3.7V–4.2V • Dioda ~0.38V", "Masukan daya primer 4V untuk rangkaian boost."),
                IcPinSpec("SW", IcPinSide.LEFT, IcPinRole.SIGNAL_OUT, "Koil L_BL & Anoda D_BL", "Pulsa Boost Switching", "Kaki sakelar internal penarik arus koil L_BL."),
                IcPinSpec("EN / PWM", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "CPU / CABC dari LCD", "DC 1.80V saat layar aktif", "Perintah menyalakan lampu dan pengatur tingkat kecerahan."),
                IcPinSpec("GND / PGND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Jalur ground penguras arus sakelar MOSFET boost."),
                IcPinSpec("OVP / VOUT", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Katoda D_BL & C_BL_OUT ➔ LED_A", "DC 16V–24V (LCD Nyala)", "Sensor batas tegangan tinggi agar boost tidak meledak >30V."),
                IcPinSpec("LED_K1", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Pin Katoda 1 Soket J_LCD", "Dioda ~0.45V • DC ~1V–2V", "Kaki balik arus negatif jalur lampu LED layar bagian 1."),
                IcPinSpec("LED_K2", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Pin Katoda 2 Soket J_LCD", "Dioda ~0.45V • DC ~1V–2V", "Kaki balik arus negatif jalur lampu LED layar bagian 2."),
                IcPinSpec("ISET", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "Resistor ISET ke GND", "Referensi arus LED", "Menentukan batas arus maksimum (mA) lampu backlight."),
            ),
        ),
        DetailedIcPinoutSpec(
            blockId = "blk_display",
            chipDesignator = "U_BIAS",
            chipTitle = "Alur Kaki IC Display Bias (±5.5V LCD)",
            summaryNote = "Menghasilkan tegangan polaritas positif (+5.5V) dan negatif (-5.5V) untuk menyalakan piksel warna panel IPS LCD.",
            pins = listOf(
                IcPinSpec("VIN", IcPinSide.LEFT, IcPinRole.POWER_IN, "VPH_PWR (3.7–4.2V)", "DC 3.7V–4.2V", "Suplai daya primer IC Bias."),
                IcPinSpec("ENP / ENN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "CPU Display Enable", "DC 1.80V saat layar aktif", "Sinyal pengaktif keluaran VSP (+) dan VSN (-)."),
                IcPinSpec("SW / C_FLY", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Koil Boost & Cap Charge Pump", "Switching ~5.5V", "Kaki bantu pembangkit tegangan plus & minus."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Referensi tengah 0V antara +5.5V dan -5.5V."),
                IcPinSpec("VSP (OUTP)", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Cap Output ➔ Soket J_LCD", "DC +5.0V s/d +6.0V", "Tegangan bias positif untuk driver kaca panel LCD."),
                IcPinSpec("VSN (OUTN)", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Cap Output ➔ Soket J_LCD", "DC -5.0V s/d -6.0V", "Tegangan bias negatif untuk driver kaca panel LCD."),
            ),
        ),
        // 7. BLOCK TOUCHSCREEN -> U_TOUCH
        DetailedIcPinoutSpec(
            blockId = "blk_touch",
            chipDesignator = "U_TOUCH",
            chipTitle = "Alur Kaki IC Kontroler Touchscreen",
            summaryNote = "Menerima 1.8V & 2.8V serta Reset dari CPU/PMIC, lalu memindai matriks kaca sentuh (TX/RX) dan mengirim koordinat jari lewat I2C & INT ke CPU.",
            pins = listOf(
                IcPinSpec("VDD_1P8", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_VIO ➔ PMIC LDO", "DC 1.80V • Dioda ~0.42V", "Tegangan logika digital kontroler sentuh."),
                IcPinSpec("AVDD_2P8", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_AVDD ➔ PMIC LDO", "DC 2.8V–3.3V • Dioda ~0.45V", "Tegangan penggerak sensor kapasitif kaca sentuh."),
                IcPinSpec("TP_RST", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "R_RST ➔ GPIO CPU", "DC 1.80V saat layar nyala", "Pin bangun/reset kontroler saat layar dinyalakan."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB / Layar", "0.0Ω ke Ground", "Referensi ground sensor kapasitif."),
                IcPinSpec("I2C_SDA", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "R_SDA (2.2kΩ) ➔ CPU", "DC 1.80V • Dioda ~0.45V", "Kaki kirim/terima data koordinat sentuh ke CPU."),
                IcPinSpec("I2C_SCL", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "R_SCL (2.2kΩ) ➔ CPU", "DC 1.80V • Dioda ~0.45V", "Kaki clock sinkronisasi bus I2C dari CPU."),
                IcPinSpec("TP_INT", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "R_INT ➔ GPIO CPU", "Dioda ~0.45V • Berdenyut", "Sinyal interupsi ke CPU begitu jari menyentuh kaca."),
                IcPinSpec("TX / RX MAT", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Jalur Kaca Sensor Sentuh", "Kapasitansi jari", "Kisi pemancar & penerima perubahan muatan sentuhan."),
            ),
        ),
        // 8. BLOCK KAMERA -> U_CAM_LDO
        DetailedIcPinoutSpec(
            blockId = "blk_camera",
            chipDesignator = "U_CAM_LDO",
            chipTitle = "Alur Kaki IC LDO Kamera 4-Channel",
            summaryNote = "Menerima VPH_PWR & perintah I2C/EN dari CPU saat kamera dibuka, lalu mengeluarkan 4 tegangan terpisah (AVDD, AFVDD, DOVDD, DVDD) ke soket kamera J_CAM.",
            pins = listOf(
                IcPinSpec("VIN1 (VPH)", IcPinSide.LEFT, IcPinRole.POWER_IN, "VPH_PWR (3.7–4.2V)", "DC 3.7V–4.2V", "Masukan daya untuk rel 2.8V (AVDD & AFVDD)."),
                IcPinSpec("VIN2 (1.8/2V)", IcPinSide.LEFT, IcPinRole.POWER_IN, "PMIC Buck S-Reg", "DC 1.35V–2.0V", "Masukan efisien untuk rel 1.2V (DVDD) & 1.8V (DOVDD)."),
                IcPinSpec("EN / I2C", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "GPIO & I2C CPU", "DC 1.80V saat buka kamera", "Perintah CPU mengaktifkan channel LDO yang dibutuhkan."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Referensi ground agar output kamera bebas noise."),
                IcPinSpec("OUT_AVDD", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_AVDD ➔ Soket J_CAM", "DC 2.80V (Kamera aktif)", "Suplai rangkaian analog piksel sensor gambar."),
                IcPinSpec("OUT_AFVDD", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_AFVDD ➔ Soket J_CAM", "DC 2.80V (Kamera aktif)", "Suplai penggerak motor fokus lensa (VCM)."),
                IcPinSpec("OUT_DOVDD", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_DOVDD ➔ Soket J_CAM", "DC 1.80V (Kamera aktif)", "Suplai logika digital I/O & I2C sensor kamera."),
                IcPinSpec("OUT_DVDD", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_DVDD ➔ Soket J_CAM", "DC 1.05V–1.20V (Kamera aktif)", "Suplai inti prosesor pengolah gambar di modul kamera."),
            ),
        ),
        // 9. BLOCK SIGNAL RF -> U_WTR & U_PA
        DetailedIcPinoutSpec(
            blockId = "blk_rf",
            chipDesignator = "U_WTR",
            chipTitle = "Alur Kaki IC Transceiver RF (WTR / SDR)",
            summaryNote = "Kaki kiri menerima VREG_RF 1.0V/1.8V, Clock, dan sinyal baseband Modem; kaki kanan mengirim sinyal pancar TX (via C_AC ke PA) & menerima sinyal masuk RX dari ASM.",
            pins = listOf(
                IcPinSpec("VREG_RF1", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_RF ➔ PMIC 1.0V", "DC 1.0V–1.2V • Dioda ~0.35V", "Daya inti osilator PLL dan mixer frekuensi tinggi."),
                IcPinSpec("VREG_RF2", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_RF ➔ PMIC 1.8V", "DC 1.80V • Dioda ~0.38V", "Daya antarmuka I/O dan logika RFFE."),
                IcPinSpec("XO_CLK", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Clock 19.2 / 26 MHz", "DC ~0.8V rata-rata", "Referensi frekuensi agar kanal 4G/5G tidak meleset."),
                IcPinSpec("BB_IQ / RFFE", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Modem CPU", "Sinyal I/Q & RFFE 1.8V", "Komunikasi digital suara/data dari dan ke Modem CPU."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Perisai ground pencegah interferensi RF."),
                IcPinSpec("TX_LB/MB/HB", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "C_AC (Seri) ➔ Input U_PA", "Gelombang RF Pancar", "Keluaran sinyal radio Low/Mid/High Band menuju RF PA."),
                IcPinSpec("PRX_IN", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Filter SAW ➔ Switch ASM", "Gelombang RF Terima", "Kaki penerima sinyal utama BTS dari antena."),
                IcPinSpec("DRX_IN", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Antena Diversity", "Gelombang RF Terima 2", "Kaki penerima sekunder (MIMO) untuk stabilitas 4G."),
            ),
        ),
        DetailedIcPinoutSpec(
            blockId = "blk_rf",
            chipDesignator = "U_PA",
            chipTitle = "Alur Kaki IC RF Power Amplifier (PA)",
            summaryNote = "Menguatkan sinyal lemah dari C_AC menggunakan tenaga besar VPH_PWR & VPA_APT (L_VPA), lalu mendorongnya keluar melewati Filter SAW ke Switch Antena.",
            pins = listOf(
                IcPinSpec("VPH_PWR", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_PA ➔ Jalur Primer", "DC 3.7V–4.2V • Dioda ~0.38V", "Suplai utama berarus besar penguat pancar sinyal."),
                IcPinSpec("VPA_APT", IcPinSide.LEFT, IcPinRole.POWER_IN, "Koil L_VPA ➔ PMIC/APT", "DC 0.8V–4.2V adaptif", "Suplai dinamis penghemat baterai sesuai jarak BTS."),
                IcPinSpec("RF_IN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "C_AC ➔ U_WTR", "Sinyal RF dari Transceiver", "Masukan sinyal radio yang akan diperkuat."),
                IcPinSpec("RFFE_DATA/CLK", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "Modem CPU (1.8V)", "DC 1.80V saat aktif", "Perintah pemilih pita frekuensi (Band 1/3/8/40)."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Thermal Pad Ground", "0.0Ω ke Ground", "Pembuang panas dan arus RF daya besar."),
                IcPinSpec("TX_OUT_LB/MB", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Filter SAW ➔ ASM ➔ Antena", "Sinyal Pancar Kuat", "Keluaran sinyal terkuat menuju antena BTS."),
                IcPinSpec("CPL_OUT", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Coupler Feedback ➔ WTR", "Sensor daya pancar", "Melaporkan kekuatan sinyal keluar agar tidak over-power."),
            ),
        ),
        // 10. BLOCK WI-FI & BLUETOOTH -> U_WCN
        DetailedIcPinoutSpec(
            blockId = "blk_wifi_bt",
            chipDesignator = "U_WCN",
            chipTitle = "Alur Kaki IC Wi-Fi, Bluetooth & GPS (WCN)",
            summaryNote = "Kaki kiri menerima 3 rel tegangan PMIC (1.3V/1.8V/3.3V), clock & WCN_EN; kaki kanan berkomunikasi dengan CPU (SDIO/UART) dan memancarkan RF 2.4/5 GHz ke Balun.",
            pins = listOf(
                IcPinSpec("VDD_1P3", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_WCN ➔ PMIC Buck/LDO", "DC 1.1V–1.3V • Dioda ~0.34V", "Suplai inti pemroses sinyal nirkabel WCN."),
                IcPinSpec("VIO_1P8", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_WCN ➔ PMIC LDO 1.8V", "DC 1.80V • Dioda ~0.40V", "Suplai logika digital SDIO/UART & WCN_EN."),
                IcPinSpec("VDD_PA_3P3", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_WCN ➔ PMIC LDO 3.3V", "DC 3.30V • Dioda ~0.45V", "Suplai penguat pemancar RF Wi-Fi 2.4/5 GHz."),
                IcPinSpec("XO_CLK / EN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "XTAL_WCN & CPU WCN_EN", "CLK ~0.8V • EN 1.80V", "Detak sinkronisasi kanal Wi-Fi dan pemicu ON."),
                IcPinSpec("GND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Ground pelindung sinyal 2.4/5 GHz."),
                IcPinSpec("SDIO / PCIe", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Bus Wi-Fi ⇄ CPU", "Dioda ~0.45V seragam", "Kaki transfer paket data internet Wi-Fi ke CPU."),
                IcPinSpec("BT_UART", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Bus Bluetooth ⇄ CPU", "Dioda ~0.45V", "Jalur data audio/perangkat Bluetooth dengan CPU."),
                IcPinSpec("WL_RF_2G/5G", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "L_BAL ➔ C_MATCH ➔ Filter", "Gelombang 2.4 & 5 GHz", "Keluaran sinyal RF Wi-Fi/BT menuju balun & antena."),
                IcPinSpec("GPS_RF_IN", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Filter SAW GPS ➔ Antena", "Sinyal satelit L1/L5", "Kaki penerima sinyal navigasi GPS."),
            ),
        ),
        // 11. BLOCK AUDIO -> U_AUD
        DetailedIcPinoutSpec(
            blockId = "blk_audio",
            chipDesignator = "U_AUD",
            chipTitle = "Alur Kaki IC Audio Smart PA",
            summaryNote = "Kaki kiri menerima VPH_PWR, VIO 1.8V, data suara digital I2S & I2C; kaki kanan menggunakan Koil L_AUD & C_FLY untuk memperkuat sinyal keluar ke SPK_P & SPK_N.",
            pins = listOf(
                IcPinSpec("VPWR / VBAT", IcPinSide.LEFT, IcPinRole.POWER_IN, "C_AUD_IN (VPH_PWR)", "DC 3.7V–4.2V • Dioda ~0.38V", "Sumber tenaga utama penguat daya suara speaker."),
                IcPinSpec("VIO_1P8", IcPinSide.LEFT, IcPinRole.POWER_IN, "PMIC LDO 1.8V", "DC 1.80V • Dioda ~0.40V", "Suplai logika digital I2S dan register kontrol I2C."),
                IcPinSpec("I2S_BCLK/DIN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "CPU Audio Codec", "Pulsa I2S 1.8V saat play", "Masukan aliran data audio digital dari prosesor."),
                IcPinSpec("I2C / PA_EN", IcPinSide.LEFT, IcPinRole.CONTROL_CLK, "CPU GPIO & I2C", "DC 1.80V", "Perintah menghidupkan PA dan mengatur volume DSP."),
                IcPinSpec("GND / PGND", IcPinSide.LEFT, IcPinRole.GROUND, "Ground PCB", "0.0Ω ke Ground", "Referensi ground dan pembuang arus audio besar."),
                IcPinSpec("SW_BOOST", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "Koil L_AUD (1–2.2µH)", "Boost internal ~7V–9V", "Kaki switching penaik tegangan suara agar lantang."),
                IcPinSpec("CP1 / CP2", IcPinSide.RIGHT, IcPinRole.CONTROL_CLK, "C_FLY (2.2µF)", "Muatan antar kaki CP", "Kaki pompa muatan Class-H/D (tidak ke Ground)."),
                IcPinSpec("OUT_P (SPK_P)", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "FB_SPK_P ➔ Speaker (+)", "Dioda ~0.40V–0.60V", "Keluaran sinyal audio polaritas positif ke speaker."),
                IcPinSpec("OUT_N (SPK_N)", IcPinSide.RIGHT, IcPinRole.SIGNAL_OUT, "FB_SPK_N ➔ Speaker (-)", "Dioda ~0.40V–0.60V", "Keluaran sinyal audio polaritas negatif ke speaker."),
            ),
        ),
    )

    fun findByBlockId(blockId: String): List<DetailedIcPinoutSpec> =
        pinouts.filter { it.blockId == blockId }
}
