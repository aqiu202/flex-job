package com.github.aqiu202.sched.server.jpa;

import java.util.Collection;

public class AndPredicateInfo extends PredicateInfo{

    private final PredicateInfo[] predicates;

    public AndPredicateInfo(PredicateInfo... predicates) {
        super(null, null, null);
        this.predicates = predicates;
    }

    public AndPredicateInfo(Collection<PredicateInfo> predicates) {
        this(predicates.toArray(new PredicateInfo[0]));
    }

    public PredicateInfo[] getPredicates() {
        return predicates;
    }
}
