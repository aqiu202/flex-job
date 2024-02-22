package com.github.aqiu202.sched.trans.serialize;

public enum MessageSerializerName {

    JSON("json", 1),
    PROTOSTUFF("PROTOSTUFF", 2);
    private final String name;
    private final byte value;

    MessageSerializerName(String name, int value) {
        this.name = name;
        this.value = (byte) value;
    }

    public String getName() {
        return name;
    }

    public byte getValue() {
        return value;
    }

}
