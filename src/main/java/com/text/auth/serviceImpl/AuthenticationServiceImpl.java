package com.text.auth.serviceImpl;

import com.text.auth.entity.UserInformation;
import com.text.auth.models.LoginRequestTO;
import com.text.auth.models.SignupRequestTO;
import com.text.auth.models.UserTO;
import com.text.auth.repository.AuthenticationRepository;
import com.text.auth.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AuthenticationServiceImpl implements AuthenticationService, UserDetailsService {

    @Autowired
    AuthenticationRepository authRepo;

    @Autowired
    JwtServiceImpl jwtServiceImpl;

    @Autowired
    PasswordEncoder passwordEncoder;

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    public UserInformation signupUser(SignupRequestTO request){
        logger.info("Started signup");
        UserInformation userInformation = null;
        try {
            userInformation = new UserInformation();
            prepareUserInfomation(userInformation, request);
            userInformation = authRepo.save(userInformation);
            return userInformation;

        }catch(DataIntegrityViolationException e){
            throw new DataIntegrityViolationException("Email already exists");
        } catch (Exception e){
            logger.error("Error saving UserInformation");
            throw new RuntimeException(e);
        }

    }

    @Override
    public String loginUser(LoginRequestTO request) {

        UserDetails user = loadUserByUsername(request.getEmail());

        if(passwordEncoder.matches(request.getPassword(), user.getPassword())){

            String token = jwtServiceImpl.generateToken(request.getEmail());

            return token;
        }

        return "Password doesn't match";
    }

    @Override
    public String deleteAllUsers() {
        try{
            authRepo.deleteAll();
        }catch(Exception e){
            return "Error deleting";
        }
        return "";
    }

    @Override
    public List<UserTO> getAllUsers() {

        List<UserTO> usersResponse = new ArrayList<>();
        List<UserInformation> users =  authRepo.findAll();
        if( users!=null && !users.isEmpty()){
            prepareUserTO(users, usersResponse);
        }

        return usersResponse;
    }

    private void prepareUserTO(List<UserInformation> users, List<UserTO> usersResponse) {
        for(UserInformation user: users){
            UserTO userResponse = new UserTO();
            userResponse.setFirstName(user.getFirstName());
            userResponse.setEmail(user.getEmail());
            usersResponse.add(userResponse);
        }
    }

    private void prepareUserInfomation(UserInformation userInformation, SignupRequestTO request) {
        try {

            if (request.getName() != null && !request.getName().equalsIgnoreCase("")) {
                userInformation.setFirstName(request.getName());
                userInformation.setLastName(request.getName());
            }

            if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase("")) {
                userInformation.setEmail(request.getEmail());
            }

            if (request.getPassword() != null && !request.getPassword().equalsIgnoreCase("")) {
                userInformation.setPassword(passwordEncoder.encode( request.getPassword()));
            }

            userInformation.setCreatedDate(new Date());
            userInformation.setModifiedDate(new Date());

        }catch (Exception e){
            logger.error("error while preparing user information");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        try {

            UserInformation user = authRepo.findByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

            List<SimpleGrantedAuthority> authorities = user.getRoleIds().stream()
                    .map(roleId -> new SimpleGrantedAuthority("ROLE_" + roleId))
                    .toList();

            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    user.getActive(),
                    true,
                    true,
                    true,
                    authorities
            );
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
        return null;
    }

}
