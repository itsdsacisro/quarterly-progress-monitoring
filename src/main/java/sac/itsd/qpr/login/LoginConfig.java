package sac.itsd.qpr.login;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import isro.cowaa.EmployeeInformation.PersonList;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Configuration
public class LoginConfig {

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@ConditionalOnProperty(name = "app.cowaa.enabled", havingValue = "true")
	PersonList personList() throws Exception {
		return new PersonList();
	}

}
