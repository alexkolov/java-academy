---
title: HTTP in 10 Minutes
minutes: 9
summary: |-
  - The web runs on **HTTP**: the browser (or another program) sends a **request**, the server answers with a **response**. Both are plain text with a start line, headers and an optional body.
  - A request has a **method** and a **path**: `GET /policies/KFZ-1001`. The main methods: `GET` reads, `POST` creates or submits, `PUT` replaces, `PATCH` changes part, `DELETE` removes.
  - The response starts with a **status code**: `2xx` success (`200 OK`, `201 Created`), `3xx` redirect, `4xx` the client's fault (`400`, `401`, `403`, `404`), `5xx` the server's fault (`500`).
  - **Headers** carry metadata: `Content-Type`, `Accept`, `Location`, `Authorization`, `Set-Cookie`/`Cookie`. The **body** carries HTML for pages or **JSON** for APIs.
  - HTTP is **stateless**: each request stands alone. Logins are remembered with a session **cookie** or a token sent with every request.
  - Always **HTTPS** in practice: the same protocol, encrypted with TLS.

  ```text
  GET /policies/KFZ-1001 HTTP/1.1        HTTP/1.1 200 OK
  Accept: application/json               Content-Type: application/json

                                         {"number":"KFZ-1001","status":"ACTIVE"}
  ```
quiz:
  - question: A customer opens their policy page in the browser. Which request does the browser send?
    options: ['`GET /policies/KFZ-1001`', '`POST /policies/KFZ-1001`', '`DELETE /policies/KFZ-1001`', '`OPEN /policies/KFZ-1001`']
    answer: 0
  - question: The server answers `404 Not Found`. What does that mean?
    options: [The server crashed, The requested resource doesn't exist, The user is not logged in, The request was successful]
    answer: 1
    explanation: 4xx codes mean the request can't be served as it is. 401/403 are about missing or insufficient rights, 500 would be a server error.
  - question: How does a web application know on the next request that you are logged in, although HTTP is stateless?
    options: [The server remembers your IP address, The browser sends a session cookie or a token with every request, HTTP keeps the connection open forever, It doesn't – you log in on every page]
    answer: 1
  - question: Which header tells the client what kind of data the body contains?
    options: ['`Content-Type`', '`Host`', '`Location`', '`Accept`']
    answer: 0
    explanation: '`Content-Type` describes the body that is sent, e.g. `application/json` or `text/html`. `Accept` is what the client would like to receive.'
---

# HTTP in 10 Minutes

Everything in the next chapters – controllers, forms, REST APIs – is about answering HTTP requests. Spring hides most of the details, but you need to know what travels between browser and server. Otherwise annotations like `@GetMapping` or `@ResponseStatus(HttpStatus.CREATED)` are just magic words.

## Request and response

HTTP is a simple conversation: a **client** (browser, mobile app, another service) sends a **request**, the **server** sends back exactly one **response**. Both are text messages with the same structure:

1. a **start line** – for a request the method and path, for a response the status code,
2. **headers** – `Name: value` lines with metadata,
3. an empty line,
4. an optional **body** – the actual content.

Run it: the program below is a tiny "web server" that reads a request as text, looks at method and path and writes a response. Change the path to `/policies/KFZ-9999` or the method to `DELETE`.

::tryit{http-request-response}

A real server like Tomcat (which Spring Boot starts for you) does exactly this – only faster, safer and for thousands of requests at once. Spring then calls the method of your controller that matches method and path.

## Methods: what the client wants

| Method | Meaning | Example |
|---|---|---|
| `GET` | Read something. Never changes data | Show a policy, list claims |
| `POST` | Create something or submit a form | Report a new claim, log in |
| `PUT` | Replace something completely | Store a changed address |
| `PATCH` | Change part of something | Change only the payment frequency |
| `DELETE` | Remove something | Cancel a standing order |

`GET` requests can be repeated, bookmarked and cached – which is why they must never change data. A link like `/policies/1/delete` that deletes on `GET` is a classic bug: a browser's prefetch or a search engine crawler could trigger it.

## Status codes: how it went

The first digit tells you the category:

| Range | Meaning | Codes you'll see |
|---|---|---|
| `2xx` | Success | `200 OK`, `201 Created`, `204 No Content` |
| `3xx` | Go somewhere else | `302 Found` / `303 See Other` (redirect after a form), `304 Not Modified` |
| `4xx` | The client's fault | `400 Bad Request` (invalid input), `401 Unauthorized` (not logged in), `403 Forbidden` (logged in, but not allowed), `404 Not Found`, `409 Conflict` |
| `5xx` | The server's fault | `500 Internal Server Error`, `503 Service Unavailable` |

Choosing the right code matters: monitoring counts `5xx` as errors of *your* system, while a `400` tells the caller to fix the request. Sending `200 OK` with an error message in the body confuses every client.

## Headers and body

Headers that you'll meet again and again:

| Header | Purpose |
|---|---|
| `Content-Type` | What the body is: `text/html`, `application/json`, `application/x-www-form-urlencoded` (a submitted form) |
| `Accept` | What the client would like back |
| `Location` | Where to go next – after a redirect, or the URL of something just created (`201`) |
| `Authorization` | Credentials, e.g. `Bearer <token>` |
| `Set-Cookie` / `Cookie` | The server sets a cookie, the browser sends it back with every request |

The body of a web page is HTML. The body of an API response is usually **JSON** – text with objects in `{ }`, lists in `[ ]` and `"name": value` pairs. Spring converts your Java objects to JSON and back automatically.

Parameters can travel in three places: in the **path** (`/policies/KFZ-1001`), in the **query string** (`/claims?status=OPEN&page=2`) or in the **body** (a form or JSON). In Spring that's `@PathVariable`, `@RequestParam` and `@RequestBody` / `@ModelAttribute` – you'll use all of them in the controllers chapter.

## Stateless – and how logins still work

HTTP has no memory: the server treats every request on its own. Yet after logging in to online banking you stay logged in. Two ways make that work:

- **Session cookie:** after the login the server creates a session, stores it on its side and sends `Set-Cookie: SESSION=abc123`. The browser sends `Cookie: SESSION=abc123` with every following request, and the server looks the session up.
- **Token:** the client gets a signed token and sends it with every request in the `Authorization` header – common for APIs and mobile apps.

The security chapters show both in detail. For now: whatever proves who you are travels with *every* request.

## HTTPS

In real systems you only use **HTTPS**: the same HTTP messages, sent through an encrypted TLS connection. Nobody on the way can read or change them – for bank and insurance data a must, and required by every client's security rules. The browser shows the lock icon; in your application code nothing changes.

> [!TIP]
> Open the developer tools of your browser (`F12`), tab *Network*, and reload any page. You see every request with method, status code, headers and body – the best way to understand what a web application really does.
