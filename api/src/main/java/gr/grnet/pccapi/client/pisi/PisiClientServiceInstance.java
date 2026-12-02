package gr.grnet.pccapi.client.pisi;


import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)

public class PisiClientServiceInstance {

    private String ipAddress;
    private boolean isPrimary;

    // Getters and setters
}