package com.github.aqiu202.sched.core.scan;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

public class FileClassResourceParser implements ClassResourceParser {
    @Override
    public Collection<String> parse(ScanResourceItem input) {
        return this.scanFile(input);
    }

    @Override
    public String resourceProtocol() {
        return "file";
    }

    private Set<String> scanFile(ScanResourceItem scanResource) {
        File file = new File(scanResource.getResource().getFile());
        String packageName = scanResource.getBasePackage();
        boolean recursive = scanResource.isRecursive();
        Set<String> classNames = new LinkedHashSet<>();
        try {
            if (file.isDirectory()) {
                if (recursive) {
                    Files.walkFileTree(file.toPath(), new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) throws IOException {
                            if (path.toString().endsWith(CLASS_PREFIX)) {
                                String filePath = path.toUri().toURL().getPath();
                                String patternPath = filePath.replaceAll("[/\\\\]", ".");
                                int start = patternPath.indexOf(packageName);
                                String className = patternPath.substring(start,
                                        patternPath.length() - CLASS_PREFIX_LENGTH);
                                classNames.add(className);
                            }
                            return FileVisitResult.CONTINUE;
                        }
                    });
                } else {
                    File[] files = file.listFiles((d, n) -> n.endsWith(CLASS_PREFIX));
                    if (files != null) {
                        Set<String> classSet = Arrays.stream(files).sorted(Comparator.reverseOrder()).map(f -> {
                                    String filePath;
                                    try {
                                        filePath = f.toPath().toUri().toURL().getPath();
                                    } catch (MalformedURLException e) {
                                        return null;
                                    }
                                    String patternPath = filePath.replaceAll("[/\\\\]", ".");
                                    int start = patternPath.indexOf(packageName);
                                    return patternPath.substring(start, patternPath.length() - CLASS_PREFIX_LENGTH);
                                }).filter(Objects::nonNull)
                                .collect(Collectors.toCollection(LinkedHashSet::new));
                        classNames.addAll(classSet);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return classNames;
    }
}
