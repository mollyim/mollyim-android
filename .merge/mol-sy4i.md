---
id: mol-sy4i
status: closed
deps: []
links: []
created: 2026-11-29T01:04:38Z
type: task
priority: 2
assignee: parent
parent: mol-ik39
---
# Restore upstream gitattributes rules alongside fork rules

The carrier's .gitattributes currently contains only the fork's merge-driver block; upstream's own rules (*.ai binary and the screenshot-test LFS rules under src/screenshotTest*/reference/**/*.png) are missing, which violates the fork guidance that fork rules are additions to upstream's rules, not a replacement. Restore upstream's rules (as present at upstream-baseline 515db93fb482 and unchanged through upstream-target) while keeping the fork block intact.

## Acceptance Criteria

.gitattributes contains both upstream rules (*.ai binary; **/src/screenshotTest*/reference/**/*.png filter=lfs diff=lfs merge=lfs -text) and the fork merge-driver block; committed on the carrier.


## Notes

**2026-11-29T01:05:52Z**

Restored both rule sets in one commit: fork merge-driver block plus upstream *.ai binary and screenshot-test LFS rules (byte-identical to upstream-baseline 515db93fb482 rules). Committed directly with this ticket.
