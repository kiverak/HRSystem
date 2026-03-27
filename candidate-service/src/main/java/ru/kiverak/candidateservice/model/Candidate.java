package ru.kiverak.candidateservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ru.kiverak.candidateservice.enums.ExperienceLevel;

import java.util.Objects;

@Entity
@Getter
@Setter
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private ExperienceLevel level;

    @Column(name = "experience")
    private Integer experience;

    @Column(name = "salary")
    private Integer salary;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Candidate candidate)) return false;
        return Objects.equals(id, candidate.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
