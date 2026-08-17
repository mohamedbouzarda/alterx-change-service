package org.dxc.changeservice.change.adapter.out.client.org;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Feign contract for the organisation directory's campus-existence endpoint.
 */
@FeignClient(
        name = "org-service",
        url = "${feign.clients.org-service.url}",
        configuration = OrgServiceFeignOAuth2Config.class
)
public interface OrgServiceOpenfeignClient {

    @RequestMapping(value = "/campus/{campusId}", method = RequestMethod.HEAD)
    void campusExists(@PathVariable String campusId);
}
