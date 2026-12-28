package com.eralp.base.service;

import com.eralp.base.domain.Hasta;
import com.eralp.base.domain.Personel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static com.eralp.base.service.HastaPersonelService.Sonuc.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("demo")
@Import(HastaPersonelService.class)
class AtamaTest {
    @Autowired
    HastaPersonelService service;

    @Test
    void ayniHastaIkinciPersoneleAtanamaz() {
        assertThat(service.ata("H1", "P2")).isEqualTo(ZATEN_ATANMIS);
        assertThat(service.personeller("H1")).extracting(Personel::getId).containsExactly("P1");
    }

    @Test
    void eksikKayitlaAtamaYapilamaz() {
        assertThat(service.ata("H2", "yok")).isEqualTo(KAYIT_BULUNAMADI);
        assertThat(service.ata("yok", "P1")).isEqualTo(KAYIT_BULUNAMADI);
        assertThat(service.personeller("H2")).isEmpty();
    }

    @Test
    void silinenAtamaBaskaPersoneleAktarilabilir() {
        assertThat(service.kaldir("P2", "H1")).isZero();
        assertThat(service.kaldir("P1", "H1")).isOne();
        assertThat(service.ata("H1", "P2")).isEqualTo(ATANDI);
        assertThat(service.hastalar("P2")).extracting(Hasta::getId).containsExactly("H1");
    }

    @Test
    void topluKaldirmaSadeceSecilenPersoneliEtkiler() {
        assertThat(service.ata("H2", "P1")).isEqualTo(ATANDI);
        assertThat(service.ata("H3", "P2")).isEqualTo(ATANDI);
        assertThat(service.tumunuKaldir("P1")).isEqualTo(2);
        assertThat(service.hastalar("P1")).isEmpty();
        assertThat(service.hastalar("P2")).extracting(Hasta::getId).containsExactly("H3");
    }
}
