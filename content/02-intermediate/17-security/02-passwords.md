---
title: Storing Passwords
minutes: 7
summary: |-
  - Never store passwords in plain text or encrypted – store a **hash** that can be checked but not reversed.
  - Fast hashes (SHA-256, MD5) are wrong for passwords: attackers try billions of guesses per second.
  - Use a **slow, salted** password hash: **Argon2id**, **bcrypt**, scrypt or PBKDF2 with many iterations. The random **salt** makes equal passwords produce different hashes.
  - In Spring: `PasswordEncoder`; `PasswordEncoderFactories.createDelegatingPasswordEncoder()` stores the algorithm as a prefix (`{bcrypt}…`) so you can upgrade later.
  - Compare secrets in **constant time**; often the best option is not to store passwords at all and use a central identity provider.
quiz:
  - question: Why is SHA-256 alone a bad choice for storing passwords?
    options: [It is not secure for anything, It is so fast that attackers can test billions of guesses per second, It produces hashes that are too long, It cannot hash Unicode]
    answer: 1
  - question: What does a salt achieve?
    options: [It encrypts the password, 'Equal passwords get different hashes, so precomputed tables and comparing users don''t work', It makes hashing faster, It replaces the need for TLS]
    answer: 1
  - question: What does the `{bcrypt}` prefix in a stored hash like `{bcrypt}$2a$10$…` allow?
    options: [Faster logins, Choosing the right algorithm per hash – so old hashes keep working when you switch algorithms, Decrypting the password, Skipping the salt]
    answer: 1
---

# Storing Passwords

If your application logs users in with a password, it must store something to check the password against. How you store it decides what happens when – not if – the database leaks.

## Not like this

- **Plain text**: a single leak exposes every password – and people reuse passwords for their e-mail and online banking.
- **Encrypted**: whoever gets the key (often stored on the same server) decrypts everything. Passwords never need to be decrypted, only checked.
- **Fast hash** (MD5, SHA-1, SHA-256): one-way, but designed to be fast. A GPU tests billions of SHA-256 guesses per second; common passwords fall in seconds. And identical passwords give identical hashes.

## Slow, salted hashes

A **password hash function** is built for this job:

- It is **slow on purpose** and tunable (iterations, memory cost). For the server, 100 ms per login is fine; for an attacker, it makes each guess expensive.
- It uses a random **salt** per password, stored with the hash. Equal passwords produce different hashes, and precomputed tables (*rainbow tables*) are useless.

Recommended algorithms: **Argon2id** (winner of the Password Hashing Competition), **bcrypt**, **scrypt**, and **PBKDF2** with a high iteration count (OWASP recommends 600,000 iterations for PBKDF2-HMAC-SHA256). The JDK includes PBKDF2, so you can see the difference right here:

::tryit{security-password-hashing}

## PasswordEncoder in Spring Security

Spring Security wraps these algorithms in the `PasswordEncoder` interface:

```java
@Bean
PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
}
```

```java
String stored = passwordEncoder.encode("Sommer2026!");
// {bcrypt}$2a$10$N9qo8uLOickgx2ZMRZoMye.IjZAgcfl7p92ldGxad68LJZdL17lhW

boolean ok = passwordEncoder.matches(input, stored);
```

The **delegating** encoder writes the algorithm as a prefix (`{bcrypt}`, `{argon2}`, `{pbkdf2}`). That makes upgrades possible: new hashes use the current default, old ones are still verified with their own algorithm and can be re-hashed at the next successful login (`upgradeEncoding`).

## Comparing secrets

When you compare secrets yourself (tokens, API keys, signatures), use a **constant-time** comparison such as `MessageDigest.isEqual(a, b)`. A normal `equals` stops at the first different character, and the timing difference can, in principle, leak how much of a guess was right. `PasswordEncoder.matches` already does this for you.

## Better: don't store passwords at all

In banks and insurers, employees log in via the company's central identity system (Active Directory, Microsoft Entra ID, Keycloak), and customers via a central customer login with a second factor. Applications then never see a password – they receive a **token** from an identity provider. That's the topic of the token lessons in this chapter. Storing passwords yourself should be the exception.

> [!WARNING]
> Also protect the login itself: limit failed attempts (rate limiting, temporary lockout), give the same error message for "unknown user" and "wrong password", and never log passwords – not even in debug logs.
