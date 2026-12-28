package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.Personel;
import com.eralp.base.repository.PersonelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PersonelService {
    private final PersonelRepository repository;

    @Transactional(readOnly = true)
    public List<Personel> findAll() {
        return repository.findAll(Sort.by("soyad", "ad"));
    }

    @Transactional
    public void save(Personel kisi) {
        repository.save(kisi);
    }
}
