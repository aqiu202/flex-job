package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.trans.client.WeightedObject;

import java.util.List;

class WeightedDecisionMaker {

    private final int[] divides;
    private final int total;

    WeightedDecisionMaker(List<? extends WeightedObject> weightedObjects) {
        this.divides = new int[weightedObjects.size()];
        int total = 0;
        for (int i = 0; i < weightedObjects.size(); i++) {
            WeightedObject weightedObject = weightedObjects.get(i);
            int weight = weightedObject.getWeight();
            if (weight <= 0) {
                divides[i] = 0;
            } else {
                total += weight;
                divides[i] = total;
            }
        }
        this.total = total;
    }

    int getIndex(int current) {
        for (int i = 0; i < this.divides.length; i++) {
            int weight = this.divides[i];
            if (weight >= current) {
                return i;
            }
        }
        // 根据权重获取不到则取第一个
        return 0;
    }

    int getTotal() {
        return total;
    }
}