package gr.grnet.pccapi.dto.prefix;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class PrefixSummaryDto {

    private String prefix;
    private Integer numberOfSubnets;
    private Integer numberOfIPAddresses;
    private Integer numberOfPrimarySites;
    private Integer numberOfSites;
    private String hsServ;
    private OffsetDateTime lastSuccessfullyCheckedAt;
    private String url;

    // Getters and setters
}
