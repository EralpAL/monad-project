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
@Table(name = "HASTA_DCA")
public class Patient implements Person {

    @Id
    @Column(name = "\"id\"")
    private String id;

    @Column(name = "\"name\"")
    private String firstName;

    @Column(name = "\"surname\"")
    private String lastName;

    @Column(name = "\"tc\"")
    private String nationalId;
}
