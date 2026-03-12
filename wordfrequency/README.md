# Exercise C - Word Frequency Analysis

REST API built with Java and Spring Boot that analizes a text file and returns the 10 most frequent words along with their occurrence count.

## Tech Stack

- Java 17
- Spring Boot 3
- Lombok
- Maven

## Endpoint

POST /word/frequency

Accepts a text file and returns the 10 most frequent words in the document.

## Sample File

A sample text file is available at `docs/test_input.txt`.

## Testing with Postman

1. Run the project with `./mvnw spring-boot:run`
2. In Postman, create a **POST** request to `http://localhost:8080/word/frequency`
3. Go to **Body** -> select **form-data**
4. Add a key named `file`, change the type from **Text** to **File**
5. Select `docs/test_input.txt` as the value (or any text file you want to test with)
6. Click **Send**

The response is a JSON array with the top 10 words and their frequency:

```json
[
  { "word": "the", "frequency": 32 },
  { "word": "is", "frequency": 12 }
]
```

## Notes

- Word comparison is case-insensitive
- Punctuation and special characters are ignored
- Words are normalized before counting (trimmed and lowercased)
