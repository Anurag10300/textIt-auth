package com.text.auth.controller;

import com.text.auth.entity.UserInformation;
import com.text.auth.models.*;
import com.text.auth.service.AuthenticationService;
import com.text.auth.serviceImpl.JwtServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AuthenticationController {

    @Autowired
    AuthenticationService authenticationService;

    @Autowired
    JwtServiceImpl jwtServiceImpl;

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    @PostMapping("/v1/signup")
    public RestResponse<UserInformation> userSignUp(@RequestBody SignupRequestTO request ){

        RestResponse<UserInformation> restResponse = new RestResponse<>();

        try{
            UserInformation response = authenticationService.signupUser(request);
            restResponse.setBody(response);
            restResponse.setIndicator(new Indicator(200, "Successfully Saved User !"));
            return restResponse;
        }catch (Exception e){
            restResponse.setBody(null);
            restResponse.setIndicator(new Indicator(400, e.getMessage()));
            return restResponse;
        }
    }

    @PostMapping("/v1/login")
    public RestResponse<String> userSignUp(@RequestBody LoginRequestTO request ){

        RestResponse<String> restResponse = new RestResponse<>();

        try{
            String response = authenticationService.loginUser(request);
            restResponse.setBody(response);
            restResponse.setIndicator(new Indicator(200, "Successfully Saved User !"));
            return restResponse;
        }catch (Exception e){
            restResponse.setBody(null);
            restResponse.setIndicator(new Indicator(400, e.getMessage()));
            return restResponse;
        }
    }

    @GetMapping("/v1/delete-users")
    public RestResponse<String> userSignUp(){
        RestResponse<String> restResponse = new RestResponse<>();
        try{
            String response = authenticationService.deleteAllUsers();
            restResponse.setBody(response);
            restResponse.setIndicator(new Indicator(200, "Deleted All Users !"));
            return restResponse;
        }catch (Exception e){
            restResponse.setBody(null);
            restResponse.setIndicator(new Indicator(400, e.getMessage()));
            return restResponse;
        }
    }

    @GetMapping("/v1/users")
    public RestResponse<List<UserTO>> getAllUsers(){
        RestResponse<List<UserTO>> restResponse = new RestResponse<>();
        try{
            List<UserTO> response = authenticationService.getAllUsers();
            restResponse.setBody(response);
            restResponse.setIndicator(new Indicator(200, "All Users Fetched !"));
            return restResponse;
        }catch (Exception e){
            restResponse.setBody(null);
            restResponse.setIndicator(new Indicator(400, e.getMessage()));
            return restResponse;
        }
    }


}
