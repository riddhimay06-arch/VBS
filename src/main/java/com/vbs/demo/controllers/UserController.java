package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController
{
    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Successfully Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());

        if(user == null)
        {
            return "user not found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "incorrect password";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "incorrect role";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user = userRepo.findById(id)
                .orElseThrow(()->new RuntimeException("user not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());

        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("user not found"));

        if(obj.getKey().equals("name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue())) return "name cannot be the same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equals("password"))
        {
            if(user.getPassword().equalsIgnoreCase(obj.getValue())) return "password not correct";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equals("email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue())) return "email cannot be the same";

            User user2 = userRepo.findByEmail(obj.getValue());
            if(user2 != null) return "email already exists";

            user.setEmail(obj.getValue());
        }
        else
        {
            return "invalid key";
        }
        userRepo.save(user);
        return "update successful";
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
        if(order.equals("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer", sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User> searchUser(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword, "customer");
    }
    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user,@PathVariable int adminId)
    {
        userRepo.save(user);
        History h1 = new History();
        h1.setDescription("admin "+adminId+" created user "+user.getUsername());
        historyRepo.save(h1);

        Transactions t = new Transactions();

        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("rs "+user.getBalance()+" deposited successfully");
        t.setUserId(user.getId());

        transactionsRepo.save(t);
        return "user created successfully";
    }
    @GetMapping("/histories")
    public List<History> getHistory()
    {
        return historyRepo.findAll();
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("user not found"));
        if(user.getBalance()>0) return "please empty the account to be deleted";

        History h1 = new History();
        h1.setDescription("admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h1);

        userRepo.delete(user);
        return "user deleted successfully";
    }
}
