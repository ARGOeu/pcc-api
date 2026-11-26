package gr.grnet.pccapi.client.pisi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PisiClientPrefixSummary {

    private String prefix;

    @JsonProperty("numberOfSubnets")
    private Integer numberOfSubnets;

    @JsonProperty("numberOfIPAddresses")
    private Integer numberOfIPAddresses;

    @JsonProperty("numberOfPrimarySites")
    private Integer numberOfPrimarySites;

    @JsonProperty("numberOfSites")
    private Integer numberOfSites;

    @JsonProperty("HS_SERV")
    private String hsServ;

    @JsonProperty("lastSuccessfullyCheckedAt")
    private OffsetDateTime lastSuccessfullyCheckedAt;

    // Getters and setters
}