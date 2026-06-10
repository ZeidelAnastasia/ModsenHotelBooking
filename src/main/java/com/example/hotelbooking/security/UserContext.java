package com.example.hotelbooking.security;

import com.example.hotelbooking.entity.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
public class UserContext {

    private User currentUser;

    public void clear(){
        this.currentUser = null;
    }

    public boolean isAuthenticated(){
        return currentUser != null;
    }
}
