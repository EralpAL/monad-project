package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.StaffMember;
import com.eralp.base.repository.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffMemberService {
    private final StaffMemberRepository repository;

    @Transactional(readOnly = true)
    public List<StaffMember> findAll() {
        return repository.findAll(Sort.by("lastName", "firstName"));
    }

    @Transactional
    public void save(StaffMember person) {
        repository.save(person);
    }
}
