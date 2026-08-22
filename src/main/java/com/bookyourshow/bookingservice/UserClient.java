package com.bookyourshow.bookingservice;

import com.bookyourshow.bookingservice.config.FeignConfig;
import com.bookyourshow.bookingservice.user.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-service",
        url = "${user-service.url}",
        configuration = FeignConfig.class
)
public interface UserClient {

    @GetMapping("/users/internal/{userId}")
    UserResponse getUserById(
            @PathVariable("userId") Long userId
    );
}