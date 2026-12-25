package org.example.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Entity
@Table(name = "lecteurs")
@Getter
@Setter
    public class Lecteur {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String nom;

        @Column(nullable = false)
        private String prenom;

        @Column(unique = true)
        private String email;

        @OneToMany(mappedBy = "lecteur")
        private List<Emprunt> emprunts;
    }
