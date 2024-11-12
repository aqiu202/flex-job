package com.github.aqiu202.sched.core.trigger;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SimpleEnumTrigger extends AbstractEnumTrigger {

    private final List<LocalDateTime> dateTimes;

    public SimpleEnumTrigger(List<LocalDateTime> dateTimes) {
        dateTimes.sort(Comparator.naturalOrder());
        this.dateTimes = dateTimes;
    }

    @Override
    protected List<LocalDateTime> getSortedDateTimes() {
        return this.dateTimes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Builder() {
        }

        private List<LocalDateTime> dateTimes;

        public Builder dateTimes(LocalDateTime... dateTimes) {
            return this.dateTimes(Arrays.asList(dateTimes));
        }

        public Builder dateTimes(List<LocalDateTime> dateTimes) {
            this.dateTimes = dateTimes;
            return this;
        }

        public Builder single(LocalDateTime dateTime) {
            return this.dateTimes(Collections.singletonList(dateTime));
        }

        public SimpleEnumTrigger build() {
            return new SimpleEnumTrigger(this.dateTimes);
        }
    }
}
