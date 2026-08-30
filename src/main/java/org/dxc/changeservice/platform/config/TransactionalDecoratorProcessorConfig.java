package org.dxc.changeservice.platform.config;

import org.aopalliance.intercept.MethodInterceptor;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Role;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Applies transaction boundaries to command-handler adapter beans without introducing framework
 * annotations into the application layer.
 */
@Component
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class TransactionalDecoratorProcessorConfig implements BeanPostProcessor {

    private final ObjectProvider<TransactionTemplate> transactionTemplateProvider;

    public TransactionalDecoratorProcessorConfig(ObjectProvider<TransactionTemplate> transactionTemplateProvider) {
        this.transactionTemplateProvider = transactionTemplateProvider;
    }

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
