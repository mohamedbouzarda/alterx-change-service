package org.dxc.changeservice.change.adapter.out.client.org;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.CampusLookupResult;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ICampusExistenceQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Resilient outbound adapter for validating client campuses with Org Service.
 */
@Component
public class OrgServiceOpenfeign implements ICampusExistenceQuery {

    private static final Logger log = LoggerFactory.getLogger(OrgServiceOpenfeign.class);

    private final OrgServiceOpenfeignClient orgServiceOpenfeignClient;

    public OrgServiceOpenfeign(OrgServiceOpenfeignClient orgServiceOpenfeignClient) {
        this.orgServiceOpenfeignClient = orgServiceOpenfeignClient;
    }

    @Override
    @CircuitBreaker(name = "org-service_findCampus", fallbackMethod = "fallbackFindCampus")
    @Retry(name = "org-service_findCampus", fallbackMethod = "fallbackFindCampus")
    @RateLimiter(name = "org-service_findCampus", fallbackMethod = "fallbackFindCampus")
    public CampusLookupResult findCampus(String campusId) {
        try {
            orgServiceOpenfeignClient.campusExists(campusId);
            return CampusLookupResult.EXISTS;
        } catch (FeignException.NotFound ignored) {
            return CampusLookupResult.NOT_FOUND;
        }
    }

    /**
     * Fails closed: an unavailable or unauthorized Org Service must not permit creation.
     */
    public CampusLookupResult fallbackFindCampus(String campusId, Throwable throwable) {
        log.warn("Org Service campus lookup failed for campusId={}: {}",
                campusId, throwable.getClass().getSimpleName());
        return CampusLookupResult.UNAVAILABLE;
    }
}
