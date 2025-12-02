package com.text.auth.service;

import com.text.auth.entity.UserInformation;
import com.text.auth.models.LoginRequestTO;
import com.text.auth.models.SignupRequestTO;
import com.text.auth.models.UserTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AuthenticationService {

    public UserInformation signupUser(SignupRequestTO request);

    public String loginUser(LoginRequestTO request);

    public String deleteAllUsers();

    public List<UserTO> getAllUsers();

}
