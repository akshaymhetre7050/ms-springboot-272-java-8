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

## Version Extraction Rules
```
Makefile.PL:  requires 'perl', '5.010';
cpanfile:     requires 'perl', '5.036';
.perl-version: 5.38.0
META.yml:     requires: perl: '5.10.0'
```

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "perl:5.38"    # Perl 5.38
    # image: "perl:5.36"  # Perl 5.36 LTS
    # image: "perl:5.32"  # Perl 5.32
```

## Commit Conventions
```
chore(migration): migrate {module} from Perl {source} to Perl {target}
```

## Known Pitfalls

1. **`use strict` and `use warnings` are non-negotiable.** If the codebase lacks
   these pragmas, enabling them on Perl 5.16+ may surface thousands of pre-existing
   issues. Run a discovery scan with `perl -cw` first.

2. **`given`/`when` (Smart Match).** This feature is experimental and was removed
   from the default feature set in 5.38. Code using it needs manual replacement
   with `if`/`elsif` chains. Always P3/Assisted.

3. **CPAN dependency compatibility.** Not all CPAN modules have releases compatible
   with recent Perl versions. Check each dependency's RT queue and metacpan for
   open tickets before upgrading.

4. **Regular expression changes.** Perl 5.18+ changed some regex behaviours
   (especially with `/x` and Unicode). Regex-heavy code should be flagged as P2
   and go to Assisted review.

5. **Unicode handling.** Perl 5.14+ improved Unicode support, but code not using
   `use utf8` or `use open ':encoding(UTF-8)'` may behave differently.

6. **Indirect object syntax.** `new Foo @args` is still legal but deprecated in
   favour of `Foo->new(@args)`. Automatable with high confidence.
