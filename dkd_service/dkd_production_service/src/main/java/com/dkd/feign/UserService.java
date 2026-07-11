package com.dkd.feign;

import com.dkd.feign.dto.UserResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "user-service")
public interface UserService {

    @GetMapping("/user/{id}")
    UserResp getUserById(@PathVariable("id") Integer id);
}
