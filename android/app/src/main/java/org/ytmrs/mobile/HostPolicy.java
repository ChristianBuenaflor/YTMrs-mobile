package org.ytmrs.mobile;

import java.util.Locale;

final class HostPolicy {
    private HostPolicy() {}

    static boolean isTrustedHost(String host) {
        if (host == null) {
            return false;
        }
        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.equals("youtube.com")
                || normalized.endsWith(".youtube.com")
                || normalized.equals("google.com")
                || normalized.endsWith(".google.com");
    }
}
