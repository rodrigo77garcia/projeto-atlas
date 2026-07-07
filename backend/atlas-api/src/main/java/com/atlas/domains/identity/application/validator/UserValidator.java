package com.atlas.domains.identity.application.validator;

import com.atlas.domains.identity.api.request.UserRequest;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {

    public void validate(UserRequest request) {
        // Domain validation rules will be introduced when user use cases are implemented.
    }
}
