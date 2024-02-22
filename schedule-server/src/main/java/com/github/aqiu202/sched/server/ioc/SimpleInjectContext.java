package com.github.aqiu202.sched.server.ioc;

import com.github.aqiu202.sched.core.util.ClassUtils;
import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.ReflectionUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.ioc.ex.*;
import com.github.aqiu202.sched.server.ioc.scan.BeanScanner;
import com.github.aqiu202.sched.server.ioc.scan.SimpleBeanScanner;
import com.github.aqiu202.sched.server.ioc.ex.*;

import javax.annotation.ManagedBean;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.Resource;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Provider;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimpleInjectContext implements InjectContext {

    private final Map<Class<?>, List<BeanWrapper>> beanMap = new ConcurrentHashMap<>();
    private final Map<String, Boolean> allBean = new ConcurrentHashMap<>();
    private final Map<String, BeanWrapper> beanNameMap = new ConcurrentHashMap<>();

    private final BeanScanner beanScanner = new SimpleBeanScanner();
    private final Stack<Class<?>> stack = new Stack<>();

    @Override
    public BeanScanner getBeanScanner() {
        return this.beanScanner;
    }

    @Override
    public BeanWrapper registerSingle(BeanWrapper beanWrapper) {
        this.allBean.putIfAbsent(beanWrapper.getBeanName(), true);
        String beanName = beanWrapper.getBeanName();
        if (beanNameMap.containsKey(beanName)) {
            throw new RepeatBeanException(String.format("bean[%s]已存在", beanName));
        }
        this.beanNameMap.put(beanName, beanWrapper);
        Class<?>[] types = beanWrapper.getTypes();
        for (Class<?> type : types) {
            beanMap.compute(type, (k, v) -> {
                if (v == null) {
                    v = new ArrayList<>();
                }
                v.add(beanWrapper);
                return v;
            });
        }
        return beanWrapper;
    }

    @Nonnull
    @Override
    public Object findSingle(String beanName) {
        return this.findWrapper(beanName).getBean();
    }

    @Nonnull
    @Override
    public <T> T findSingle(Class<T> type) {
        return (T) this.findSingleWrapper(type).getBean();
    }

    @Nonnull
    @Override
    public <T> List<T> findBeans(Class<T> type) {
        List<BeanWrapper> bws = this.findWrapper(type);
        if (CollectionUtils.isEmpty(bws)) {
            return new ArrayList<>();
        }
        return bws.stream()
                .map(bw -> (T) bw.getBean())
                .collect(Collectors.toList());
    }

    @Override
    public <T> Map<String, T> findBeansWithMap(Class<T> type) {
        List<BeanWrapper> bws = this.findWrapper(type);
        if (CollectionUtils.isEmpty(bws)) {
            return new LinkedHashMap<>();
        }
        return bws.stream()
                .collect(Collectors.toMap(BeanWrapper::getBeanName, (bw) -> (T) bw.getBean()));
    }

    @Override
    public Set<Class<?>> findAllType() {
        return this.beanMap.keySet();
    }

    @Override
    public Set<Object> findAllObject() {
        return this.beanNameMap.values().stream().map(BeanWrapper::getBean)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Override
    public void inject(Object target) {
        Class<?> c = target.getClass();
        // 字段注入
        List<Field> fields = ReflectionUtils
                .getAllField(c, ReflectionUtils.ScanDirection.DIRECTION_PARENT_FIRST)
                .stream().filter(this::isInjectable)
                .collect(Collectors.toList());
        for (Field field : fields) {
            this.inject(target, field);
        }
        // setter方法注入
        List<Method> methods = ReflectionUtils
                .getAllMethod(c, ReflectionUtils.ScanDirection.DIRECTION_PARENT_FIRST)
                .stream()
                .filter(this::isInjectable)
                .collect(Collectors.toList());
        for (Method method : methods) {
            this.inject(target, method);
        }
    }

    private boolean isInjectableElement(AnnotatedElement element) {
        return ReflectionUtils.hasAnnotationPresent(element, Inject.class, Resource.class);
    }

    protected boolean isInjectable(Field field) {
        return this.isInjectableElement(field);
    }

    protected boolean isInjectable(Method method) {
        return this.isInjectableElement(method)
                && method.getName().startsWith("set")
                && method.getParameterCount() == 1;
    }

    protected boolean isInjectable(Constructor<?> constructor) {
        return this.isInjectableElement(constructor);
    }

    protected String getBeanName(AnnotatedElement element) {
        String beanName = null;
        if (ReflectionUtils.isAnnotationPresent(element, Named.class)) {
            beanName = ReflectionUtils.getAnnotation(element, Named.class).value();
        }
        if (StringUtils.isBlank(beanName)) {
            if (element instanceof Class<?>) {
                if (ReflectionUtils.isAnnotationPresent(element, ManagedBean.class)) {
                    beanName = ReflectionUtils.getAnnotation(element, ManagedBean.class).value();
                }
                if (StringUtils.isBlank(beanName)) {
                    beanName = ClassUtils.beanName(((Class<?>) element));
                }
            }
        }
        return beanName;
    }

    protected Class<?> findType(AnnotatedElement element) {
        if (element instanceof Field) {
            return this.findPropertyType(((Field) element));
        } else if (element instanceof Method) {
            return this.findPropertyType(((Method) element));
        }
        Class<?> type = this.findTypeWithAnnotation(element);
        if (type != null) {
            if (element instanceof Parameter) {
                return ((Parameter) element).getType();
            }
        }
        return type;
    }

    protected Class<?> findPropertyType(Field field) {
        Class<?> type = this.findTypeWithAnnotation(field);
        if (type == null) {
            type = field.getType();
        }
        return type;
    }

    protected Class<?> findPropertyType(Method setter) {
        Class<?> type = this.findTypeWithAnnotation(setter);
        if (type == null) {
            type = setter.getParameterTypes()[0];
        }
        return type;
    }

    protected Class<?> findTypeWithAnnotation(AnnotatedElement element) {
        if (ReflectionUtils.isAnnotationPresent(element, Resource.class)) {
            Resource resource = ReflectionUtils.getAnnotation(element, Resource.class);
            if (!Object.class.equals(resource.type())) {
                return resource.type();
            }
        }
        return null;
    }

    protected Object findValue(AnnotatedElement element, Type type) {
        Class<?> elementType = this.findType(element);
        String beanName = this.getBeanName(element);
        Class<?> beanType = this.findValueType(type);
        List<BeanWrapper> bws;
        if (ClassUtils.isCollection(elementType)
                || ClassUtils.isMap(elementType)) {
            if (StringUtils.isNotBlank(beanName)) {
                try {
                    bws = Collections.singletonList(this.findWrapper(beanName));
                } catch (NoSuchBeanException e) {
                    bws = Collections.emptyList();
                }
            } else {
                bws = this.findWrapper(beanType);
            }
        } else {
            BeanWrapper bw;
            if (StringUtils.isNotBlank(beanName)) {
                bw = this.findWrapper(beanName);
            } else {
                bw = this.findSingleWrapper(elementType);
            }
            bws = Collections.singletonList(bw);
        }
        return this.wrapValue(bws, elementType);
    }

    protected Object wrapValue(List<BeanWrapper> bws, Class<?> wrapperType) {
        if (bws == null) {
            return null;
        }
        if (ClassUtils.isCollection(wrapperType)) {
            Stream<Object> os = bws.stream().map(BeanWrapper::getBean);
            if (List.class.isAssignableFrom(wrapperType)) {
                return Collections.unmodifiableList(os.collect(Collectors.toList()));
            } else if (SortedSet.class.isAssignableFrom(wrapperType)) {
                return Collections.unmodifiableSortedSet(os.collect(Collectors.toCollection(TreeSet::new)));
            } else if (Set.class.isAssignableFrom(wrapperType)) {
                return Collections.unmodifiableSet((Set<Object>) os.collect(Collectors.toCollection(LinkedHashSet::new)));
            } else {
                // 暂不支持其他集合类型注入
                return null;
            }
        } else if (ClassUtils.isMap(wrapperType)) {
            return Collections.unmodifiableMap(bws.stream().collect(Collectors.toMap(BeanWrapper::getBeanName, BeanWrapper::getBean)));
        } else {
            Object bean = bws.get(0).getBean();
            if (Optional.class.isAssignableFrom(wrapperType)) {
                return Optional.of(bean);
            } else if (Provider.class.isAssignableFrom(wrapperType)) {
                return (Provider<?>) () -> bean;
            } else if (Supplier.class.isAssignableFrom(wrapperType)) {
                return (Supplier<?>) () -> bean;
            }
            return bean;
        }
    }

    @Nullable
    @Override
    public BeanWrapper getWrapper(String beanName) {
        return this.beanNameMap.get(beanName);
    }

    @Nonnull
    @Override
    public BeanWrapper findWrapper(String beanName) {
        BeanWrapper beanWrapper = this.getWrapper(beanName);
        if (beanWrapper == null) {
            throw new NoSuchBeanException(String.format("bean[%s]不存在", beanName));
        }
        return beanWrapper;
    }

    @Nullable
    @Override
    public List<BeanWrapper> findWrapper(Class<?> type) {
        return this.beanMap.get(type);
    }

    @Override
    public boolean containsBean(String beanName) {
        return this.beanNameMap.containsKey(beanName);
    }

    @Nonnull
    @Override
    public BeanWrapper findSingleWrapper(Class<?> type) {
        List<BeanWrapper> wrappers = this.findWrapper(type);
        if (CollectionUtils.isEmpty(wrappers)) {
            throw new NoSuchBeanException(String.format("bean类型[%s]不存在", type.getName()));
        }
        if (wrappers.size() > 1) {
            throw new UniqueBeanException(String.format("类型[%s]的bean存在多个", type.getName()));
        }
        return wrappers.get(0);
    }

    protected void inject(Object target, Field field) {
        Object fieldValue = this.findFieldValue(field);
        if (fieldValue != null) {
            ReflectionUtils.setValue(target, field, fieldValue);
        } else {
            throw new NoSuchBeanException(String.format("bean[%s]不存在--类%s的%s字段",
                    this.getBeanName(field), target.getClass().getName(), field.getName()));
        }
    }

    protected void inject(Object target, Method method) {
        Object fieldValue = this.findSetterValue(method);
        if (fieldValue != null) {
            ReflectionUtils.invokeMethod(method, target, fieldValue);
        } else {
            throw new NoSuchBeanException(String.format("bean[%s]不存在--类%s的%s方法", this.getBeanName(method),
                    target.getClass().getName(), method.getName()));
        }
    }

    protected Object findFieldValue(Field field) {
        return this.findValue(field, field.getGenericType());
    }

    protected Object findSetterValue(Method method) {
        return this.findValue(method, method.getParameters()[0].getParameterizedType());
    }

    @Override
    public List<BeanWrapper> initialize(Class<?>[] classes) {
        String[] beanNames = new String[classes.length];
        for (int i = 0; i < classes.length; i++) {
            Class<?> c = classes[i];
            String beanName = this.getBeanName(c);
            this.allBean.putIfAbsent(beanName, true);
            this.beanMap.compute(c, (k, v) -> {
                if (v == null) {
                    v = new ArrayList<>();
                }
                return v;
            });
            beanNames[i] = beanName;
        }
        List<BeanWrapper> bws = new ArrayList<>();
        for (int i = 0; i < classes.length; i++) {
            Class<?> type = classes[i];
            String beanName = beanNames[i];
            BeanWrapper existsBean = this.getWrapper(beanName);
            if (existsBean != null) {
                bws.add(existsBean);
                continue;
            }
            bws.add(this.initialize(type));
        }
        this.findAllObject().forEach(this::inject);
        return bws;
    }

    public BeanWrapper initialize(Class<?> c) {
        Constructor<?> constructor = this.findInjectableConstructor(c);
        if (constructor != null) {
            this.stack.push(c);
            ReflectionUtils.makeAccessible(constructor);
            String beanName = this.getBeanName(c);
            Object[] args = new Object[constructor.getParameterCount()];
            Parameter[] parameters = constructor.getParameters();
            for (int i = 0; i < parameters.length; i++) {
                Parameter parameter = parameters[i];
                String bn = this.getBeanName(parameter);
                Class<?> parameterType = parameter.getType();
                Class<?> type = this.findValueType(parameter.getParameterizedType());
                if (StringUtils.isNotBlank(bn)) {
                    if (!this.allBean.containsKey(bn)) {
                        throw new NoSuchBeanException(String.format("bean[%s]不存在", bn));
                    }
                } else {
                    if (!this.beanMap.containsKey(type)) {
                        throw new NoSuchBeanException(String.format("bean[%s]不存在", type.getName()));
                    }
                }
                if (this.stack.contains(type)) {
                    throw new CircularDependencyException(String.format("bean[%s]存在循环依赖", type.getName()));
                }
                this.stack.push(type);
                List<BeanWrapper> bws;
                if (ClassUtils.isCollection(parameterType)
                        || ClassUtils.isMap(parameterType)) {
                    if (StringUtils.isNotBlank(bn)) {
                        try {
                            bws = Collections.singletonList(this.findWrapper(bn));
                        } catch (NoSuchBeanException e) {
                            // 如果不存在符合bean名称的bean，获取该bean类上配置的名称是否与bean名称相同
                            String cbn = this.getBeanName(type);
                            //相同则初始化（因为有依赖关系）
                            if (StringUtils.equals(cbn, bn)) {
                                bws = Collections.singletonList(this.initializeAndRegister(type));
                            } else {
                                // 否则无依赖不初始化，返回空集合
                                bws = Collections.emptyList();
                            }
                        }
                    } else {
                        bws = this.findWrapper(type);
                        if (CollectionUtils.isEmpty(bws)) {
                            bws = Collections.singletonList(this.initializeAndRegister(type));
                        }
                    }
                } else {
                    BeanWrapper bw;
                    if (StringUtils.isNotBlank(bn)) {
                        try {
                            bw = this.findWrapper(bn);
                        } catch (NoSuchBeanException e) {
                            // 如果不存在符合bean名称的bean，获取该bean类上配置的名称是否与bean名称相同
                            String cbn = this.getBeanName(type);
                            if (StringUtils.equals(cbn, bn)) {
                                bw = this.initializeAndRegister(type);
                            } else {
                                throw e;
                            }
                        }
                    } else {
                        try {
                            bw = this.findSingleWrapper(type);
                        } catch (NoSuchBeanException e) {
                            bw = this.initializeAndRegister(type);
                        }
                    }
                    bws = Collections.singletonList(bw);
                }
                args[i] = this.wrapValue(bws, parameterType);
                this.stack.pop();
            }
            this.stack.pop();
            return this.registerSingle(beanName, ReflectionUtils.newInstance(constructor, args));
        } else {
            throw new CannotInstanceException("无法实例化" + c.getName());
        }
    }

    protected BeanWrapper initializeAndRegister(Class<?> beanType) {
        BeanWrapper bw = this.initialize(beanType);
        this.registerSingle(bw);
        return bw;
    }

    protected Constructor<?> findInjectableConstructor(Class<?> c) {
        return Arrays.stream(ReflectionUtils.getDeclaredConstructors(c))
                .filter(this::isInjectable)
                .findFirst()
                .orElseGet(() -> ReflectionUtils.getDefaultConstructor(c));
    }

    protected Class<?> findValueType(Type type) {
        if (ClassUtils.isActualType(type)) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Class<?> rawType = (Class<?>) parameterizedType.getRawType();
            Type resultType;
            if (Provider.class.isAssignableFrom(rawType)) {
                resultType = ClassUtils.getActualType(parameterizedType, 0);
            } else {
                resultType = ClassUtils.findValueType(parameterizedType);
            }
            if (resultType instanceof Class) {
                return (Class<?>) resultType;
            }
        } else if (type instanceof Class) {
            return (Class<?>) type;
        }
        return null;
    }

}
