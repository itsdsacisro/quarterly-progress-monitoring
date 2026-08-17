package sac.itsd.qpr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import sac.itsd.qpr.login.User;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DivisionCoordinator {
    @Id
    private String username; // same as User.username

    @Column(name = "division_egd")
    private String divisionEgd;

    @Column(name = "division_name")
    private String divisionName;

    @ToString.Exclude
    @OneToOne
    @MapsId // maps the PK to User.username
    @JoinColumn(name = "username")
    private User user;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_of_division_username", columnDefinition = "varchar(100)")
    private User headOfDivision;

}

