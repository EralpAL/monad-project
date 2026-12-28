package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.Hasta;
import com.eralp.base.repository.HastaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HastaService {
    private final HastaRepository repository;

    @Transactional(readOnly = true)
    public List<Hasta> findAll() {
        return repository.findAll(Sort.by("soyad", "ad"));
    }

    @Transactional
    public void save(Hasta kisi) {
        repository.save(kisi);
    }
}
