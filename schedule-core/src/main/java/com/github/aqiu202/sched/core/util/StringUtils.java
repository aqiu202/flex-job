package com.github.aqiu202.sched.core.util;

public class StringUtils {

    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }

    public static boolean isNotEmpty(CharSequence str) {
        return !isEmpty(str);
    }

    public static boolean isBlank(CharSequence str) {
        return isEmpty(str) || !containsText(str);
    }

    public static boolean isNotBlank(CharSequence str) {
        return !isBlank(str);
    }

    private static boolean containsText(CharSequence str) {
        int strLen = str.length();

        for (int i = 0; i < strLen; ++i) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return true;
            }
        }

        return false;
    }

    public static boolean equals(CharSequence cs1, CharSequence cs2) {
        if (cs1 == cs2) {
            return true;
        } else if (cs1 != null && cs2 != null) {
            if (cs1.length() != cs2.length()) {
                return false;
            } else if (cs1 instanceof String && cs2 instanceof String) {
                return cs1.equals(cs2);
            } else {
                int length = cs1.length();
                for (int i = 0; i < length; ++i) {
                    if (cs1.charAt(i) != cs2.charAt(i)) {
                        return false;
                    }
                }
                return true;
            }
        } else {
            return false;
        }
    }

    public static boolean equalsAny(CharSequence string, CharSequence... searchStrings) {
        for (CharSequence next : searchStrings) {
            if (equals(string, next)) {
                return true;
            }
        }

        return false;
    }

    public static boolean equalsAnyIgnoreCase(CharSequence string, CharSequence... searchStrings) {
        for (CharSequence next : searchStrings) {
            if (equalsIgnoreCase(string, next)) {
                return true;
            }
        }
        return false;
    }

    public static boolean equalsIgnoreCase(CharSequence cs1, CharSequence cs2) {
        if (cs1 == cs2) {
            return true;
        } else if (cs1 != null && cs2 != null) {
            if (cs1.length() != cs2.length()) {
                return false;
            }
            int thisStart = 0;
            int start = 0;
            int length = cs2.length();
            if (cs1 instanceof String && cs2 instanceof String) {
                return ((String) cs1).regionMatches(true, thisStart, (String) cs2, start, length);
            } else {
                int index1 = thisStart;
                int index2 = start;
                int tmpLen = length;
                int srcLen = cs1.length() - thisStart;
                int otherLen = cs2.length() - start;
                if (srcLen >= length && otherLen >= length) {
                    while (tmpLen-- > 0) {
                        char c1 = cs1.charAt(index1++);
                        char c2 = cs2.charAt(index2++);
                        if (c1 != c2) {
                            char u1 = Character.toUpperCase(c1);
                            char u2 = Character.toUpperCase(c2);
                            if (u1 != u2 && Character.toLowerCase(u1) != Character.toLowerCase(u2)) {
                                return false;
                            }
                        }
                    }

                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

}
