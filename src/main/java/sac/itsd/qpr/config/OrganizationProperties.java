package sac.itsd.qpr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "app.org")
public class OrganizationProperties {
    private String ministryHindi;
    private String ministryEnglish;
    private String officeHindi;
    private String officeEnglish;
    private String officerPhone;
    private String officerEmail;
    private String chairmanNameHindi;
    private String chairmanNameEnglish;
    private String chairmanDesignationHindi;
    private String chairmanDesignationEnglish;
    private String chairmanPhone;
    private String chairmanFax;
    private String chairmanEmail;
    private String regionHindi;
    private String regionEnglish;
}
