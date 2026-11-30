void main() {
    String template = "<p>Dear ${name}, your premium for policy ${policy} is ${premium} EUR.</p>";
    IO.println(render(template, Map.of("name", "Ada", "policy", "KFZ-1001", "premium", "450")));
    IO.println(render(template, Map.of("name", "<b>Bob</b>", "policy", "HR-7", "premium", "120")));
}

// Replaces every ${key} in the template with the HTML-escaped value from values.
String render(String template, Map<String, String> values) {
    StringBuilder result = new StringBuilder();
    int position = 0;
    while (true) {
        int start = template.indexOf("${", position);
        if (start < 0) {
            break;
        }
        int end = template.indexOf("}", start);
        if (end < 0) {
            break;                                  // no closing brace: keep the rest as text
        }
        String key = template.substring(start + 2, end);
        String value = values.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing value for " + key);
        }
        result.append(template, position, start).append(escape(value));
        position = end + 1;
    }
    result.append(template.substring(position));
    return result.toString();
}

// Escapes the five HTML special characters: & < > " '
String escape(String text) {
    return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
}
