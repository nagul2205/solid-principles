# E-Commerce Order Processing System
## Enterprise-Grade Java Project Demonstrating SOLID Principles & Design Patterns

---

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [SOLID Principles](#solid-principles)
4. [Design Patterns](#design-patterns)
5. [Project Structure](#project-structure)
6. [Building & Running](#building--running)
7. [Code Walkthrough](#code-walkthrough)
8. [Best Practices](#best-practices)

---

## Project Overview

This Java project demonstrates a production-grade **E-Commerce Order Processing System** using an enterprise architecture that emphasizes:

- **Clean Architecture**: Clear separation of concerns with distinct layers
- **SOLID Principles**: Creating maintainable, scalable, and testable code
- **Design Patterns**: Industry-standard patterns used in real-world systems
- **Dependency Injection**: Loose coupling through interface-based dependencies
- **Testability**: Easy unit testing through proper design

### System Domain: Order Processing
The system simulates a complete order processing workflow:
```
User Creates Order 
  → Apply Discounts (Strategy Pattern)
  → Validate Order (Chain of Responsibility)
  → Process Payment (Decorator + Factory)
  → Check Fraud (Decorator)
  → Notify Observers (Observer Pattern)
  → Audit Log (Observer Pattern)
  → Complete Order (Command Pattern)
```

---

## Architecture

### Layered Architecture (Clean Architecture)

```
┌─────────────────────────────────────────────────────┐
│                  Application Layer                   │
│  (ECommerceOrderProcessingApplication.java)         │
│  - Orchestrates business workflows                  │
│  - Uses Facade to hide complexity                   │
└─────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────┐
│                   Service Layer                      │
│  (OrderProcessingFacade)                            │
│  - High-level operations                            │
│  - Coordinates subsystems                           │
│  - Implements Facade Pattern                        │
└─────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────┐
│                 Business Logic Layer                 │
│  - Payment Processors (Factory Pattern)             │
│  - Validators (Chain of Responsibility)             │
│  - Discount Strategies (Strategy Pattern)           │
│  - Commands (Command Pattern)                       │
│  - Observers (Observer Pattern)                     │
└─────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────┐
│                  Domain Layer                        │
│  - Order, OrderItem, Money (Value Objects)          │
│  - OrderStatus (State Pattern)                      │
│  - Domain Interfaces                                │
└─────────────────────────────────────────────────────┘
```

---

## SOLID Principles

### 1. **Single Responsibility Principle (SRP)**

Each class has **one reason to change**.

**Examples:**

#### ✓ Good: Segregated Responsibility
```java
// Each class has ONE responsibility

// Only handles credit card payment logic
public class CreditCardPayment implements PaymentProcessor {
    // Only implements payment processing
}

// Only handles fraud detection
public class FraudCheckDecorator implements PaymentProcessor {
    // Only adds fraud checking capability
}

// Only sends notifications
public class NotificationObserver implements OrderObserver {
    // Only handles notifications
}

// Only performs auditing
public class AuditObserver implements OrderObserver {
    // Only performs audit logging
}
```

**Benefits:**
- Easy to understand and maintain
- Changes to notification logic don't affect payment logic
- Testable in isolation
- Reusable in different contexts

---

### 2. **Open/Closed Principle (OCP)**

Software entities should be **open for extension, closed for modification**.

**Example: Adding New Payment Methods**

```java
// CLOSED for modification: PaymentProcessor interface doesn't change
public interface PaymentProcessor {
    PaymentResult processPayment(Order order, Money amount);
    boolean canProcess(Order order, Money amount);
    String getPaymentMethodName();
}

// OPEN for extension: Easy to add new payment methods
public class CreditCardPayment implements PaymentProcessor { }
public class UpiPayment implements PaymentProcessor { }
public class NetBankingPayment implements PaymentProcessor { }

// New payment method can be added WITHOUT modifying existing code
public class WalletPayment implements PaymentProcessor {
    // New implementation
}

// Factory automatically supports new method
public static PaymentProcessor createPaymentProcessor(PaymentMethod method) {
    switch (method) {
        case CREDIT_CARD:
            return new CreditCardPayment();
        case UPI:
            return new UpiPayment();
        case NET_BANKING:
            return new NetBankingPayment();
        case WALLET:  // NEW - just add here
            return new WalletPayment();
    }
}
```

**Similarly for Discount Strategies:**
```java
// New discount strategies can be added
public class BlackFridayDiscount implements DiscountStrategy { }
public class ReferralDiscount implements DiscountStrategy { }
public class VIPDiscount implements DiscountStrategy { }
```

**Benefits:**
- Add new features without touching existing code
- Reduces risk of breaking existing functionality
- Easier to maintain and deploy

---

### 3. **Liskov Substitution Principle (LSP)**

Objects of superclasses **should be replaceable with objects of subclasses**.

**Example: Payment Processors**

```java
// All payment processors can substitute for PaymentProcessor interface
PaymentProcessor processor;

// Can use ANY implementation
processor = new CreditCardPayment();
processor = new UpiPayment();
processor = new NetBankingPayment();

// Code works with any implementation
PaymentResult result = processor.processPayment(order, amount);

// This principle ensures:
// - CreditCardPayment can be replaced with UpiPayment without breaking code
// - Each implementation respects the contract of PaymentProcessor
// - Contract violations are caught early
```

**Contract Rules:**
```java
public interface PaymentProcessor {
    // Every implementation must:
    // 1. Process payment successfully or return failure result
    // 2. Never throw unexpected exceptions
    // 3. Validate amount >= 0
    // 4. Return non-null PaymentResult
    PaymentResult processPayment(Order order, Money amount);
}
```

**Benefits:**
- Flexible design allows easy testing with different implementations
- Reduces dependencies on specific implementations
- Enables polymorphic design

---

### 4. **Interface Segregation Principle (ISP)**

Clients **shouldn't depend on interfaces they don't use**.

**Example: Segregated Payment Interfaces**

```java
// BAD: One large interface
public interface PaymentService {
    PaymentResult processPayment(Order order, Money amount);
    RefundResult refund(Order order, Money amount);
    boolean canProcess(Order order, Money amount);
    boolean canRefund(Order order);
    TransferResult transfer(String from, String to, Money amount);
    BalanceResult checkBalance(String accountId);
    // ... more methods
}

// GOOD: Segregated interfaces
public interface PaymentProcessor {
    PaymentResult processPayment(Order order, Money amount);
    boolean canProcess(Order order, Money amount);
    String getPaymentMethodName();
}

public interface RefundProcessor {
    RefundResult processRefund(Order order, Money amount);
    boolean canRefund(Order order);
}

// Clients depend only on what they need
public class OrderService {
    private PaymentProcessor paymentProcessor;  // Only needs payment
    // NOT dependent on refund if not using it
}

public class RefundService {
    private RefundProcessor refundProcessor;  // Only needs refund
    // NOT dependent on payment if not using it
}
```

**Benefits:**
- Lean dependencies
- Clients aren't forced to depend on methods they don't use
- Easier to test with minimal mocks
- More maintainable contracts

---

### 5. **Dependency Inversion Principle (DIP)**

High-level modules should **not depend on low-level modules**. Both should **depend on abstractions**.

**Example: Discount Strategies**

```java
// BAD: OrderService depends on concrete implementations
public class OrderService {
    void applyBestDiscount(Order order) {
        // Tightly coupled to concrete classes
        if (isLoyalCustomer(order.getCustomerId())) {
            applyLoyaltyDiscount(order);  // Hard-coded dependency
        } else if (isFestivalPeriod()) {
            applyFestivalDiscount(order);  // Hard-coded dependency
        }
    }
}

// GOOD: OrderService depends on abstraction (DiscountStrategy)
public class OrderProcessingFacade {
    private List<DiscountStrategy> discountStrategies;  // Abstraction!
    
    void applyBestDiscount(Order order) {
        for (DiscountStrategy strategy : discountStrategies) {
            if (strategy.isApplicable(order)) {
                Money discount = strategy.calculateDiscount(order);
                order.applyDiscount(discount);
                break;
            }
        }
    }
}

// Strategies are injected (externally provided)
List<DiscountStrategy> strategies = Arrays.asList(
    new FestivalDiscount(),
    new LoyaltyDiscount(loyaltyService),
    new CouponDiscount("WELCOME10", 0.10, minAmount)
);
OrderProcessingFacade facade = new OrderProcessingFacade(validator, strategies);
```

**Benefits:**
- Decoupled from concrete implementations
- Easy to add new strategies without modifying OrderService
- Testable with mock strategies
- Follows Open/Closed Principle

---

## Design Patterns

### 1. **Creational Patterns**

#### A. Factory Pattern

**Location:** `factory/PaymentProcessorFactory.java`

**Purpose:** Create payment processors without client knowing concrete classes.

```java
// Without factory: Client needs to know concrete classes
if ("CREDIT_CARD".equals(method)) {
    processor = new CreditCardPayment();
} else if ("UPI".equals(method)) {
    processor = new UpiPayment();
}

// With factory: Client just requests what it needs
PaymentProcessor processor = PaymentProcessorFactory.createPaymentProcessor(
    PaymentProcessorFactory.PaymentMethod.CREDIT_CARD
);
```

**Benefits:**
- Encapsulates object creation
- Centralizes creation logic
- Easy to add new payment methods
- Reduces coupling in client code

---

#### B. Builder Pattern

**Location:** `domain/Order.java`, `payment/PaymentResult.java`

**Purpose:** Construct complex objects step-by-step, ensuring validity.

```java
// Without builder: Constructor with many parameters
Order order = new Order("ORD-001", "CUST-001", items, amount, discount, status, ...);

// With builder: Clear, readable, optional parameters
Order order = new Order.Builder()
    .orderId("ORD-001")
    .customerId("CUST-001")
    .addItem(item1)
    .addItem(item2)
    .totalAmount(amount)
    .build();  // Validates at build time
```

**Benefits:**
- Enhanced readability
- Flexible parameter combinations
- Validation at build time
- Immutable objects after construction

---

### 2. **Structural Patterns**

#### A. Decorator Pattern

**Location:** `decorator/FraudCheckDecorator.java`, `decorator/LoggingDecorator.java`

**Purpose:** Add behavior dynamically without modifying original objects.

```java
// Base payment processor
PaymentProcessor base = new CreditCardPayment();

// Add fraud checking
PaymentProcessor withFraud = new FraudCheckDecorator(base);

// Add logging
PaymentProcessor withLogging = new LoggingDecorator(withFraud);

// Result: Credit card payment + fraud check + logging
PaymentResult result = withLogging.processPayment(order, amount);
```

**Benefits:**
- Add responsibilities without modifying original class
- Stack multiple decorators
- Single Responsibility: Each decorator handles one concern
- Composition over inheritance

---

#### B. Facade Pattern

**Location:** `facade/OrderProcessingFacade.java`

**Purpose:** Provide unified interface to complex subsystems.

```java
// Without facade: Client manages complexity
OrderValidator validator = setupValidationChain();
validator.validate(order);

PaymentProcessor processor = createPaymentProcessor(method);
FraudCheckDecorator fraudCheck = new FraudCheckDecorator(processor);
PaymentResult payment = fraudCheck.processPayment(order, amount);

// Notify observers
notificationObserver.update(event);
auditObserver.update(event);

// With facade: Simple high-level interface
OrderProcessingFacade facade = new OrderProcessingFacade(validator, strategies);
facade.registerObserver(new NotificationObserver());
facade.registerObserver(new AuditObserver());

// One call does everything
boolean success = facade.processOrder(order, paymentMethod);
```

**Benefits:**
- Hides complex subsystem interactions
- Provides simple API to clients
- Acts as single point of change for system coordination
- Reduces coupling between subsystems

---

### 3. **Behavioral Patterns**

#### A. Strategy Pattern

**Location:** `strategy/DiscountStrategy.java` and implementations

**Purpose:** Define family of algorithms, make them interchangeable.

```java
// Strategy interface
public interface DiscountStrategy {
    Money calculateDiscount(Order order);
    boolean isApplicable(Order order);
}

// Different strategies
DiscountStrategy festival = new FestivalDiscount();
DiscountStrategy loyalty = new LoyaltyDiscount(loyaltyService);
DiscountStrategy coupon = new CouponDiscount("WELCOME10", 0.10, minAmount);

// Use any strategy
Money discount = festival.calculateDiscount(order);
```

**Benefits:**
- Encapsulate algorithms
- Change algorithm at runtime
- Avoid multiple if-else chains
- Easy to test each strategy independently

---

#### B. Observer Pattern

**Location:** `observer/OrderObserver.java`, `observer/OrderObservable.java`

**Purpose:** Notify multiple objects of state changes without tight coupling.

```java
// Observable (subject) that changes state
OrderObservable facade = new OrderProcessingFacade(...);

// Observers that react to changes
OrderObserver notificationService = new NotificationObserver();
OrderObserver auditService = new AuditObserver();

// Register observers - observers listen for events
facade.registerObserver(notificationService);
facade.registerObserver(auditService);

// When state changes, all observers are notified
facade.notifyObservers(new OrderEvent("ORDER_CREATED", order, "..."));

// Output:
// - NotificationObserver sends email/SMS
// - AuditObserver logs to database
// - No tight coupling between observers
```

**Benefits:**
- Loose coupling between subject and observers
- Dynamic observer registration/unregistration
- Multiple observers can react to same event
- Observer doesn't need to know about other observers

---

#### C. Chain of Responsibility Pattern

**Location:** `chainOfResponsibility/OrderValidator.java`

**Purpose:** Pass request along chain of handlers until handled.

```java
// Setup chain of validators
OrderValidator fraudValidator = new FraudCheckValidator();
OrderValidator balanceValidator = new BalanceCheckValidator(accountService);
OrderValidator limitValidator = new TransactionLimitValidator();

// Chain them
fraudValidator.setNextValidator(balanceValidator);
balanceValidator.setNextValidator(limitValidator);

// Pass order through chain
boolean isValid = fraudValidator.validate(order);
// Order goes through: Fraud → Balance → Limit
```

**Flow:**
```
fraudValidator.validate()
  └─ If fails: return false
  └─ If passes: call balanceValidator.validate()
     └─ If fails: return false
     └─ If passes: call limitValidator.validate()
        └─ Return result
```

**Benefits:**
- Flexible handler composition
- Handlers don't know about each other
- Easy to add/remove handlers
- Order of processing can be changed

---

#### D. Command Pattern

**Location:** `command/OrderCommand.java` and implementations

**Purpose:** Encapsulate requests as objects, enabling queuing and undo.

```java
// Command interface
public interface OrderCommand {
    boolean execute();
    boolean undo();
}

// Concrete commands
OrderCommand processCommand = new ProcessOrderCommand(order);
OrderCommand completeCommand = new CompleteOrderCommand(order);

// Execute commands
processCommand.execute();  // Move to PROCESSING
completeCommand.execute(); // Move to COMPLETED

// Possible undo (if implemented)
processCommand.undo();     // Revert
```

**Benefits:**
- Encapsulate operations as objects
- Enable undo/redo
- Queue or schedule commands
- Decouple invoker from receiver

---

### 4. **Architectural Patterns**

#### A. Dependency Injection

Throughout the codebase, dependencies are injected rather than created:

```java
// Instead of creating dependencies internally
public class BalanceCheckValidator {
    private AccountBalanceService balanceService = new AccountBalanceServiceImpl();  // BAD
}

// Dependencies are injected
public class BalanceCheckValidator {
    private final AccountBalanceService balanceService;
    
    public BalanceCheckValidator(AccountBalanceService balanceService) {
        this.balanceService = balanceService;  // GOOD
    }
}

// Usage
AccountBalanceService service = new RealAccountService();  // Production
OrderValidator validator = new BalanceCheckValidator(service);

// Testing
AccountBalanceService mockService = mock(AccountBalanceService.class);
OrderValidator testValidator = new BalanceCheckValidator(mockService);
```

**Benefits:**
- Loose coupling
- Easy testing with mocks
- Flexible configuration
- Follows DIP principle

---

## Project Structure

```
src/main/java/com/example/ecommerce/
├── ECommerceOrderProcessingApplication.java  # Entry point - demonstrates all patterns
│
├── domain/                                   # Domain Layer
│   ├── Order.java                           # Main entity with Builder Pattern
│   ├── OrderItem.java                       # Item entity
│   ├── OrderStatus.java                     # State enum
│   └── Money.java                           # Value object for currency handling
│
├── payment/                                 # Payment Processing (Creational + DIP)
│   ├── PaymentProcessor.java               # Interface (DIP)
│   ├── RefundProcessor.java                # Segregated interface (ISP)
│   ├── CreditCardPayment.java              # Concrete implementation (OCP, LSP)
│   ├── UpiPayment.java                     # Alternative implementation (LSP)
│   ├── NetBankingPayment.java              # Alternative implementation (LSP)
│   ├── PaymentResult.java                  # Value object with Builder
│   └── RefundResult.java                   # Value object
│
├── factory/                                 # Factory Pattern (Creational)
│   └── PaymentProcessorFactory.java        # Centralized object creation
│
├── strategy/                               # Strategy Pattern (Behavioral)
│   ├── DiscountStrategy.java               # Strategy interface
│   ├── FestivalDiscount.java              # Concrete strategy
│   ├── LoyaltyDiscount.java               # Concrete strategy with DI
│   └── CouponDiscount.java                # Concrete strategy
│
├── decorator/                              # Decorator Pattern (Structural)
│   ├── FraudCheckDecorator.java           # Adds fraud checking
│   └── LoggingDecorator.java              # Adds logging
│
├── chainOfResponsibility/                # Chain of Responsibility (Behavioral)
│   ├── OrderValidator.java                # Validator interface
│   ├── AbstractOrderValidator.java        # Base class for chain
│   ├── FraudCheckValidator.java          # Concrete validator
│   ├── BalanceCheckValidator.java        # Concrete validator
│   └── TransactionLimitValidator.java    # Concrete validator
│
├── observer/                              # Observer Pattern (Behavioral)
│   ├── OrderObserver.java                # Observer interface
│   ├── OrderObservable.java              # Observable interface
│   ├── OrderEvent.java                    # Event object
│   ├── NotificationObserver.java         # Concrete observer
│   └── AuditObserver.java                # Concrete observer
│
├── command/                               # Command Pattern (Behavioral)
│   ├── OrderCommand.java                  # Command interface
│   ├── ProcessOrderCommand.java           # Concrete command
│   └── CompleteOrderCommand.java          # Concrete command
│
├── facade/                                # Facade Pattern (Structural)
│   └── OrderProcessingFacade.java        # Orchestrates subsystems
│
├── adapter/                               # Placeholder for Adapter Pattern
├── proxy/                                 # Placeholder for Proxy Pattern
├── config/                                # Configuration
├── util/                                  # Utilities
└── service/                               # Services

src/test/java/com/example/ecommerce/      # Unit Tests
├── PaymentProcessorTest.java             # Factory & Liskov Substitution tests
├── ChainOfResponsibilityTest.java       # Chain of Responsibility tests
└── StrategyPatternTest.java              # Strategy Pattern tests

pom.xml                                    # Maven configuration
README.md                                  # This file
```

---

## Building & Running

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Build
```bash
mvn clean compile
```

### Run Main Application
```bash
mvn exec:java -Dexec.mainClass="com.example.ecommerce.ECommerceOrderProcessingApplication"
```

### Run Tests
```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=PaymentProcessorTest

# With coverage
mvn test jacoco:report
```

---

## Code Walkthrough

### Scenario: Processing a Complete Order

**Step 1: Create Order (Builder Pattern)**
```java
Order order = new Order.Builder()
    .orderId("ORD-001")
    .customerId("CUST-100")
    .addItem(new OrderItem("PROD-001", "Laptop", 1, new Money(1000, Currency.USD)))
    .addItem(new OrderItem("PROD-002", "Mouse", 2, new Money(25, Currency.USD)))
    .totalAmount(new Money(1050, Currency.USD))
    .build();
```

**Step 2: Apply Discount Strategy**
```java
// Facade holds list of strategies
List<DiscountStrategy> strategies = Arrays.asList(
    new FestivalDiscount(),
    new LoyaltyDiscount(loyaltyService),
    new CouponDiscount("WELCOME", 0.10, minAmount)
);

// Applies first applicable strategy
for (DiscountStrategy strategy : strategies) {
    if (strategy.isApplicable(order)) {
        Money discount = strategy.calculateDiscount(order);
        order.applyDiscount(discount);
        break;
    }
}
```

**Step 3: Validate Order (Chain of Responsibility)**
```java
// Validation chained: Fraud → Balance → Limit
OrderValidator fraud = new FraudCheckValidator();
OrderValidator balance = new BalanceCheckValidator(accountService);
OrderValidator limit = new TransactionLimitValidator();

fraud.setNextValidator(balance);
balance.setNextValidator(limit);

if (!fraud.validate(order)) {
    // Validation failed at some point in chain
    order.markAsFailed();
    return false;
}
```

**Step 4: Process Payment (Decorator Pattern)**
```java
// Create base payment processor
PaymentProcessor baseProcessor = PaymentProcessorFactory.createPaymentProcessor(
    PaymentProcessorFactory.PaymentMethod.CREDIT_CARD
);

// Wrap with decorators
PaymentProcessor withFraud = new FraudCheckDecorator(baseProcessor);
PaymentProcessor withLogging = new LoggingDecorator(withFraud);

// Execute payment with all decorators applied
PaymentResult result = withLogging.processPayment(order, order.getTotalAmount());
```

**Decorator Chain Execution:**
```
withLogging.processPayment()
  └─ Log start, call next
  └─ withFraud.processPayment()
     └─ Check fraud score
     └─ If pass, call next
     └─ baseProcessor.processPayment()
        └─ Process with credit card
        └─ Return PaymentResult
     └─ Check result
     └─ Return result
  └─ Log result
  └─ Return result
```

**Step 5: Notify Observers (Observer Pattern)**
```java
// Register observers
facade.registerObserver(new NotificationObserver());  // Sends emails/SMS
facade.registerObserver(new AuditObserver());         // Logs audit trail

// When order state changes, notify all
facade.notifyObservers(new OrderEvent(
    "PAYMENT_SUCCESSFUL",
    order,
    "Payment completed with ID: " + result.getTransactionId()
));

// Result:
// - NotificationObserver sends customer notification
// - AuditObserver logs to audit database
// - Both happen independently (loose coupling)
```

**Step 6: Execute Command (Command Pattern)**
```java
// Encapsulate order completion as command
OrderCommand completeCommand = new CompleteOrderCommand(order);

// Execute command
boolean success = completeCommand.execute();

// Possible undo
if (needsReversal) {
    completeCommand.undo();
}
```

---

## Best Practices

### 1. Dependency Injection
Always inject dependencies through constructors, not create them internally:

```java
// BAD
public class PaymentService {
    private PaymentProcessor processor = new CreditCardPayment();
}

// GOOD
public class PaymentService {
    private final PaymentProcessor processor;
    
    public PaymentService(PaymentProcessor processor) {
        this.processor = processor;
    }
}
```

### 2. Program to Interfaces, Not Implementations
```java
// BAD
CreditCardPayment processor = new CreditCardPayment();

// GOOD
PaymentProcessor processor = factorycreatepaymentprocessor(...);
// Or
PaymentProcessor processor = new CreditCardPayment(); // Type is interface
```

### 3. Use Value Objects for Domain Concepts
```java
// BAD
Money amount = 100.50;  // Primitive - could be negative

// GOOD
Money amount = new Money(100.50, Currency.USD);  // Validated, typed
```

### 4. Builder for Complex Objects
```java
// BAD
Order order = new Order("ORD-001", "CUST-001", items, 1050, 0, 
                        OrderStatus.CREATED, LocalDateTime.now(), ...);

// GOOD
Order order = new Order.Builder()
    .orderId("ORD-001")
    .customerId("CUST-001")
    .addItems(items)
    .totalAmount(new Money(1050, Currency.USD))
    .build();
```

### 5. Immutable Value Objects
```java
// Money is immutable - operations return new instances
Money original = new Money(100, Currency.USD);
Money result = original.add(new Money(50, Currency.USD));
// original is still 100, result is 150
```

### 6. Segregate Interfaces
```java
// BAD: One large interface
public interface PaymentService {
    processPayment(...);
    refundPayment(...);
    transfer(...);
    checkBalance(...);
}

// GOOD: Segregated interfaces
public interface PaymentProcessor { processPayment(...); }
public interface RefundProcessor { refundPayment(...); }
public interface TransferService { transfer(...); }
public interface BalanceService { checkBalance(...); }
```

### 7. Composition Over Inheritance
```java
// BAD: Inheritance
public class LoggedPaymentProcessor extends CreditCardPayment { ... }

// GOOD: Composition (Decorator)
PaymentProcessor processor = new LoggingDecorator(new CreditCardPayment());
```

### 8. Single Responsibility
```java
// BAD: Multiple responsibilities
public class OrderProcessor {
    processPayment() { ... }
    sendEmail() { ... }
    saveToDatabase() { ... }
    checkFraud() { ... }
}

// GOOD: Single responsibility each
public class PaymentProcessor { processPayment() { ... } }
public class NotificationService { sendEmail() { ... } }
public class OrderRepository { saveToDatabase() { ... } }
public class FraudDetector { checkFraud() { ... } }
```

---

## Testing Approach

The project includes unit tests demonstrating:

### 1. Factory Pattern Testing
```java
@Test
public void testPaymentProcessorFactory() {
    PaymentProcessor creditCard = PaymentProcessorFactory
        .createPaymentProcessor(PaymentMethod.CREDIT_CARD);
    PaymentProcessor upi = PaymentProcessorFactory
        .createPaymentProcessor(PaymentMethod.UPI);
    
    assertNotEquals(creditCard.getClass(), upi.getClass());
}
```

### 2. Liskov Substitution Testing
```java
@Test
public void testPaymentProcessorSubstitutability() {
    PaymentProcessor[] processors = {
        new CreditCardPayment(),
        new UpiPayment(),
        new NetBankingPayment()
    };
    
    for (PaymentProcessor processor : processors) {
        assertTrue(processor.canProcess(order, amount));
        PaymentResult result = processor.processPayment(order, amount);
        assertTrue(result.isSuccess());
    }
}
```

### 3. Strategy Pattern Testing
```java
@Test
public void testStrategyInterchangeability() {
    DiscountStrategy loyaltyStrategy = new LoyaltyDiscount(loyaltyService);
    DiscountStrategy couponStrategy = new CouponDiscount("TEST", 0.10);
    
    Money discount1 = loyaltyStrategy.calculateDiscount(order);
    Money discount2 = couponStrategy.calculateDiscount(order);
    
    assertTrue(discount1.getAmount() >= 0);
    assertTrue(discount2.getAmount() >= 0);
}
```

### 4. Chain of Responsibility Testing
```java
@Test
public void testValidationChain() {
    FraudCheckValidator fraud = new FraudCheckValidator();
    BalanceCheckValidator balance = new BalanceCheckValidator(balanceService);
    
    fraud.setNextValidator(balance);
    
    order.setFraudScore(20);
    assertTrue(fraud.validate(order));
    
    order.setFraudScore(90);
    assertFalse(fraud.validate(order));
}
```

---

## Key Takeaways

### SOLID Principles in Practice
1. **SRP**: Each class has one responsibility - easy to understand and modify
2. **OCP**: Add new payment methods/strategies without changing existing code
3. **LSP**: Any PaymentProcessor implementation works interchangeably
4. **ISP**: Segregated interfaces - clients don't depend on unused methods
5. **DIP**: Depend on PaymentProcessor interface, not concrete classes

### Design Patterns Enable
1. **Flexibility**: Add new payment methods, validators, strategies at runtime
2. **Testability**: Mock dependencies, test in isolation
3. **Maintainability**: Clear separation of concerns
4. **Scalability**: Easy to add new features
5. **Reusability**: Patterns used across multiple features

### Real-World Applicability
This project demonstrates patterns used in production systems:
- Payment processing systems
- Order management platforms
- Notification services
- Fraud detection systems
- Audit logging systems

---

## Further Enhancements

Suggested additions to expand the project:

1. **Proxy Pattern**: Lazy-loading payment gateway
2. **Composite Pattern**: Hierarchical order items
3. **Adapter Pattern**: Third-party payment gateway integration
4. **Template Method Pattern**: Custom payment workflows
5. **State Pattern**: Explicit order state transitions
6. **Repository Pattern**: Data persistence
7. **Service Locator**: Dynamic service registration
8. **Event Sourcing**: Order event history

---

## References

- **SOLID Principles**: Robert C. Martin (Uncle Bob)
- **Design Patterns**: Gang of Four (GoF)
- **Clean Architecture**: Robert C. Martin
- **Refactoring**: Martin Fowler

---

## License

This educational project is provided as-is for learning purposes.

---

**Created**: March 11, 2026  
**Target**: Enterprise Java Backend Developers  
**Purpose**: Demonstration of SOLID Principles & Design Patterns in Production-Grade Code
