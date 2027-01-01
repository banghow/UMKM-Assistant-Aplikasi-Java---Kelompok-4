package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.enums.JenisInsight;

/**
 * Kontrak strategi (Strategy Pattern) untuk aturan rule-based UMKM Assistant.
 * Aturan baru dapat ditambahkan dengan mengimplementasikan interface ini tanpa mengubah UmkmAssistant.
 */
public interface AturanInsight {

    boolean cek(HasilAnalisis h);

    String buatPesan(HasilAnalisis h);

    String buatRekomendasi(HasilAnalisis h);

    JenisInsight getJenis();

    boolean isPeringatan();
}
