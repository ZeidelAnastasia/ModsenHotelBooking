package com.example.hotelbooking.dto;

import lombok.Data;
import org.apache.logging.log4j.util.SortedArrayStringMap;

@Data
public class LoginDTO {

    private String username;

    private String password;
}
