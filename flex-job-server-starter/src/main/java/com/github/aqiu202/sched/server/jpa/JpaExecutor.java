package com.github.aqiu202.sched.server.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

public class JpaExecutor {

    private final EntityManagerFactory entityManagerFactory;

    public JpaExecutor(EntityManagerFactory emf) {
        this.entityManagerFactory = emf;
    }

    public void persist(Object entity) {
        EntityManager entityManager = this.buildNewEntityManager();
        try {
            this.executeInTransaction(entityManager.getTransaction(),
                    () -> entityManager.persist(entity)
            );
        } finally {
            entityManager.close();
        }
    }

    public void merge(Object entity) {
        EntityManager entityManager = this.buildNewEntityManager();
        try {
            this.executeInTransaction(entityManager.getTransaction(),
                    () -> entityManager.merge(entity)
            );
        } finally {
            entityManager.close();
        }
    }

    public void remove(Object entity) {
        EntityManager entityManager = this.buildNewEntityManager();
        try {
            this.executeInTransaction(entityManager.getTransaction(),
                    () -> {
                        entityManager.merge(entity);
                        entityManager.remove(entity);
                    }
            );
        } finally {
            entityManager.close();
        }
    }

    public <T> T findOne(Class<T> entityClass, Object primaryKey) {
        EntityManager entityManager = this.buildNewEntityManager();
        try {
            return entityManager.find(entityClass, primaryKey);
        } finally {
            entityManager.close();
        }
    }

    public <T> JpaQuery<T> forQuery(Class<T> entityClass) {
        EntityManager entityManager = this.buildNewEntityManager();
        return new JpaQuery<>(entityManager, entityClass);
    }

    public <T> JpaQuery<T> forQuery(EntityManager entityManager, Class<T> entityClass) {
        return new JpaQuery<>(entityManager, entityClass, false);
    }

    public <T> JpaUpdate<T> forUpdate(Class<T> entityClass) {
        return new JpaUpdate<>(this.buildNewEntityManager(), entityClass);
    }

    public <T> JpaDelete<T> forDelete(Class<T> entityClass) {
        return new JpaDelete<>(this.buildNewEntityManager(), entityClass);
    }

    public <T> JpaUpdate<T> forUpdate(EntityManager entityManager, Class<T> entityClass) {
        return new JpaUpdate<>(entityManager, entityClass, false);
    }

    public <T> JpaDelete<T> forDelete(EntityManager entityManager, Class<T> entityClass) {
        return new JpaDelete<>(entityManager, entityClass, false);
    }

    public EntityManager buildNewEntityManager() {
        return this.entityManagerFactory.createEntityManager();
    }

    public void executeInTransaction(EntityTransaction transaction, Runnable runnable) {
        transaction.begin();
        try {
            runnable.run();
            // 提交事务
            transaction.commit();
        } catch (Exception e) {
            // 如果出现异常，回滚事务
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException(e);
        }
    }

    public static class TransactionHolder {
        private static final ThreadLocal<EntityTransaction> transactions = new ThreadLocal<>();

        public static boolean hasTransaction() {
            return getTransaction() != null;
        }

        public static void setTransaction(EntityTransaction transaction) {
            transactions.set(transaction);
        }

        public static EntityTransaction getTransaction() {
            return transactions.get();
        }

        public static void removeTransaction() {
            transactions.remove();
        }

        public static void begin() {
            EntityTransaction transaction = getTransaction();
            if (transaction != null) {
                transaction.begin();
            }
        }

        public static void commit() {
            EntityTransaction transaction = getTransaction();
            if (transaction != null) {
                transaction.commit();
            }
        }

        public static void rollback() {
            EntityTransaction transaction = getTransaction();
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }

    }

}
