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

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "python:3.12-slim"    # Python 3.12 LTS
    # image: "python:3.11-slim"  # Python 3.11
    # image: "python:3.10-slim"  # Python 3.10
```

## Commit Conventions
```
chore(migration): migrate {module} from Python {source} to Python {target}
```

## Known Pitfalls

1. **Integer division.** The `/` operator in Python 2 performs integer division on
   integers. In Python 3 it always returns a float. Any code relying on `/` for integer
   truncation must use `//` explicitly. Silent logic bugs result if not caught.

2. **Unicode everywhere.** Python 3 strings are Unicode by default. Code that mixes
   `str` and `bytes` will raise `TypeError`. Byte-string literals (`b"..."`) and
   `.encode()`/`.decode()` calls must be audited in network and file I/O code.

3. **`print` as a function.** The most common Python 2→3 change is also the most
   misleading: `print "x"` is valid Python 2 syntax, but `print("x")` is also valid
   (as a no-op expression). Automated tools may miss `print` calls that happen to be
   wrapped in parentheses already.

4. **`dict.keys()` / `.values()` / `.items()` return views, not lists.** Code that
   relies on these being lists (e.g., indexing `d.keys()[0]`) will fail silently on
   Python 3. Wrap in `list()` where list behaviour is needed.

5. **Django `SECRET_KEY` and settings structure.** Django 4.x changed several settings
   defaults. Always flag `settings.py` as ASSISTED — config changes are silent and
   hard to test.

6. **WSGI vs ASGI.** Migrating Django from WSGI to ASGI (for async views) is an
   architectural change. Always P4/Manual.
