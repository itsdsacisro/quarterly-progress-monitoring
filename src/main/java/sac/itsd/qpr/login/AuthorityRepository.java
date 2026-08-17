
package sac.itsd.qpr.login;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorityRepository  extends JpaRepository<Authority, String> {

	Authority findByName(String name);

}

