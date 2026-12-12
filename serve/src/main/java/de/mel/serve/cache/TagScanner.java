package de.mel.serve.cache;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Methods to find "mel_" tags within an HTML page.
 * Written by Mistral Large 4.
 */
public class TagScanner {

    private static final String REPLACEMENT_TAG_PREFIX = "mel_";

    /**
     * finds all elements whose tag name starts with {@value #REPLACEMENT_TAG_PREFIX} and that carry a
     * {@code name="..."} attribute, e.g. {@code <mel_ name="replaceMe">placeholder</mel_>} or self-closing
     * {@code <mel_ name="x"/>}. The map key is the value of the name attribute, the positions cover the
     * whole element including its content, so a replacer can swap the entire tag.
     */
    public static Map<String, List<ReplacementPosition>> scanReplacementTags(String html) {
        Map<String, List<ReplacementPosition>> map = new LinkedHashMap<>();
        final int n = html.length();
        int i = 0;
        while (i < n) {
            int lt = html.indexOf('<', i);
            if (lt < 0)
                break;
            if (html.startsWith("<!--", lt)) { // comment
                int end = html.indexOf("-->", lt + 4);
                i = end < 0 ? n : end + 3;
                continue;
            }
            if (lt + 1 >= n)
                break;
            char c = html.charAt(lt + 1);
            if (c == '/' || c == '!' || c == '?') { // closing tag, doctype, processing instruction
                i = lt + 1;
                continue;
            }
            int nameStart = lt + 1;
            int j = nameStart;
            while (j < n && isNameChar(html.charAt(j)))
                j++;
            String tagName = html.substring(nameStart, j);
            if (j == nameStart || !tagName.regionMatches(true, 0, REPLACEMENT_TAG_PREFIX, 0, REPLACEMENT_TAG_PREFIX.length())) {
                i = j;
                continue;
            }
            // scan attributes until '>' or '/>', respecting quotes
            Map<String, String> attributes = new LinkedHashMap<>();
            boolean selfClosing = false;
            boolean tagEndFound = false;
            while (j < n) {
                char ch = html.charAt(j);
                if (Character.isWhitespace(ch)) {
                    j++;
                    continue;
                }
                if (ch == '>') {
                    j++;
                    tagEndFound = true;
                    break;
                }
                if (ch == '/' && j + 1 < n && html.charAt(j + 1) == '>') {
                    j += 2;
                    selfClosing = true;
                    tagEndFound = true;
                    break;
                }
                int attrStart = j;
                while (j < n && !Character.isWhitespace(html.charAt(j)) && html.charAt(j) != '=' && html.charAt(j) != '>' && html.charAt(j) != '/')
                    j++;
                String attrName = html.substring(attrStart, j).toLowerCase();
                while (j < n && Character.isWhitespace(html.charAt(j)))
                    j++;
                String attrValue = "";
                if (j < n && html.charAt(j) == '=') {
                    j++;
                    while (j < n && Character.isWhitespace(html.charAt(j)))
                        j++;
                    if (j < n && (html.charAt(j) == '"' || html.charAt(j) == '\'')) {
                        char quote = html.charAt(j++);
                        int valStart = j;
                        while (j < n && html.charAt(j) != quote)
                            j++;
                        attrValue = html.substring(valStart, j);
                        if (j < n)
                            j++; // skip closing quote
                    } else {
                        int valStart = j;
                        while (j < n && !Character.isWhitespace(html.charAt(j)) && html.charAt(j) != '>')
                            j++;
                        attrValue = html.substring(valStart, j);
                    }
                }
                attributes.put(attrName, attrValue);
            }
            if (!tagEndFound)
                break; // malformed tag, ran off the end of the document
            int elementEnd = j;
            if (!selfClosing) {
                int close = findClosingTag(html, j, tagName);
                if (close < 0) { // no matching close tag -> not an element
                    i = j;
                    continue;
                }
                elementEnd = close;
            }
            String name = attributes.get("name");
            if (name != null) {
                map.computeIfAbsent(name, k -> new ArrayList<>())
                        .add(new ReplacementPosition(lt, elementEnd - lt));
            }
            i = elementEnd;
        }
        return map;
    }

    /**
     * @return index just past the '&gt;' of the first matching {@code </tagName ...>}, or -1
     */
    public static int findClosingTag(String html, int from, String tagName) {
        final int n = html.length();
        int i = from;
        while (i < n) {
            int lt = html.indexOf("</", i);
            if (lt < 0)
                return -1;
            int nameStart = lt + 2;
            int j = nameStart;
            while (j < n && isNameChar(html.charAt(j)))
                j++;
            if (j > nameStart && html.substring(nameStart, j).equalsIgnoreCase(tagName)) {
                int gt = html.indexOf('>', j);
                return gt < 0 ? -1 : gt + 1;
            }
            i = lt + 2;
        }
        return -1;
    }

    public static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == ':';
    }
}
