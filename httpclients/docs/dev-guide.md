# Developer Guide

## Selecting a Post Client

The application selects the `SyncClientApi` bean with the
`http.clients.sync-client` property. The current value is set in
`src/main/resources/application.properties`:

```properties
http.clients.sync-client=restclient
```

`JsonPlaceholderRestClient` is registered only when that property has the value
`restclient`; `JsonPlaceholderRestTemplate` is selected with `resttemplate`. Each
implementation declares its own condition. For example:

```java
@Component
@ConditionalOnProperty(
    prefix = "http.clients",
    name = "sync-client",
    havingValue = "restclient"
)
public class JsonPlaceholderRestClient implements SyncClientApi {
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
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "jdk")
public class JdkClient implements SyncClientApi {
    // ...
}
```

Set `http.clients.sync-client=jdk` to select it. The currently available values are
`restclient` and `resttemplate`. Only one implementation should match the
configured value. If the property is missing or does not match an implementation,
no `SyncClientApi` bean is registered and the application fails to start because
the controller requires one. If multiple implementations use the same matching
value, Spring finds multiple candidates and cannot choose one for the controller.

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
