# Password Security Intelligence Platform — API Documentation

**Base URL:** `https://your-backend.onrender.com/api`  
**Content-Type:** `application/json`  
**Auth:** None required (public API with rate limiting)

---

## Response Envelope

All endpoints return this standard wrapper:

```json
{
  "success": true,
  "message": "Operation description",
  "data": { ... },
  "timestamp": 1703001234567
}
```

On error:
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": 1703001234567
}
```

---

## Endpoints

### 1. POST `/api/analyze`

Analyzes a password for strength, entropy, patterns, and security issues.

**Request:**
```json
{
  "password": "MyP@ssw0rd123!",
  "userId": null
}
```

| Field    | Type    | Required | Notes                     |
|----------|---------|----------|---------------------------|
| password | string  | ✅       | Max 1000 chars             |
| userId   | integer | ❌       | For history tracking       |

**Response:**
```json
{
  "success": true,
  "message": "Analysis complete",
  "data": {
    "score": 85,
    "strength": "Strong",
    "entropy": 76.4,
    "estimatedCrackTime": "3 years",
    "securityLevel": "Very Strong",
    "hasUppercase": true,
    "hasLowercase": true,
    "hasDigits": true,
    "hasSpecialChars": true,
    "isCommonPassword": false,
    "hasKeyboardPattern": false,
    "hasSequentialPattern": false,
    "hasRepeatedChars": false,
    "isDictionaryWord": false,
    "length": 14,
    "characterSetSize": 94,
    "recommendations": ["Great password! Consider using a password manager."],
    "weaknesses": [],
    "isCompromised": false,
    "breachCount": 0
  },
  "timestamp": 1703001234567
}
```

**Strength Labels:** `Very Weak` | `Weak` | `Fair` | `Good` | `Strong` | `Very Strong`

**Score Breakdown:**
- Length ≥ 8: +10, ≥ 12: +10, ≥ 16: +10, ≥ 20: +5
- Uppercase: +10, Lowercase: +10, Digits: +10, Special: +10
- Entropy bonuses: +5 each at 50, 70, 90, 110 bits
- Common password penalty: -50
- Keyboard pattern penalty: -15
- Sequential pattern penalty: -10
- Repeated chars penalty: -10
- Weak word penalty: -10

---

### 2. POST `/api/generate`

Generates cryptographically secure passwords using `java.security.SecureRandom`.

**Request:**
```json
{
  "length": 16,
  "includeUppercase": true,
  "includeLowercase": true,
  "includeDigits": true,
  "includeSymbols": true,
  "count": 5
}
```

| Field            | Type    | Default | Min | Max |
|------------------|---------|---------|-----|-----|
| length           | integer | 16      | 8   | 128 |
| includeUppercase | boolean | true    | —   | —   |
| includeLowercase | boolean | true    | —   | —   |
| includeDigits    | boolean | true    | —   | —   |
| includeSymbols   | boolean | true    | —   | —   |
| count            | integer | 1       | 1   | 10  |

**Response:**
```json
{
  "success": true,
  "data": {
    "passwords": [
      "xK9#mP2@vL5!nR7q",
      "Tz4$wB8%yJ1^cF6&"
    ],
    "length": 16,
    "averageEntropy": 104.7,
    "strengthRating": "Very Strong"
  }
}
```

---

### 3. POST `/api/check-breach`

Checks if a password appears in known data breaches using the Have I Been Pwned API with k-anonymity.

**k-Anonymity Model:** Only the first 5 characters of the SHA-1 hash are sent to HIBP. The full hash never leaves your system.

**Request:**
```json
{
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "compromised": true,
    "breachCount": 247022,
    "riskLevel": "CRITICAL",
    "message": "This password appeared in 247022 data breach(es). Change it immediately!",
    "sha1Prefix": "CBFDA"
  }
}
```

**Risk Levels:**
| Level    | Breach Count      |
|----------|-------------------|
| NONE     | 0                 |
| LOW      | 1–9               |
| MEDIUM   | 10–99             |
| HIGH     | 100–9,999         |
| CRITICAL | 10,000+           |

---

### 4. POST `/api/hash`

Hashes text using one or more cryptographic algorithms. For the Cryptography Education module.

**Request:**
```json
{
  "text": "hello",
  "algorithms": ["MD5", "SHA-1", "SHA-256", "SHA-512", "BCrypt"]
}
```

If `algorithms` is null or empty, all five are used.

**Supported algorithms:** `MD5`, `SHA-1`, `SHA-256`, `SHA-512`, `BCrypt`

**Response:**
```json
{
  "success": true,
  "data": {
    "originalText": "hello",
    "hashes": {
      "MD5": "5d41402abc4b2a76b9719d911017c592",
      "SHA-1": "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d",
      "SHA-256": "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
      "SHA-512": "9b71d224bd62f3785d96d46ad3ea3d73...",
      "BCrypt": "$2a$12$..."
    },
    "descriptions": {
      "MD5": "MD5 (Message Digest 5) — 128-bit hash. Cryptographically broken...",
      "SHA-1": "SHA-1 — 160-bit hash. Deprecated...",
      "SHA-256": "SHA-256 — Part of SHA-2 family. 256-bit hash...",
      "SHA-512": "SHA-512 — 512-bit hash...",
      "BCrypt": "BCrypt — Adaptive password hashing with built-in salt..."
    }
  }
}
```

---

### 5. GET `/api/dashboard`

Returns aggregate analytics about all password analyses performed.

**Response:**
```json
{
  "success": true,
  "data": {
    "totalAnalyses": 1024,
    "averageScore": 54.3,
    "weakPasswordCount": 312,
    "strongPasswordCount": 408,
    "weakPasswordPercentage": 30.5,
    "strongPasswordPercentage": 39.8,
    "averageEntropy": 52.7,
    "compromisedCount": 87,
    "strengthDistribution": [
      { "name": "Very Weak", "value": 102 },
      { "name": "Weak", "value": 210 },
      { "name": "Fair", "value": 278 },
      { "name": "Good", "value": 220 },
      { "name": "Strong", "value": 144 },
      { "name": "Very Strong", "value": 70 }
    ],
    "entropyDistribution": [
      { "range": "0-10 bits", "count": 45 },
      { "range": "10-20 bits", "count": 89 }
    ],
    "recentTrend": [
      { "day": "Mon", "analyses": 120 },
      { "day": "Tue", "analyses": 145 }
    ]
  }
}
```

---

### 6. GET `/api/health`

Service liveness check.

**Response:**
```json
{
  "success": true,
  "data": "Service is running",
  "timestamp": 1703001234567
}
```

---

## Error Codes

| HTTP | Scenario                          |
|------|-----------------------------------|
| 200  | Success                           |
| 400  | Invalid request / validation fail |
| 429  | Rate limit exceeded               |
| 500  | Internal server error             |
| 503  | Dependency (HIBP) unavailable     |

---

## Rate Limits

| Endpoint       | Limit         |
|----------------|---------------|
| `/api/analyze` | 20 req/minute |
| `/api/generate`| 30 req/minute |
| All others     | 30 req/minute |

---

## Security Notes

- Passwords are **never** logged or stored in plaintext.
- HIBP check transmits only the first 5 characters of a SHA-1 hash (k-anonymity).
- All inputs are validated server-side using Jakarta Bean Validation.
- SQL injection is prevented via JPA parameterized queries.
- CORS is restricted to configured trusted origins.
