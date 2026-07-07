package com.atlas.domains.identity.application.validator;

import com.atlas.domains.identity.api.request.UserRequest;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {

    public void validate(UserRequest request) {
        // Additional domain validation rules will be introduced as registration evolves.
    }
}
