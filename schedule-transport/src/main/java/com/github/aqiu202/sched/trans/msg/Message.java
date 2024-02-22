package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerStore;
import io.netty.buffer.ByteBuf;

public abstract class Message<T extends MessageBody> {

    private MessageHeader header;

    private T body;

    public void encode(ByteBuf byteBuf, MessageSerializerStore messageSerializerStore) {
        byteBuf.writeInt(header.getMagic());
        byteBuf.writeInt(header.getVersion());
        byteBuf.writeLong(header.getStreamId());
        byteBuf.writeInt(header.getCommandCode());
        byte serializeMode = header.getSerializeMode();
        byteBuf.writeByte(serializeMode);
        byte[] bytes = messageSerializerStore.serialize(serializeMode, this.body);
        if (bytes != null) {
            byteBuf.writeBytes(bytes);
        }
    }

    public abstract Class<? extends T> getBodyClass(int commandCode);

    public void decode(ByteBuf msg, MessageSerializerStore messageSerializer) {
        int magic = msg.readInt();
        int version = msg.readInt();
        long streamId = msg.readLong();
        int commandCode = msg.readInt();
        byte serializeMode = msg.readByte();
        MessageHeader header = MessageHeader.create(serializeMode);
        header.setMagic(magic);
        header.setVersion(version);
        header.setStreamId(streamId);
        header.setCommandCode(commandCode);
        int readableLength = msg.readableBytes();
        byte[] bodyBytes = new byte[readableLength];
        msg.readBytes(bodyBytes);
        this.header = header;
        this.body = messageSerializer.deserialize(serializeMode, bodyBytes, this.getBodyClass(commandCode));
    }

    public MessageHeader getHeader() {
        return header;
    }

    public void setHeader(MessageHeader header) {
        this.header = header;
    }

    public T getBody() {
        return body;
    }

    public void setBody(T body) {
        this.body = body;
    }

    @Override
    public String toString() {
        return "Message{" +
                "header=" + header +
                ", body=" + body +
                '}';
    }
}
