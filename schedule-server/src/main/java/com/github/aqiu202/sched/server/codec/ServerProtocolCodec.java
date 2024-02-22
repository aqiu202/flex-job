package com.github.aqiu202.sched.server.codec;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerStore;
import io.netty.channel.CombinedChannelDuplexHandler;

public class ServerProtocolCodec extends CombinedChannelDuplexHandler<ServerProtocolDecoder, ServerProtocolEncoder> {

    public ServerProtocolCodec() {
        this(new ServerProtocolDecoder(), new ServerProtocolEncoder());
    }

    public ServerProtocolCodec(MessageSerializerStore messageSerializerStore) {
        this(new ServerProtocolDecoder().setMessageSerializerStore(messageSerializerStore),
                new ServerProtocolEncoder().setMessageSerializerStore(messageSerializerStore));
    }

    public ServerProtocolCodec(ServerProtocolDecoder inboundHandler, ServerProtocolEncoder outboundHandler) {
        super(inboundHandler, outboundHandler);
    }
}
