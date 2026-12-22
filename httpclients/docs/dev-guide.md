# Developer Guide

## Request flow from Spring entry point to DTO

The following flow describes a call to `GET /api/posts/detail/{postId}`:

```text
HTTP client
  |
  | GET /api/posts/detail/{postId}
  v
Spring Boot embedded server
  |
  | Dispatches the request
  v
DispatcherServlet
  |
  | Resolves route and method argument
  v
HttpClientDemoController.getPostDetail(postId)
  |
  | Calls the configured SyncClientApi
  v
JdkHttpClientAdapter
  OR RestClientAdapter
  OR RestTemplateAdapter
  |
  | Sets Accept and sends GET /posts/{postId}
  v
Selected PayloadFormatter
  |
  | Sends the upstream request
  v
JSONPlaceholder
  |
  | HTTP 2xx response with JSON Content-Type
  v
Jackson ObjectMapper
  |
  | Deserializes the response body
  v
PostDto
  |
  | PostDetailDto.from(post)
  v
PostDetailDto
  |
  | Jackson applies @JsonProperty, @JsonAlias, @JsonFormat,
  | @JsonInclude, @JsonIgnoreProperties, and @JsonIgnore
  v
Spring HttpMessageConverter
  |
  | Serializes PostDetailDto into the response body
  v
HTTP response
```

For `GET /api/new-posts/detail/{postId}`, the upstream and DTO flow is similar,
but `NewHttpClientDemoController` converts `PostDetailDto` with
`ToonPayloadFormatter.encodeDetail(...)` instead of returning it to a Jackson
HTTP response converter:

```text
PostDto
  -> PostDetailDto.from(post)
  -> ToonPayloadFormatter.encodeDetail(detail)
  -> application/toon response body
```

Spring MVC uses `DispatcherServlet` to select the controller and method.
`SyncClientApi` provides the selected blocking HTTP client implementation.
The selected `PayloadFormatter` encodes and decodes upstream payloads;
`PostDto` represents the upstream post response, and `PostDetailDto` is the
application response model enriched with demo formatting fields.

## Selecting a Post Client

The application selects the `SyncClientApi` bean with the
`http.clients.sync-client` property. The current value is set in
`src/main/resources/application.properties`:

```properties
http.clients.sync-client=restclient
```

`JdkHttpClientAdapter` is selected with `jdk`, `RestClientAdapter` with
`restclient`, and `RestTemplateAdapter` with `resttemplate`. Each
implementation declares its own condition. For example:

```java
@Component
@ConditionalOnProperty(
    prefix = "http.clients",
    name = "sync-client",
    havingValue = "jdk"
)
public class JdkHttpClientAdapter implements SyncClientApi {
    // ...
}
```

Spring scans the implementation and evaluates its condition. When it matches,
Spring creates the bean as a `SyncClientApi`. `HttpClientDemoController` injects that
interface, so it does not depend on the concrete client class.

## Adding another implementation

Implement `SyncClientApi` and give the implementation its own property value:

```java
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "example")
public class ExampleSyncClient implements SyncClientApi {
    // ...
}
```

The currently available values are `jdk`, `restclient`, and `resttemplate`.
Only one implementation should match the configured value. If the property is
missing or does not match an implementation, no `SyncClientApi` bean is
registered and the application fails to start because the controller requires
one. If multiple implementations use the same matching value, Spring finds
multiple candidates and cannot choose one for the controller.

The value can also be overridden at launch:

```powershell
.\gradlew.bat bootRun --args="--http.clients.sync-client=jdk"
```

Or with the environment variable `HTTP_CLIENTS_SYNC_CLIENT=jdk` (Spring Boot
removes dashes when mapping property names to environment variables).

The current blocking `SyncClientApi` suits clients such as `RestClient`, JDK
`HttpClient`, OpenFeign, and `RestTemplate`. A future non-blocking `WebClient`
implementation should use a separate `ReactiveClientApi`, typically returning
Reactor `Mono` and `Flux` values, rather than blocking to fit this interface.

## Selecting a data format

The application selects the `PayloadFormatter` implementation with
`http.clients.format`:

```properties
http.clients.format=json
# http.clients.format=xml
# http.clients.format=toon
```

`JsonPayloadFormatter` is the default and is selected when the property is missing.
`XmlPayloadFormatter` and `ToonPayloadFormatter` are selected with `xml` and `toon`.
Each implementation sets the corresponding HTTP `Accept` and `Content-Type`
headers and is used by all configured synchronous client implementations.

JSON and XML are standard payload formats supported by Jackson. The project uses
Jackson 3 with `tools.jackson.databind.ObjectMapper` for JSON and
`tools.jackson.dataformat.xml.XmlMapper` for XML. Jackson annotations and
configuration apply only to their mapper. They do not register XML or TOON support
globally, and they do not change the upstream API's supported formats.

Use the appropriate Jackson module and dependencies before adding another
standard format. XML support is provided by `jackson-dataformat-xml`, while JSON
is provided by the existing Spring/Jackson dependencies. TOON is a custom format
for this project and has no standard Jackson module or Spring HTTP converter.
It therefore requires an implementation that explicitly parses and serializes
TOON payloads.

The format property selects the local conversion implementation; it does not
make an external service accept that format. JSONPlaceholder primarily accepts
and returns JSON. Switching to XML or TOON requires an upstream endpoint that
supports the corresponding `application/xml` or `application/toon` media type.

## HTTP `MessageConverter` flow

A Spring `HttpMessageConverter` converts Java objects into HTTP request payloads
and converts HTTP response payloads into Java objects. Spring selects a converter
from both the Java type and the media type.

The request/response flow is:

1. The client sets `Accept` to advertise the response formats it can process.
2. The client sets `Content-Type` to describe an outgoing request body.
3. Spring chooses a converter whose supported media types match the headers.
4. On a response, Spring examines the server's `Content-Type` and chooses a
   compatible converter.
5. The converter serializes or deserializes the Java object.

For example, a standard JSON or XML Jackson converter can handle JSON or XML
without application code calling an encoder or decoder directly. The
`PayloadFormatter` implementations in this project demonstrate format selection
explicitly, but the same responsibility can be moved into registered
`HttpMessageConverter` beans.

A custom format requires a custom converter. For example:

```java
public class ToonHttpMessageConverter
        extends AbstractHttpMessageConverter<PostDto> {

    public ToonHttpMessageConverter() {
        super(MediaType.valueOf("application/toon"));
    }

    @Override
    protected boolean supports(Class<?> type) {
        return PostDto.class.isAssignableFrom(type);
    }

    @Override
    protected PostDto readInternal(
            Class<? extends PostDto> type,
            HttpInputMessage inputMessage) {
        // Read and parse application/toon payload.
        throw new UnsupportedOperationException();
    }

    @Override
    protected void writeInternal(
            PostDto post,
            HttpOutputMessage outputMessage) {
        // Serialize post as application/toon payload.
        throw new UnsupportedOperationException();
    }
}
```

Register the converter with `RestClient`, `RestTemplate`, or Spring MVC. Jackson
XML support requires `jackson-dataformat-xml` and the appropriate XML converter;
adding a dependency alone does not register a new format in every HTTP client.

Spring cannot automatically support an unknown media type. It does not know how
to parse TOON from a `Content-Type` such as `application/toon`. A converter must
declare that media type and implement the parsing or serialization. The upstream
server must return `Content-Type` correctly; otherwise, Spring or the HTTP client
cannot dispatch the response to the custom converter reliably.

## Using TOON only in `NewHttpClientDemoController`

TOON can be isolated to a demo controller without changing the format used by
the configured `SyncClientApi`. `NewHttpClientDemoController` retrieves
`PostDto` values through the normal JSON upstream client, then `ToonPayloadFormatter`
encodes those values for the local HTTP response.

```java
@GetMapping(produces = "application/toon")
public String getNewPosts() {
    return toonPayloadFormatter.encodeList(clientApi.getPosts());
}
```

This keeps `/api/posts` on the configured upstream format while
`/api/new-posts` advertises `application/toon`. It is a local presentation
demo: it does not send TOON requests upstream or make JSONPlaceholder support
TOON. Use this approach only when the controller response itself should demonstrate
TOON; use the `PayloadFormatter` bean flow when the upstream service and HTTP client
must also exchange TOON payloads.

## Demonstrating Jackson formatting with `PostDetailDto`

`PostDetailDto` extends the basic post view with fields that demonstrate Jackson
formatting options:

- `LocalDate publishedDate`, serialized using `yyyy-MM-dd`
- `Double rating`, serialized as a JSON string
- `String internalCode`, excluded from JSON using `@JsonIgnore`

The Jackson 3 annotations are applied directly to the record components:

```java
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
LocalDate publishedDate,

@JsonFormat(shape = JsonFormat.Shape.STRING)
Double rating,

@JsonIgnore String internalCode
```

`PostDetailDto.from(PostDto)` creates demo-only detail values from an existing
post. The additional fields are not supplied by JSONPlaceholder.

The standard controller exposes the detail response as JSON:

```text
GET /api/posts/detail/{postId}
```

The same detail is available in TOON from the new demo controller:

```text
GET /api/new-posts/detail/{postId}
Accept: application/toon
```

`ToonPayloadFormatter.encodeDetail(PostDetailDto)` serializes the additional
fields for the TOON response. These Jackson annotations control JSON/XML-style
formatted object serialization; they do not change the custom TOON output.
