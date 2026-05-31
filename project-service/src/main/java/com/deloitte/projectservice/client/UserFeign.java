package com.deloitte.projectservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "api-gateway", contextId = "userFeignClient", path = "/api/users")
public interface UserFeign {
    
    @GetMapping("/{userId}/role")
    ResponseEntity<Integer> getUserRoleById(@PathVariable Long userId);

}
