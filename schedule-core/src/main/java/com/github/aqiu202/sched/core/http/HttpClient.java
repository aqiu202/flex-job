package com.github.aqiu202.sched.core.http;

import com.github.aqiu202.sched.core.server.IPAddress;
import com.github.aqiu202.sched.core.server.ServerAddress;
import com.github.aqiu202.sched.core.util.StringUtils;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

import java.net.URI;

public interface HttpClient {

    default FullHttpResponse request(FullHttpRequest request) {
        String uri = request.uri();
        URI url = URI.create(uri);
        request.setUri(url.getPath());
        IPAddress serverAddress = new IPAddress();
        String host = url.getHost();
        if (StringUtils.isNotBlank(host)) {
            serverAddress.setHost(host);
        }
        int port = url.getPort();
        if (port == -1) {
            String scheme = url.getScheme();
            if ("https".equals(scheme)) {
                serverAddress.setPort(443);
            } else if ("http".equals(scheme)) {
                serverAddress.setPort(80);
            }
        } else {
            serverAddress.setPort(port);
        }
        return this.request(serverAddress, request);
    }

    FullHttpResponse request(ServerAddress serverAddress, FullHttpRequest request);

    default HttpResponseFuture asyncRequest(FullHttpRequest request) {
        String uri = request.uri();
        URI url = URI.create(uri);
        IPAddress serverAddress = new IPAddress();
        String host = url.getHost();
        if (StringUtils.isNotBlank(host)) {
            serverAddress.setHost(host);
        }
        int port = url.getPort();
        if (port == -1) {
            String scheme = url.getScheme();
            if ("https".equals(scheme)) {
                serverAddress.setPort(443);
            } else if ("http".equals(scheme)) {
                serverAddress.setPort(80);
            }
        } else {
            serverAddress.setPort(port);
        }
        return this.asyncRequest(serverAddress, request);
    }

    HttpResponseFuture asyncRequest(ServerAddress serverAddress, FullHttpRequest request);


}
