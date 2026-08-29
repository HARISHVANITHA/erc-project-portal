package com.x10think.erc.security;

import com.x10think.erc.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String employeeCode) {
        return employeeRepository.findByEmployeeCodeAndActiveTrue(employeeCode)
                .map(CustomUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown or inactive employee: " + employeeCode));
    }
}
