package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.Patient;
import com.eralp.base.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository repository;

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return repository.findAll(Sort.by("lastName", "firstName"));
    }

    @Transactional
    public void save(Patient person) {
        repository.save(person);
    }
}
