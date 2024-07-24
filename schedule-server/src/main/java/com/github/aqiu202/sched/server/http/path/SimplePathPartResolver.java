package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimplePathPartResolver implements PathPartResolver {

    @Override
    public List<PathPart> resolveParts(String template) {
        List<PathPart> parts = new ArrayList<>();
        String[] ts = template.substring(1).split("/");
        for (int i = 0; i < ts.length; i++) {
            String t = ts[i];
            if (StringUtils.isBlank(t)) {
                continue;
            }
            t = t.trim();
            if (t.contains("{")) {
                parts.add(this.resolveWithParameters(i, t));
            } else {
                parts.add(this.resolveSimplePart(i, t));
            }
        }
        return parts;
    }

    public PathPart resolveSimplePart(int index, String template) {
        return new SimplePathPart(index, template);
    }

    public RegexPathPart resolveWithParameters(int index, String template) {
        // 正则表达式匹配变量模式
        String _s = Pattern.quote("}");
        String variableRegex = Pattern.quote("{") + "([^" + _s + "]+)" + _s;
        Pattern pattern = Pattern.compile(variableRegex);
        Matcher matcher = pattern.matcher(template.replace("\\", "\\\\"));
        StringBuffer output = new StringBuffer();
        List<PathParameter> parameters = new ArrayList<>();
        int i = 0;
        while (matcher.find()) {
            String varName = matcher.group(1); // 获取变量名
            String[] names = varName.split(":");
            String name = names[0];
            String regex;
            if (names.length > 1) {
                regex = names[1];
            } else {
                regex = ".+";
            }
            parameters.add(new SimplePathParameter(i++, varName));
            // 无法替换正则参数
            matcher.appendReplacement(output, "(?<" + name + ">" + regex + ")");
        }
        matcher.appendTail(output);
        return new RegexPathPart(index, parameters, output.toString());
    }
}
