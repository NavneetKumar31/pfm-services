package com.pfm.services.serviceImpls;

import com.pfm.exceptions.DbAccessException;
import com.pfm.exceptions.ResourceNotFound;
import com.pfm.models.Account;
import com.pfm.models.AuditLog;
import com.pfm.repositories.AccountRepository;
import com.pfm.services.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);
    private final AccountRepository accountRepository;

    @Autowired
    public AccountServiceImpl(AccountRepository repository) {
        this.accountRepository = repository;
    }

    @Override
    public List<Account> getAllAccounts() {
        logger.info("[INFO] Fetching all accounts from DB.");

        try {
            List<Account> accounts = accountRepository.findAll();

            if (accounts.isEmpty()) {
                throw new ResourceNotFound("No accounts found");
            }

            logger.debug("[SUCCESS] Fetched all accounts from DB.");

            return accounts;
        } catch (DataAccessException ex) {
             throw new DbAccessException("Unable to fetch all accounts", ex);
        }
    }

    @Override
    public Account getAccountById(String id) {
        logger.info("[INFO] Fetch account with ID -> {}", id);

        try {
            Account account = accountRepository.findById(id).orElseThrow(() -> new ResourceNotFound("[ERROR] Account not found with ID -> " + id));

            logger.debug("[SUCCESS] Fetched account with ID -> {}", id);

            return account;
        } catch (DataAccessException ex) {
            throw new DbAccessException("Unable to fetch account with ID -> " + id, ex);
        }
    }

    @Override
    public List<Account> getAllAccountsByUserId(String userId) {
        logger.info("[INFO] Fetch accounts with userId -> {}", userId);

        try {
            List<Account> accounts = accountRepository.findByUser(userId);

            if (accounts.isEmpty()) {
                throw new ResourceNotFound("[ERROR] Unable to fetch accounts with userId -> " + userId);
            }

            logger.debug("[SUCCESS] Fetched accounts with userId -> {}", userId);

            return accounts;
        } catch (DataAccessException ex) {
            throw new DbAccessException("Unable to fetch accounts with userId -> " + userId, ex);
        }
    }

    @Override
    public Account addAccount(Account account) {
        logger.info("[INFO] Add new account with title -> {}", account.getTitle());

        try {
            // insert custom validation logic here...

            account.setLog(AuditLog.newLog("system - new"));

            Account saved = accountRepository.save(account);

            logger.debug("[SUCCESS] Added account with title -> {}", account.getTitle());

            return saved;
        } catch (DataAccessException ex) {
            throw new DbAccessException("Unable to add account with title -> " + account.getTitle(), ex);
        }
    }

    @Override
    public Account updateAccountById(String id, Account updated) {
        logger.info("[INFO] Update an existing account with ID -> {}", id);

        try {
            // insert custom validation logic here...

            return accountRepository.findById(id)
                    .map(existing -> {
                        existing.setTitle(updated.getTitle());
                        existing.setUser(updated.getUser());
                        existing.setBalance(updated.getBalance());
                        existing.setAccountNumber(updated.getAccountNumber());

                        existing.setLog(updated.getLog().modifiedBy("navneet - updated"));

                        Account saved = accountRepository.save(existing);

                        logger.debug("[SUCCESS] Updated account with ID -> {}", id);

                        return saved;
                    }).orElseThrow(() -> {
                        return new ResourceNotFound("Unable to find account with ID -> " + id);
                    });
        } catch (DataAccessException ex) {
            throw new DbAccessException("Unable to update account with ID -> " + id, ex);
        }
    }

    @Override
    public void deleteAccountById(String id) {
        logger.info("[INFO] Delete account with ID -> {}", id);

        try {
            Optional<Account> optional = accountRepository.findById(id);

            if (optional.isEmpty()) {
                throw  new ResourceNotFound("Unable to find account with ID -> " + id);
            }

            accountRepository.deleteById(id);

            logger.debug("[SUCCESS] Deleted account with ID -> {}", id);
        } catch (DataAccessException ex) {
            throw new DbAccessException("Unable to delete account with ID -> " + id, ex);
        }
    }
}
