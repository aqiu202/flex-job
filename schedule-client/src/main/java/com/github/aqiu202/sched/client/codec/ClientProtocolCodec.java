package com.github.aqiu202.sched.client.codec;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerStore;
import io.netty.channel.CombinedChannelDuplexHandler;

public class ClientProtocolCodec extends CombinedChannelDuplexHandler<ClientProtocolDecoder, ClientProtocolEncoder> {

    public ClientProtocolCodec() {
        this(new ClientProtocolDecoder(), new ClientProtocolEncoder());
    }

    public ClientProtocolCodec(MessageSerializerStore messageSerializerStore) {
        this(new ClientProtocolDecoder().setMessageSerializerStore(messageSerializerStore),
                new ClientProtocolEncoder().setMessageSerializerStore(messageSerializerStore));
    }

    public ClientProtocolCodec(ClientProtocolDecoder inboundHandler, ClientProtocolEncoder outboundHandler) {
        super(inboundHandler, outboundHandler);
    }

}
