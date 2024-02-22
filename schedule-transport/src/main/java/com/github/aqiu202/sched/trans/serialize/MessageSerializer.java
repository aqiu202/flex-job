package com.github.aqiu202.sched.trans.serialize;

import com.github.aqiu202.sched.core.http.HttpBodySerializer;

public interface MessageSerializer extends HttpBodySerializer {

    byte getSerializeMode();

}
