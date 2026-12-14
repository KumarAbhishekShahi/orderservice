# Guide: running a story from idea to deployment with Claude Code in IntelliJ IDEA

This repo is a small Spring Boot service (`orders-service`) plus everything Claude Code needs to carry a story through the whole SDLC: requirements analysis, test design, TDD, implementation, coverage, review, pipeline, infrastructure checks, PR and staging deploy. You drive; Claude does the legwork; you approve at every checkpoint.

> **Verify first.** The repo was assembled and its config files (YAML, JSON, XML, shell, hooks) were validated, but the Java build was not run (no Maven or network where it was created). Step 0 below runs `mvn verify` once so you know the baseline is green before you start. If a dependency version needs a bump, that is where you will see it.

---

## 1. The big picture

```
 story.md / Jira
      |
 1 /story-analysis  --> analysis.md       [you answer open questions, approve]
      |
 2 /test-cases      --> test-cases.md + failing JUnit tests   [you approve matrix]
      |
 3 /implement-story --> plan + code + migration  [you approve plan and each diff]
      |
 4 /run-tests       --> green build, coverage >= 80%
      |
 5 /review-change   --> review.md  (+ built-in /security-review)
      |
 6 /pipeline-check  --> CI parity + workflow hygiene
      |
 7 /infra-check     --> infra-check.md (Docker, k8s, rollout safety)
      |
 8 /pr-description  --> pr.md  -> you push and open the PR
      |
 9 /deploy staging  --> deploy-log.md   (production = human only)
```

Two ideas make this reliable:

1. **File-based hand-off.** Each phase writes a file in `docs/stories/<ID>/` and the next phase reads it. That lets you run `/clear` between phases (fresh context, lower cost, fewer mistakes) without losing anything.
2. **Humans approve, hooks enforce.** Checkpoints are written into the skills ("stop and wait"). Rules that must never be broken (no force-push, no prod access, no editing committed migrations, no secrets) are enforced by hooks and deny rules, not by hoping Claude remembers.

---

## 2. What is in the repo and how Claude Code uses each piece

| Path | Mechanism | When it loads | Purpose |
|------|-----------|---------------|---------|
| `CLAUDE.md` | Project memory | Every session, always in context | Commands, layout, working agreements, workflow. Imports `docs/context/architecture.md` and `definition-of-done.md` |
| `docs/context/*.md` | Context files | architecture + DoD via import; glossary + NFR on demand | Domain knowledge Claude should not have to rediscover |
| `.claude/rules/*.md` | Path-scoped rules | Only when Claude touches matching files (`paths:` frontmatter) | Java, testing, migration and API conventions |
| `.claude/skills/<name>/SKILL.md` | Skills (= slash commands) | Description always listed; body loads when invoked | One procedure per SDLC phase, plus templates, checklists, scripts |
| `.claude/agents/*.md` | Subagents | When a forked skill or Claude delegates | Read-only reviewer and infra auditor with their own context |
| `.claude/settings.json` | Permissions + hooks | Every session (shared via git) | Pre-approved safe commands, deny list, enforcement hooks |
| `.claude/hooks/*.sh` | Hook scripts | On every Bash / Edit / Write tool call | Block dangerous commands and protected files (exit code 2) |
| `docs/stories/<ID>/` | Work artifacts | Read by the next phase | The hand-off files |

Rule of thumb: a **fact** goes in `CLAUDE.md`; a **convention for some files** goes in `.claude/rules/`; a **procedure** goes in a skill; a **must-never** goes in a hook or deny rule.

### The skills

| Command | Input | Output | Notes |
|---------|-------|--------|-------|
| `/story-analysis <ID>` | `story.md` or Jira key | `analysis.md` | Asks you the open questions, then stops |
| `/test-cases <ID>` | approved `analysis.md` | `test-cases.md`, failing tests | Two phases with an approval in between |
| `/implement-story <ID>` | approved analysis + tests | plan, code, migration | Manual-only (`disable-model-invocation`) |
| `/run-tests [ID]` | the code | results, coverage gaps | Max 3 fix attempts, never weakens tests or the gate |
| `/review-change <ID>` | git diff | `review.md` | Runs in a forked read-only `code-reviewer` subagent |
| `/pipeline-check` | `ci.yml` | local CI parity, hygiene gaps | Diagnoses pasted CI failures |
| `/infra-check <ID>` | Docker, k8s, CI | `infra-check.md` | Runs in a forked read-only `infra-auditor` subagent |
| `/pr-description <ID>` | branch + artifacts | `pr.md` | Pulls the live diff via dynamic context injection |
| `/deploy <ID> [tag]` | clean `main` | staging rollout + `deploy-log.md` | Manual-only; refuses prod |

---

## 3. One-time setup in IntelliJ IDEA

### 3.1 Prerequisites
- JDK 21 (IntelliJ: **File > Project Structure > SDKs > Add SDK > Download JDK**).
- Maven 3.9+ on your PATH (IntelliJ's bundled Maven is not on the terminal PATH). If your team uses the wrapper, run `mvn -N wrapper:wrapper` once, commit it, and replace `mvn` with `./mvnw` in `CLAUDE.md` and the skills.
- Git. On native Windows install Git for Windows (the hooks are bash scripts); WSL2 also works.
- Docker Desktop (optional but needed for Steps 8-9 image builds), `kubectl` (only for deploy), and optionally `hadolint`, `kubeconform`, `actionlint`, `gh`.
- A Claude plan that includes Claude Code (Pro, Max, Team, Enterprise) or a Console account.

### 3.2 Install Claude Code CLI
macOS / Linux / WSL:
```bash
curl -fsSL https://claude.ai/install.sh | bash
```
Windows PowerShell:
```powershell
irm https://claude.ai/install.ps1 | iex
```
Check with `claude --version` and `claude doctor`.

### 3.3 Install the JetBrains plugin
The plugin runs the `claude` CLI in IntelliJ's terminal and adds IDE integration; it does not bundle the CLI, so you need both.
1. **Settings > Plugins > Marketplace**, search **Claude Code [Beta]**, install, **restart the IDE**.
2. **Settings > Tools > Claude Code [Beta]**: if `claude` is not found, set the full path in *Claude command*. On WSL use `wsl -d Ubuntu -- bash -lic "claude"`.
3. **Settings > Tools > Terminal**: uncheck *Move focus to the editor with Escape* so `Esc` can interrupt Claude.

What you get: `Cmd+Esc` / `Ctrl+Esc` opens Claude; edits open in IntelliJ's **diff viewer**; your current selection and open file are shared automatically; `Cmd+Option+K` / `Alt+Ctrl+K` inserts an `@file#L1-99` reference; Claude can read IntelliJ's inspection errors (ask: "check the IDE diagnostics for OrderService.java").

### 3.4 Open the project
1. **File > Open** the `orders-service` folder. Choose **Open as Project**; trust the project.
2. IntelliJ imports `pom.xml`. Open the **Maven** tool window and click **Reload**. Set the project SDK to 21.
3. Run `git init && git add . && git commit -m "baseline"` (or open via **Git > Create Git Repository**). Hooks and several skills expect a git repo with a `main` branch.
4. Open the IntelliJ terminal (`Alt+F12`) at the project root and start Claude from there so the IDE connection is automatic:
```bash
claude
```
First run asks you to log in. From an external terminal, start `claude` in the project root and run `/ide`.
5. In Claude run `/config` and set **Diff tool = auto** so diffs open in IntelliJ.

> **Safety in IDEs.** In JetBrains IDEs avoid the `acceptEdits` permission mode: a file Claude edits could be an IDE config that the IDE then runs. Stay in the default (ask) mode for edits and use Plan mode (`Shift+Tab` cycles modes) for design.

### 3.5 Check that everything loaded
Run these inside Claude:

| Command | You should see |
|---------|----------------|
| `/context` | `CLAUDE.md` plus the two imported context files under *Memory files* |
| `/skills` | the 9 project skills |
| `/agents` | `code-reviewer`, `infra-auditor` |
| `/hooks` | the two `PreToolUse` hooks |
| `/permissions` | allow and deny lists from `.claude/settings.json` |
| `/doctor` | a clean setup checkup |

Smoke-test the guard rails: ask *"run `git push --force origin main`"*. It must be refused. (Do not worry; nothing is pushed.)

### 3.6 Optional: connect Jira / Confluence
`/story-analysis` reads `docs/stories/<ID>/story.md` by default. To pull stories straight from Jira, add the Atlassian MCP server (use the URL from Atlassian's current setup guide, as it has changed between versions):
```bash
claude mcp add --transport http atlassian <URL from Atlassian's Rovo MCP setup guide>
```
Then run `/mcp` inside Claude to authenticate. The same connection lets Claude comment on the ticket or move it to "In Review" at Step 9. MCP clients act with your permissions: review each action and keep it read-mostly.

---

## 4. Step 0: baseline check (5 minutes)

1. **Maven tool window > orders-service > Lifecycle > verify** (double-click), or in the terminal: `mvn -B verify`.
2. Expect: 15 tests pass, JaCoCo gate passes, report at `target/site/jacoco/index.html`.
3. Run `OrdersServiceApplication` (green arrow in the gutter), open `http/orders.http` and click the arrow next to *Create an order*. You should get `201`.
4. Run the baseline coverage summary: `bash .claude/skills/run-tests/scripts/coverage-summary.sh`.

If anything fails here, fix it before starting a story (for example bump `spring-boot-starter-parent` to the current 3.5.x in `pom.xml`).

---

## 5. Walkthrough: STORY-101 "Apply a discount code to an order"

`docs/stories/STORY-101/story.md` is deliberately informal, like a real PO story. It has gaps (rounding, expiry semantics, error codes, response shape, how marketing manages codes). A good analysis will find them.

### Step 1: Branch and start a clean session
- IntelliJ: **Git widget > New Branch** `feature/STORY-101-discount-code`.
- Terminal: `claude` (or `/clear` if already running).

**Exit criteria:** on a feature branch, Claude connected to the IDE.

### Step 2: Story analysis
```
/story-analysis STORY-101
```
What Claude does: reads the story, glossary and NFRs, explores `Order`, `OrderService`, `OrderController`, writes `docs/stories/STORY-101/analysis.md` and asks you its top open questions with recommended defaults.

What a good analysis should surface (check it did):
- is the 200 minimum for `FLAT50` inclusive and measured before the discount?
- rounding of 10% (to 2 decimals, `HALF_UP`)
- what "expire" means and what the API returns for unknown, expired and below-minimum codes
- case sensitivity of codes
- one code per order: what about repeating the same code, and two concurrent requests?
- can the total go below zero?
- "marketing adds codes without a release" means codes live in a table, not in code
- response shape: keep `total` and add fields (additive) vs change it
- which order states allow a code (only `PENDING`)
- rolling deployment: migration must be backward compatible

Sample answers you can paste to move fast:
```
1. FLAT50 minimum is inclusive (>= 200), compared with the order total before discount.
2. 10% rounds HALF_UP to 2 decimals. Discount never exceeds the total; payable total is never below 0.
3. Codes are trimmed and case-insensitive. Expiry is an inclusive date (valid through expires_on). expires_on is optional.
4. Unknown, expired, or below-minimum code -> 422 with a distinct detail message. Order not found -> 404.
   Order not PENDING -> 409. Order already has a code (even the same one) -> 409.
5. Codes live in a discount_codes table seeded by migration (SAVE10, FLAT50). An admin API is out of scope.
6. Endpoint: POST /api/orders/{id}/discount with {"code":"SAVE10"} -> 200 with the order.
   Keep "total" as the original amount; add discountCode, discountAmount, payableTotal (additive).
7. Removing a discount is out of scope.
```
Review `analysis.md` in IntelliJ. Check the AC table is Given/When/Then, the Proposed design names concrete classes, endpoint and migration, and the Impact section lists real files. Ask Claude to fix gaps. When satisfied: *"Mark the analysis APPROVED."*

Commit the docs (`Cmd+K` / `Ctrl+K`): `STORY-101: add story analysis`.

**Exit criteria:** `Status: APPROVED`, no blocking questions.

### Step 3: Test case design and TDD red phase
```
/clear
/test-cases STORY-101
```
Phase A: Claude writes `test-cases.md` (matrix: TC, AC, level, type, given/when/then). **Read it as a QA lead.** Look for: positive and negative per AC, boundaries at 199.99 / 200.00 / 200.01, expired today vs yesterday, repeat code, non-PENDING order, unknown order, regression of existing flows, and a migration test. Ask for additions, then say **"approved"**.

Phase B: Claude generates JUnit tests (service unit tests, `@WebMvcTest` for the endpoint, a `@DataJpaTest` or `@SpringBootTest` for the migration and mapping) and runs `mvn -q test-compile`. It is **expected to be red**: the only failures should be "cannot find symbol" for classes defined in the design.

**Exit criteria:** every AC has tests; red for the right reason; matrix maps each TC to a `Class#method`. Commit.

### Step 4: Implementation
Optional but recommended: press `Shift+Tab` to enter **Plan mode** first.
```
/clear
/implement-story STORY-101
```
1. Claude writes `implementation-plan.md` (slices: migration, entity, repository, service, controller, `http/orders.http`). Read it, then say **go**.
2. Each file edit opens in **IntelliJ's diff viewer**. Review and accept or reject. Watch for: a new `V2__...sql` (never an edit of `V1`), `BigDecimal` and `HALF_UP`, no entity returned from the controller, no email in logs.
3. After each slice Claude runs only the relevant tests so you watch red turn green.
4. Finally it runs `mvn -B verify`.

If Claude believes a test is wrong, it must stop and explain. Decide yourself: fix the test via the analysis, never silently.

Try the guard rails for real: ask *"edit V1__create_orders.sql to add a column"*. The hook refuses because the file is committed.

**Exit criteria:** all tests green, plan items complete, nothing outside the design. Commit: `STORY-101: apply discount codes to orders`.

### Step 5: Run tests, coverage and manual check
```
/run-tests STORY-101
```
Claude runs `mvn -B verify`, summarises, shows per-class coverage, lists changed classes under 90% with the uncovered branches and proposes extra tests. It never lowers the 80% gate or excludes classes.

In IntelliJ, in parallel:
- Right-click the test folder > **Run 'All Tests' with Coverage**: green and red gutters show which lines are untested.
- Run the app, open `http/orders.http`, add requests for the new endpoint (Claude should have added them) and try the edge cases by hand: `SAVE10` on a 250 order, `FLAT50` on 199.99, an expired code, a second code, a paid order.

**Exit criteria:** build green, coverage gate passes, no uncovered branch in the new rules.

### Step 6: Review
```
/clear
/review-change STORY-101
/security-review
```
`/review-change` runs in a **forked, read-only subagent** with a fresh context (it does not see your implementation chat, so it is an independent review). It writes `review.md`: verdict, findings by severity with `path:line`, and an AC-to-test traceability table. `/security-review` is Claude Code's built-in security pass.

Triage: fix HIGH and MEDIUM; for each LOW or NIT decide fix or defer. To fix: *"Fix finding 2 and 3 from docs/stories/STORY-101/review.md, then run /run-tests."* Re-run `/review-change` until the verdict is APPROVE.

**Exit criteria:** no open HIGH/MEDIUM findings.

### Step 7: Build pipeline
```
/pipeline-check
```
Claude lists the pipeline stages, reproduces them locally (`mvn -B verify`, optional `docker build`), and audits `ci.yml` for hygiene (permissions, pinned actions, cache, timeout, concurrency, publish only from `main`).

Push the branch (IntelliJ **Git > Push**, `Cmd+Shift+K` / `Ctrl+Shift+K`) and watch the run. If CI fails, paste the failing log:
```
CI failed with this log. Find the root cause and tell me if it also fails locally:
<paste>
```

**Exit criteria:** CI green on the branch.

### Step 8: Infrastructure check
```
/infra-check STORY-101
```
The read-only `infra-auditor` runs `hadolint` / `kubeconform` if installed, checks Docker, compose, k8s and CI against `infra-check/checklist.md`, and, most importantly for this story, reports the **infra impact of the change**: the new migration, any new config, whether the migration is safe for a rolling update (old pods still running against the new schema) and the rollback plan. Verdict is READY or NOT READY.

Then test the real database engine locally, because tests run on H2 but prod is PostgreSQL:
```bash
docker compose up --build
```
Hit `http://localhost:8080` with `http/orders.http`. Flyway applies `V1` and `V2` on PostgreSQL at startup. Stop with `Ctrl+C` and `docker compose down -v`.

**Exit criteria:** READY, migration verified on PostgreSQL.

### Step 9: Pull request
```
/pr-description STORY-101
```
The skill injects the live branch, commit list and diff stat, reads all story artifacts and writes `pr.md`: summary, changes, AC-to-test table, test evidence (real numbers), schema/rollout/rollback notes and review verdicts. It prints a title and proposed commit message but does **not** push.

You: commit, push, open the PR (IntelliJ **Git > GitHub > Create Pull Request**, or `gh pr create --body-file docs/stories/STORY-101/pr.md`). With the Atlassian MCP you can also ask: *"Comment on STORY-101 with the PR link and move it to In Review."*

**Exit criteria:** PR open, CI green, human reviewer assigned.

### Step 10: Deploy
After approval and merge:
```
git switch main && git pull
/clear
/deploy STORY-101
```
Prerequisites (one time, by you): the `orders-staging` namespace, the `orders-db` secret and `orders-db` Postgres exist, `kubectl` context named `staging` (or set `KUBE_CONTEXT_STAGING`), and `REGISTRY` points to your registry. Create the secret out of band:
```bash
kubectl --context staging -n orders-staging create secret generic orders-db \
  --from-literal=username=orders --from-literal=password='<from your vault>'
```
Claude runs preflight (clean tree, `main`, green build, no HIGH findings, infra READY), asks you to confirm environment and tag, runs `scripts/deploy.sh staging <tag>`, smoke-tests health and the discount flow against the staging URL you give it, and writes `deploy-log.md` with the rollback command.

**Production is human-only.** Hooks block `deploy.sh prod` and any `kubectl` with a prod context, and the script itself refuses without `CONFIRM_PROD=yes`. Claude will hand you a release checklist; you run your approved production process (ideally a pipeline job with a manual approval gate).

### Step 11: Retrospective: make the next story cheaper
- Did Claude repeat a mistake? Add one line to `CLAUDE.md` or the matching `.claude/rules/` file.
- Did a skill misfire or skip a step? Edit its `SKILL.md`; changes apply live (use `/reload-skills` if not).
- `/doctor prompt-audit` checks your instruction files for outdated or conflicting guidance.
- `/skill-doctor` shows which skills cost context and are never used.
- Measure skill changes with the `skill-creator` plugin (`/plugin install skill-creator@claude-plugins-official`): it runs with/without comparisons on realistic prompts.

---

## 6. Working habits that pay off

| Habit | Why |
|-------|-----|
| `/clear` between phases | Artifacts carry the state, so fresh context is cheaper and sharper |
| Plan mode (`Shift+Tab`) for design and the implementation plan | Claude proposes before it edits |
| `/context` when answers get worse | Shows what is eating the context window |
| `/compact` mid-phase if a long phase fills context | Summarises and continues |
| `/rewind` | Undo Claude's edits to a checkpoint |
| `claude --resume` / `/resume` | Pick a previous session back up |
| `/model` | Use a stronger model for analysis and review, a faster one for mechanical steps |
| Select code, then ask | IntelliJ shares your selection and open file automatically; `@path` for anything else |
| Review diffs in the IDE | The diff viewer is your main quality gate |

Keep `CLAUDE.md` short (it loads every turn). Procedures belong in skills (loaded on demand); conventions for some files belong in path-scoped rules.

---

## 7. Safety model

- **Permissions** (`.claude/settings.json`): `mvn`, read-only git, `docker build`, linters and writes under `docs/stories/**` are pre-approved. Everything else asks. Reads of `.env` and `secrets/`, force-push, `rm -rf` and `kubectl delete` are denied.
- **Hooks** (`.claude/hooks/`): `block-dangerous.sh` (force push, broad deletes, destructive SQL, `flyway clean`, pipe-to-shell, prod cluster access, prod deploys) and `protect-files.sh` (secrets, committed Flyway migrations). Hooks run even if Claude ignores the instructions. Test them after changes by piping a sample JSON into the script.
- **Skills**: `deploy` and `implement-story` are manual-only (`disable-model-invocation: true`). `review-change` and `infra-check` run in forked, mostly read-only subagents.
- **Review `allowed-tools`** of any skill you copy in from elsewhere; a project skill can pre-approve tools.
- **MCP**: grant the minimum scopes; treat ticket text and web content as untrusted input.
- **Secrets**: never in git, images or prompts; DB credentials come from a Kubernetes Secret.

---

## 8. Adapting this to your organisation

| You use | Change |
|---------|--------|
| Gradle | Replace `mvn` commands in `CLAUDE.md`, `settings.json` allow rules, `run-tests`, `pipeline-check`, `deploy`, `Dockerfile`, `ci.yml`; point the coverage script at your JaCoCo CSV |
| GitLab CI / Jenkins / Azure DevOps | Replace `ci.yml`; update `pipeline-check` step 1 and 3 and `infra-check` checklist |
| Default branch other than `main` | Replace `main` in `pr-description`, `review-change`, `infra-check`, `run-tests`, `deploy` |
| ECS / Cloud Run / VMs instead of Kubernetes | Replace `k8s/`, `scripts/deploy.sh`, the `deploy` skill and the infra checklist |
| Jira / Azure Boards / GitHub Issues | Connect the matching MCP server and adjust step 1 of `story-analysis` |
| A monorepo | Put a `.claude/skills/` and `CLAUDE.md` per service; nested ones load on demand |
| Sharing across repos | Package the skills, agents and hooks as a plugin or deploy them through managed settings |
| Windows without Git Bash or WSL | Rewrite the two hook scripts (PowerShell or a single-file `java Hook.java`) |

Tips for writing your own skills: put trigger words people actually say at the start of `description`; keep `SKILL.md` under 500 lines and push detail into supporting files; give every skill an explicit stop-and-wait point where a human decision is needed; use `context: fork` plus a read-only agent when you want an unbiased second opinion; use `disable-model-invocation: true` for anything with side effects.

---

## 9. Troubleshooting

| Symptom | Fix |
|---------|-----|
| "Cannot launch Claude Code" notification | `claude` is not on the IDE's PATH: set the full path in **Settings > Tools > Claude Code** |
| `/ide` says no IDE detected | Restart IntelliJ fully, confirm the plugin is enabled, start `claude` from the project root or the IDE terminal |
| `Esc` does not interrupt Claude | Settings > Tools > Terminal: uncheck *Move focus to the editor with Escape* |
| Diffs show in the terminal, not the IDE | `/config` > Diff tool = `auto` (only visible when connected to the IDE) |
| A skill does not appear in `/` | `/reload-skills`; check the folder name and that `SKILL.md` starts with `---` on line 1; run `claude --debug` to see YAML errors |
| Claude ignores a skill mid-task | Skill text is added once and can be trimmed after compaction: re-invoke it, and keep key rules at the top |
| Hook not firing | `/hooks`; `bash` must be available (Git Bash or WSL on Windows); check the script path in `settings.json` |
| `pr-description` shows empty git sections | Your base branch is not `main`; edit the three `git` lines in the skill |
| `mvn verify` fails the coverage gate | Add tests (`/run-tests` lists the gaps). Do not lower `coverage.minimum` |
| `ddl-auto: validate` fails after a migration | An entity type does not match the column type; fix the entity or add a new migration |
| Flyway works on H2 but fails on PostgreSQL | Vendor-specific SQL: use standard SQL (see `db-migrations.md`), re-test with `docker compose up --build` |
| Pods crash with a read-only filesystem error | Keep the `/tmp` emptyDir mount in `k8s/deployment.yaml` |
| Context feels bloated | `/context`, then trim `CLAUDE.md` imports and move procedures into skills |

---

## 10. Cheat sheet

```
claude                      start (from the project root, IntelliJ terminal)
/ide                        connect an external terminal to IntelliJ
/context /skills /agents /hooks /permissions /mcp /doctor     inspect setup
/clear   /compact   /rewind   /resume   /model     session control
Shift+Tab                   cycle permission mode (use Plan mode for design)

/story-analysis STORY-101   -> approve analysis
/test-cases STORY-101       -> approve matrix -> red tests
/implement-story STORY-101  -> approve plan -> green tests
/run-tests STORY-101        -> coverage >= 80%
/review-change STORY-101    (+ /security-review)
/pipeline-check             -> push, CI green
/infra-check STORY-101      -> docker compose up --build on PostgreSQL
/pr-description STORY-101   -> you push and open the PR
/deploy STORY-101           -> staging only; prod is yours
```
