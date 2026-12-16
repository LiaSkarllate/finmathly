# finmathly

A reference system for Brazilian fixed-income securities, made of a registry service and a calculation service. Read `README.md` first: it explains the domain, the system design, the data model and the software design, and the code is implemented against it.

## Layout

- `backend/`: Java, Spring Boot and Maven (`./mvnw`), with one (1) module per service: `registry-service/` and `calculation-service/`. The unit tests, named `*Test`, run with `./mvnw test`, and the integration tests, named `*IT`, with `./mvnw verify`. The integration tests read their settings, such as those of the database, from environment variables, as in `backend/registry-service/src/test/resources/config/application.properties`.
- `frontend/`: React, TypeScript and Vite (`yarn dev`, `yarn build`).
- `k8s/`: the manifests of Kubernetes, in the three (3) layers of [README 3.6.3](../README.md#363-manifests-and-kubectl): `base/` holds what every environment runs, `k3s/` adds what staging and the local environment run on k3s, and `overlays/local/` adds what only the local environment of [README 3.6](../README.md#36-local-environment) has. That environment is staging on one (1) machine, with Keycloak, the identity provider, in a pod (`kubectl apply -k k8s/overlays/local`), and `k8s/overlays/local/.env.example` lists the variables to copy to `k8s/overlays/local/.env`.
- `docs/`: the sources of the diagrams and their generated images, and the contract of the API in `docs/api/openapi.yaml`.
- `.claude/`: these instructions, the project settings and the skills in `.claude/skills/`.

## How to work

Every change follows the strategic programming of [README 1](../README.md#1-approach-strategic-programming-with-ai):

1. read the parts of the README that the change touches before writing, and use their names. If the code and the README differ, the README wins, unless the user decides otherwise;
2. never invent a business rule. If the README does not settle it, ask;
3. before writing, name the quality attribute that the change serves, check that it adds no symptom of complexity from [README 5.2](../README.md#52-complexity), and put the behavior in the class that owns the data and the rules;
4. prefer a small change that a person can review in full;
5. review code through the five (5) steps of README 1: the quality attribute it hurts, its symptom, the cause of that symptom, the principle that removes the cause, and the design pattern when one applies;
6. when a change alters the data model, the architecture, CI/CD included, the API or the layout of a snapshot, update in the same commit what describes it (the README, the contract of the API in `docs/api/openapi.yaml` and the diagram sources in `docs/`), run `docs/render.sh`, and commit the generated images with their sources;
7. when delivering, explain the design decisions and their trade-offs in a few lines, naming the principle involved, and point out what was left out on purpose and any open question of a business rule;
8. when a change to the frontend needs a design decision that the `finmathly-interface-designer` skill does not record, ask, and record the answer in that skill in the same commit.

Everything in the repository is written in English, even when the user talks in another language. Branches, commits and pull requests follow the `finmathly-committer` skill.

## Editing the README

`README.md` is the documentation of finmathly and the material from which the user studies it. Revise every change to its prose with the `rewriter` skill, which sets fidelity, precision, structural coherence and clarity for any text, and then apply the rules below, which add what a document for study needs. Edit the README only when the user asks.

### Teaching

The second note at the top of the README is the goal: each section reads on its own, and the whole builds knowledge in layers.

- Explain each concept before using it, or link the mention to where it is explained. Every link to one concept points to one target, and for a glossary term that target is the section the glossary links it to.
- Open every heading with at least one (1) paragraph before its first subsection.
- Place a new section where it fits the order in which the README builds knowledge, then update every citation of the numbers that moved: the README, `docs/api/openapi.yaml`, the skills, these instructions and the comments in the code. A section with a lone subsection signals a bad structure.
- Argue a design decision through the five (5) steps of [README 1](../README.md#1-approach-strategic-programming-with-ai): the quality attribute, the symptom, the cause, the principle and the pattern.
- Simplify by removing: cut a hard passage down to the one idea it carries, with one (1) example the reader already knows.
- Put each kind of fact in its place: a difference from the market in the opening of chapter 2 and its subsection, a feature finmathly lacks in 2.4, and a fact of the implementation in chapters 3 to 5, where prose names facts in words rather than by field names. Name a market product, such as the NTN-B, only as the example of a general case stated first.
- Keep out of the README: the amounts of costs, switching staging or production on and off, security groups and network ACLs, the memory values of the pods, and the study or pending work of the user. A cost may still be the reason for a decision.

### Truth

- Check every statement against the code, the contract, the manifests and the migrations, down to the file and line. Counts and quantifiers, such as "three (3) groups", "every", "only" and "never", are claims to check like any other.
- Give a reason only with a source: the user, the code or a cited document. Without one, state the fact alone, since most facts need no reason.
- A passage that repeats a fact explained elsewhere adds ", as explained in [X.Y](#anchor)" and uses the terms of the section it cites.

### Style

- No bold. External links end in "↗", and each address appears once in the README, though several links may point to different parts of one (1) document. The first mention of an AWS concept uses its full name and links to its basic page in the AWS documentation. Each principle of 5.3 and each pattern of 5.4 has its external link on its name, in the opening of its own subsection. Book titles are in italics and carry their link.
- A count in words carries its numeral, as in "two (2) services", except for pronouns and idioms. An enumeration of described items is written inline as "(i) …; (ii) …; and (n) …". Semicolons only separate list items: each Markdown list item ends in ";" and the last in ".".
- One idea per paragraph, and about five (5) sentences at most. Headings go down to the fourth level, except the five (5) SOLID principles at the fifth.
- Possessives are "the X of Y". Prose uses the English terms of the glossary, which is one (1) table in the alphabetical order of the English term, and keeps a term whole when its short form is ambiguous, as "authorization code" and never "the code".
- The market symbols VNE, VNe, VNA, PU and PU par follow every mention of their term, in parentheses, headings included. A face value is already per unit. Principal is repaid, interest is paid, and a security is remunerated by a rate or an index and is "with" or "without" a contractual rate, an index, a contractual remuneration or a monetary adjustment.
- The value of a factor or a rate is LaTeX math, as $1$. A formula takes one (1) line per case.
- A code example shows its class. A code block that repeats code shown elsewhere serves another point, and the sentence before it says where the full version is. A one-line comment is `//`, starts with a capital letter and ends with a period.
- The README opens with a plain blockquote saying that it results from a partnership between its author and AI, built over many iterations and reviewed in full by the author.

### Checks after every change

Check that every internal link resolves, that the index matches the headings, and that the links to one concept share one target.

### Review

A review of the README measures it against this section and the `rewriter` skill.

1. Each finding names the rule it breaks and its evidence: the line of the README and the file and line of the source. A finding without a rule is a suggestion and leaves the count.
2. A finding is serious when the text is false against the source or contradicts another section, medium when it uses a concept without explanation or link, says more than the source, or gives a reason without a source, and light when it breaks a rule of style.
3. A second reviewer confirms each finding before it is applied. A finding whose fix would break a rule of this section is dropped.
4. The first round reads the whole README, one (1) reviewer per section of two (2) levels, plus one (1) that compares terms and numbers across sections. Each later round reads only the paragraphs that changed and those that depend on them.
5. The review ends when a round finds no serious or medium finding, and a last full reading by a new reviewer confirms it.
