void main() {
    String template = "<p>Dear ${name}, your premium for policy ${policy} is ${premium} EUR.</p>";
    IO.println(render(template, Map.of("name", "Ada", "policy", "KFZ-1001", "premium", "450")));
    IO.println(render(template, Map.of("name", "<b>Bob</b>", "policy", "HR-7", "premium", "120")));
}

// Replaces every ${key} in the template with the HTML-escaped value from values.
String render(String template, Map<String, String> values) {
    // TODO 1: find each "${" with indexOf, then the matching "}" after it
    // TODO 2: the text in between is the key – look it up with values.get(key)
    //         (null means: missing -> throw new IllegalArgumentException("Missing value for " + key))
    // TODO 3: append the escaped value instead of the placeholder; keep all other text as it is
    return template;
}

// Escapes the five HTML special characters: & < > " '
String escape(String text) {
    // TODO 4: & -> &amp;   < -> &lt;   > -> &gt;   " -> &quot;   ' -> &#39;   (replace & first!)
    return text;
}
