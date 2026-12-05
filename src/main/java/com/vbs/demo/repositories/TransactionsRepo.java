package com.vbs.demo.repositories;

import com.vbs.demo.models.Transactions;
import jakarta.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionsRepo extends JpaRepository<Transactions, Integer> {

    List<Transactions> findAllByUserId(int id);
}
