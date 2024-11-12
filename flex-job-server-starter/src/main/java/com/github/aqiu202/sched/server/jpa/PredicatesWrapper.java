package com.github.aqiu202.sched.server.jpa;

import javax.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public abstract class PredicatesWrapper<T> {

    protected final List<PredicateInfo> predicates = new ArrayList<>();

    protected abstract Root<?> getRoot();

    protected abstract CriteriaBuilder getCriteriaBuilder();

    protected Path<?> buildPath(String pathString) {
        return this.buildPath(this.getRoot(), pathString);
    }

    protected Path<?> buildPath(Root<?> root, String pathString) {
        String[] paths = pathString.split("\\.");
        Path<?> targetPath = null;
        for (String s : paths) {
            if (targetPath == null) {
                targetPath = root.get(s);
            } else {
                targetPath = targetPath.get(s);
            }
        }
        return targetPath;
    }

    private PredicateInfo buildPredicateInfo(String pathString, Logic logic, Object value) {
        return new PredicateInfo(pathString, logic, value);
    }

    protected Predicate buildPredicate(Root<?> root, PredicateInfo predicateInfo) {
        if (predicateInfo instanceof OrPredicateInfo) {
            OrPredicateInfo orPredicateInfo = (OrPredicateInfo) predicateInfo;
            return this.getCriteriaBuilder().or(
                    Arrays.stream(orPredicateInfo.getPredicates())
                            .map(pi -> this.buildPredicate(root, pi))
                            .toArray(Predicate[]::new));
        }
        if (predicateInfo instanceof AndPredicateInfo) {
            AndPredicateInfo andPredicateInfo = (AndPredicateInfo) predicateInfo;
            return this.getCriteriaBuilder().and(
                    Arrays.stream(andPredicateInfo.getPredicates())
                            .map(pi -> this.buildPredicate(root, pi))
                            .toArray(Predicate[]::new));
        }
        String pathString = predicateInfo.getPathString();
        Path<?> path = this.buildPath(root, pathString);
        Logic logic = predicateInfo.getLogic();
        Object value = predicateInfo.getValue();
        CriteriaBuilder criteriaBuilder = this.getCriteriaBuilder();
        switch (logic) {
            case eq:
                return criteriaBuilder.equal(path, value);
            case neq:
                return criteriaBuilder.notEqual(path, value);
            case lt:
                return criteriaBuilder.lessThan((Path<Comparable>) path, (Comparable) value);
            case gt:
                return criteriaBuilder.greaterThan((Path<Comparable>) path, (Comparable) value);
            case le:
                return criteriaBuilder.lessThanOrEqualTo((Path<Comparable>) path, (Comparable) value);
            case ge:
                return criteriaBuilder.greaterThanOrEqualTo((Path<Comparable>) path, (Comparable) value);
            case between:
                if (value.getClass().isArray()) {
                    Object[] arr = (Object[]) value;
                    return criteriaBuilder.between((Path<Comparable>) path, (Comparable) arr[0], (Comparable) arr[1]);
                }
            case notBetween:
                if (value.getClass().isArray()) {
                    Object[] arr = (Object[]) value;
                    return criteriaBuilder.between((Path<Comparable>) path, (Comparable) arr[0], (Comparable) arr[1]).not();
                }
            case like:
                return criteriaBuilder.like((Expression<String>) path, String.valueOf(value));
            case notLike:
                return criteriaBuilder.notLike((Expression<String>) path, String.valueOf(value));
            case in: {
                CriteriaBuilder.In<?> in = criteriaBuilder.in(path);
                Class<?> valueClass = value.getClass();
                if (valueClass.isArray()) {
                    return in.in((Object[]) value);
                }
                if (value instanceof Collection) {
                    return in.in(((Collection<?>) value));
                }
            }
            case notIn: {
                CriteriaBuilder.In<?> in = criteriaBuilder.in(path);
                Class<?> valueClass = value.getClass();
                if (valueClass.isArray()) {
                    return in.in((Object[]) value).not();
                }
                if (value instanceof Collection) {
                    return in.in(((Collection<?>) value)).not();
                }
            }
            case isNull:
                return criteriaBuilder.isNull(path);
            case notNull:
                return criteriaBuilder.isNotNull(path);
        }
        return null;
    }

    public OrPredicateInfo buildOrPredicate(PredicateInfo... predicates) {
        return new OrPredicateInfo(predicates);
    }

    public AndPredicateInfo buildAndPredicate(PredicateInfo... predicates) {
        return new AndPredicateInfo(predicates);
    }

    public PredicateInfo isNull(String path) {
        return new PredicateInfo(path, Logic.isNull, null);
    }

    public PredicateInfo isNotNull(String path) {
        return new PredicateInfo(path, Logic.notNull, null);
    }

    public T andIsNull(String path) {
        this.predicates.add(this.isNull(path));
        return (T) this;
    }

    public T andIsNotNull(String path) {
        this.predicates.add(this.isNotNull(path));
        return (T) this;
    }

    private T and(String pathString, Logic logic, Object value) {
        return this.and(this.buildPredicateInfo(pathString, logic, value));
    }

    public T andEqual(String path, Object value) {
        return this.and(path, Logic.eq, value);
    }

    public T andNotEqual(String path, Object value) {
        return this.and(path, Logic.neq, value);
    }

    public T andLessThan(String path, Comparable<?> value) {
        return this.and(path, Logic.lt, value);
    }

    public T andLessThanOrEqual(String path, Comparable<?> value) {
        return this.and(path, Logic.le, value);
    }

    public T andGreaterThan(String path, Comparable<?> value) {
        return this.and(path, Logic.gt, value);
    }

    public T andGreaterThanOrEqual(String path, Comparable<?> value) {
        return this.and(path, Logic.ge, value);
    }

    public T andLike(String path, String value) {
        return this.and(path, Logic.like, value);
    }

    public T andNotLike(String path, String value) {
        return this.and(path, Logic.notLike, value);
    }

    public T andIn(String path, Collection<?> value) {
        return this.and(path, Logic.in, value);
    }

    public T andNotIn(String path, Collection<?> value) {
        return this.and(path, Logic.notIn, value);
    }

    public T andBetween(String path, Object[] values) {
        return this.and(path, Logic.between, values);
    }

    public T andNotBetween(String path, Object[] values) {
        return this.and(path, Logic.notBetween, values);
    }

    public PredicateInfo isEqual(String path, Object value) {
        return this.buildPredicateInfo(path, Logic.eq, value);
    }

    public PredicateInfo isNotEqual(String path, Object value) {
        return this.buildPredicateInfo(path, Logic.neq, value);
    }

    public PredicateInfo isLessThan(String path, Comparable<?> value) {
        return this.buildPredicateInfo(path, Logic.lt, value);
    }

    public PredicateInfo isLessThanOrEqual(String path, Comparable<?> value) {
        return this.buildPredicateInfo(path, Logic.le, value);
    }

    public PredicateInfo isGreaterThan(String path, Comparable<?> value) {
        return this.buildPredicateInfo(path, Logic.gt, value);
    }

    public PredicateInfo isGreaterThanOrEqual(String path, Comparable<?> value) {
        return this.buildPredicateInfo(path, Logic.ge, value);
    }

    public PredicateInfo isLike(String path, String value) {
        return this.buildPredicateInfo(path, Logic.like, value);
    }

    public PredicateInfo isNotLike(String path, String value) {
        return this.buildPredicateInfo(path, Logic.notLike, value);
    }

    public PredicateInfo isIn(String path, Collection<?> value) {
        return this.buildPredicateInfo(path, Logic.in, value);
    }

    public PredicateInfo isNotIn(String path, Collection<?> value) {
        return this.buildPredicateInfo(path, Logic.notIn, value);
    }

    public PredicateInfo isBetween(String path, Object[] values) {
        return this.buildPredicateInfo(path, Logic.between, values);
    }

    public PredicateInfo isNotBetween(String path, Object[] values) {
        return this.buildPredicateInfo(path, Logic.notBetween, values);
    }

    public T and(PredicateInfo predicate) {
        this.predicates.add(predicate);
        return (T) this;
    }

    public List<PredicateInfo> getPredicates() {
        return this.predicates;
    }

    public List<Predicate> buildPredicates() {
        return this.buildPredicates(this.getRoot());
    }

    public List<Predicate> buildPredicates(Root<?> root) {
        return this.getPredicates().stream().map(pi -> this.buildPredicate(root, pi))
                .collect(Collectors.toList());
    }

    public enum Logic {
        eq,
        neq,
        ge,
        gt,
        le,
        lt,
        like,
        notLike,
        between,
        notBetween,
        in,
        notIn,
        isNull,
        notNull
    }
}
