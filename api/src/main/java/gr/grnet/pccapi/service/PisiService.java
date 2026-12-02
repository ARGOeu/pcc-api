package gr.grnet.pccapi.service;

import gr.grnet.pccapi.client.pisi.PisiClient;
import gr.grnet.pccapi.client.pisi.PisiClientServiceInstance;
import gr.grnet.pccapi.dto.prefix.PrefixSummaryDto;
import gr.grnet.pccapi.repository.PrefixRepository;
import io.quarkus.rest.client.reactive.QuarkusRestClientBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.net.URI;

@ApplicationScoped
public class PisiService {

    private static final Logger LOG = Logger.getLogger(PisiService.class);

    @Inject
    PrefixRepository prefixRepository;

    @ConfigProperty(name = "pisi.proxy-base-url", defaultValue = "https://pisi.lab.pidconsortium.net/")
    String proxyBaseUrl;

    private PisiClient pisiClient;

    @PostConstruct
    void init() {
        pisiClient = QuarkusRestClientBuilder.newBuilder()
                .baseUri(URI.create(proxyBaseUrl))
                .build(PisiClient.class);
    }

    public PrefixSummaryDto getPrefixSummary(Integer prefixId) {

        var prefix = prefixRepository.findById(prefixId);

        if (prefix == null) {
            throw new NotFoundException("Prefix with id " + prefixId + " not found");
        }

        var prefixName = prefix.name;
        var response = pisiClient.get(prefixName);

        var result = new PrefixSummaryDto();
        result.setPrefix(response.getPrefix());
        result.setNumberOfSubnets(response.getNumberOfSubnets());
        result.setNumberOfIPAddresses(response.getNumberOfIPAddresses());
        result.setNumberOfPrimarySites(response.getNumberOfPrimarySites());
        result.setNumberOfSites(response.getNumberOfSites());
        result.setHsServ(response.getHsServ());
        result.setLastSuccessfullyCheckedAt(response.getLastSuccessfullyCheckedAt());
        result.setUrl(proxyBaseUrl + prefixName);

        return result;
    }
}