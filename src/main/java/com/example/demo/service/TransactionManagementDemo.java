package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * TRANSACTION MANAGEMENT PATTERNS - DECLARATIVE vs PROGRAMMATIC
 * ============================================================================
 *
 * Two approaches to manage transactions in Spring:
 * 1. DECLARATIVE: @Transactional annotation (preferred - cleaner, easier to test)
 * 2. PROGRAMMATIC: TransactionTemplate (more control for complex scenarios)
 *
 * ============================================================================
 * KEY CONCEPTS
 * ============================================================================
 *
 * ACID Properties:
 * - Atomicity: All or nothing (commit or rollback entire transaction)
 * - Consistency: Data integrity preserved before and after transaction
 * - Isolation: Transactions don't interfere with each other
 * - Durability: Once committed, data survives system failure
 *
 * Isolation Levels (Database property):
 * 1. READ_UNCOMMITTED: Dirty reads possible; lowest isolation, highest performance
 * 2. READ_COMMITTED: Prevents dirty reads; default for most DBs
 * 3. REPEATABLE_READ: Prevents dirty reads + non-repeatable reads
 * 4. SERIALIZABLE: Highest isolation; effectively sequential execution (lowest performance)
 *
 * Transaction Propagation (Spring property):
 * - REQUIRED (default): Join existing TX; create new if none exists
 * - REQUIRES_NEW: Always create new TX; suspend existing if any
 * - NESTED: Create savepoint; rollback independently within parent TX
 * - SUPPORTS: Use existing TX if any; else execute non-transactional
 * - MANDATORY: Must be called within existing TX; throw error if none
 * - NOT_SUPPORTED: Suspend existing TX; execute non-transactional
 * - NEVER: Must NOT be in a TX; throw error if called from TX
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: What's the difference between PROPAGATION_REQUIRED and PROPAGATION_REQUIRES_NEW?
 * A: REQUIRED joins existing transaction; REQUIRES_NEW always creates new (suspends existing).
 *    Use REQUIRED for most cases; REQUIRES_NEW for independent operations (e.g., audit logging).
 *
 * Q2: When does @Transactional NOT work?
 * A: - Private methods (Spring creates proxy, can't intercept private)
 *    - Self-invocation (calling method from same bean; proxy not invoked)
 *    - Non-Spring managed classes (not beans)
 *    - Early transactional state checks in constructor
 *    SOLUTION: Call through injected bean reference or extract to separate bean.
 *
 * Q3: What happens if @Transactional method throws checked exception?
 * A: By default, ONLY RuntimeException triggers rollback. Checked exceptions DON'T rollback.
 *    Use rollbackFor = {CheckedException.class} to explicitly rollback on checked exceptions.
 *
 * Q4: What's the performance cost of opening/closing transactions?
 * A: - DB connection acquisition from pool
 *    - Isolation level setup on connection
 *    - Lock management overhead
 *    - Commit/rollback I/O (flush to DB)
 *    OPTIMIZATION: Minimize transaction scope; don't include read-only operations if not needed.
 *
 * Q5: How does Spring implement transactions?
 * A: Using AOP proxy. Spring wraps bean in proxy that:
 *    1. Checks @Transactional annotation on method
 *    2. Starts transaction before calling method (via PlatformTransactionManager)
 *    3. Calls actual method
 *    4. Commits or rolls back based on success/exception
 *    This is why self-invocation and private methods don't work!
 *
 * Q6: What's @Transactional readOnly = true?
 * A: Hint to database that this is read-only. Some DBs optimize (skip write locks).
 *    Doesn't prevent writes in application code; purely advisory to DB.
 *
 * Q7: Can nested transactions rollback independently?
 * A: Only with PROPAGATION_NESTED (savepoint-based). Parent can catch exception
 *    from nested TX and continue. Other propagations don't support this.
 *
 * ============================================================================
 * PERFORMANCE CONSIDERATIONS
 * ============================================================================
 *
 * - Smaller scope = better performance (fewer locks, less resource contention)
 * - Read-only TXs are cheaper (hint to DB, no write locks)
 * - Batch operations within same TX reduce round trips
 * - Monitor transaction duration (slow TXs block threads)
 * - Watch out for N+1 query problem (query in loop within TX)
 * - Use connection pool tuning (HikariCP) to maximize throughput
 *
 * ============================================================================
 */
@Service
public class TransactionManagementDemo {
    private static final Logger log = LoggerFactory.getLogger(TransactionManagementDemo.class);
    private final UserRepository userRepo;
    private final TransactionTemplate transactionTemplate;

    public TransactionManagementDemo(UserRepository userRepo, PlatformTransactionManager txManager) {
        this.userRepo = userRepo;
        this.transactionTemplate = new TransactionTemplate(txManager);
    }

    // =========================================================================
    // DECLARATIVE TRANSACTION EXAMPLES
    // =========================================================================

    /**
     * Example 1: Simple read-only transactional method
     * - readOnly = true: Optimize DB for queries (no write locks)
     * - timeout = 30 seconds: Max query duration; throws TransactionTimedOutException if exceeded
     *
     * USE CASE: Heavy queries that might take time; prevent hanging queries
     */
    @Transactional(readOnly = true, timeout = 30)
    public long countUsers() {
        log.debug("Declarative TX (read-only): countUsers");
        return userRepo.count();
    }

    /**
     * Example 2: Write operation with automatic rollback on exception
     * - Default behavior: RuntimeException triggers rollback
     * - Checked exceptions do NOT trigger rollback by default
     *
     * USE CASE: Simple create/update operations
     */
    @Transactional
    public User createUserDeclarative(User user) {
        log.debug("Declarative TX (write): Creating user {}", user.getUsername());
        return userRepo.save(user);
    }

    /**
     * Example 3: Explicit rollback on checked exception
     * - rollbackFor = {Exception.class}: Force rollback on ANY exception (checked or unchecked)
     *
     * USE CASE: Custom exception handling where rollback is mandatory
     */
    @Transactional(rollbackFor = {Exception.class})
    public User createUserWithValidation(User user) throws Exception {
        log.debug("Declarative TX with explicit rollback: Creating user {}", user.getUsername());
        
        // Custom validation
        if (user.getUsername().length() < 3) {
            throw new IllegalArgumentException("Username too short");
        }
        
        return userRepo.save(user);
    }

    /**
     * Example 4: No rollback on specific exception
     * - noRollbackFor = {ValidationException.class}: Commit even if this exception is thrown
     *
     * USE CASE: Some failures are expected and shouldn't rollback (e.g., validation)
     */
    @Transactional(noRollbackFor = {ValidationException.class})
    public User createUserNoRollbackOnValidation(User user) throws ValidationException {
        log.debug("Declarative TX no-rollback: Creating user {}", user.getUsername());
        
        if (user.getUsername().length() < 3) {
            throw new ValidationException("Username too short"); // Doesn't rollback TX
        }
        
        return userRepo.save(user);
    }

    // =========================================================================
    // PROGRAMMATIC TRANSACTION EXAMPLES
    // =========================================================================

    /**
     * Example 5: Programmatic transaction with full control
     * USE CASE: 
     * - Conditional transaction boundaries
     * - Multiple transaction managers
     * - Need to catch and handle exceptions mid-transaction
     *
     * More verbose but gives fine-grained control over transaction lifecycle.
     */
    public void createUserProgrammatically(User user) {
        log.debug("Programmatic TX: Creating user {}", user.getUsername());
        
        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus status) {
                try {
                    log.debug("  Inside TX: Saving user {}", user.getUsername());
                    userRepo.save(user);
                    
                    // If we reach here, TX will commit automatically
                    log.debug("  User saved successfully; will commit");
                } catch (Exception e) {
                    log.error("  Error creating user, marking for rollback", e);
                    status.setRollbackOnly(); // Explicit rollback
                    throw new RuntimeException(e); // Re-throw to propagate
                }
            }
        });
    }

    /**
     * Example 6: Programmatic transaction with return value
     * TransactionTemplate.execute() allows returning computed value from TX
     */
    public User createUserProgrammaticallyWithReturn(User user) {
        log.debug("Programmatic TX with return: Creating user {}", user.getUsername());
        
        return transactionTemplate.execute(status -> {
            try {
                User saved = userRepo.save(user);
                log.debug("  User saved: {}", saved.getUsername());
                return saved;
            } catch (Exception e) {
                log.error("  Error; marking for rollback", e);
                status.setRollbackOnly();
                throw new RuntimeException(e);
            }
        });
    }

    // =========================================================================
    // TRANSACTION PROPAGATION EXAMPLES
    // =========================================================================

    /**
     * Example 7: Outer transaction
     * PROPAGATION_REQUIRED (default): If inner method throws uncaught exception,
     * entire TX (outer + inner) rolls back.
     */
    @Transactional
    public void outerTransactionRequired() {
        log.info("=== OUTER TX: PROPAGATION_REQUIRED ===");
        User user1 = new User("user1", "User One");
        userRepo.save(user1);
        log.info("Outer TX: Saved user1");
        
        try {
            innerTransactionRequired(); // Exception will rollback entire TX
        } catch (RuntimeException e) {
            log.warn("Outer TX: Inner transaction failed (entire TX will rollback)");
            throw e; // Let outer TX rollback
        }
    }

    /**
     * Inner method with default PROPAGATION_REQUIRED
     * Exception here rolls back outer TX too
     */
    @Transactional
    public void innerTransactionRequired() {
        log.info("  Inner TX: PROPAGATION_REQUIRED - joining outer TX");
        User user2 = new User("user2", "User Two");
        userRepo.save(user2);
        log.info("  Inner TX: Saved user2");
        throw new RuntimeException("Simulated failure in inner TX");
    }

    /**
     * Example 8: Outer transaction with REQUIRES_NEW inner
     * Inner creates NEW independent transaction; can rollback independently
     * Outer can catch exception and continue
     */
    @Transactional
    public void outerTransactionRequiresNew() {
        log.info("=== OUTER TX: Outer calls inner with REQUIRES_NEW ===");
        User user1 = new User("user1", "User One");
        userRepo.save(user1);
        log.info("Outer TX: Saved user1");
        
        try {
            innerTransactionRequiresNew(); // Creates separate TX
        } catch (RuntimeException e) {
            log.warn("Outer TX: Inner transaction failed, but outer continues");
            // Exception caught; outer TX continues and will COMMIT
        }
        
        User user3 = new User("user3", "User Three");
        userRepo.save(user3);
        log.info("Outer TX: Saved user3 (will commit along with user1)");
    }

    /**
     * Inner method with REQUIRES_NEW propagation
     * Creates independent TX; exception doesn't affect outer TX
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void innerTransactionRequiresNew() {
        log.info("  Inner TX: REQUIRES_NEW - independent TX created");
        User user2 = new User("user2", "User Two");
        userRepo.save(user2);
        log.info("  Inner TX: Saved user2");
        throw new RuntimeException("Simulated failure in inner TX (user2 rolls back only)");
    }

    /**
     * Example 9: NESTED propagation (savepoint-based)
     * Inner TX creates savepoint; can rollback independently
     * Outer can catch exception; inner rolls back to savepoint, outer continues
     */
    @Transactional
    public void outerTransactionNested() {
        log.info("=== OUTER TX: Outer calls inner with NESTED ===");
        User user1 = new User("user1", "User One");
        userRepo.save(user1);
        log.info("Outer TX: Saved user1");
        
        try {
            innerTransactionNested(); // Creates savepoint
        } catch (RuntimeException e) {
            log.warn("Outer TX: Inner transaction failed at savepoint, but outer continues");
            // Exception caught; outer TX continues and will COMMIT
        }
        
        User user3 = new User("user3", "User Three");
        userRepo.save(user3);
        log.info("Outer TX: Saved user3 (will commit along with user1)");
    }

    /**
     * Inner method with NESTED propagation
     * Creates savepoint; exception rolls back to savepoint (not entire TX)
     */
    @Transactional(propagation = Propagation.NESTED)
    public void innerTransactionNested() {
        log.info("  Inner TX: NESTED - savepoint created");
        User user2 = new User("user2", "User Two");
        userRepo.save(user2);
        log.info("  Inner TX: Saved user2");
        throw new RuntimeException("Simulated failure (user2 rolls back to savepoint only)");
    }

    /**
     * Example 10: SUPPORTS propagation
     * If called from TX context: participates in TX
     * If called without TX context: executes non-transactional
     *
     * USE CASE: Methods that work both inside and outside TX context
     */
    @Transactional(propagation = Propagation.SUPPORTS)
    public long countUsersIfInTx() {
        log.debug("Transactional if in TX context; else non-transactional");
        return userRepo.count();
    }

    // =========================================================================
    // CUSTOM EXCEPTIONS
    // =========================================================================

    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}
