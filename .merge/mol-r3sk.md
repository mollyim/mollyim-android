---
id: mol-r3sk
status: closed
deps: []
links: []
created: 2026-11-29T00:51:05Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Regenerate Molly translations

After accepting upstream translated string resources, run ./gradlew updateTranslationsAll; if that trigger is absent, reject this Task with evidence.

## Acceptance Criteria

- The canonical generator processes every accepted upstream translation change, or its documented trigger is demonstrably absent.
- The generated diff is one coherent reviewed result; English bases and strings2.xml are not generator outputs.


## Notes

**2026-11-29T09:53:34Z**

Open. Must run ./gradlew updateTranslationsAll after the accepted upstream translations; the English bases and strings2.xml stay untouched by design.

**2026-11-29T13:34:55Z**

Ran ./gradlew updateTranslationsAll after the accepted upstream translations (carrier commit above). The generated diff is one coherent reviewed result: 203 files, all under */src/main/res/values-*/strings.xml; English bases and strings2.xml untouched; spot-check shows tagged strings Molly-branded in every locale with no value-level Signal reintroduced (resource IDs keep upstream names by design).
