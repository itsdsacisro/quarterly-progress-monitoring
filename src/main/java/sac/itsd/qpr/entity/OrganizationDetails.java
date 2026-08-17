package sac.itsd.qpr.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Office Details
    @Column(columnDefinition = "TEXT")
    private String ministryDepartmentNameHindi;

    @Column(columnDefinition = "TEXT")
    private String ministryDepartmentNameEnglish;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressHindi;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressEnglish;

    private String rajbhashaOfficerPhoneNumber;
    private String rajbhashaOfficerEmail;

    // Committee Chairman Details
    private String chairmanNameHindi;
    private String chairmanNameEnglish;

    private String chairmanDesignationHindi;
    private String chairmanDesignationEnglish;

    private String chairmanPhoneNumber;
    private String chairmanFaxNumber;
    private String chairmanEmail;

    private String regionHindi;
    private String regionEnglish;
}
