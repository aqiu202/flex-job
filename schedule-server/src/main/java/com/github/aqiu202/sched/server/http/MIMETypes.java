package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.core.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

public abstract class MIMETypes {

    private static final Map<String, String> mimeMap = new HashMap<String, String>() {
        {
            put("3gp", "video/3gpp");
            put("apk", "application/vnd.android.package-archive");
            put("asf", "video/x-ms-asf");
            put("avi", "video/x-msvideo");
            put("bin", "application/octet-stream");
            put("bmp", "image/bmp");
            put("c", "text/plain");
            put("class", "application/octet-stream");
            put("conf", "text/plain");
            put("cpp", "text/plain");
            put("doc", "application/msword");
            put("docx", "application/msword");
            put("exe", "application/octet-stream");
            put("gif", "image/gif");
            put("gtar", "application/x-gtar");
            put("gz", "application/x-gzip");
            put("h", "text/plain");
            put("htm", "text/html");
            put("html", "text/html");
            put("jar", "application/java-archive");
            put("java", "text/plain");
            put("jpeg", "image/jpeg");
            put("jpg", "image/jpeg");
            put("ico", "image/x-icon");
            put("js", "text/javascript");
            put("css", "text/css");
            put("json", "application/json");
            put("log", "text/plain");
            put("m3u", "audio/x-mpegurl");
            put("m4a", "audio/mp4a-latm");
            put("m4b", "audio/mp4a-latm");
            put("m4p", "audio/mp4a-latm");
            put("m4u", "video/vnd.mpegurl");
            put("m4v", "video/x-m4v");
            put("mov", "video/quicktime");
            put("mp2", "audio/x-mpeg");
            put("mp3", "audio/x-mpeg");
            put("mp4", "video/mp4");
            put("mpc", "application/vnd.mpohun.certificate");
            put("mpe", "video/mpeg");
            put("mpeg", "video/mpeg");
            put("mpg", "video/mpeg");
            put("mpg4", "video/mp4");
            put("mpga", "audio/mpeg");
            put("msg", "application/vnd.ms-outlook");
            put("ogg", "audio/ogg");
            put("pdf", "application/pdf");
            put("png", "image/png");
            put("pps", "application/vnd.ms-powerpoint");
            put("ppt", "application/vnd.ms-powerpoint");
            put("pptx", "application/vnd.ms-powerpoint");
            put("prop", "text/plain");
            put("rar", "application/x-rar-compressed");
            put("rc", "text/plain");
            put("rmvb", "audio/x-pn-realaudio");
            put("rtf", "application/rtf");
            put("sh", "text/plain");
            put("tar", "application/x-tar");
            put("tgz", "application/x-compressed");
            put("txt", "text/plain");
            put("wav", "audio/x-wav");
            put("wma", "audio/x-ms-wma");
            put("wmv", "audio/x-ms-wmv");
            put("wps", "application/vnd.ms-works");
            //put("xml",    "text/xml");
            put("xml", "text/plain");
            put("z", "application/x-compress");
            put("zip", "application/zip");
        }
    };

    public static String getMIMEType(String suffix) {
        if (StringUtils.isBlank(suffix)) {
            return "*/*";
        }
        //在MIME和文件类型的匹配表中找到对应的MIME类型。
        return mimeMap.getOrDefault(suffix, "*/*");
    }

}
