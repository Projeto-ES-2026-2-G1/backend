---
name: verify-findings
description: >
  Verify review findings before trusting them. For each claim made in a pull
  request's comments (review bots or humans), locate the cited code, check
  whether the described behavior actually exists, and classify it as
  confirmed, false positive, partial, or unverified. Use when asked to
  "avaliar apontamentos", "verify the findings", "check the review comments",
  or after a review round produced claims that need a second look.
---

# Verify findings

Review the claims made in the pull request comments like a skeptic. The goal
is to separate what is real from what was invented, before the team spends
time on a false positive.

## Process

1. List every finding from the PR comments (bots and humans), with author and cited file.
2. For each finding:
   - Open the cited file and lines.
   - Confirm whether the described behavior actually exists in the code.
   - If the cited lines are wrong, look up the correct version in the diff.
   - Classify:
     - `confirmed` - described behavior verified; give the evidence `file:line`.
     - `false positive` - behavior does not exist; explain what the code actually does.
     - `partial` - the point exists but a detail is wrong; separate the two parts.
     - `unverified` - could not confirm (missing context, code not present); say what would be needed.
3. Never classify as `confirmed` without citing evidence. When in doubt, use `unverified`.
4. If the finding was already fixed in the diff, say so.
5. Do not restate confirmed findings in detail: group and prioritize them.

## Response format

- **Confirmed** (highest to lowest priority): item - evidence `file:line` - suggested fix.
- **False positives**: item - what the code actually does.
- **Unverified / partial**: what is missing to decide.
- Keep it short: one line per item, at most three lines for severe ones.
