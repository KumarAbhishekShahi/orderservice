# orders-service: Claude Code SDLC sample

A small Spring Boot 3.5 / Java 21 service (5 production classes, 2 baseline test classes) wired up for a full Claude Code driven SDLC in IntelliJ IDEA: story analysis, test design, TDD, implementation, coverage, review, pipeline, infrastructure checks, PR and staging deploy.

**Start here: [`docs/GUIDE.md`](docs/GUIDE.md)**

```
orders-service/
├── CLAUDE.md                          project memory (commands, layout, working agreements)
├── .claude/
│   ├── settings.json                  permissions + hooks
│   ├── hooks/                         block-dangerous.sh, protect-files.sh
│   ├── rules/                         java-conventions, testing, db-migrations, api-standards (path-scoped)
│   ├── agents/                        code-reviewer, infra-auditor (read-only)
│   └── skills/                        story-analysis, test-cases, implement-story, run-tests,
│                                      review-change, pipeline-check, infra-check, pr-description, deploy
├── docs/
│   ├── GUIDE.md                       step-by-step walkthrough
│   ├── context/                       architecture, glossary, NFRs, definition of done
│   └── stories/STORY-101/story.md     the sample story to run through the workflow
├── src/main/java/com/example/orders/  OrdersServiceApplication, Order, OrderRepository, OrderService, OrderController
├── src/main/resources/                application*.yml, db/migration/V1__create_orders.sql
├── src/test/java/com/example/orders/  OrderServiceTest, OrderControllerTest
├── http/orders.http                   IntelliJ HTTP Client requests
├── Dockerfile, docker-compose.yml, k8s/, scripts/deploy.sh, .github/workflows/ci.yml
└── pom.xml                            JaCoCo coverage gate at 80% on `mvn verify`
```

Quick start: open in IntelliJ, `mvn -B verify`, then in the IntelliJ terminal run `claude` and `/story-analysis STORY-101`.
