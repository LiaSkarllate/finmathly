---
name: finmathly-committer
description: Use whenever creating or rewriting a branch, creating a git commit, or opening, editing or merging a pull request, in the finmathly repository, to decide how to name a branch and when to rewrite it, to split or group the changes into commits, to write each message in the Conventional Commits format with finmathly's types, scopes and wording rules, to split a large change into a stack of pull requests, and to write the title and description of each pull request.
---

# Commits and pull requests in finmathly

The history of a repository is documentation: it tells when, what and why something changed. This skill explains how finmathly writes that history, from the reasoning behind a good history down to the rules of each branch, commit and pull request. It can be read from start to end, and each section can also be read on its own.

- [1. Approach: the history as documentation](#1-approach-the-history-as-documentation)
- [2. Quality requirements](#2-quality-requirements)
- [3. Symptoms and causes](#3-symptoms-and-causes)
- [4. Principles](#4-principles)
  - [4.1 One logical change per commit](#41-one-logical-change-per-commit)
  - [4.2 When to split](#42-when-to-split)
  - [4.3 When to keep together](#43-when-to-keep-together)
  - [4.4 Order of the commits](#44-order-of-the-commits)
  - [4.5 How to split in practice](#45-how-to-split-in-practice)
  - [4.6 Each part of a message has one job](#46-each-part-of-a-message-has-one-job)
  - [4.7 Small pull requests](#47-small-pull-requests)
- [5. Conventional Commits](#5-conventional-commits)
  - [5.1 Type](#51-type)
  - [5.2 Scope](#52-scope)
  - [5.3 Description](#53-description)
  - [5.4 Body](#54-body)
  - [5.5 Footer](#55-footer)
  - [5.6 Examples](#56-examples)
- [6. Branches and pull requests](#6-branches-and-pull-requests)
  - [6.1 Branches](#61-branches)
  - [6.2 Rewriting a short branch](#62-rewriting-a-short-branch)
  - [6.3 Stacked pull requests](#63-stacked-pull-requests)
  - [6.4 Title](#64-title)
  - [6.5 Description](#65-description)
  - [6.6 Merge](#66-merge)

## 1. Approach: the history as documentation

Code shows what the system does now. Only the history shows how it got there and why. A person who finds a strange line asks who changed it, when and for what reason, and a good history answers without anyone having to read the whole diff. It also lets a single change be reverted on its own, and it lets tools generate changelogs.

AI tends to commit as it programs: it finishes a request and records everything in one (1) commit, with a message that repeats the diff. It also keeps adding to one (1) branch until the branch holds a whole feature, and the pull request of that branch grows past what a person can review. Each commit and each pull request like these makes the history harder to read and to check. This skill counters both tendencies with an adaptation of the five (5) steps that the [README](../../../README.md#1-approach-strategic-programming-with-ai) uses for good design:

1. the [quality attribute](#2-quality-requirements) that is wanted;
2. the [symptom](#3-symptoms-and-causes) that shows the attribute is missing;
3. the [cause](#3-symptoms-and-causes) that produces the symptom;
4. the [principle](#4-principles) that removes the cause;
5. the [convention](#5-conventional-commits) that offers a proven way to apply the principle, such as Conventional Commits for the messages and a [stack of pull requests](#63-stacked-pull-requests) for a change too large for one (1) review.

The person behind the AI stays in control: commits, pull requests, merges, deletions of branches and force pushes are made only when that person asks, under the git identity configured by the environment, which is never changed.

Everything in the repository is written in English: code, comments, commit messages, pull requests and documentation, even when the user talks in another language.

## 2. Quality requirements

A good history has four (4) attributes. The first three (3) belong to its commits, and the fourth to the pull requests that bring them in:

1. traceability, which means that a reader can find when, what and why something changed;
2. reversibility, which means that one (1) change can be undone with [`git revert`↗](https://git-scm.com/docs/git-revert) without undoing anything else;
3. integrity, which means that every commit leaves the project working, so that anyone can check out any commit, and [`git bisect`↗](https://git-scm.com/docs/git-bisect) can search the history for the commit that introduced a bug;
4. reviewability, which means that the reviewer of a pull request can read all of it in one (1) sitting, and so approves only what the reviewer has read.

## 3. Symptoms and causes

The absence of these attributes shows through four (4) symptoms: (i) a reader needs the diff to learn what a commit did; (ii) reverting a commit also removes something that should stay; (iii) a commit in the middle of the history does not build or fails its tests; and (iv) a reviewer approves a pull request without reading all of it, or needs several sittings to read it.

The symptoms have three (3) causes: (i) mixed commits, which join changes with different intents; (ii) empty messages, which repeat the diff and leave out the reason; and (iii) large pull requests, which bring many subjects, or a whole first version, into one (1) review.

## 4. Principles

### 4.1 One logical change per commit

A commit is one (1) logical change: the smallest change that makes sense on its own. This principle removes the cause of mixed commits. Three (3) tests decide whether a commit has the right size, and all of them must pass:

1. one (1) sentence: the header describes it without "and" joining two (2) unrelated things;
2. reverts alone: reverting it undoes exactly one (1) thing and breaks nothing that should stay;
3. works alone: after it, the project builds and every test passes.

When the work in progress fails the first two (2) tests, split it. When splitting it would fail the third, keep it together.

### 4.2 When to split

Split the changes when:

1. they have different intents. A refactoring and a new feature are two (2) commits, even in the same file. The refactoring comes first, so the feature commit only adds behavior, as in the advice of Kent Beck: make the change easy, then make the easy change. A bug fix noticed along the way gets its own `fix` commit;
2. they touch different services. The registry service and the calculation service are deployed separately, so a change to each is its own commit, and its description names the service, since both share the `backend` scope;
3. formatting is mixed with logic. Reformatting, reordering imports and whitespace changes go in a `style` commit, so that the diff of the logic stays readable;
4. a file is moved or renamed and also edited. Move or rename it in one (1) commit and edit it in the next, so that git can follow its history;
5. dependencies are upgraded. A version bump goes in its own `build` commit, apart from the code that uses the new version, unless that code is needed for the build to pass;
6. documentation describes something else. A README change about a different subject from the code change is its own `docs` commit.

### 4.3 When to keep together

Keep the changes together when they are:

1. code and its tests. Tests that verify a change go in the same commit as the change, and a `test` commit is only for tests added to, or corrected in, code that already exists;
2. a change and everything that keeps the project working. Renaming a method and updating its callers is one (1) commit, because either half alone does not compile. The same holds for a JPA entity change and the database migration it needs, which takes the `backend` scope, while `database` is kept for changes made only of migrations;
3. a change and the documentation of that same change. If a behavior changes, the README section or the comment that describes it changes in the same commit, so that the documentation is never wrong at any point in the history. A diagram follows the same rule: its source in `docs/` and its generated image go in the same commit;
4. a change and its own corrections before its branch is merged. Typos and small fixes are folded into the commit they correct, with an amend or by rewriting the branch as set in [6.2](#62-rewriting-a-short-branch), instead of becoming "fix typo" commits.

### 4.4 Order of the commits

The commits follow three (3) rules:

1. a refactoring comes before the feature that needs it;
2. in a change to the contract between the services, the side that must accept the new format goes first, and every change stays backward compatible, so that each commit can be deployed on its own;
3. commits on `dev` and `main` are never rewritten, so a correction there is a new commit. A short branch may be rewritten until its pull request is merged, so that every commit follows this skill, as explained in [6.2](#62-rewriting-a-short-branch).

### 4.5 How to split in practice

The work follows these steps:

1. read `git status` and `git diff`, and list the logical changes;
2. stage each logical change separately, by file or by hunk;
3. check it with `git diff --staged`, because the message must describe exactly what is staged, nothing more and nothing less;
4. if one (1) file holds two (2) logical changes, split it by hunks. If that is not possible, reconsider whether they are really separate.

Secrets, credentials, `.env` files and generated build output are never committed. The diagram images in `docs/` are the exception: they are generated, but they are committed together with their source.

### 4.6 Each part of a message has one job

This principle removes the cause of empty messages. The header says what changed, the body says why, and the footer carries breaking changes and references. The pull request description summarizes the whole set of commits and says how it was checked, as set in [6.5](#65-description).

### 4.7 Small pull requests

This principle removes the cause of large pull requests. A pull request carries one (1) subject, small enough for its reviewer to read in full in one (1) sitting. The [Google guide to small changes↗](https://google.github.io/eng-practices/review/developer/small-cls.html) gives a measure: about 100 lines is usually a reasonable size for a change, and 1,000 lines is usually too large. The guide also weighs the number of files that a change touches.

finmathly sets its limit at 1,000 lines, added and removed, without the generated files, lockfiles and images, which nobody reviews line by line. It is the only limit, but a line of prose, such as a paragraph of the README, takes longer to review than a line of code, so the author keeps a change of prose further below it.

The author splits a change above the limit into a stack of pull requests, as explained in [6.3](#63-stacked-pull-requests). When splitting a change would mean building and testing intermediate states that never existed, as in a first version of the frontend or of the backend that nobody planned as a stack, its pull request is an exception, which its description declares, as set in [6.5](#65-description).

## 5. Conventional Commits

[Conventional Commits 1.0.0↗](https://www.conventionalcommits.org/en/v1.0.0/) is a specification for commit messages. People and tools can both read its fixed format, which maps to [Semantic Versioning↗](https://semver.org/). Every message of finmathly follows it, where square brackets mark optional parts:

```
<type>[(<scope>)][!]: <description>

[<body>]

[<footer>]
```

The header is required and is a single line of at most 72 characters. The body and the footer are optional, each separated by one (1) blank line.

### 5.1 Type

The type states the main intent of the change:

| Type | Use for |
| --- | --- |
| `feat` | A new behavior visible to users or clients of the API |
| `fix` | A bug fix |
| `refactor` | A change of structure that keeps behavior, such as a rename, an extraction or moved code |
| `test` | Adding or correcting tests only |
| `docs` | Documentation only: the README, comments, the diagrams in `docs/`, the contract of the API in `docs/api/openapi.yaml` when no code changes with it, and the project instructions in `.claude/CLAUDE.md` |
| `perf` | A performance improvement, measured before and after |
| `build` | Build system and dependencies (Maven, Yarn) |
| `ci` | Continuous integration configuration |
| `chore` | Maintenance that fits no other type, such as tooling, repository settings and the skills in `.claude/skills/` |
| `revert` | Reverting a previous commit |
| `style` | Formatting only, with no change in meaning |

A refactoring that also fixes a bug is a `fix`, with the refactoring explained in the body. The specification defines only `feat` and `fix`; the other types follow [`@commitlint/config-conventional`↗](https://github.com/conventional-changelog/commitlint/tree/master/%40commitlint/config-conventional).

### 5.2 Scope

The scope names the part of finmathly that changed:

| Scope | Part |
| --- | --- |
| `backend` | The backend code: the registry service (write side) and the calculation service (read side) |
| `frontend` | The React frontend |
| `database` | Changes made only of database migrations, with no change to the code that uses them |
| `infra` | Terraform and AWS configuration |
| `contract` | The formats of the security snapshot and of the index value snapshot, the contract shared by both services. A change to the contract of the API takes the scope of the code that implements it |
| `skills` | The skills in `.claude/skills/` |

The scope is omitted when the change spans the whole project, as in `docs: ...` for `README.md` or for the project instructions in `.claude/CLAUDE.md`. A commit uses one (1) scope, because a change that needs two (2) is probably two (2) commits.

### 5.3 Description

The description says what changed, in the language of the domain, with the names of the [README](../../../README.md#26-glossary), such as `par unit price` or `day count convention`. It follows three (3) rules:

1. it uses the imperative mood, as if completing "If applied, this commit will...": `add`, `fix`, `rename`, and not `added` or `adds`;
2. it starts with a lowercase letter;
3. it has no final period.

A header that cannot say what changed without "and" joining unrelated things usually belongs to a commit that is too big.

### 5.4 Body

The body explains why: the cause of a bug, the constraint or decision behind the change, the trade-off, and what was left out on purpose. It never explains how, because the diff shows that.

A commit has a body when it is a `fix` whose cause is not obvious from the header, when it changes behavior, or when a decision or trade-off would otherwise be lost. It has none when the header is enough, as in a rename, a formatting change, a typo, a dependency bump, or tests that only add coverage.

The body is a few lines of plain prose, wrapped at 72 characters. It does not repeat the header or list files, and it mentions the design principle when that principle drove the change, as in "keeps behavior with its data". When these skills are available, its text is revised with the `rewriter` skill and then with the `stop-slop` skill, keeping every fact. The header does not need them.

### 5.5 Footer

The footer holds three (3) kinds of line:

1. `BREAKING CHANGE: <what breaks and how to migrate>`, when the change breaks a public API of the registry service or the calculation service, together with `!` after the type or scope in the header;
2. `Refs: #<issue>`, when an issue exists;
3. attribution trailers, such as `Co-Authored-By:`, which go last and only if the environment requires them. The project settings currently turn them off.

Footer tokens use `-` in place of spaces, as in `Reviewed-by:`. Only `BREAKING CHANGE` keeps its space, and it is always uppercase.

In finmathly, the version number does not come from commit types: builds count the merges into `dev` that change the code, and the major version goes up only when the OpenAPI comparison of [README 3.6.1](../../../README.md#361-version-numbers) finds a breaking change. `!` and `BREAKING CHANGE` document that change for readers; they do not set the number.

The snapshots must stay backward compatible, as explained in [README 4.5.2](../../../README.md#452-versioning-and-the-snapshots), so a change to them is not breaking, and `BREAKING CHANGE` is never a way around that rule.

### 5.6 Examples

A header is enough for a new behavior:

```
feat(backend): calculate the par unit price for any security category
```

A fix whose cause is not obvious explains it in the body:

```
fix(backend): resolve the transient security reference in EventService

Event.security arrived as a stand-in built from a DTO that only has
the security code, so creating an event threw
TransientPropertyValueException. The service now loads the persisted
Security before saving.
```

A refactoring records the design reason:

```
refactor(backend): move event effects into PaymentScheduleState

Each EventType value only called back into the state, which forced the
state to expose its operations. The switch now lives next to the data,
and the operations are private.
```

Tests and documentation usually need only a header:

```
test(backend): cover the rejected events in the controller tests
```

```
docs: explain the transactional outbox in the README
```

A breaking change uses `!` and the footer:

```
feat(backend)!: rename unitPrice to price in the calculation API

BREAKING CHANGE: clients of the calculation API must read price instead
of unitPrice.
```

## 6. Branches and pull requests

A short branch holds one (1) change while its author, the AI or a person, makes it, and its pull request summarizes its commits for the person who decides whether to merge it.

### 6.1 Branches

finmathly follows a simplified [Git Flow↗](https://nvie.com/posts/a-successful-git-branching-model/), as explained in [README 3.6](../../../README.md#36-cicd), with three (3) kinds of branch:

1. `dev`, the branch of development, which receives every change through a pull request. A merge into `dev` that changes the code becomes a build, which runs in staging;
2. `main`, the branch of releases, which receives only `dev`. A merge into `main` that brings new builds becomes a release, which runs in production;
3. a short branch, which the author creates from `dev` for one (1) change, or from another short branch in a [stack](#63-stacked-pull-requests). It reaches `dev` through a pull request and is deleted after the merge, as set in [6.6](#66-merge).

`dev` and `main` are protected branches: nobody commits on them directly, and GitHub lets a person merge a pull request into them only after the continuous integration passes.

The name of a short branch starts with the type of its change and says what is specific to finmathly, as in `feat/par-unit-price` or `chore/refine-finmathly-skills`. A later branch on the same subject as a merged one takes the same name with a number, as in `docs/readme-revision-2`. A change made only of documentation or skills, about a subject apart from any code change, goes in its own branch and pull request. Documentation that describes a code change travels with that change, as in [4.3](#43-when-to-keep-together).

### 6.2 Rewriting a short branch

Until its pull request is merged, a short branch belongs to its author, who may rewrite its history so that every commit follows this skill: the author folds a correction into the commit it corrects, reorders commits or splits one (1) in two (2), as set in [4](#4-principles). How the author rewrites it depends on where the branch is:

1. a branch that exists only on the author's machine is rewritten there, and nothing else changes;
2. a branch already on GitHub is rewritten on the machine and then pushed with [`git push --force-with-lease`↗](https://git-scm.com/docs/git-push), which replaces the history on GitHub only if nobody pushed to the branch since the author last fetched it. Anyone else with a copy of the branch then holds the old history, so the author tells them before rewriting.

Nobody rewrites `dev` or `main`, for three (3) reasons: every short branch starts from `dev`, directly or through a stack; `main` receives only `dev`; and the git tags of the builds and the releases mark their commits, as explained in [README 3.6.3](../../../README.md#363-tags). A correction reaches them as a new commit, through a short branch and a pull request like any change, and a merged change is undone with [`git revert`↗](https://git-scm.com/docs/git-revert). The ruleset of the repository also refuses a force push to them, as explained in [README 3.6](../../../README.md#36-cicd).

### 6.3 Stacked pull requests

A change above the limit of [4.7](#47-small-pull-requests) often splits into parts that build on each other, such as a first version of the frontend, whose screens need its components, which need its styles. A stack of pull requests delivers these parts in order, with one (1) review for each.

Each part has its own short branch, with a name that says the part. The author creates the branch of the lowest part from `dev`, and the branch of each other part from the branch of the part below it, as in:

1. `feat/frontend-setup`, created from `dev`;
2. `feat/frontend-components`, created from `feat/frontend-setup`;
3. `feat/frontend-screens`, created from `feat/frontend-components`.

A part builds on another when it needs files of that part. Two (2) parts that build on the same part, but not on each other, both start from its branch, side by side, such as the first version of the frontend and a revision of its design skill, which both need the API contract below them and none of each other's files. The person who decides can then merge them in any order.

The pull request of each part takes the branch below it as its base, the branch it asks to be merged into. GitHub then shows in it only the commits of that part, and the reviewer reads the stack from the bottom, one (1) part per sitting.

The person who decides merges the stack from the bottom, one (1) pull request at a time, always into `dev`:

1. that person merges the lowest pull request into `dev`, and the repository deletes its branch, as set in [6.6](#66-merge);
2. GitHub [retargets↗](https://github.blog/changelog/2020-05-19-pull-request-retargeting) each pull request whose base was that branch, so that its base becomes `dev`;
3. that person merges each of those pull requests in turn, under the same rules as any pull request to `dev`.

Each part must therefore build and pass its tests on its own, as every commit must under [4.1](#41-one-logical-change-per-commit). Nobody merges a pull request of a stack into the branch below it, because the part below would then carry both parts into `dev`, under a review that saw only one (1).

The stack relies on the merge commit of [6.6](#66-merge), which keeps the commits of each part unchanged. When a part reaches `dev`, the commits of the parts below it are already there, so its pull request still shows only its own. A squash would replace those commits with one (1) new commit, and the next pull request would show the part below it again.

When the author rewrites a part, as set in [6.2](#62-rewriting-a-short-branch), the parts above it still start from its old commits. The author checks out the top branch of the stack, makes sure that no other worktree has a branch of the stack checked out, and runs [`git rebase -i --update-refs dev`↗](https://git-scm.com/docs/git-rebase), which moves every branch of the stack along with the commits it rewrites. The author then pushes each branch with `--force-with-lease`.

A stack costs least when the author plans it before the work starts, with each part one (1) subject that builds on its own. Splitting a finished branch afterwards costs little only when each part ends at a commit that already exists, as when a revision of the README is split from the API contract that comes after it. A split anywhere else means building intermediate states that never existed and testing each of them.

### 6.4 Title

The title follows the format of a commit header, in Conventional Commits, as explained in [5](#5-conventional-commits), such as `docs: revise the README and the architecture diagrams`.

### 6.5 Description

The description is simple Markdown: short paragraphs and bulleted or numbered lists, with no headings, tables or diagrams. It speaks in the first person of its author and opens with what the author changed, as in "I revised the README in one (1) commit per subject". It summarizes what changes and why, in one (1) short item per subject, so that the reviewer knows the whole change before opening the diff. Each item names a thing as the reviewer sees it, such as a file, a commit type or a pull request, and not by a name that only the changed document uses, such as "the table of types", and shows an abstract rule on a case, such as the pull request in which the rule applied. It also says how the change was checked, and anything the reviewer must know before merging, such as a pull request outside its stack that must be merged first. It does not list every commit or file, and it does not tell the reviewer how to read the change, because the commits already follow the order of [4.4](#44-order-of-the-commits) and each one says what it did.

Two (2) kinds of pull request start with one (1) more line:

1. a pull request of a [stack](#63-stacked-pull-requests) says which part it is and links the pull request below it, as in "Part 2 of 3, after #12.". Two (2) parts side by side, as set in [6.3](#63-stacked-pull-requests), take the same number;
2. a pull request above the limit of [4.7](#47-small-pull-requests) declares the exception and its reason, as in "Exception to the limit of 1,000 lines: the first version of the frontend, which nobody planned as a stack.", and names the files that the reviewer may skip, such as generated ones.

The author revises the text of the description with the `rewriter` skill and then with the `stop-slop` skill, keeping every fact. Both passes are required: when either skill is missing, the AI neither opens the pull request nor changes its description, and tells the person behind it which skill is missing.

### 6.6 Merge

A pull request is merged with a merge commit, so that its commits stay in the history and a [stack](#63-stacked-pull-requests) keeps working. The repository allows no squash and no rebase merge, as explained in [README 3.6](../../../README.md#36-cicd). The merge commit keeps the default message of GitHub, and changelogs read the title of the pull request, which follows Conventional Commits. The repository deletes the source branch of a pull request after the merge, and its ruleset keeps `dev` and `main` from being deleted.
