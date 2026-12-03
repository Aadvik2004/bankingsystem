package com.aadvik.bankingsystem.controller;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.aadvik.bankingsystem.entity.Account;
import com.aadvik.bankingsystem.repository.AccountRepository;

@RestController             //it answers requests in the form of data in JSON form
@RequestMapping("/accounts")//it decides which URLs reach this particular class, it begins with "/accounts"

public class AccountController { //class name

    private final AccountRepository repository;
    //private - only AccountController can access it
    //final - assigned only once, cannot point to a different object
    //field type:AccountRepository
    //field name:repository

    public AccountController(AccountRepository repository) { 
    	//constructor; same name as class no return type, 1 parameter
    	//Spring calls this and passes the repository in constructor injection
        this.repository = repository; //field=parameter
    }
    
    
    @PostMapping
    public Account create(@RequestBody Account account) {
        return repository.save(account);
    }

    @GetMapping
    public List<Account> getAll() {
        return repository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<Account> found = repository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
        }
        return ResponseEntity.ok(found.get());
    }
    
    @PutMapping("/{id}/deposit") //it handles PUT requests to /accounts/{id}/deposit and runs this method
    //PUT is used because we are updating an already existing account
    
    public ResponseEntity<?> deposit(@PathVariable Long id, @RequestParam double amount) {
    	//ResponseEntity lets us control the status and body
    	//the question mark is there because the body changes
    	//it can return account object on success; or a string message on error
    	
    	//@PathVariable = identifies which resource (part of which path)
    	//@RequestParam = gives extra input after the "?"
    	
    	//fail fast: validate input before hitting the database
    	if (amount <= 0) { //checks if amount is +ve; if it is 0 or -ve it returns a 400 error (bad request)
            return ResponseEntity.badRequest().body("Amount must be positive");
        }
    	
    	Optional<Account> found = repository.findById(id); 
    	//findByID returns an <Optional>, either holds the account or empty, but never null
    	
    	if (found.isEmpty()) {
    	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
    	}
    	//it will return 404 error if account is not found
    	
    	Account account = found.get();
        account.setBalance(account.getBalance()+amount);
        
        return ResponseEntity.ok(repository.save(account));
        
    }
    
    @PutMapping("/{id}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable Long id, @RequestParam double amount) {
    	
    	if (amount <= 0) {
            return ResponseEntity.badRequest().body("Amount must be positive");
        }
    	
    	Optional<Account> found = repository.findById(id);
    	if (found.isEmpty()) {
    	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
    }
    	
    	Account account = found.get();

        if (amount > account.getBalance()) {
            return ResponseEntity.badRequest().body("Insufficient balance");
            
        }

        account.setBalance(account.getBalance() - amount);
        return ResponseEntity.ok(repository.save(account));
    }
    
    @Transactional
    @PutMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestParam Long fromId, @RequestParam Long toId, @RequestParam double amount) {
    	
    	if (amount <= 0) {
            return ResponseEntity.badRequest().body("Amount must be positive");      
    	}
    	
    	Optional<Account> foundSender = repository.findById(fromId);
    	if (foundSender.isEmpty()) {
    	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Sender account not found");
    	}
    	Account sender = foundSender.get();
    	
    	Optional<Account> foundReceiver = repository.findById(toId);
    	if (foundReceiver.isEmpty()) {
    	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Receiver account not found");
    	}
    	Account receiver = foundReceiver.get();

        if (amount>sender.getBalance()) {
        	return ResponseEntity.badRequest().body("Insufficient balance");
        }

        sender.setBalance(sender.getBalance()-amount);
        receiver.setBalance(receiver.getBalance()+amount);

        repository.save(sender);
        repository.save(receiver);

        return ResponseEntity.ok("Transfer successful");    
        
    }
}