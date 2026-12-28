package com.eralp.base.repository;

import com.eralp.base.domain.HastaPersonel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HastaPersonelRepository extends JpaRepository<HastaPersonel, Long> {
    boolean existsByHastaId(String hastaId);

    long deleteByPersonelIdAndHastaId(String personelId, String hastaId);
    long deleteByPersonelId(String personelId);
}
