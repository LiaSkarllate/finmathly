# finmathly

A reference system for Brazilian fixed-income securities, made of a registry service and a calculation service. Read `README.md` first: it explains the domain, the system design, the data model and the software design, and the code is implemented against it.

## Layout

- `backend/`: Java, Spring Boot and Maven (`./mvnw`), with one (1) module per service: `registry-service/` and `calculation-service/`. The unit tests, named `*Test`, run with `./mvnw test`, and the integration tests, named `*IT`, with `./mvnw verify`. The integration tests read their settings, such as those of the database, from environment variables, as in `backend/registry-service/src/test/resources/config/application.properties`.
- `frontend/`: React, TypeScript and Vite (`yarn dev`, `yarn build`).
- `k8s/`: the manifests of Kubernetes, in the three (3) layers of [README 3.6.3](../README.md#363-manifests-and-kubectl): `base/` holds what every environment runs, `k3s/` adds what staging and the local environment run on k3s, and `overlays/local/` adds what only the local environment of [README 3.6](../README.md#36-local-environment) has. That environment is staging on one (1) machine, with Keycloak, the identity provider, in a pod (`kubectl apply -k k8s/overlays/local`), and `k8s/overlays/local/.env.example` lists the variables to copy to `k8s/overlays/local/.env`.
- `docs/`: the sources of the diagrams and their generated images, and the contract of the API in `docs/api/openapi.yaml`.
- `.github/workflows/`: the workflows of the CI/CD of [README 3.7](../README.md#37-cicd), which GitHub Actions runs.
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

`README.md` is the documentation of finmathly and the material from which the user studies it, so it is written as a lesson. Its reader is a web developer who, beyond web development, knows only what the earlier sections and those that the passage links explain. Each section reads on its own, and the whole builds knowledge in layers, as the second note at the top of the README says.

Edit the README only when the user asks or when a change alters what it describes, as set in step 6 of How to work. Each edit takes five (5) steps:

1. choose what the passage teaches, and in which order, by the rules of Teaching and Truth;
2. revise its prose with the `rewriter` skill, which sets what makes any text faithful, precise, coherent and clear. A passage that is hard to study usually fails in the last two (2) objectives of that skill, structural coherence and clarity: it changes the subject without saying so, or leaves out the step that links one fact to the next. Reorganize such a passage and add the missing step, since new words in the same structure leave it as hard as before;
3. apply the rules of Style, Internal links and External links, and run the checks;
4. show the paragraphs to the user;
5. improve them with the user, in as many rounds as the user needs. Take each doubt of the user as a sign that the text skips a step, or holds a detail that it does not need: answer it, and correct the passage so that the next reader does not have the same doubt. Take what changed through steps 1 to 3 again, and show it. Commit only what the user approved.

The rules below hold only what is specific to the README, and they win where the `rewriter` skill differs, as when a paragraph becomes a list. A rule that would serve any text belongs in that skill, and not here.

### Teaching

- Teach in this order: the problem, the thing that solves it, how that thing works, and only then the details, such as the list of its values and the places where they are. Follow one (1) case from start to end, as the path of one password from its file to the service. A cause comes before its effect.
- Choose the facts before writing them. A fact stays when the reader needs it to understand the system or to use it, and a detail that only the manifest or the code needs stays there. Cut a hard passage down to the one idea it carries, with one (1) example the reader already knows.
- Say how two (2) concepts relate when the reader may take one for the other, such as the ConfigMap and the environment variable, or may not know whether one is part of the other, such as Karpenter and Kubernetes.
- Explain every part of a command that the reader runs: the program, what it does, each option and what takes the place of a placeholder. Explain the command in full in one (1) section, the one whose subject it belongs to. Another section shows it only where the reader runs it, and recalls what it does in a few words, by the rules of Internal links. No section shows the same command twice.
- Open every heading with at least one (1) paragraph before its first subsection. An opening that announces what comes later says it in words the reader knows, and leaves each new name to the paragraph that defines it.
- Place a new section where it fits the order in which the README builds knowledge, then update every citation of the numbers that moved: the README, `docs/api/openapi.yaml`, the skills, these instructions and the comments in the code. A section with a lone subsection signals a bad structure.
- Argue a design decision through the five (5) steps of [README 1](../README.md#1-approach-strategic-programming-with-ai): the quality attribute, the symptom, the cause, the principle and the pattern.
- Put each kind of fact in its place: a difference from the market in the opening of chapter 2 and its subsection, a feature finmathly lacks in 2.4, and a fact of the implementation in chapters 3 to 5, where prose names facts in words rather than by field names. Name a market product, such as the NTN-B, only as the example of a general case stated first.
- Compare the environments in the order in which the README explains them, each one only with the one before it: staging with production, and the local environment with staging. The subsections on what an environment shares and on what differs hold that comparison, so production is compared with none. The three (3) appear together only in the table of 3.6 and in a subsection that holds for all of them.
- Write a subsection that holds for more than one (1) environment once, in the section where it already is. Its opening says for which environments it holds, its text says what changes in each, and the lists of what differs link to it.
- Keep out of the README: the amounts of costs, switching staging or production on and off, security groups and network ACLs, the memory values of the pods, and the study or pending work of the user. A cost may still be the reason for a decision.

### Truth

- Check every statement against the code, the contract, the manifests and the migrations, down to the file and line, and a statement about a tool or a service from outside finmathly against the document that the README cites for it, or against its official documentation when the README cites none. Counts and quantifiers, such as "three (3) groups", "every", "only" and "never", are claims to check like any other.
- Give a reason only with a source: the user, the code or a cited document. Without one, state the fact alone, since most facts need no reason.

### Style

- No bold. Book titles are in italics. The first mention of a concept from outside finmathly uses its full name, when it has one.
- A count in words carries its numeral, as in "two (2) services", except for pronouns and idioms. An enumeration of up to three (3) short items is written inline as "(i) …; (ii) …; and (n) …". A longer one, or one whose items carry an explanation, is a numbered Markdown list. Semicolons only separate list items: each Markdown list item ends in ";" and the last in ".".
- A paragraph has about five (5) sentences at most. Headings go down to the fourth level, except the five (5) SOLID principles at the fifth.
- Possessives are "the X of Y". Prose uses the English terms of the glossary, which is one (1) table in the alphabetical order of the English term, and writes "authorization code" whole, never "the code".
- The market symbols VNE, VNe, VNA, PU and PU par follow every mention of their term, in parentheses, headings included. A face value is already per unit. Principal is repaid, interest is paid, and a security is remunerated by a rate or an index and is "with" or "without" a contractual rate, an index, a contractual remuneration or a monetary adjustment.
- The value of a factor or a rate is LaTeX math, as $1$. A formula takes one (1) line per case.
- A code example shows its class. A code block that repeats code shown elsewhere, other than a command, serves another point, and the sentence before it says where the full version is. A one-line comment is `//`, starts with a capital letter and ends with a period.
- The README opens with a plain blockquote saying that it results from a partnership between its author and AI, built over many iterations and reviewed in full by the author.

### Internal links

- Explain each concept that the reader does not know yet in one (1) section, and refer to that section from the others. Every link to one concept points to that section, which for a glossary term is the one that the glossary links it to.
- Put the link on the name of the concept, at its first mention in a section.
- Beside that link, add a few words that recall what the concept is when the passage depends on it, as in "kubectl, the program with which the developer commands the cluster from a terminal". To decide, read the sentence as someone who forgot the concept: if it no longer makes sense, add the words, and if it still does, the link alone is enough.
- When a passage repeats a fact or a reason that another section explains, and not only a name, add ", as explained in [X.Y](#anchor)", and use the terms of that section. Write "as detailed in" when that section says more than the passage, and "as shown in" when it holds a command, a diagram or an example.

### External links

- An external link has one (1) of two (2) uses: (i) it leads to the page of a book, or of a concept from outside finmathly, such as one of AWS, Kubernetes, Spring or the market, and goes on its name; or (ii) it supports a statement about something from outside finmathly, and goes on the words that state it, as in "spreads it over three (3) availability zones↗".
- The external link of a concept is in the section that explains it, where the reader may want to go deeper. Elsewhere, the concept takes an internal link. Each principle of 5.3 and each pattern of 5.4 has its external link in the opening of its own subsection.
- Link the page of whoever defines the thing: the official documentation of a tool, the specification of a standard, the author of a pattern or of a book, or a reference of the market. MDN serves for what browsers do, and Wikipedia for a general concept of computing that has no such page.
- Open each link before adding it, and open again those of a passage whenever it changes. The page that opens, after any redirect, must be about that concept, or say what the passage states.
- Each external link ends in "↗", and each address appears once in the README, though several links may point to different parts of one (1) document.

### Checks after every change

- Read the changed passage as the reader described above, and list each word, reason and relation between two (2) concepts that it leaves unexplained. Explain, link or remove each one, until the list is empty.
- Reread the whole of the smallest section that holds the change, from its heading to the next heading of the same or a higher level. Apply the tests of the `rewriter` skill to all of it, and check that no paragraph repeats another and that its opening still announces what it holds.
- Search the README for the other passages that state or cite the changed fact, and keep them in agreement with it.
- Check that every internal link resolves, that the index matches the headings, and that the links to one concept share one target. Open the section that each internal link of the changed passage points to, and check that it keeps the promise of the words beside the link: that it explains the concept named, or holds what "as explained in", "as detailed in", "as listed in", "as shown in" or any phrase like them announces.
