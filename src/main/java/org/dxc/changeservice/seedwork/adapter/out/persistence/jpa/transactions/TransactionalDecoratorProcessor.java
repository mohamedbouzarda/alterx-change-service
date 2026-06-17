package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.transactions;

import org.aopalliance.intercept.MethodInterceptor;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Role;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
/**
 * Contract for transactional decorator processor.
 */

@Component
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class TransactionalDecoratorProcessor implements BeanPostProcessor {

    private final ObjectProvider<TransactionTemplate> transactionTemplateProvider;
    /**
     * Initializes TransactionalDecoratorProcessor with its required collaborators.
     *
     * @param transactionTemplateProvider transaction template provider
     */

    public TransactionalDecoratorProcessor(ObjectProvider<TransactionTemplate> transactionTemplateProvider) {
        this.transactionTemplateProvider = transactionTemplateProvider;
    }
    /**
     * Wraps eligible application handlers with transaction-aware decorators after bean initialization.
     *
     * @param bean bean
     * @param beanName bean name
     * @return result
     */

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // Find any bean that is a Command Handler
        if (bean instanceof IReturnCommandHandler<?, ?> || bean instanceof IVoidCommandHandler<?>) {

            // Create a dynamic proxy that implements ALL the original interfaces (like IAddActionHandler)
            ProxyFactory factory = new ProxyFactory(bean);

            // Add the Transactional Interceptor
            factory.addAdvice((MethodInterceptor) invocation -> {
                // Only wrap the actual 'handle' method in a transaction
                if ("handle".equals(invocation.getMethod().getName())) {
                    return transactionTemplateProvider.getObject().execute(status -> {
                        try {
                            return invocation.proceed();
                        } catch (RuntimeException | Error e) {
                            throw e; // Let application exceptions pass through natively
                        } catch (Throwable e) {
                            throw new RuntimeException("Unexpected error in transactional proxy", e);
                        }
                    });
                }
                // For any other methods (like toString, equals), just proceed normally
                return invocation.proceed();
            });

            return factory.getProxy();
        }

        return bean;
    }
}
