# Project Instructions

This repository contains a university software engineering project for a housing rental platform.

## Technology

- Java
- Maven
- Spring boot
- Spring data JPA
- JUnit

## Architecture

Prefer a layered architecture:

Controller -> Service -> Repository -> Persistence

Business logic should not be placed directly in controllers.

## Development process

Before implementign a task:

1. Read the related issue and its acceptance criteria.
2. Inspect the relevant repository files.
3. Propose an implementation plan.
4. Identify affected components and possible risks.
5. Do not make changes until the plan has been reviewed.

After implementation:

1. Build the project.
2. Execute the relevant test.
3. Explain the change performed.
4. Report any unresolved problems or assumption.

## Restrictions

- Do not invent requirements.
- Do not silently change architecture.
- Do not remove tests to make the build pass.
- Do not integrante or approve changes.


## Skill: Review persistence impementation

### Qué debe revisar
- Entidades, repositorios, servicios y controladores.
- Logica de negocio fuera del controlador.
- IDs, relaciones y cardinalidades JPA.
- Dependencias y configuración H2/JPA.

### Límites
- No inventar requisitos ni relaciones.
- No ampliar el alcance de la issue.
- No aprobar ni integrar cambios.
- El equipo ejecuta verify y decide.

## Skill: Review JUnit tests
Use this skill when implementing or reviewing automated tests.

1. Read the related issue, acceptance criteria and relevant entries in `TEST_PLAN.md`. 
2. Inspect the production code and the affected test classes. 
3. Check that each relevant test protects a clear behavior or criterion. 
4. Review whether the test uses suitable valid, invalid or boundary data when applicable. 
5. Check that assertions verify meaningful outcomes and are not trivially always true. 
6. Review whether the test scope is appropiate and avoids unnecessary coupling to implementation details.
7. Check that the test name clearly describes the behavior being verified. 
8. Execute the relevant Maven test or verification command. 
9. Summarize: 
    - what behavior is protected; 
    - any weak, fragile or missing test; 
    - assumptions or pending questions. 

Do not: 

- remove or disable tests to make the build pass;
- weaken assertions to obtain a green result; 
- change production requirements to fit the test; 
- hide failing tests or verification errors; 
- add unrelated functionality; 
- approve or integrate changes automatically. 

Human review is required before integration.


## Skill: Software Verification
Use when reviewing tests, Maven, Surefire or JaCoCo.

1. Read issue and TEST_PLAN.md.
2. Inspect existing tests.
3. Interpret test/verify and reports.
4. Relate coverage to requirements.
5. Propose changes before editing.
6. Wait for human approval.

Never delete tests, weaken asserts or chase coverage only.


### Skill: Software quality analysis
Use when reviewing SonarQube results, quality issues or technical debt.

1. Read `docs/quality/quality-plan.md`.
2. Inspect isse, rule and affected code.
3. Explain why the issue appears.
4. Evaluate its real impact.
5. Relate it to quality objectives and debt.
6. Propose alternative treatments.
7. Identify risks and regression tests.
8. Recommend an action.
9. Wait for human approval.
