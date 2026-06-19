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

## Version Extraction Rules
```
package.json:
  "engines": { "node": ">=16.0.0" }
  "dependencies": { "react": "^18.0.0" }
  "@angular/core": "^17.0.0"
  "vue": "^3.0.0"

.nvmrc:             20.11.0
.node-version:      20.11.0
```

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "node:20-alpine"    # Node 20 LTS
    # image: "node:18-alpine"  # Node 18 LTS
    # image: "node:22-alpine"  # Node 22 Current
```

## Commit Conventions
```
chore(migration): migrate {module} from {framework} {source} to {target}
```

## Known Pitfalls

1. **React class→hooks conversion is always MANUAL or P4.** Converting a class
   component to a function component requires understanding lifecycle semantics.
   `componentDidMount` + `componentDidUpdate` together may need a carefully
   structured `useEffect` — not a mechanical replacement.

2. **AngularJS (1.x) → Angular (2+) is a full rewrite.** There is no automated
   migration path. These are completely different frameworks. Always P4.

3. **Vue 2 → 3: Composition API is opt-in.** The Options API still works in Vue 3,
   so a minimal migration (fixing breaking changes only) is possible without
   rewriting components. Recommend minimal migration first, Composition API later.

4. **Webpack config format changed v4 → v5.** Plugin APIs changed significantly.
   `webpack.config.js` must be reviewed manually. Consider Vite as a migration
   target for simpler config.

5. **`process.env` in browser bundles.** After a bundler upgrade, previously
   inlined `process.env.NODE_ENV` references may break. Check how the bundler
   handles environment variable injection.

6. **TypeScript strict mode surfacing errors.** When upgrading a framework, adding
   `"strict": true` to `tsconfig.json` may reveal hundreds of type errors.
   Run `tsc --strict --noEmit` in discovery to inventory these separately from
   framework migration errors.

7. **CSS-in-JS and styled-components.** Major React version upgrades may break
   styled-components or Emotion due to concurrent rendering changes. Check library
   compatibility with the target React version before migrating.

8. **`ReactDOM.render()` → `createRoot()` (React 18).** This is the most common
   breaking change and is agentic-eligible, but note that `createRoot` enables
   concurrent features — test rendering behaviour carefully after migration.
