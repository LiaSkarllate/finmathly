# finmathly

A reference system for Brazilian fixed-income securities, made of a registry service and a calculation service. Read `README.md` first: it explains the domain, the system design, the data model and the software design, and the code is implemented against it.

## Layout

- `backend/`: Java, Spring Boot and Maven (`./mvnw`), with one (1) module per service: `registry-service/` and `calculation-service/`. The unit tests, named `*Test`, run with `./mvnw test`, and the integration tests, named `*IT`, with `./mvnw verify`. The integration tests read their settings, such as those of the database, from environment variables, as in `backend/registry-service/src/test/resources/config/application.properties`.
- `frontend/`: React, TypeScript and Vite (`yarn dev`, `yarn build`).
- `k8s/`: the manifests of Kubernetes, in the three (3) layers of [README 3.6.3](../README.md#363-manifests-kustomize-and-kubectl): `base/` holds what every environment runs, `k3s/` adds what staging and the local environment run on k3s, and `overlays/local/` adds what only the local environment of [README 3.6](../README.md#36-local-environment) has. That environment is staging on one (1) machine, with Keycloak, the identity provider, in a pod (`kubectl apply -k k8s/overlays/local`), and `k8s/overlays/local/.env.example` lists the variables to copy to `k8s/overlays/local/.env`.
- `docs/`: the sources of the diagrams and their generated images, and the contract of the API in `docs/api/openapi.yaml`.
- `.github/workflows/`: the workflows of the CI/CD of [README 3.7.2](../README.md#372-workflows-and-their-access-to-aws), which GitHub Actions runs.
- `.claude/`: these instructions, the project settings and the skills in `.claude/skills/`.

## How to work

Every change follows the strategic programming and the spec-driven development of [README 1](../README.md#1-approach-programming-with-ai-without-vibe-coding):

1. read the parts of the README that the change touches before writing, and use their names. If the code and the README differ, the README wins, except in a detail of the implementation, as Truth in Editing the README sets, and unless the user decides otherwise;
2. never invent a business rule. If the README does not settle it, ask;
3. before writing, name the quality attribute that the change serves, check that it adds no symptom of complexity from [README 5.2](../README.md#52-complexity), and put the behavior in the class that owns the data and the rules. When the change brings a new behavior or a new decision of design, first write its specification, as set below, and wait for the user to approve it;
4. prefer a small change that a person can review in full;
5. review code through the five (5) steps of [README 1.1](../README.md#11-strategic-programming): the quality attribute it hurts, its symptom, the cause of that symptom, the principle that removes the cause, and the design pattern when one applies;
6. when a change alters the data model, the architecture, CI/CD included, the API or the layout of a snapshot, update in the same commit what describes it (the README, the contract of the API in `docs/api/openapi.yaml` and the diagram sources in `docs/`), run `docs/render.sh`, and commit the generated images with their sources;
7. when delivering, explain the design decisions and their trade-offs in a few lines, naming the principle involved, and point out what was left out on purpose and any open question of a business rule;
8. when a change to the frontend needs a design decision that the `finmathly-interface-designer` skill does not record, ask, and record the answer in that skill in the same commit.

A specification is one (1) page at most, which the user reads in about five (5) minutes. It is shown in the conversation, in the language of the user, and never saved in the repository, even when a skill asks for a file. It has five (5) parts:

1. the problem that the change solves, and the quality attribute that it serves;
2. the behavior after the change, with one (1) case followed from start to end;
3. what changes in the README and in the contract of the API;
4. how that behavior will be checked, with the tests that will show it, or the steps on the screen when the change is only of the frontend;
5. what the change leaves out, and the questions that only the user can answer.

Refine it with the user, in as many rounds as the user needs, and show it again after each one, until the user approves it. One (1) specification covers one (1) change: a new behavior, or a new decision of design, that fits in that page and works on its own once it is made. When a request does not fit, first agree with the user on a list of changes, in order, and write the specification of each one only when its turn comes, since the change before it may alter the next. When the work shows that an approved specification was wrong or left out a decision, stop, correct it and ask again. A change that decides nothing new needs none, such as a typo, a rename, the upgrade of a dependency or a fix that brings the code back to what the README states. An edit of the README alone follows Editing the README instead.

Everything in the repository is written in English, even when the user talks in another language. Branches, commits and pull requests follow the `finmathly-committer` skill.

A comment in the code may name a product that finmathly uses, such as PostgreSQL or SQS, when the behavior that it describes is of that product. It never names an AI product.

## Editing the README

`README.md` is the documentation of finmathly and the material from which the user studies it. It is a lesson that also serves as a reference: the user reads it from start to end to learn, and opens a single section to look something up. Its goal is that each section can be trusted, holds what the reader came for and is understood in one (1) reading.

The reader is a web developer, who knows HTTP, JSON, SQL databases, Git and how to read code in a typed language. Of everything else, such as fixed income, AWS, Kubernetes, Spring, queues and software design, the reader knows only what the open section says and what is behind its links. The reader may open any section first.

Edit the README only when the user asks or when a change alters what it describes, as set in step 6 of How to work. Each edit takes five (5) steps:

1. choose what the passage teaches, and in which order, by the rules of Truth, Structure and Teaching;
2. revise its prose with the `rewriter` skill. A passage that is hard to study usually changes the subject without saying so, or leaves out the step that links one fact to the next. Reorganize it and add the missing step, since new words in the same structure leave it as hard as before;
3. apply the rules of Style, Internal links and External links, and run the checks;
4. show the paragraphs to the user;
5. improve them with the user, in as many rounds as the user needs. A doubt of the user shows that the text skips a step, or holds a detail that it does not need: answer it, and correct the passage so that the next reader does not have it. Take what changed through steps 1 to 3 again, and show it. Commit only what the user approved.

The rules below win where the `rewriter` skill differs, as when a paragraph becomes a list or a term takes a link instead of an explanation.

### When a section is ready

A section is, in these rules, a heading with the text below it, down to the next heading of any level. It is ready when it is correct, complete and easy to follow, in this order of importance, since a clear section that is wrong teaches an error. The other rules are the ways to reach this.

It is correct when every statement agrees with its source, as Truth sets, and with the other sections that state the same fact.

It is complete when it holds all that its heading and the links to it promise, with every condition and exception of the rules that it states. When it says which cases a rule leaves out, it names them all or links to where the others are. What its subsections hold, or what Teaching leaves to the code, is not missing.

It is easy to follow when it passes five (5) tests. The reader, who opened it from the index and read it once, following a link only to learn what a word means, can:

1. say, after its first paragraph, what its subject is and which problem it solves, or, when the subject is a value or an idea, what it is used for;
2. say, after each paragraph, its one idea in one (1) sentence, and how it follows from the paragraph before, by words that say so or because it goes on with the same subject;
3. find what every word, abbreviation and symbol that the reader may not know means, in the section itself or behind the link on its first mention;
4. follow its example from start to end, when it has one, and say why each step is there, where each number comes from and why a value changes from one step to the next, without opening another section;
5. go on from every sentence without reading it again.

An example is a calculation, a path through the system or a piece of code. A table, or a list that is looked up rather than read, such as the glossary or the rules of a validation, answers only to tests 1 and 3. A list of rules passes test 1 when its section says what the rules are for.

A word without a link fails test 3 only when the reader cannot tell what it means, as "DynamoDB local". When its common meaning is enough to follow the sentence, as that of "business day", the missing link is a broken rule of Internal links and not a failure. A link on another word, or on the number of a section, does not count, even when it leads to the right place.

### When the sections work together

Sections that are ready one by one may still not form a whole. A section and its subsections work together, at each level, when:

1. the opening of the section says what its subsections hold as a whole, and all that it announces is there. It does not need to name every subsection, since the index does. When it lists them, the list follows their order, or says by what else it is ordered, as the principles of 5.3 by the cause that each one removes;
2. each subsection belongs to the subject of the section, or holds for several environments, as Structure allows, and together they hold all that the heading of the section promises;
3. no subsection builds on one that comes later;
4. no two (2) subsections explain the same concept or disagree, and each concept has the same name in all of them. A fact repeated because the reasoning uses it is not a second explanation.

The same holds for the chapters, whose opening is the text at the top of the README.

### Truth

- A fact of the domain has as its source the document of the market that the README cites, or a decision of the user. A fact of finmathly has the code, the contract, the manifests and the migrations. A fact of a tool or a service from outside has the document that the README cites for it, or its official documentation.
- A part of finmathly that has no code or manifest yet, such as production, has as its source the decisions of the user and the documentation of the tools that it uses.
- Check every statement against its source, down to the file and line. Counts and quantifiers, such as "three (3) groups", "every", "each", "only" and "never", are claims to check to the letter, so one (1) exception makes the statement wrong.
- A simplified statement may leave a detail out, but must still be true.
- A cause must be enough to produce its effect. When it also holds in a case without that effect, the explanation leaves out what makes the difference. An adjustment that starts in 2000, for example, does not explain alone why the price of the LFT is refused, since that of the NTN-B starts in the same year.
- A list after a colon is a claim that nothing else belongs to it, unless its words say that it gives examples, as "such as" does.
- A statement that holds for fewer cases than its section, such as one (1) of the environments or one (1) kind of security, says so in its own paragraph, and not only in the opening. In a section about a single environment, the heading says it.
- A passage that repeats a part of what another section explains keeps its conditions and exceptions. An interest period, for example, may also start on the compounding start date and end at maturity, and not only on a payment.
- When the README and the code differ, one of them is wrong. A business rule or a design decision holds as the README states it, so the code is corrected. A detail of the implementation holds as the code has it, so the README is corrected. When it is not clear which of the two it is, ask the user.
- Give a reason only with a source. Without one, state the fact alone, since most facts need no reason.
- Describe finmathly in its final state, in the present tense, production and staging included, and never say that a part is not built yet.

### Structure

- Place each section after those that it builds on. A section builds on a concept when its reasoning or its formula cannot be followed without it, as the formula of the rate factor builds on compound interest. It only mentions a concept when a link is enough, and a link to a later section is then correct. When a section builds on a later one, move one of the two, since a link does not repair that order.
- Let the reader find each concept from the index. A concept that a reader looks up by its name, such as scope or role, has that name in the heading of the section that explains it.
- Divide a section, at any level down to the fifth, when it explains more than one (1) such concept and each part reads on its own. A part whose subject is another becomes a section beside it, and not a subsection. A section that explains one (1) concept stays whole, however long, so that the index stays short enough to search. A lone subsection signals a bad structure.
- Open every heading with at least one (1) paragraph before its first subsection. An opening announces what comes later in words that the reader knows, and leaves each name that the section defines to the paragraph that defines it.
- Put each kind of fact in its place: a difference from the market in the opening of chapter 2 and its subsection, a feature finmathly lacks in 2.7, and a fact of the implementation in chapters 3 to 5.
- Compare each environment only with the one before it, in the order in which the README explains them: staging with production, and the local environment with staging. The subsections on what an environment shares and on what differs hold that comparison. The three (3) appear together only in the table of 3.6 and in a subsection that holds for all of them.
- Write a subsection that holds for more than one (1) environment once, in the section where it already is. Its opening says for which environments it holds, its text says what changes in each, and the lists of what differs link to it.
- When a number of a section changes, update every citation of it: the README, `docs/api/openapi.yaml`, the skills, these instructions and the comments in the code.
- Keep out of the README: the amounts of costs, switching staging or production on and off, security groups and network ACLs, the memory values of the pods, and the study or pending work of the user. A cost may still be the reason for a decision.

### Teaching

- Choose the facts before writing them. A fact stays when the reader needs it to understand the system or to use it, and a detail that only the manifest or the code needs stays there.
- Leave each rule to the section that explains it. Another section says that the rule exists and links to it, and repeats a part of it only when its own reasoning uses that part, since each summary is one more statement that can be wrong.
- Teach in this order: the problem, the thing that solves it, how that thing works, and only then the details, such as the list of its values. A cause comes before its effect. State the general case first, and name a market product, such as the NTN-B, only as its example.
- Follow one (1) case from start to end, as the path of one password from its file to the service. Cut a hard passage down to the one idea it carries, with one (1) such case.
- Derive each formula from what the reader already has: the section explains, or an earlier one explained, every term of the formula and the formula from which it comes.
- Write an example with numbers as a calculation that the reader could repeat on paper. Say first which values are given, and then make one (1) calculation at a time, with its reason before its result. When a value changes along the example, such as a factor on two (2) dates, say on which date each value holds and what made it change.
- Say how two (2) concepts relate, in the section that explains one of them, when the reader may take one for the other, such as the ConfigMap and the environment variable, or may not know whether one is part of the other, such as Karpenter and Kubernetes.
- Explain every part of a command that the reader runs, in the one (1) section whose subject it belongs to: the program, what the command does, each option and what takes the place of a placeholder. Another section shows the command only where the reader runs it, and says in one (1) sentence what it does.
- Argue a design decision through the five (5) steps of [README 1.1](../README.md#11-strategic-programming): the quality attribute, the symptom, the cause, the principle and the pattern.

### Style

- A sentence makes one (1) main statement, has at most 40 words, without counting formulas and what is in parentheses (a longer one is divided or becomes a list), and never stops in the middle to explain a concept. A paragraph has at most five (5) sentences.
- An enumeration that the text announces, as in "in two (2) ways", is written inline when it has up to three (3) items of a few words each, as "(i) …; (ii) …; and (n) …". Any other is a numbered Markdown list, whose items end in ";" and the last in ".". A plain series inside a sentence takes commas. Semicolons only separate the items of these enumerations.
- The items of a list have about the same length. What one item needs beyond the others goes in a paragraph before or after the list. A list that is looked up is free of this limit.
- A count in words carries its numeral, as in "two (2) services", except for pronouns and idioms. The values of a calculation, such as a factor, a rate or a price, are LaTeX math, as $1$, and a value that a field holds is code, as `1000.00`. A formula takes one (1) line per case.
- Prose uses the English terms of the glossary, which is one (1) table in the alphabetical order of the English term. It names facts in words rather than by field names, except where the field is the subject, as in the tables of 4.4. It writes "authorization code" whole, never "the code".
- The market symbols VNE, VNe, VNA, PU and PU par follow every mention of their term, in parentheses, headings included. A face value is already per unit. Principal is repaid, interest is paid, and a security is remunerated by a rate or an index and is "with" or "without" a contractual rate, an index, a contractual remuneration or a monetary adjustment.
- Possessives are "the X of Y". No bold. Book titles are in italics. The first mention of a concept from outside finmathly uses its full name, when it has one.
- A code example shows its class. A code block that repeats code shown elsewhere, other than a command, serves another point, and the sentence before it says where the full version is. A one-line comment is `//`, starts with a capital letter and ends with a period.
- The README opens with a plain blockquote saying that it results from a partnership between its author and AI, built over many iterations and reviewed in full by the author.

### Internal links

Each concept that the reader does not know yet is explained in one (1) section, and the others refer to it. An internal link has one (1) of two (2) forms, by what the reader finds there:

1. on the name of a concept, it leads to what the concept is;
2. on the number of a section, it leads to where a statement of the passage comes from, or to what the passage leaves out.

The link on a name follows these rules:

- Put it at the first mention of the concept in a section. Every link to one concept points to the same section, which for a glossary term is the one that the glossary links it to.
- Leave the link alone, without words beside it that say what the concept is in general, as in "the contract of an [LTN] sets only the face value". Two (2) things are not such an explanation: what the concept does in the passage, as in "a [Service] for PostgreSQL, which the registry service calls at the name `postgres`", and the line with which an opening announces a subsection.
- State a fact about the concept only when the reasoning of the section uses that fact, as the par unit price (PU par) uses the dates on which an interest period starts and ends. Give the fact a sentence of its own, before the reasoning that uses it.
- Explain a concept that no section explains where it is used, in a sentence of its own.

The link on a number follows these rules:

- Add it to a fact or a reason that another section explains, when no link on a name in the same paragraph already leads to that section.
- Introduce it with one (1) of four (4) phrases, by what the reader finds there: "as explained in", for an explanation or a reason; "as listed in", for a list or a table to look up; "as shown in", for a command, a piece of code, a diagram or an example; and "cited in", for an external document that the other section links, as in "the methodology cited in [2.4.4]". A phrase loses its "as" when it qualifies a noun, as in "the rule explained in".
- When the section itself is what the sentence speaks of, name it without a phrase, as in "the rules of [4.6]", or in an opening that says where each part is, as in "the class diagram, in [4.1]".

### External links

- An external link has one (1) of two (2) uses: (i) it leads to the page of a book, or of a concept from outside finmathly, and goes on its name; or (ii) it supports a statement about something from outside finmathly, and goes on the words that state it, as in "spreads it over three (3) availability zones↗".
- The external link of a concept is in the section that explains it. Elsewhere, the concept takes an internal link. Each principle of 5.3 and each pattern of 5.4 has its external link in the opening of its own subsection.
- Link the page of whoever defines the thing: the official documentation of a tool, the specification of a standard, the author of a pattern or of a book, or a reference of the market. MDN serves for what browsers do, and Wikipedia for a general concept of computing that has no such page.
- Open each link before adding it, and open again those of a passage whenever it changes. The page that opens, after any redirect, must be about that concept, or say what the passage states.
- Each external link ends in "↗", and each address appears once in the README, though several links may point to different parts of one (1) document.

### Checks after every change

- Reread the whole of the smallest section that holds the change, with its subsections. Check that each section in it is ready, that they work together, that the text passes the tests of the `rewriter` skill, and that no paragraph repeats another.
- Search the README for the other passages that state or cite the changed fact, and keep them in agreement with it. When a term of the domain is new or its definition changes, update the glossary, and the concept tips of the frontend as the `finmathly-interface-designer` skill sets.
- Check that every internal link resolves, that the index matches the headings, and that the links to one concept share one target. Open the section behind each internal link of the changed passage, and check that it explains the concept named, or holds what the phrase beside the link announces.

### How to review the whole README

A review finds what keeps the sections from being ready and from working together. The reviewer only reports, and whoever edits the README, called here the editor, corrects. A finding is one (1) of three (3) kinds:

1. a failure is what makes a section wrong, incomplete or unable to pass a test, or breaks a condition of the sections together. Only a failure fails a section;
2. a doubt is a failure of which the reviewer is not sure. It becomes one if the editor confirms it;
3. a notice is a broken rule that causes no failure.

Each finding quotes the passage and gives its proof: what the text leaves unanswered, for a test; the source, with its file and line or its document, for an error or an omission; the passages that do not fit, for a condition of the sections together; or the rule, for a notice. A wish for other words is not a finding.

The answer to each test must be in the text, so the reviewer looks for the words that give it. What the reviewer already knew, or read in another section, does not count: a reviewer who knows what a pod is still reports a section that uses the word without explaining or linking it.

The review takes these steps:

1. the editor checks with a script what can be counted or matched, such as the words of a sentence, bold, the punctuation of the lists, broken links and a term that a section uses without a link, and corrects it. The editor runs the script again before each new reading. The reviewers do not look for these;
2. the editor divides the sections among the reviewers there are. Each one takes one (1) or more whole sections, neighbors in the README, with about the same amount of text for all. A single reviewer takes all of them;
3. each reviewer, who neither wrote the sections nor read them before, reads all of Editing the README and then reviews the sections one at a time. The review of a section is one (1) task, which judges at once whether it is correct, complete and easy to follow. Its only fixed order is to read the section once before opening its sources, since whoever has read the code no longer sees what the text leaves out;
4. the editor checks each finding against the text and the source, corrects those that hold and discards the others. A section passes, and is then closed, when one (1) reading leaves in it no failure, confirmed doubts included. The editor changes a closed section again only for a failure found later, such as a contradiction with another section, and it then takes a new reading. The notices go to a list for the user. To correct, the editor first removes the statement that failed, if the section does not need it, and otherwise rewrites its paragraph with as few new facts as possible, since words added to a finished sentence bring the next failure. The editor then checks each new sentence against its source, before a new reviewer reads it;
5. a new reviewer takes each section that changed to correct a failure, since nobody reads a section twice for the first time. Steps 3 to 5 repeat until no section fails;
6. new reviewers then check whether the sections work together, from the lowest level to the chapters. Each one takes one (1) or more sections with all their subsections. A failure corrected here sends the sections that changed back to step 3, and the level that they belong to is checked again.

What fails three (3) times goes to the user, because its problem is then one of structure or of a missing decision, and not of words. When nothing fails, the editor shows the user what changed, as in steps 4 and 5 of an edit.
