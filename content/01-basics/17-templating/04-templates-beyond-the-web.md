---
title: Templates Beyond the Web
minutes: 8
summary: |-
  - Template engines produce any text, not just web pages: **emails**, **letters and PDF documents**, SQL, configuration, code.
  - Thymeleaf runs **standalone**: a `TemplateEngine` with `process(name, context)` returns the rendered text – Spring Boot's `SpringTemplateEngine` can be injected anywhere.
  - Emails: render HTML with Thymeleaf, send with `JavaMailSender` (`spring-boot-starter-mail`); keep a plain-text alternative.
  - PDFs: render XHTML with a template, then convert it with a library such as **OpenHTMLtoPDF** – common for policy documents and letters.
  - **FreeMarker** is a popular alternative for documents and generated files; large insurers often use dedicated output-management systems for mass printing.
quiz:
  - question: How do you render a Thymeleaf template outside of a web request, e.g. for an email?
    options: [It is not possible, 'Call the template engine directly with a template name and a context holding the variables', Send an HTTP request to your own controller, Use JSP instead]
    answer: 1
  - question: A nightly job creates 50,000 policy renewal letters as PDF. Which approach fits?
    options: [Write the PDF bytes by hand in Java, Render an HTML/XHTML template per letter and convert it to PDF with a library, Ask clerks to print the web page, Store the letters as screenshots]
    answer: 1
  - question: Why should a generated HTML email also contain a plain-text part?
    options: [Plain text is required by Java, 'Some email clients and screen readers show only text – and spam filters like it', HTML emails cannot contain links, Thymeleaf cannot render HTML emails]
    answer: 1
---

# Templates Beyond the Web

Insurers and banks produce enormous amounts of documents: policy documents, premium invoices, renewal letters, account statements, confirmation emails. Behind most of them is the same technique you've just learned – a template filled with data. Only the output channel differs.

## Thymeleaf without a web request

Thymeleaf doesn't need a controller. In Spring Boot you can inject the `SpringTemplateEngine` into any service and render a template yourself:

```java
@Service
public class ConfirmationMailService {
    private final SpringTemplateEngine templates;
    private final JavaMailSender mailSender;

    public ConfirmationMailService(SpringTemplateEngine templates, JavaMailSender mailSender) {
        this.templates = templates;
        this.mailSender = mailSender;
    }

    public void sendClaimConfirmation(Claim claim, Locale locale) throws MessagingException {
        Context context = new Context(locale);                // variables for the template
        context.setVariable("claim", claim);
        String html = templates.process("mail/claim-confirmation", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(claim.customerEmail());
        helper.setSubject("Your claim " + claim.number());
        helper.setText(plainText(claim), html);               // text and HTML alternative
        mailSender.send(message);
    }
}
```

`templates/mail/claim-confirmation.html` is an ordinary Thymeleaf template with `th:text`, `#{…}` messages and formatting – the same skills as for web pages. The `Context` plays the role of the `Model`.

Things to keep in mind for emails:

- Email clients support only a limited part of HTML and CSS – use simple tables and **inline styles**.
- Send a **plain-text alternative** for clients and screen readers that don't show HTML.
- Don't send sensitive data (health data, full account details) in emails – link to the secure portal instead.

## PDF documents

Policy documents and letters must look exactly the same on every screen and printer – that means PDF. A common approach in Java:

1. Render the document as **XHTML** with a Thymeleaf template (CSS for page size, margins, headers and footers).
2. Convert the XHTML to PDF with a library such as **OpenHTMLtoPDF**.

```java
String xhtml = templates.process("documents/policy-certificate", context);

try (OutputStream out = Files.newOutputStream(target)) {
    PdfRendererBuilder builder = new PdfRendererBuilder();
    builder.withHtmlContent(xhtml, baseUri);    // base URI for images and fonts
    builder.toStream(out);
    builder.run();
}
```

```html
<style>
    @page { size: A4; margin: 25mm 20mm; }
    .address { position: absolute; top: 45mm; }   /* fits a DIN window envelope */
</style>
```

Other tools you may meet: **JasperReports** (report designer, tables and charts), **Apache FOP** (XSL-FO) and commercial output-management systems that large insurers use for mass printing, archiving and sending letters by post or digitally. The principle is always the same: a template defines the layout, the application supplies the data.

> [!WARNING]
> Documents sent to customers are often **legally relevant** (contract terms, cancellation notices). Templates are therefore versioned and reviewed like code, and the generated documents are archived – you must be able to show years later exactly what a customer received.

## FreeMarker and other engines

**FreeMarker** is often chosen for documents and generated text because its template language is powerful and not tied to HTML:

```text
Dear ${customer.firstName} ${customer.lastName},

your policy ${policy.number} will be renewed on ${policy.renewalDate?string("dd.MM.yyyy")}.
<#if policy.premiumChanged>
Your new yearly premium is ${policy.newPremium?string.currency}.
</#if>
```

Spring Boot has a starter for it (`spring-boot-starter-freemarker`), and it can be used standalone just like Thymeleaf. Template engines are also used to **generate code and configuration** – for example, OpenAPI generators produce Java client code from templates.

## Choosing the right tool

| Output | Typical choice |
|---|---|
| Web pages rendered on the server | Thymeleaf (or JTE, Mustache) |
| Transactional emails | Thymeleaf or FreeMarker + `JavaMailSender` |
| Single PDF documents and letters | Thymeleaf/FreeMarker + OpenHTMLtoPDF |
| Reports with tables and charts | JasperReports |
| Mass printing and archiving | The company's output-management system |
| Rich interactive front ends | No server templates – an Angular/React SPA with a REST API |

Whatever you choose, the MVC idea holds: the model provides the data, the template only decides how it looks.
