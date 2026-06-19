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

---
---

# Language Adapter — Python

## Detection
```
Indicator files:  requirements.txt | pyproject.toml | setup.py | setup.cfg | Pipfile
File extensions:  .py
Test patterns:    tests/**/*.py | test_*.py | *_test.py
```

## Version Extraction Rules
```
setup.py:         python_requires='>=3.8'
pyproject.toml:   requires-python = ">=3.8"
.python-version:  3.11.4
runtime.txt:      python-3.11.4
```

## Supported Migration Corridors
| From        | To      | Complexity | Notes                                        |
|-------------|---------|------------|----------------------------------------------|
| Python 2.7  | 3.8+    | High       | Print, unicode, iterators, all changed       |
| Python 3.6  | 3.11+   | Low-Medium | Deprecated features, f-strings available     |
| Python 3.8  | 3.12+   | Low        | Minor syntax deprecations                    |
| Django 2.x  | 4.x     | Medium     | URL patterns, middleware, async support      |
| Flask 1.x   | 2.x/3.x | Low        | Click upgrade, async support                 |

## Breaking Changes

### Python 2 → 3
```
print "..."            → print("...")
print >> sys.stderr    → print(..., file=sys.stderr)
unicode(x)             → str(x)
basestring             → str
xrange(n)              → range(n)
dict.has_key(k)        → k in dict
dict.iteritems()       → dict.items()
dict.itervalues()      → dict.values()
dict.iterkeys()        → dict.keys()
/  (integer division)  → //  (explicit integer division)
raw_input()            → input()
reduce()               → from functools import reduce; reduce()
filter(), map()        → return iterators not lists; wrap in list() if needed
raise Exception, msg   → raise Exception(msg)
except Exception, e:   → except Exception as e:
exec "code"            → exec("code")
long                   → int (long removed; int is arbitrary precision)
```

### Django 2 → 4
```
from django.conf.urls import url   → from django.urls import re_path (or path)
url(r'^...', ...)                  → re_path(r'^...', ...) or path('...', ...)
from django.utils.encoding import force_text → force_str
from django.utils.encoding import smart_text → smart_str
from django.utils.translation import ugettext → gettext
from django.utils.translation import ugettext_lazy → gettext_lazy
AUTH_USER_MODEL usage              → verify custom user model compatibility
```

## Build Commands
```yaml
verification:
  build:
    command: "python -m py_compile $(find . -name '*.py' | head -100)"
  test:
    command: "pytest tests/ -x --tb=short"
  sandbox:
    image: "python:3.12-slim"
```

## Comment Syntax
```python
# MIGRATION: [explanation]
# TODO [MIGRATION]: [what needs manual attention]
```

---
---

# Language Adapter — PHP

## Detection
```
Indicator files:  composer.json | composer.lock | artisan (Laravel)
File extensions:  .php | .phtml
Test patterns:    tests/**/*Test.php | **/*Test.php
```

## Version Extraction Rules
```
composer.json:    "require": { "php": "^7.4" }
.php-version:     8.2
```

## Supported Migration Corridors
| From      | To     | Complexity | Notes                                         |
|-----------|--------|------------|-----------------------------------------------|
| PHP 5.6   | PHP 7  | Medium     | mysql_* removed; strict types available       |
| PHP 5.6   | PHP 8  | High       | Many deprecations; named args; match expr      |
| PHP 7.x   | PHP 8  | Low-Medium | Nullable types, union types, named arguments  |
| Laravel 8 | 10     | Medium     | Service providers, routing, facades           |
| Laravel 9 | 11     | Low        | Minor changes; PHP 8.2+ required              |

## Breaking Changes

### PHP 5 → 7+
```
mysql_connect()          → mysqli_connect() or PDO::__construct()
mysql_query()            → mysqli_query() or PDOStatement::execute()
mysql_fetch_array()      → mysqli_fetch_array() or PDOStatement::fetch()
mysql_real_escape_string → mysqli_real_escape_string() or PDO prepared statements
ereg()                   → preg_match()
eregi()                  → preg_match() with 'i' flag
split()                  → preg_split() or explode()
session_register()       → $_SESSION['key'] = value
session_is_registered()  → isset($_SESSION['key'])
Call-time pass-by-ref    → REMOVED: &$var in function call — move to signature
```

### PHP 7 → 8
```
create_function()         → REMOVED → anonymous function
each()                    → REMOVED → foreach or list()
__autoload()              → REMOVED → spl_autoload_register()
Undefined variables in interpolation → TypeError
str_contains, str_starts_with, str_ends_with → now built-in (use directly)
match expression          → use instead of switch where returning a value
Named arguments           → available and recommended for clarity
```

## Build Commands
```yaml
verification:
  build:
    command: "php -l src/**/*.php"
  test:
    command: "./vendor/bin/phpunit --testdox"
  sandbox:
    image: "php:8.2-cli"
```

## Comment Syntax
```php
// MIGRATION: [explanation]
// TODO [MIGRATION]: [what needs manual attention]
```

---
---

# Language Adapter — Perl

## Detection
```
Indicator files:  Makefile.PL | Build.PL | cpanfile | META.yml | META.json
File extensions:  .pl | .pm | .t
Test patterns:    t/**/*.t
```

## Supported Migration Corridors
| From      | To     | Complexity | Notes                                          |
|-----------|--------|------------|------------------------------------------------|
| Perl 5.8  | 5.36+  | Medium     | Many deprecations; strict/warnings required    |
| Perl 5.14 | 5.36+  | Low        | Mainly deprecated syntax removal               |

## Breaking Changes
```
POSIX::*         → Verify each function — some deprecated
defined(@array)  → REMOVED in 5.16 → use @array instead
defined(%hash)   → REMOVED in 5.16 → use %hash instead
$[              → REMOVED (array base, always assumed 0)
Indirect object syntax (new Foo) → use Foo->new() always
given/when      → EXPERIMENTAL/removed in 5.38 — use if/elsif chains
Unicode pragma  → 'use utf8' and 'use open' recommended
```

## Build Commands
```yaml
verification:
  build:
    command: "perl -c lib/**/*.pm"
  test:
    command: "prove -l t/"
  sandbox:
    image: "perl:5.38"
```

## Comment Syntax
```perl
# MIGRATION: [explanation]
# TODO [MIGRATION]: [what needs manual attention]
```

---
---

# Language Adapter — Frontend (JavaScript / TypeScript)

## Detection
```
Indicator files:  package.json | tsconfig.json | webpack.config.js | vite.config.ts
File extensions:  .js | .ts | .jsx | .tsx | .vue | .svelte
Test patterns:    **/*.test.ts | **/*.spec.ts | **/*.test.jsx
```

## Framework Detection (from package.json dependencies)
```
react / react-dom            → React (check version for migration corridor)
@angular/core                → Angular
vue                          → Vue (check version: 2 vs 3)
svelte                       → Svelte
next                         → Next.js
nuxt                         → Nuxt.js
gatsby                       → Gatsby
```

## Supported Migration Corridors
| From               | To               | Complexity | Notes                              |
|--------------------|------------------|------------|-------------------------------------|
| React 16 (classes) | React 18 (hooks) | High       | Class→function components           |
| React 17           | React 18         | Low        | Automatic JSX transform             |
| AngularJS 1.x      | Angular 14+      | Very High  | Completely different framework      |
| Angular 12         | Angular 17+      | Medium     | Standalone components, new control flow |
| Vue 2              | Vue 3            | High       | Composition API, breaking changes   |
| Webpack 4          | Webpack 5/Vite   | Medium     | Config format changes               |
| Node 14            | Node 20 LTS      | Low        | ESM, fetch native, crypto changes   |

## Key Breaking Changes

### React Class → Hooks (always ASSISTED/MANUAL)
```
class MyComponent extends React.Component
  → function MyComponent(props) — requires reasoning about lifecycle
this.state = {...}  → const [state, setState] = useState(...)
this.setState(...)  → setState(...)
componentDidMount   → useEffect(..., [])
componentDidUpdate  → useEffect(..., [deps])
componentWillUnmount→ useEffect(() => { return () => { /* cleanup */ } }, [])
```

### React 18
```
ReactDOM.render(<App />, el)          → createRoot(el).render(<App />)
ReactDOM.hydrate(...)                  → hydrateRoot(...)
```

### Vue 2 → 3
```
Vue.component(...)  → app.component(...)
Vue.directive(...)  → app.directive(...)
new Vue({...})      → createApp({...})
$on / $off / $once  → REMOVED — use mitt or external event bus
Vue.set(...)        → direct assignment (Proxy-based reactivity)
Vue.delete(...)     → delete operator
.sync modifier      → v-model:propName
$listeners          → merged into $attrs
```

### Angular (NgModules → Standalone)
```
@NgModule declarations → @Component({ standalone: true, imports: [...] })
CommonModule import    → import NgIf, NgFor etc. individually
FormsModule            → import FormsModule or ReactiveFormsModule in standalone
RouterModule           → provideRouter() in bootstrapApplication
```

### Node.js Upgrades
```
require('crypto').createHash('md5')  → verify algorithm still supported
Buffer(string)                       → Buffer.from(string)     (Node 6+ safe)
new Buffer(...)                      → Buffer.alloc() / Buffer.from()
process.binding(...)                 → REMOVED internal — find alternative
url.parse(...)                       → new URL(...)            (Node 10+)
```

## Build Commands
```yaml
verification:
  build:
    command: "npm run build"           # or: npx tsc --noEmit (type-check only)
  test:
    command: "npm test -- --passWithNoTests"
  sandbox:
    image: "node:20-alpine"
```

## Comment Syntax
```javascript
// MIGRATION: [explanation]
// TODO [MIGRATION]: [what needs manual attention]
/* MIGRATION: multi-line */
```

## Special Consideration — TypeScript
If the project uses TypeScript, add type-checking as a separate verification step:
```yaml
verification:
  build:
    command: "npx tsc --noEmit && npm run build"
```
TypeScript strict mode (`"strict": true`) may surface additional issues after a
framework upgrade — run `tsc --strict` during discovery to surface these early.
