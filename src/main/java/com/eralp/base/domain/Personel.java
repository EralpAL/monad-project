package com.eralp.base.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "PERSONAL")
public class Personel implements Kisi {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "FIRST_NAME")
    private String ad;

    @Column(name = "LAST_NAME")
    private String soyad;

    @Column(name = "IDENTITY_NUMBER")
    private String tc;
}
