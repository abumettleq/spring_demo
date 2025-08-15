package com.example.demo.Service;

import com.example.demo.DTO.AccountDTO;
import com.example.demo.DTO.UserDTO;
import com.example.demo.Entity.Account;
import com.example.demo.Entity.User;

import com.example.demo.Repository.AccountRepository;
import com.example.demo.Repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AuthService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public void registerAccount(AccountDTO accountDTO) {
        if (accountRepository.findByEmail(accountDTO.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        Account account = new Account(
                accountDTO.getId(),
                accountDTO.getEmail(),
                accountDTO.getPassword(), // TODO: hash with BCrypt
                accountDTO.getIsActive(),
                accountDTO.getHasFilledInfo()
        );
        accountRepository.save(account);

        // Create corresponding User entry
        User user = new User();
        user.setFirstName("New");
        user.setLastName("User");
        user.setPhoneNumber("");
        user.setAddress("");
        user.setDateOfBirth(null);
        userRepository.save(user);
    }

    public boolean verifyCredentials(String email, String password) {
        return accountRepository.findByEmail(email)
                .map(acc -> acc.getPassword().equals(password))
                .orElse(false);
    }

    public UserDTO getUserByEmail(String email) {
        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User user = userRepository.findById(account.getId())
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        return new UserDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getAddress(),
                user.getDateOfBirth()
        );
    }
}
