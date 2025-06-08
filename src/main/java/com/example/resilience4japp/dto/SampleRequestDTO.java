package com.example.resilience4japp.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SampleRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L; // Standard practice for Serializable classes

    private String name;
    private String mobile;
}
