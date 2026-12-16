# Day 25 — Notification Lab (Spring DI, Lifecycle, Singleton vs Prototype)

## What This Demonstrates
1. **`NotificationSender`** interface with two Spring beans:
   - `EmailNotificationSender` (`@Primary`, default `singleton` scope)
   - `SmsNotificationSender` (`@Scope("prototype")`)
2. **Constructor Injection**: `NotificationCoordinator` injects `NotificationSender` (`@Primary` resolves to Email) and `@Qualifier("smsNotificationSender")` (resolves to SMS).
3. **Bean Lifecycle Logging**: Logs constructor, `BeanNameAware.setBeanName`, `@PostConstruct`, `InitializingBean.afterPropertiesSet`, `@PreDestroy`, and `DisposableBean.destroy`.
4. **Singleton vs Prototype**: Prints `System.identityHashCode(...)` for two lookups of each bean (`true` for Email singleton, `false` for SMS prototype).

## Run Command
```powershell
cd "Daily Task\Day 25"
mvn -o spring-boot:run
```
