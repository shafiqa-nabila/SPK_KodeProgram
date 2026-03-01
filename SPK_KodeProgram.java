import java.text.DecimalFormat;
import java.util.Arrays;

public class SPK_Laptop {
    
    static DecimalFormat df = new DecimalFormat("#.####");
    
    // Kelas untuk menyimpan hasil perhitungan
    static class Hasil {
        String alternatif;
        double skorWSM;
        double skorWPM;
        int rankingWSM;
        int rankingWPM;
        
        Hasil(String alternatif, double skorWSM, double skorWPM) {
            this.alternatif = alternatif;
            this.skorWSM = skorWSM;
            this.skorWPM = skorWPM;
        }
    }
    
    public static void main(String[] args) {
        System.out.println("=== SISTEM PENDUKUNG KEPUTUSAN PEMILIHAN LAPTOP ===");
        System.out.println("Metode: Weighted Sum Model (WSM) dan Weighted Product Model (WPM)\n");
        
        // Data awal
        double[][] dataAwal = {
            {10, 8, 512, 9000, 4500, 8, 1.8, 2},  // A1 - Asus
            {12, 16, 512, 12000, 6000, 7, 2.0, 3}, // A2 - Acer
            {9, 8, 256, 8500, 4000, 9, 1.7, 2},    // A3 - Lenovo
            {14, 16, 1024, 15000, 8000, 6, 2.2, 3}, // A4 - HP
            {11, 16, 512, 11000, 5500, 8, 1.9, 2}   // A5 - Dell
        };
        
        // Data setelah perubahan
        double[][] dataBaru = {
            {10, 8, 1024, 9000, 4500, 8, 1.8, 2},  // A1 - Asus (C3=1024)
            {32, 16, 512, 12000, 6000, 7, 2.0, 3}, // A2 - Acer (C1=32)
            {9, 8, 256, 8500, 4000, 9, 1.7, 2},    // A3 - Lenovo
            {14, 16, 1024, 15000, 8000, 6, 2.2, 3}, // A4 - HP
            {11, 16, 512, 11000, 5500, 8, 1.9, 2}   // A5 - Dell
        };
        
        // Bobot kriteria
        double[] bobot = {0.15, 0.15, 0.10, 0.15, 0.15, 0.10, 0.10, 0.10};
        
        // Index kriteria cost (C1=Harga, C7=Berat)
        int[] costIndex = {0, 6};
        
        // Nama alternatif
        String[] namaAlt = {"A1 (Asus)", "A2 (Acer)", "A3 (Lenovo)", "A4 (HP)", "A5 (Dell)"};
        
        // Hitung untuk data awal
        System.out.println("=== PERHITUNGAN DATA AWAL ===");
        hitungDanTampilkan(dataAwal, bobot, costIndex, namaAlt, "AWAL");
        
        // Hitung untuk data setelah perubahan
        System.out.println("\n=== PERHITUNGAN DATA SETELAH PERUBAHAN ===");
        System.out.println("Perubahan:");
        System.out.println("- A1: C3 (Storage) = 1024 GB (naik)");
        System.out.println("- A2: C1 (Harga) = 32 Juta (naik)\n");
        hitungDanTampilkan(dataBaru, bobot, costIndex, namaAlt, "BARU");
        
        // Analisis perubahan untuk A1 dan A2
        System.out.println("\n=== ANALISIS PERUBAHAN A1 DAN A2 ===");
        analisisPerubahan(dataAwal, dataBaru, bobot, costIndex, namaAlt);
    }
    
    public static void hitungDanTampilkan(double[][] data, double[] bobot, int[] costIndex, 
                                          String[] namaAlt, String keterangan) {
        
        int nAlternatif = data.length;
        int nKriteria = data[0].length;
        
        // Hitung nilai max dan min untuk normalisasi
        double[] max = new double[nKriteria];
        double[] min = new double[nKriteria];
        
        for (int j = 0; j < nKriteria; j++) {
            max[j] = data[0][j];
            min[j] = data[0][j];
            for (int i = 1; i < nAlternatif; i++) {
                if (data[i][j] > max[j]) max[j] = data[i][j];
                if (data[i][j] < min[j]) min[j] = data[i][j];
            }
        }
        
        // Tampilkan data
        System.out.println("Matriks Keputusan (" + keterangan + "):");
        System.out.println("Alt\tC1\tC2\tC3\tC4\tC5\tC6\tC7\tC8");
        for (int i = 0; i < nAlternatif; i++) {
            System.out.print(namaAlt[i] + "\t");
            for (int j = 0; j < nKriteria; j++) {
                System.out.print(data[i][j] + "\t");
            }
            System.out.println();
        }
        
        // Normalisasi untuk WSM
        double[][] normalWSM = new double[nAlternatif][nKriteria];
        for (int i = 0; i < nAlternatif; i++) {
            for (int j = 0; j < nKriteria; j++) {
                if (isCost(j, costIndex)) {
                    // Cost attribute: min / nilai
                    normalWSM[i][j] = min[j] / data[i][j];
                } else {
                    // Benefit attribute: nilai / max
                    normalWSM[i][j] = data[i][j] / max[j];
                }
            }
        }
        
        // Hitung skor WSM
        double[] skorWSM = new double[nAlternatif];
        for (int i = 0; i < nAlternatif; i++) {
            skorWSM[i] = 0;
            for (int j = 0; j < nKriteria; j++) {
                skorWSM[i] += normalWSM[i][j] * bobot[j];
            }
        }
        
        // Hitung skor WPM
        double[] skorWPM = new double[nAlternatif];
        for (int i = 0; i < nAlternatif; i++) {
            skorWPM[i] = 1.0;
            for (int j = 0; j < nKriteria; j++) {
                if (isCost(j, costIndex)) {
                    // Cost: nilai ^ (-bobot)
                    skorWPM[i] *= Math.pow(data[i][j], -bobot[j]);
                } else {
                    // Benefit: nilai ^ bobot
                    skorWPM[i] *= Math.pow(data[i][j], bobot[j]);
                }
            }
        }
        
        // Buat array hasil
        Hasil[] hasil = new Hasil[nAlternatif];
        for (int i = 0; i < nAlternatif; i++) {
            hasil[i] = new Hasil(namaAlt[i], skorWSM[i], skorWPM[i]);
        }
        
        // Ranking WSM
        Arrays.sort(hasil, (a, b) -> Double.compare(b.skorWSM, a.skorWSM));
        for (int i = 0; i < nAlternatif; i++) {
            hasil[i].rankingWSM = i + 1;
        }
        
        // Ranking WPM
        Arrays.sort(hasil, (a, b) -> Double.compare(b.skorWPM, a.skorWPM));
        for (int i = 0; i < nAlternatif; i++) {
            hasil[i].rankingWPM = i + 1;
        }
        
        // Urutkan kembali berdasarkan nama untuk tampilan
        Arrays.sort(hasil, (a, b) -> a.alternatif.compareTo(b.alternatif));
        
        // Tampilkan hasil
        System.out.println("\nHasil Perhitungan WSM dan WPM (" + keterangan + "):");
        System.out.println("--------------------------------------------------------");
        System.out.println("Alternatif\tSkor WSM\tRank\tSkor WPM\tRank");
        System.out.println("--------------------------------------------------------");
        
        double maxWSM = -1, maxWPM = -1;
        String terbaikWSM = "", terbaikWPM = "";
        
        for (Hasil h : hasil) {
            System.out.println(h.alternatif + "\t" + df.format(h.skorWSM) + "\t\t" + 
                               h.rankingWSM + "\t" + df.format(h.skorWPM) + "\t\t" + h.rankingWPM);
            
            if (h.skorWSM > maxWSM) {
                maxWSM = h.skorWSM;
                terbaikWSM = h.alternatif;
            }
            if (h.skorWPM > maxWPM) {
                maxWPM = h.skorWPM;
                terbaikWPM = h.alternatif;
            }
        }
        
        System.out.println("--------------------------------------------------------");
        System.out.println("Alternatif Terbaik WSM: " + terbaikWSM + " (Skor: " + df.format(maxWSM) + ")");
        System.out.println("Alternatif Terbaik WPM: " + terbaikWPM + " (Skor: " + df.format(maxWPM) + ")");
    }
    
    public static boolean isCost(int indexKriteria, int[] costIndex) {
        for (int idx : costIndex) {
            if (idx == indexKriteria) return true;
        }
        return false;
    }
    
    public static void analisisPerubahan(double[][] dataAwal, double[][] dataBaru, 
                                          double[] bobot, int[] costIndex, String[] namaAlt) {
        
        int nKriteria = dataAwal[0].length;
        
        // Hitung max/min untuk normalisasi data awal
        double[] maxAwal = new double[nKriteria];
        double[] minAwal = new double[nKriteria];
        
        for (int j = 0; j < nKriteria; j++) {
            maxAwal[j] = dataAwal[0][j];
            minAwal[j] = dataAwal[0][j];
            for (int i = 1; i < dataAwal.length; i++) {
                if (dataAwal[i][j] > maxAwal[j]) maxAwal[j] = dataAwal[i][j];
                if (dataAwal[i][j] < minAwal[j]) minAwal[j] = dataAwal[i][j];
            }
        }
        
        // Hitung max/min untuk data baru
        double[] maxBaru = new double[nKriteria];
        double[] minBaru = new double[nKriteria];
        
        for (int j = 0; j < nKriteria; j++) {
            maxBaru[j] = dataBaru[0][j];
            minBaru[j] = dataBaru[0][j];
            for (int i = 1; i < dataBaru.length; i++) {
                if (dataBaru[i][j] > maxBaru[j]) maxBaru[j] = dataBaru[i][j];
                if (dataBaru[i][j] < minBaru[j]) minBaru[j] = dataBaru[i][j];
            }
        }
        
        // Hitung skor A1 dan A2 untuk data awal
        double skorWSM_A1_awal = 0;
        double skorWSM_A2_awal = 0;
        double skorWPM_A1_awal = 1.0;
        double skorWPM_A2_awal = 1.0;
        
        for (int j = 0; j < nKriteria; j++) {
            // Normalisasi WSM A1 awal
            if (isCost(j, costIndex)) {
                skorWSM_A1_awal += (minAwal[j] / dataAwal[0][j]) * bobot[j];
            } else {
                skorWSM_A1_awal += (dataAwal[0][j] / maxAwal[j]) * bobot[j];
            }
            
            // Normalisasi WSM A2 awal
            if (isCost(j, costIndex)) {
                skorWSM_A2_awal += (minAwal[j] / dataAwal[1][j]) * bobot[j];
            } else {
                skorWSM_A2_awal += (dataAwal[1][j] / maxAwal[j]) * bobot[j];
            }
            
            // WPM A1 awal
            if (isCost(j, costIndex)) {
                skorWPM_A1_awal *= Math.pow(dataAwal[0][j], -bobot[j]);
            } else {
                skorWPM_A1_awal *= Math.pow(dataAwal[0][j], bobot[j]);
            }
            
            // WPM A2 awal
            if (isCost(j, costIndex)) {
                skorWPM_A2_awal *= Math.pow(dataAwal[1][j], -bobot[j]);
            } else {
                skorWPM_A2_awal *= Math.pow(dataAwal[1][j], bobot[j]);
            }
        }
        
        // Hitung skor A1 dan A2 untuk data baru
        double skorWSM_A1_baru = 0;
        double skorWSM_A2_baru = 0;
        double skorWPM_A1_baru = 1.0;
        double skorWPM_A2_baru = 1.0;
        
        for (int j = 0; j < nKriteria; j++) {
            // Normalisasi WSM A1 baru
            if (isCost(j, costIndex)) {
                skorWSM_A1_baru += (minBaru[j] / dataBaru[0][j]) * bobot[j];
            } else {
                skorWSM_A1_baru += (dataBaru[0][j] / maxBaru[j]) * bobot[j];
            }
            
            // Normalisasi WSM A2 baru
            if (isCost(j, costIndex)) {
                skorWSM_A2_baru += (minBaru[j] / dataBaru[1][j]) * bobot[j];
            } else {
                skorWSM_A2_baru += (dataBaru[1][j] / maxBaru[j]) * bobot[j];
            }
            
            // WPM A1 baru
            if (isCost(j, costIndex)) {
                skorWPM_A1_baru *= Math.pow(dataBaru[0][j], -bobot[j]);
            } else {
                skorWPM_A1_baru *= Math.pow(dataBaru[0][j], bobot[j]);
            }
            
            // WPM A2 baru
            if (isCost(j, costIndex)) {
                skorWPM_A2_baru *= Math.pow(dataBaru[1][j], -bobot[j]);
            } else {
                skorWPM_A2_baru *= Math.pow(dataBaru[1][j], bobot[j]);
            }
        }
        
        // Tampilkan analisis
        System.out.println("--------------------------------------------------------");
        System.out.println("Perbandingan Skor A1 dan A2:");
        System.out.println("--------------------------------------------------------");
        System.out.println("Alternatif\tMetode\tSkor Awal\tSkor Baru\tPerubahan");
        System.out.println("--------------------------------------------------------");
        System.out.println("A1 (Asus)\tWSM\t" + df.format(skorWSM_A1_awal) + "\t\t" + 
                           df.format(skorWSM_A1_baru) + "\t\t↑ " + 
                           df.format(skorWSM_A1_baru - skorWSM_A1_awal));
        System.out.println("\t\tWPM\t" + df.format(skorWPM_A1_awal) + "\t\t" + 
                           df.format(skorWPM_A1_baru) + "\t\t↑ " + 
                           df.format(skorWPM_A1_baru - skorWPM_A1_awal));
        System.out.println("A2 (Acer)\tWSM\t" + df.format(skorWSM_A2_awal) + "\t\t" + 
                           df.format(skorWSM_A2_baru) + "\t\t↓ " + 
                           df.format(skorWSM_A2_awal - skorWSM_A2_baru));
        System.out.println("\t\tWPM\t" + df.format(skorWPM_A2_awal) + "\t\t" + 
                           df.format(skorWPM_A2_baru) + "\t\t↓ " + 
                           df.format(skorWPM_A2_awal - skorWPM_A2_baru));
        System.out.println("--------------------------------------------------------");
        
        System.out.println("\nAnalisis:");
        System.out.println("1. Pengaruh perubahan nilai kriteria:");
        System.out.println("   - A1 (storage naik 512 → 1024 GB/BENEFIT): skor NAIK");
        System.out.println("   - A2 (harga naik 12 → 32 juta/COST): skor TURUN");
        System.out.println("   - Perubahan nilai pada satu kriteria dapat mengubah peringkat");
        System.out.println("   - Cost attribute lebih sensitif karena pembagi dalam normalisasi");
        
        System.out.println("\n2. Perbedaan Benefit dan Cost Attribute:");
        System.out.println("   - BENEFIT: nilai besar = baik (contoh: storage A1 naik → skor naik)");
        System.out.println("   - COST: nilai kecil = baik (contoh: harga A2 naik → skor turun)");
        System.out.println("   - Dalam normalisasi WSM:");
        System.out.println("     * Benefit: nilai / max");
        System.out.println("     * Cost: min / nilai");
        System.out.println("   - Dalam WPM:");
        System.out.println("     * Benefit: nilai ^ bobot");
        System.out.println("     * Cost: nilai ^ (-bobot)");
    }
}