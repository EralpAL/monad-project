package com.eralp.base.repository;

import java.util.List;

import com.eralp.base.domain.Personel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface PersonelRepository extends JpaRepository<Personel, String> {

    @Query("select p from Personel p, HastaPersonel a where a.personelId = p.id and a.hastaId = ?1")
    List<Personel> personeller(String hastaId);
}
