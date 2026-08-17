package sac.itsd.qpr.login;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "user_profile")
public class UserProfile {

	@Id
	private String username;

	private String employeeCode;
	private String salutation;
	private String fullName;
	private String hindiName;
	private String gender;
	private String email;
	private String phoneNumber;
	private String mobileNumber;
	private String designation;
	private String functionalDesignation;
	private String division;
	private String divisionGroup;
	private String divisionArea;
	private String centre;
	private String egd;
	private boolean isHead = false;
	private boolean isRetired = false;
	private boolean inService;
	private String allEmailAddress;
	@Column(columnDefinition = "DATETIME(0)")
	private LocalDateTime joinDate;
	@Column(columnDefinition = "DATETIME(0)")
	private LocalDateTime retirementDate;
	@Column(columnDefinition = "DATETIME(0)")
	private LocalDateTime scaleDate;
	private String employeeType;
}

