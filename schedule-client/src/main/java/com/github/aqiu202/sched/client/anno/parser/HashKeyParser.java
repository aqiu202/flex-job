package com.github.aqiu202.sched.client.anno.parser;

import java.util.Objects;

public interface HashKeyParser {

    char[] intChartArray = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    default int getHashCode(Object... values) {
        return Objects.hash(values);
    }

    default String getHashHexString(Object... values) {
        return this.intToHexString(this.getHashCode(values));
    }

    default String intToHexString(int num) {
        //十进制转16进制
        if (num == 0) return "0";
        StringBuilder result = new StringBuilder();
        while (num != 0) {
            int x = num & 0xF;
            result.insert(0, intChartArray[(x)]);
            num = (num >>> 4);
        }
        return result.toString();
    }

}
