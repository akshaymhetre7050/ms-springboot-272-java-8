# Language Adapter — .NET

## Detection
```
Indicator files:  *.csproj | *.sln | global.json | NuGet.Config | Directory.Build.props
File extensions:  .cs | .vb | .fs | .cshtml | .razor
Test patterns:    **/*Tests.cs | **/*Test.cs | **/*Spec.cs
```

## Version Extraction Rules
```
*.csproj:
  <TargetFramework>net472</TargetFramework>
  <TargetFramework>net8.0</TargetFramework>
  <TargetFrameworks>net6.0;net7.0;net8.0</TargetFrameworks>

global.json:
  "sdk": { "version": "8.0.200" }
```

## Supported Migration Corridors
| From                | To        | Complexity | Notes                                        |
|---------------------|-----------|------------|----------------------------------------------|
| .NET Framework 4.x  | .NET 6    | High       | System.Web gone; runtime fundamentally diff  |
| .NET Framework 4.x  | .NET 8    | High       | LTS target; largest change set               |
| .NET Core 2.1       | .NET 6    | Low-Medium | Minor breaking changes                       |
| .NET 5              | .NET 8    | Low        | Minor API surface changes                    |
| .NET 6              | .NET 8    | Low        | LTS to LTS; minimal changes                  |

## Breaking Changes

### System.Web — REMOVED in .NET Core/.NET 5+
```
System.Web.HttpContext          → Microsoft.AspNetCore.Http.HttpContext
System.Web.HttpRequest          → Microsoft.AspNetCore.Http.HttpRequest
System.Web.HttpResponse         → Microsoft.AspNetCore.Http.HttpResponse
System.Web.SessionState.*       → Microsoft.AspNetCore.Http.ISession
System.Web.Security.FormsAuthentication → Microsoft.AspNetCore.Authentication.Cookies.*
System.Web.UI.Page (WebForms)   → ARCHITECTURAL: no equivalent; migrate to MVC/Razor/Blazor
System.Web.UI.UserControl       → ARCHITECTURAL: Razor Component or MVC Partial View
HttpServerUtility.MapPath(...)  → IWebHostEnvironment.WebRootPath
HttpUtility.HtmlEncode(...)     → System.Net.WebUtility.HtmlEncode(...)
                                   or HtmlEncoder from System.Text.Encodings.Web
```

### WCF — ARCHITECTURAL
```
System.ServiceModel.*           → ARCHITECTURAL (CoreWCF available as third-party)
                                   or migrate to gRPC, REST, or minimal API
```

### AppSettings / ConfigurationManager
```
System.Configuration.ConfigurationManager.AppSettings["key"]
  → IConfiguration["key"]
  → Or: _configuration.GetValue<string>("key")
  → Requires dependency injection setup in Program.cs
```

### Thread & Async
```
Thread.Abort()                  → REMOVED — use CancellationToken instead
Thread.Suspend() / Resume()     → REMOVED
AppDomain.CreateDomain()        → REMOVED (single AppDomain in .NET Core)
BinaryFormatter                 → OBSOLETE (security) → use System.Text.Json or JsonSerializer
```

### NuGet Packages
```
Microsoft.AspNet.Mvc            → Microsoft.AspNetCore.Mvc (different package)
EntityFramework (EF6)           → Microsoft.EntityFrameworkCore (EF Core)
System.Data.SQLite              → Microsoft.Data.Sqlite
Newtonsoft.Json                 → System.Text.Json (built-in) or keep Newtonsoft
```

## Build Commands
```yaml
verification:
  build:
    command: "dotnet build --configuration Release --no-incremental"
  test:
    command: "dotnet test --no-build --filter Category!=Integration"
  sandbox:
    image: "mcr.microsoft.com/dotnet/sdk:8.0"
```

## Comment Syntax
```csharp
// MIGRATION: [explanation]
// TODO [MIGRATION]: [what needs manual attention]
```

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "mcr.microsoft.com/dotnet/sdk:8.0"   # .NET 8 LTS
    # image: "mcr.microsoft.com/dotnet/sdk:6.0"  # .NET 6 LTS
```

## Commit Conventions
```
chore(migration): migrate {module} from {source} to {target}
```

## Known Pitfalls

1. **WebForms has no direct equivalent.** `System.Web.UI.Page` cannot be migrated
   automatically. Plan a parallel workstream to rewrite WebForms pages as MVC/Razor/Blazor
   before or alongside the runtime upgrade.

2. **WCF services.** `System.ServiceModel.*` is not included in .NET 6+. Either adopt
   CoreWCF (community port), migrate to gRPC, or expose as REST. Always P4/Manual.

3. **ConfigurationManager.** Any code using `System.Configuration.ConfigurationManager`
   must be refactored to use `IConfiguration` via dependency injection. This requires
   Program.cs / Startup.cs changes — always flag as Assisted.

4. **BinaryFormatter is OBSOLETE.** Classes using `BinaryFormatter` for serialization
   will fail. Replace with `System.Text.Json`, `Newtonsoft.Json`, or `MessagePack`.

5. **AppDomain.CreateDomain().** .NET Core has a single AppDomain. Any code creating
   additional AppDomains must be redesigned. Always P4/Manual.

6. **HttpContext.Current.** The static `HttpContext.Current` is not available in .NET
   Core. Inject `IHttpContextAccessor` instead. Affects any code outside the request
   pipeline that needs the HTTP context.
