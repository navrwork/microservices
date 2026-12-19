# HTTP Clients

A learning project for comparing Java and Spring HTTP clients against the
[JSONPlaceholder](https://jsonplaceholder.typicode.com/) Posts API.

The shared model is `PostDto`, and `SyncClientApi` defines blocking CRUD
operations so each client implementation can provide the same behavior. Spring
`RestClient` and `RestTemplate` implementations are available. The base URL and
selected client are configured in `src/main/resources/application.properties`:

```properties
http.clients.sync-client=restclient
clients.jsonplaceholder.base-url=https://jsonplaceholder.typicode.com
```

`http.clients.sync-client` selects the implementation: use `restclient` or
`resttemplate`. See the [developer guide](docs/dev-guide.md) for how
the selection works and how to add another implementation.

The local endpoint `GET /api/posts/{postId}` proxies a request to
`GET /posts/{postId}` on JSONPlaceholder. Start the app and try:

```text
http://localhost:8080/api/posts/1
```

Other client options to explore:

| Client | Brief overview | Status |
| --- | --- | --- |
| JDK `HttpClient` | Built into Java; supports synchronous and asynchronous requests without a Spring dependency. | Planned |
| Spring `WebClient` | Non-blocking, reactive API; should use a reactive contract rather than blocking to fit the synchronous one. | Planned |
| Spring Cloud OpenFeign | Declarative client generated from an annotated Java interface. | Planned |
| Spring `RestClient` | Fluent, synchronous API for imperative applications. | Available |
| `RestTemplate` | Older synchronous Spring client, useful mainly for understanding and maintaining existing applications. | Available |

JSONPlaceholder is a demo service: write operations return simulated responses
and do not persist changes.

## Requirements

- JDK 21

## Run

On Windows:

```powershell
.\gradlew.bat bootRun
.\gradlew.bat test
```
