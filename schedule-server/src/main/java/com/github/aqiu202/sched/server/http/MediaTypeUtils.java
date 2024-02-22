package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.core.util.StringUtils;
import javax.ws.rs.core.MediaType;

public abstract class MediaTypeUtils {

    public static MediaType resolveMediaType(String contentType) {
        if (StringUtils.isBlank(contentType)) {
            return MediaType.WILDCARD_TYPE;
        }
        contentType = contentType.trim().toLowerCase();
        String[] parts = contentType.split(";");
        String type = "*";
        String subType = "*";
        if (parts.length > 0) {
            String types = parts[0];
            String[] ts = types.split("/");
            type = ts[0];
            if (ts.length > 1) {
                subType = ts[1];
            }
        }
        String charset = null;
        if (parts.length > 1) {
            for (int i = 1; i < parts.length; i++) {
                String[] kv = parts[i].split("=");
                if (kv.length > 1) {
                    if ("charset".equals(kv[0].trim())) {
                        charset = kv[1].trim();
                    }
                }
            }
        }
        return new MediaType(type, subType, charset);
    }
}
