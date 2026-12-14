---
paths:
  - "src/test/java/**/*.java"
---
# Testing conventions

- JUnit 5 + AssertJ + Mockito. Name tests `method_condition_expectedResult`.
- Service logic: plain unit tests with `@ExtendWith(MockitoExtension.class)`; see `OrderServiceTest`.
- Controllers: `@WebMvcTest(Controller.class)` with `@MockitoBean` for collaborators; see `OrderControllerTest`.
- Repositories and migrations: `@DataJpaTest` (H2, Flyway enabled) or `@SpringBootTest` for end-to-end flow. Add at least one test that proves a new migration applies and the entity maps to it.
- Every acceptance criterion needs a positive and a negative test; numeric rules need boundary tests (just below, at, just above).
- Assert behaviour, not implementation: no verifying private calls, no `Thread.sleep`, no real network.
- Money assertions use `isEqualByComparingTo("10.00")`.
- Never `@Disabled` a test without a ticket id in the reason. Never weaken an assertion to get green.
- Each test builds its own data; no ordering dependencies between tests.
