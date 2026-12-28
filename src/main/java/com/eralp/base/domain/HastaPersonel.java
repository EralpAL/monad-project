package com.eralp.base.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "HASTAPERSONELERALP")
@Getter
@Setter
public class HastaPersonel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hasta_personel_seq")
    @SequenceGenerator(name = "hasta_personel_seq", sequenceName = "HASTAPERSONELERALP_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "HASTA_ID", unique = true, nullable = false)
    private String hastaId;

    @Column(name = "PERSONEL_ID", nullable = false)
    private String personelId;
}
