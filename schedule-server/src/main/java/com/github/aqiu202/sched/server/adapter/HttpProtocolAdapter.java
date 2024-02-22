package com.github.aqiu202.sched.server.adapter;

import com.github.aqiu202.sched.server.net.HttpServerProcessHandler;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.compression.CompressionOptions;
import io.netty.handler.codec.http.HttpContentCompressor;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.cors.CorsConfig;
import io.netty.handler.codec.http.cors.CorsConfigBuilder;
import io.netty.handler.codec.http.cors.CorsHandler;
import io.netty.handler.stream.ChunkedWriteHandler;

public class HttpProtocolAdapter implements ProtocolAdapter {

    private final CorsConfig corsConfig;

    private final HttpServerProcessHandler serverProcessHandler;

    public HttpProtocolAdapter(HttpServerProcessHandler serverProcessHandler) {
        this(serverProcessHandler, CorsConfigBuilder.forAnyOrigin()
                .allowedRequestHeaders("*")
                .allowNullOrigin()
                .allowCredentials()
                .build());
    }

    public HttpProtocolAdapter(HttpServerProcessHandler serverProcessHandler, CorsConfig corsConfig) {
        this.serverProcessHandler = serverProcessHandler;
        this.corsConfig = corsConfig;
    }

    public CorsConfig getCorsConfig() {
        return corsConfig;
    }

    @Override
    public boolean support(ByteBuf byteBuf) {
        final int magic1 = byteBuf.getUnsignedByte(byteBuf.readerIndex());
        final int magic2 = byteBuf.getUnsignedByte(byteBuf.readerIndex() + 1);
        final int magic3 = byteBuf.getUnsignedByte(byteBuf.readerIndex() + 2);
        return this.isHttp(magic1, magic2, magic3);
    }

    /**
     * 判断请求是否是HTTP请求
     *
     * @param magic1 报文第一个字节
     * @param magic2 报文第二个字节
     * @param magic3 报文第三个字节
     * @return 是否是Http请求
     */
    private boolean isHttp(int magic1, int magic2, int magic3) {
        return magic1 == 'G' && magic2 == 'E' && magic3 == 'T' || // GET
                magic1 == 'P' && magic2 == 'O' && magic3 == 'S' || // POST
                magic1 == 'P' && magic2 == 'U' && magic3 == 'T' || // PUT
                magic1 == 'H' && magic2 == 'E' && magic3 == 'A' || // HEAD
                magic1 == 'O' && magic2 == 'P' && magic3 == 'T' || // OPTIONS
                magic1 == 'P' && magic2 == 'A' && magic3 == 'T' || // PATCH
                magic1 == 'D' && magic2 == 'E' && magic3 == 'L' || // DELETE
                magic1 == 'T' && magic2 == 'R' && magic3 == 'A' || // TRACE
                magic1 == 'C' && magic2 == 'O' && magic3 == 'N';   // CONNECT
    }

    @Override
    public void switchProtocol(ChannelHandlerContext channelHandlerContext) {
        ChannelPipeline pipeline = channelHandlerContext.pipeline();
        pipeline
                .addLast(new HttpServerCodec())
                .addLast(new HttpObjectAggregator(65536))
                .addLast(new ChunkedWriteHandler())
                .addLast("compressor", new HttpContentCompressor(4096, new CompressionOptions[0]))
                .addLast(new CorsHandler(this.getCorsConfig()))
                .addLast(this.serverProcessHandler);
    }
}
