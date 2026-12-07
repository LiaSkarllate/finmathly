# finmathly

A reference system for Brazilian fixed-income securities, made of a registry service and a calculation service. Read `README.md` first: it explains the domain, the system design, the data model and the software design, and the code is implemented against it.

## Layout

- `backend/`: Java, Spring Boot and Maven (`./mvnw`), with one (1) module per service: `registry-service/` and `calculation-service/`. The unit tests, named `*Test`, run with `./mvnw test`, and the integration tests, named `*IT`, with `./mvnw verify`. The integration tests read their settings, such as those of the database, from environment variables, as in `backend/registry-service/src/test/resources/config/application.properties`.
- `frontend/`: React, TypeScript and Vite (`yarn dev`, `yarn build`).
- `compose.yaml` and `local/`: the local environment of [README 3.10](../README.md#310-local-environment), which is staging on one (1) machine, with Docker Compose in place of k3s and a mock OAuth 2.0 server in place of the identity provider (`docker compose up -d`). `local/` holds the settings of each piece, and `.env.example` lists the variables to copy to `.env`.
- `docs/`: the sources of the diagrams and their generated images, and the contract of the API in `docs/api/openapi.yaml`.
- `.claude/`: these instructions, the project settings and the skills in `.claude/skills/`.

## How to work

Every change follows the strategic programming of [README 1](../README.md#1-approach-strategic-programming-with-ai):

1. read the parts of the README that the change touches before writing, and use their names. If the code and the README differ, the README wins, unless the user decides otherwise;
2. never invent a business rule. If the README does not settle it, ask;
3. before writing, name the quality attribute that the change serves, check that it adds no symptom of complexity from [README 5.2](../README.md#52-complexity), and put the behavior in the class that owns the data and the rules;
4. prefer a small change that a person can review in full;
5. review code through the five (5) steps of README 1: the quality attribute it hurts, its symptom, the cause of that symptom, the principle that removes the cause, and the design pattern when one applies;
6. when a change alters the data model, the architecture, CI/CD included, the API or the format of a snapshot, update in the same commit what describes it (the README, the contract of the API in `docs/api/openapi.yaml` and the diagram sources in `docs/`), run `docs/render.sh`, and commit the generated images with their sources;
7. when delivering, explain the design decisions and their trade-offs in a few lines, naming the principle involved, and point out what was left out on purpose and any open question of a business rule;
8. when a change to the frontend needs a design decision that the `finmathly-interface-designer` skill does not record, ask, and record the answer in that skill in the same commit.

Everything in the repository is written in English, even when the user talks in another language. Branches, commits and pull requests follow the `finmathly-committer` skill.
