package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.adapter.in;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedCommand;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.in.ITryMarkAsProcessedHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.lang.reflect.Method;
/**
 * Inbound adapter that triggers the idempotent consumer aspect use case.
 *
 * @author SAADEN Yassin
 */

@Aspect
@Component
public class IdempotentConsumerAspect {

    private static final Logger log = LoggerFactory.getLogger(IdempotentConsumerAspect.class);

    private final ITryMarkAsProcessedHandler handler;
    private final TransactionOperations transactionOperations;
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer parameterNameDiscoverer =
            new DefaultParameterNameDiscoverer();
    /**
     * Initializes IdempotentConsumerAspect with its required collaborators.
     *
     * @param handler handler
     * @param transactionOperations transaction operations
     */

    public IdempotentConsumerAspect(ITryMarkAsProcessedHandler handler,
                                    TransactionOperations transactionOperations) {
        this.handler = handler;
        this.transactionOperations = transactionOperations;
    }
    /**
     * Applies idempotency protection around an annotated consumer method.
     *
     * @param joinPoint join point
     * @param idempotentConsumer idempotent consumer
     * @return result
     */

    @Around("@annotation(idempotentConsumer)")
    public Object deduplicate(ProceedingJoinPoint joinPoint, IdempotentConsumer idempotentConsumer)
            throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(
                joinPoint.getTarget(),
                method,
                joinPoint.getArgs(),
                parameterNameDiscoverer
        );

        String messageId = expressionParser.parseExpression(idempotentConsumer.key())
                .getValue(context, String.class);

        if (messageId == null || messageId.isBlank()) {
            throw new IllegalArgumentException("@IdempotentConsumer key must resolve to a non-empty String");
        }

        try {
            return transactionOperations.execute(status -> {
                if (handler.handle(new TryMarkAsProcessedCommand(messageId))) {
                    log.warn("Duplicate message [{}] received by {}.{}; skipping.",
                            messageId,
                            method.getDeclaringClass().getSimpleName(),
                            method.getName());
                    return null;
                }

                try {
                    return joinPoint.proceed();
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable e) {
                    throw new IdempotentConsumerInvocationException(e);
                }
            });
        } catch (IdempotentConsumerInvocationException e) {
            throw e.getCause();
        }
    }

    private static final class IdempotentConsumerInvocationException extends RuntimeException {

        private IdempotentConsumerInvocationException(Throwable cause) {
            super(cause);
        }
    }
}
