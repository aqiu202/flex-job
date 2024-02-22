package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerName;

public class MessageHeader {

    public static final int CUSTOM_PROTOCOL_MAGIC = 0x0006688f;
    private int magic = CUSTOM_PROTOCOL_MAGIC;
    private int version = 1;
    private long streamId;
    private int commandCode;
    private byte serializeMode;

    private MessageHeader() {}

    public static MessageHeader create(byte serializeMode) {
        MessageHeader messageHeader = new MessageHeader();
        messageHeader.setSerializeMode(serializeMode);
        return messageHeader;
    }

    public static MessageHeader create() {
        return create(MessageSerializerName.PROTOSTUFF.getValue());
    }

    public int getMagic() {
        return magic;
    }

    public void setMagic(int magic) {
        this.magic = magic;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public long getStreamId() {
        return streamId;
    }

    public void setStreamId(long streamId) {
        this.streamId = streamId;
    }

    public int getCommandCode() {
        return commandCode;
    }

    public void setCommandCode(int commandCode) {
        this.commandCode = commandCode;
    }

    public byte getSerializeMode() {
        return serializeMode;
    }

    public void setSerializeMode(byte serializeMode) {
        this.serializeMode = serializeMode;
    }

    public String uniqueKey() {
        return String.valueOf(this.streamId);
    }

    @Override
    public String toString() {
        return "MessageHeader{" +
                "version=" + version +
                ", streamId=" + streamId +
                ", commandCode=" + commandCode +
                ", serializeMode=" + serializeMode +
                '}';
    }
}
