package sac.itsd.qpr.login;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@IdClass(FunctionalDesignationAuthorityId.class)
public class FunctionalDesignationAuthority {

	@Id
	private String designation;

	@Id
	@ManyToOne
	@JoinColumn(name = "authority_name", referencedColumnName = "name")
	private Authority authority;
}
