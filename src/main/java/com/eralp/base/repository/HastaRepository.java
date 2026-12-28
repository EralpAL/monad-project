package com.eralp.base.repository;

import java.util.List;

import com.eralp.base.domain.Hasta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface HastaRepository extends JpaRepository<Hasta, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Hasta h where h.id = ?1")
    Optional<Hasta> lockById(String id);

    @Query("select h from Hasta h, HastaPersonel a where a.hastaId = h.id and a.personelId = ?1 order by h.soyad, h.ad")
    List<Hasta> hastalar(String personelId);
}
