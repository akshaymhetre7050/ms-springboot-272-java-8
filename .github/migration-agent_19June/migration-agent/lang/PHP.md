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

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "php:8.2-cli"    # PHP 8.2
    # image: "php:8.1-cli"  # PHP 8.1
    # image: "php:8.0-cli"  # PHP 8.0
```

## Commit Conventions
```
chore(migration): migrate {module} from PHP {source} to PHP {target}
```

## Known Pitfalls

1. **`mysql_*` functions removed in PHP 7.** Any code using `mysql_connect()`,
   `mysql_query()`, etc., will produce fatal errors. PDO or MySQLi is required.
   These are always scannable and agentic-eligible, but verify query results handling.

2. **Strict type coercion.** PHP 8 changed several type coercion rules. Code that
   previously passed loosely-typed arguments may now throw `TypeError`. Functions
   accepting mixed numeric types are especially risky.

3. **`create_function()` removed in PHP 8.** Replace with anonymous functions.
   The pattern is automatable but requires verifying the closure scope.

4. **Composer autoload after upgrade.** After changing `php` version constraint in
   `composer.json`, run `composer update` and check for dependency conflicts.
   Always flag `composer.json` as ASSISTED.

5. **Laravel version coupling.** Laravel major versions are tightly coupled to PHP
   versions. Ensure the Laravel version in composer.json is compatible with the
   target PHP version before running the agent.

6. **`match` expression vs `switch`.** The `match` expression (PHP 8) uses strict
   comparison (`===`). Mechanical conversion from `switch` is NOT safe if the
   original code relied on loose comparison. Always ASSISTED.
