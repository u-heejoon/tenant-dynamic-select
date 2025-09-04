package com.example.demo.web;


import com.example.demo.domain.Account;
import com.example.demo.domain.AccountRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class DemoController {

    private final AccountRepository repo;

    public DemoController(AccountRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Account> findAll() {
        return repo.findAll();
    }

    @PostMapping
    public Account create(@RequestBody Account req) {
        return repo.save(req);
    }
}