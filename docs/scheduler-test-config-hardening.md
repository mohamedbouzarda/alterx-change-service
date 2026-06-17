# Scheduler And Test Configuration Hardening

This document explains the production and test configuration changes made around
scheduled jobs, the outbox relay, Kotlin bytecode target, and Hibernate dialect
configuration.

## Why This Was Needed

During the full integration test run, the application context test started the
whole Spring Boot application. Because scheduling was enabled, background jobs
could run while the test context was starting or shutting down.

That is risky in tests because scheduled jobs are not part of a simple
`contextLoads` test. They can:

- query a Testcontainers database while it is being closed
- publish outbox messages unexpectedly
- create noisy logs
- make tests flaky

The fix is to make scheduled infrastructure jobs explicitly configurable, then
turn them off in the `test` profile.

## 1. Scheduler Enable Switches

### What Changed

The auto-reject assignment timeout job now has an enable switch:

```java
@Component
@ConditionalOnProperty(
        prefix = "scheduler.auto-reject-actions",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AutoRejectAssignmentTimeoutJob {
    // ...
}
```

The outbox relay job now has an enable switch:

```java
@Component
@ConditionalOnProperty(
        prefix = "outbox.relay",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class KafkaOutboxPublisherJob {
    // ...
}
```

### What It Means

`@ConditionalOnProperty` tells Spring:

```text
Create this bean only if this property has the expected value.
```

For example:

```yaml
scheduler:
  auto-reject-actions:
    enabled: true
```

means the auto-reject job is active.

But:

```yaml
scheduler:
  auto-reject-actions:
    enabled: false
```

means Spring will not create the scheduled job bean.

### Why `matchIfMissing = true`

This keeps production behavior backward-compatible.

If the property is missing, the job still runs:

```java
matchIfMissing = true
```

So production defaults stay safe:

```text
missing enabled property -> job enabled
```

The job is disabled only when we explicitly set:

```yaml
enabled: false
```

## 2. Corrected `HardDeleteExpiredChangesJob` Property Prefix

### What Was Wrong

The hard-delete job had this condition:

```java
@ConditionalOnProperty(
        prefix = "hard-delete-changes.retention",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
```

But the real configuration lives under:

```yaml
scheduler:
  hard-delete-changes:
    retention:
      enabled: true
```

So the Java condition was checking the wrong property path.

### What Was Fixed

The prefix was corrected to:

```java
@ConditionalOnProperty(
        prefix = "scheduler.hard-delete-changes.retention",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
```

### Why It Matters

Before the fix, this setting would not disable the job:

```yaml
scheduler:
  hard-delete-changes:
    retention:
      enabled: false
```

because the Java code was looking for:

```yaml
hard-delete-changes:
  retention:
    enabled: false
```

After the fix, the Java code and YAML structure match.

## 3. Test Profile Disables Schedulers, Outbox Relay, And Retention

### What Changed

The `application-test.yaml` file now disables background infrastructure:

```yaml
scheduler:
  auto-reject-actions:
    enabled: false
  hard-delete-changes:
    retention:
      enabled: false

outbox:
  relay:
    enabled: false
  retention:
    enabled: false

idempotency:
  retention:
    enabled: false
```

### Why This Is Correct

Most tests should control exactly what they execute.

For example, this test:

```java
@SpringBootTest
class ChangeServiceApplicationIT {

    @Test
    void given_application_context_when_started_then_all_required_beans_are_loaded() {
    }
}
```

should verify:

```text
Can the Spring context start?
```

It should not accidentally also run:

```text
auto-reject assignments
outbox relay
outbox cleanup
processed-message cleanup
hard-delete cleanup
```

Those jobs already have their own focused tests. Keeping them disabled in the
test profile makes the test suite more deterministic.

### Production Still Enables Them

The production/default config keeps the jobs enabled:

```yaml
scheduler:
  auto-reject-actions:
    enabled: true
    delay-ms: 100000
  hard-delete-changes:
    retention:
      enabled: true

outbox:
  relay:
    enabled: true
    delay-ms: 5000
  retention:
    enabled: true
```

So this change does not remove production behavior. It only gives us a clean way
to disable background jobs when needed.

## 4. Kotlin `jvmTarget` Cleanup

### What Was Changed

The Kotlin Maven plugin previously used:

```xml
<jvmTarget>1.8</jvmTarget>
```

The project Java version is:

```xml
<java.version>21</java.version>
```

So the Kotlin target was changed to:

```xml
<jvmTarget>${java.version}</jvmTarget>
```

### Why This Is Better

The project is built for Java 21. Keeping Kotlin configured for Java 8 is
confusing and can create inconsistent bytecode targets if Kotlin code is added
later.

Now both Java and Kotlin agree:

```text
Java target  -> 21
Kotlin target -> 21
```

Even though the project currently has no Kotlin source files, this keeps the
build configuration consistent.

## 5. Hibernate Dialect Cleanup

### What Was Removed

The application config previously set:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

This was removed.

### Why It Was Removed

Hibernate 6 can detect the PostgreSQL dialect automatically from the database
connection.

During tests, Hibernate logged a warning saying that the PostgreSQL dialect does
not need to be specified explicitly.

So the config now keeps the useful Hibernate settings:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        default_schema: public
        jdbc.batch_size: 50
        order_inserts: true
        order_updates: true
```

but removes the redundant dialect setting.

## Final Result

These changes make the project safer and cleaner:

- production schedulers are still enabled by default
- tests can disable background jobs explicitly
- the hard-delete job now reads the correct property
- integration tests avoid accidental scheduler side effects
- Java and Kotlin build targets are aligned
- Hibernate config is less noisy

The behavior is controlled by configuration, not by changing business logic.
