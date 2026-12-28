package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.Hasta;
import com.eralp.base.domain.HastaPersonel;
import com.eralp.base.domain.Personel;
import com.eralp.base.repository.HastaPersonelRepository;
import com.eralp.base.repository.HastaRepository;
import com.eralp.base.repository.PersonelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HastaPersonelService {
    private final HastaPersonelRepository atamalar;
    private final HastaRepository hastalar;
    private final PersonelRepository personeller;

    public enum Sonuc { ATANDI, ZATEN_ATANMIS, KAYIT_BULUNAMADI }

    @Transactional
    public Sonuc ata(String hastaId, String personelId) {
        // Aynı hasta için eşzamanlı atamaları tek işlem sırasına al.
        if (hastalar.lockById(hastaId).isEmpty() || !personeller.existsById(personelId)) {
            return Sonuc.KAYIT_BULUNAMADI;
        }
        if (atamalar.existsByHastaId(hastaId)) {
            return Sonuc.ZATEN_ATANMIS;
        }
        var atama = new HastaPersonel();
        atama.setHastaId(hastaId);
        atama.setPersonelId(personelId);
        atamalar.save(atama);
        return Sonuc.ATANDI;
    }

    @Transactional(readOnly = true)
    public List<Hasta> hastalar(String personelId) {
        return hastalar.hastalar(personelId);
    }

    @Transactional(readOnly = true)
    public List<Personel> personeller(String hastaId) {
        return personeller.personeller(hastaId);
    }

    @Transactional
    public long kaldir(String personelId, String hastaId) {
        return atamalar.deleteByPersonelIdAndHastaId(personelId, hastaId);
    }

    @Transactional
    public long tumunuKaldir(String personelId) {
        return atamalar.deleteByPersonelId(personelId);
    }
}
