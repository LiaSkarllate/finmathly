# finmathly

A reference system for Brazilian fixed-income securities. The registry service receives every change to the data, the calculation service calculates the prices, and a web frontend lets users work with both.

## Layout

- `backend/`: Java, Spring Boot and Maven (`./mvnw`), with one (1) module per service: `registry-service/` and `calculation-service/`. Both build with the national holidays of `holiday-calendar/`. The unit tests, named `*Test`, run with `./mvnw test`, and the integration tests, named `*IT`, with `./mvnw verify`. The integration tests read their settings, such as those of the database, from environment variables, as in `backend/registry-service/src/test/resources/config/application.properties`.
- `frontend/`: React, TypeScript and Vite (`yarn dev`, `yarn build`).
- `k8s/`: the manifests of Kubernetes, in the three (3) layers of [README 3.6.3](../README.md#363-manifests-kustomize-and-kubectl): `base/` holds what every environment runs, `k3s/` adds what staging and the local environment run on k3s, and `overlays/local/` adds what only the local environment of [README 3.6](../README.md#36-local-environment) has. That environment is staging on one (1) machine, with Keycloak, the identity provider, in a pod (`kubectl apply -k k8s/overlays/local`), and `k8s/overlays/local/.env.example` lists the variables to copy to `k8s/overlays/local/.env`.
- `docs/`: the sources of the diagrams and their generated images, the script that generates them, `docs/render.sh`, and the contract of the API in `docs/api/openapi.yaml`.
- `.github/workflows/`: the workflows of the CI/CD of [README 3.7.2](../README.md#372-workflows-and-their-access-to-aws), which GitHub Actions runs.
- `.claude/`: these instructions, the project settings and the three (3) skills in `.claude/skills/`: `finmathly-readme-editor` for the README, `finmathly-interface-designer` for the screens of the frontend, and `finmathly-committer` for branches, commits and pull requests.

## How to use the README

`README.md` is the lasting specification of finmathly. It holds the business rules, the system design, the API, the data model and the software design, and the code is implemented against it. It is too long to read whole, so read only what the task needs:

1. list its headings with `grep -n '^##' README.md`, and choose the sections that the task touches;
2. read each of these sections whole, from its heading to the next one;
3. follow a link only when the task depends on the concept behind it;
4. when no heading shows a concept, search for its term in the glossary, in [README 2.8](../README.md#28-glossary), whose links lead to the section that explains it.

Use the names of the README in the code and in the conversation.

When the code and the README differ, one of them is wrong. A business rule or a design decision holds as the README states it, so correct the code. A detail of the implementation holds as the code has it, so correct the README. The person behind the AI, called here the person, may decide otherwise. When it is not clear which of the two it is, ask.

Before writing, changing or reviewing any part of `README.md`, load the `finmathly-readme-editor` skill.

## How to work

Vibe coding, which is to ask for a change and accept whatever comes back, has two (2) risks: the code may be badly built, and it may do something other than what the person wanted. Two (2) practices answer them. Strategic programming takes care of how the code is built, and spec-driven development takes care of what it does. The person then reviews every line, so prefer a small change that can be read in full.

Section 1 of the README explains this approach to its readers, and this section sets how to follow it. When one of the two changes, change the other in the same commit.

### Strategic programming

The goal of a change is a good design, and not only code that works. A good design has little complexity, which is anything that makes the system hard to understand or to change. Each shortcut adds a little of it, so take care of the design in every change.

Reason about a design in five (5) steps, both to write code and to review it:

1. the quality attribute that the change serves, or that a line hurts. For the code, it is maintainability before all, then testability, correctness and efficiency. For the system as a whole, it is availability, scalability or consistency;
2. the symptom that shows the attribute is missing. Complexity has three (3): change amplification, when a simple change needs edits in many places; cognitive load, when a change needs much to be known; and unknown unknowns, when it is not clear what must be known;
3. the cause of the symptom. Complexity has two (2): dependencies, when code cannot be understood or changed on its own; and obscurity, when important information is not visible;
4. the principle that removes the cause, such as information hiding, cohesion or precise names;
5. the design pattern, only when the principle is applied through one.

When writing the code:

1. put each behavior in the class that owns the data and the rules that it uses;
2. write no comment by default. First try a precise name, a function or a constant, a type, or a test named after the business rule. A comment is left for what none of them can say: the contract of a type or a method, or a reason that lies outside the code;
3. name in a comment a product that finmathly uses, such as PostgreSQL or SQS, only when the behavior described is of that product. Never name an AI product.

When delivering, explain the design decisions and their trade-offs in a few lines, naming the principle involved, and point out what was left out on purpose.

### Spec-driven development

A request leaves decisions open, and they belong to the person. When a change brings a new behavior or a new decision of design, write its specification first, and write the code only after the person approves it.

A specification is one (1) page at most, which the person reads in about five (5) minutes. It is shown in the conversation, in the language of the person, and never saved in the repository, even when a skill asks for a file. It has five (5) parts:

1. the problem that the change solves, and the quality attribute that it serves;
2. the behavior after the change, with one (1) case followed from start to end;
3. what changes in the README and in the contract of the API;
4. how that behavior will be checked, with the tests that will show it, or the steps on the screen when the change is only of the frontend;
5. what the change leaves out, and the questions that only the person can answer.

These rules guide it from the request to the code:

1. never invent a business rule. When the README does not settle it, ask, even in a change that needs no specification;
2. refine the specification with the person, in as many rounds as the person needs, and show it again after each one;
3. write one (1) specification for each change: a new behavior, or a new decision of design, that fits in that page and works on its own once it is made;
4. divide a request that does not fit into a list of changes, in order, and agree on it with the person. Write the specification of each one only when its turn comes, since the change before it may alter the next;
5. when the work shows that an approved specification was wrong or left out a decision, stop, correct it and ask again.

A change that decides nothing new needs no specification, such as a typo, a rename, the upgrade of a dependency or a fix that brings the code back to what the README states. An edit of the README alone needs none either, since it follows the `finmathly-readme-editor` skill.

What must last goes into the repository with the code. When a change alters a business rule, the data model, the architecture, CI/CD included, the API or the layout of a snapshot, update in the same commit what describes it: the README, the contract of the API and the sources of the diagrams. When a diagram changes, run `docs/render.sh` and commit the generated images with their sources.
