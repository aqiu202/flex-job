package com.github.aqiu202.sched.server.ioc;

import com.github.aqiu202.sched.server.ioc.scan.BeanScanner;
import com.github.aqiu202.sched.server.ioc.scan.SimpleBeanScanner;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface InjectContext {

    default BeanWrapper registerSingle(Object obj) {
        return this.registerSingle(new BeanWrapper(obj));
    }

    default BeanWrapper registerSingle(String beanName, Object obj) {
        return this.registerSingle(new BeanWrapper(beanName, obj));
    }

    BeanWrapper registerSingle(BeanWrapper beanWrapper);

    @Nonnull
    Object findSingle(String beanName);

    @Nonnull
    <T> T findSingle(Class<T> type);

    @Nonnull
    <T> List<T> findBeans(Class<T> type);

    <T> Map<String, T> findBeansWithMap(Class<T> type);

    Set<Class<?>> findAllType();

    Set<Object> findAllObject();

    @Nullable
    BeanWrapper getWrapper(String beanName);

    @Nonnull
    BeanWrapper findWrapper(String beanName);

    @Nullable
    List<BeanWrapper> findWrapper(Class<?> type);

    @Nonnull
    BeanWrapper findSingleWrapper(Class<?> type);

    boolean containsBean(String beanName);

    void inject(Object target);

    default BeanScanner getBeanScanner() {
        return new SimpleBeanScanner();
    }

    List<BeanWrapper> initialize(Class<?>[] classes);

    default List<BeanWrapper> addPackage(String packageName, boolean recursive) {
        return this.initialize(this.getBeanScanner().scanBeans(packageName, recursive).toArray(new Class[0]));
    }
    default List<BeanWrapper> addPackage(String packageName) {
        return this.addPackage(packageName, true);
    }
}
