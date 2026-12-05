package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionsController
{
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("id not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();

            t.setAmount(obj.getAmount());
            t.setCurrBalance(newBalance);
            t.setDescription("rs "+obj.getAmount()+" deposited successfully");
            t.setUserId(obj.getId());

            transactionRepo.save(t);
            return "deposited successfully";

    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("id not found"));
        double newBalance = user.getBalance() - obj.getAmount();

        if (newBalance < 0)
        {
            return "insufficient balance";
        }

        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();

            t.setAmount(obj.getAmount());
            t.setCurrBalance(newBalance);
            t.setDescription("rs "+obj.getAmount()+" Withdrawal successfully");
            t.setUserId(obj.getId());

            transactionRepo.save(t);
            return "Withdrawal successfully";

    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("user not found"));
        User rec = userRepo.findByUsername(obj.getUsername());

        if(rec == null) return "recipient not found";

        if(obj.getAmount() < 1) return "invalid amount";

        if(obj.getId() == rec.getId()) return "self transfer not allowed";

        double sbalance = sender.getBalance() - obj.getAmount();

        if(sbalance < 0) return "insufficient balance";
        sender.setBalance(sbalance);

        double rbalance = rec.getBalance() + obj.getAmount();
        rec.setBalance(rbalance);

        userRepo.save(sender);
        userRepo.save(rec);

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("rs "+obj.getAmount()+" sent to "+obj.getUsername());
        t1.setUserId(obj.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rbalance);
        t2.setDescription("rs "+obj.getAmount()+" received from "+sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        return "transfer completed successfully";
    }
}
