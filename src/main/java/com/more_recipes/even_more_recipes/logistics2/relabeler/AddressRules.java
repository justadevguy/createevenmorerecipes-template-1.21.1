package com.more_recipes.even_more_recipes.logistics2.relabeler;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.simibubi.create.content.logistics.box.PackageItem;

/** The address maths of the Address Relabeler, kept apart from the block so it can be tested alone. */
public final class AddressRules {

    /** Longest address a relabeled package gets (Create's own edit boxes stop at 25; this only guards against growth by repeated prefixes). */
    public static final int MAX_LENGTH = 64;

    /** Whether a package with this address matches the "from" pattern (Create's own rule: blank matches only blank, "*" anything, globs). */
    public static boolean matches(String pattern, String address) {
        return PackageItem.matchAddress(address, pattern);
    }

    /** The address a matching package gets. {@code to} may hold "*" (filled from the captures of {@code from}). */
    public static String rewrite(String address, String from, String to, RelabelMode mode) {
        String result = switch (mode) {
            case REPLACE -> expand(to, captures(from, address));
            case PREFIX -> expand(to, captures(from, address)) + address;
            case SUFFIX -> address + expand(to, captures(from, address));
        };
        return result.length() > MAX_LENGTH ? result.substring(0, MAX_LENGTH) : result;
    }

    /** What each "*" of the pattern matched in the address (a "?" matches one character and is not captured). Empty if there is no "*" or no match. */
    static List<String> captures(String pattern, String address) {
        if (pattern.indexOf('*') < 0)
            return List.of();
        StringBuilder regex = new StringBuilder();
        for (char c : pattern.toCharArray()) {
            if (c == '*')
                regex.append("(.*)");
            else if (c == '?')
                regex.append('.');
            else
                regex.append(Pattern.quote(String.valueOf(c)));
        }
        Matcher matcher = Pattern.compile(regex.toString()).matcher(address);
        if (!matcher.matches())
            return List.of();
        List<String> groups = new ArrayList<>();
        for (int i = 1; i <= matcher.groupCount(); i++)
            groups.add(matcher.group(i));
        return groups;
    }

    /** Fills each "*" of {@code to} with the next capture (nothing once they run out). */
    static String expand(String to, List<String> captures) {
        if (to.indexOf('*') < 0)
            return to;
        StringBuilder out = new StringBuilder();
        int next = 0;
        for (char c : to.toCharArray()) {
            if (c == '*')
                out.append(next < captures.size() ? captures.get(next++) : "");
            else
                out.append(c);
        }
        return out.toString();
    }

    private AddressRules() {}
}
