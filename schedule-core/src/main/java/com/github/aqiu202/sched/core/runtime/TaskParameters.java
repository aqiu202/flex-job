package com.github.aqiu202.sched.core.runtime;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.aqiu202.sched.util.ClassUtils;
import com.github.aqiu202.sched.util.JacksonUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class TaskParameters {

    private Map<String, Object> parameters = new HashMap<>();

    public TaskParameters() {
    }

    public TaskParameters(String str) {
        this(JacksonUtils.toObject(str, new TypeReference<Map<String, Object>>() {}));
    }

    public TaskParameters(Map<String, Object> parameters) {
        if (parameters != null) {
            this.parameters = parameters;
        }
    }

    protected String serialize(Object object) {
        return JacksonUtils.toJson(object);
    }

    protected <T> T deserialize(String source, Class<T> type) {
        return JacksonUtils.toObject(source, type);
    }

    public void setParameter(String name, String value) {
        this.parameters.put(name, value);
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public void set(String name, Object object) {
        if (object == null) {
            return;
        }
        Class<?> type = object.getClass();
        if (ClassUtils.isBasicType(type)) {
            this.parameters.put(name, object);
        } else {
            this.parameters.put(name, this.serialize(object));
        }
    }

    public String getParameter(String name, String defaultValue) {
        return String.valueOf(this.parameters.getOrDefault(name, defaultValue));
    }

    public String getParameter(String name) {
        return String.valueOf(this.parameters.get(name));
    }

    public Boolean getBoolean(String name, Boolean defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Boolean.valueOf(parameter);
    }

    public Boolean getBoolean(String name) {
        return this.getBoolean(name, null);
    }

    public Byte getByte(String name, Byte defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Byte.valueOf(parameter);
    }

    public Byte getByte(String name) {
        return this.getByte(name, null);
    }

    public Short getShort(String name, Short defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Short.valueOf(parameter);
    }

    public Short getShort(String name) {
        return this.getShort(name, null);
    }

    public Float getFloat(String name, Float defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Float.valueOf(parameter);
    }

    public Float getFloat(String name) {
        return this.getFloat(name, null);
    }

    public Double getDouble(String name, Double defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Double.valueOf(parameter);
    }

    public Double getDouble(String name) {
        return this.getDouble(name, null);
    }

    public Integer getInt(String name, Integer defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Integer.valueOf(parameter);
    }

    public Integer getInt(String name) {
        return this.getInt(name, null);
    }

    public Long getLong(String name, Long defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return Long.valueOf(parameter);
    }

    public Long getLong(String name) {
        return this.getLong(name, null);
    }

    public BigDecimal getBigDecimal(String name, BigDecimal defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return new BigDecimal(parameter);
    }

    public BigDecimal getBigDecimal(String name) {
        return this.getBigDecimal(name, null);
    }

    public <T> T getAs(String name, Class<T> type) {
        return this.getAs(name, type, null);
    }

    public <T> T getAs(String name, Class<T> type, T defaultValue) {
        String parameter = this.getParameter(name);
        if (parameter == null) {
            return defaultValue;
        }
        return this.deserialize(this.getParameter(name), type);
    }

    public void addAll(Map<String, Object> objectMap) {
        for (Map.Entry<String, Object> entry : objectMap.entrySet()) {
            this.set(entry.getKey(), entry.getValue());
        }
    }

    public Map<String, Object> toMap() {
        return new HashMap<>(this.parameters);
    }

    public boolean isEmpty() {
        return this.parameters.isEmpty();
    }

    public void merge(TaskParameters parameters) {
        this.merge(parameters.toMap());
    }

    public void merge(Map<String, Object> properties) {
        properties.forEach((k, v) -> {
            this.set(String.valueOf(k), v);
        });
    }

    public String toJson() {
        return JacksonUtils.toJson(this.parameters);
    }
}
