# merge-embedded-element-collection

Reproducer for [OpenLiberty/open-liberty#36423](https://github.com/OpenLiberty/open-liberty/issues/36423).

## Steps to Reproduce

```
git clone https://github.com/rslemos/merge-embedded-element-collection
cd merge-embedded-element-collection
mvn verify
```

One `mvn verify` starts Liberty 26.0.0.11 and runs the same scenario (`Scenario.java`) in three runtimes: inside Liberty (through a servlet), and in the test JVM with plain EclipseLink 2.7.16 and plain Hibernate 5.6.15. Three models change one variable at a time, and each case is tried with a new and an existing employee. Every case asserts the correct behaviour by reading the database back with native SQL, so a bug shows up as a test failure.

| Model | Employee | Liberty (EclipseLink 2.7.16) | EclipseLink 2.7.16 (Java SE) | Hibernate 5.6.15 (Java SE) |
|---|---|:-:|:-:|:-:|
| `EmbeddedElementCollection` (`@Embedded` → `@ElementCollection`) | new | ❌ | ❌ | ✅ |
| `EmbeddedElementCollection` | existing | ✅ | ✅ | ✅ |
| `DirectElementCollection` (`@ElementCollection` on the entity) | new | ✅ | ✅ | ✅ |
| `DirectElementCollection` | existing | ✅ | ✅ | ✅ |
| `EmbeddedOneToMany` (`@Embedded` → `@OneToMany`) | new | ✅ | ✅ | ✅ |
| `EmbeddedOneToMany` | existing | ✅ | ✅ | ✅ |

