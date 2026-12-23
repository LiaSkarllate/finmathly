---
name: finmathly-committer
description: Use whenever dividing work into branches and pull requests, creating, renaming, rewriting or deleting a branch, creating a git commit, or opening, editing, closing, reopening or merging a pull request, in the finmathly repository, to decide which changes are separate pull requests and when one starts from the branch of another, how to name a branch and when to rewrite it, to split or group the changes into commits, to write each message in the Conventional Commits format with finmathly's types, scopes and wording rules, to split a change above the limit into a stack of pull requests, and to write the title and description of each pull request.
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
  - [4.8 Independent changes](#48-independent-changes)
  - [4.9 How to divide the work in practice](#49-how-to-divide-the-work-in-practice)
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

AI tends to commit as it programs: it finishes a request and records everything in one (1) commit, with a message that repeats the diff. It also keeps adding to one (1) branch until the branch holds a whole feature, and the pull request of that branch grows past what a person can review. When it does divide the work, it piles each branch on the one before, so that changes with nothing in common wait on each other. Each commit, each pull request and each pile like these makes the history harder to read and to check. This skill counters the three (3) tendencies with an adaptation of the five (5) steps that the [README](../../../README.md#1-approach-strategic-programming-with-ai) uses for good design:

1. the [quality attribute](#2-quality-requirements) that is wanted;
2. the [symptom](#3-symptoms-and-causes) that shows the attribute is missing;
3. the [cause](#3-symptoms-and-causes) that produces the symptom;
4. the [principle](#4-principles) that removes the cause;
5. the [convention](#5-conventional-commits) that offers a proven way to apply the principle, such as Conventional Commits for the messages and a [stack of pull requests](#63-stacked-pull-requests) for a change too large for one (1) review.

The person behind the AI stays in control. The AI commits on its working branch as the work goes, as set in [4.9](#49-how-to-divide-the-work-in-practice), and pushes nothing from it. It divides the work, pushes a branch, opens, closes, reopens or merges a pull request, and renames or deletes a branch only when that person asks. One (1) push needs no new request: after the AI rewrites a short branch whose pull request is open, as set in [6.2](#62-rewriting-a-short-branch), it pushes that branch with `--force-with-lease`. It works under the git identity configured by the environment, which is never changed.

Everything in the repository is written in English: code, comments, commit messages, pull requests and documentation, even when the user talks in another language.

## 2. Quality requirements

A good history has five (5) attributes. The first three (3) belong to its commits, and the last two (2) to the pull requests that bring them in:

1. traceability, which means that a reader can find when, what and why something changed;
2. reversibility, which means that one (1) change can be undone with [`git revert`↗](https://git-scm.com/docs/git-revert) without undoing anything else;
3. integrity, which means that every commit leaves the project working, so that anyone can check out any commit, and [`git bisect`↗](https://git-scm.com/docs/git-bisect) can search the history for the commit that introduced a bug;
4. reviewability, which means that the reviewer of a pull request can read all of it in one (1) sitting, and so approves only what the reviewer has read;
5. independence, which means that the person who decides can merge or refuse one (1) change without deciding another that it does not need.

## 3. Symptoms and causes

The absence of these attributes shows through five (5) symptoms: (i) a reader needs the diff to learn what a commit did; (ii) reverting a commit also removes something that should stay; (iii) a commit in the middle of the history does not build or fails its tests; (iv) a reviewer approves a pull request without reading all of it, or needs several sittings to read it; and (v) a pull request cannot be merged, or refused, without another whose change it does not need.

The symptoms have four (4) causes: (i) mixed commits, which join changes with different intents; (ii) empty messages, which repeat the diff and leave out the reason; (iii) large pull requests, which bring many subjects, or a whole first version, into one (1) review; and (iv) piled changes, which start the branch of one (1) change from the branch of another that it does not need.

## 4. Principles

Each principle below removes one (1) or more of the causes of [3](#3-symptoms-and-causes). Those of [4.1](#41-one-logical-change-per-commit) to [4.5](#45-how-to-split-in-practice) remove mixed commits, [4.6](#46-each-part-of-a-message-has-one-job) removes empty messages, [4.7](#47-small-pull-requests) removes large pull requests, and [4.8](#48-independent-changes) and [4.9](#49-how-to-divide-the-work-in-practice) remove piled changes.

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
2. in a change to the layout of a snapshot, which both services share, the side that must accept the new layout goes first, and every change stays backward compatible, so that each commit can be deployed on its own;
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

finmathly sets its limit at 1,000 lines, added and removed. The count leaves out what nobody reviews line by line: generated files, lockfiles, images, files deleted whole and data files copied from a source, such as a list of holidays. It is the only limit, but a line of prose, such as a paragraph of the README, takes longer to review than a line of code, so the author keeps a change of prose further below it.

A change is the subject of a pull request, as defined in [4.8](#48-independent-changes). A change within the limit is one (1) pull request, with one (1) commit for each logical change of [4.1](#41-one-logical-change-per-commit), and the author never splits it into parts. The author splits a change above the limit into a stack of pull requests, as explained in [6.3](#63-stacked-pull-requests).

### 4.8 Independent changes

This principle removes the cause of piled changes. A change is what one (1) pull request would carry if size did not matter: one (1) subject that the person who decides accepts or refuses as a whole, such as a feature, a fix, a first version of a service or a revision of a document. Two (2) tests tell one (1) change from two (2), and both must pass:

1. one (1) sentence: the title of its pull request, as set in [6.4](#64-title), describes it without "and" joining two (2) unrelated things;
2. refused alone: the person who decides could refuse it and still merge the rest of the work.

Each change has its own short branch and its own pull request, or one (1) of each for every part when it is above the limit of [4.7](#47-small-pull-requests). A change needs another when it edits lines that the other wrote or uses code that the other adds. The branch of a change starts from `dev`, so that the person who decides can merge or refuse it on its own. When the change needs another whose pull request is not yet merged, it starts from the branch of that change, in a [stack](#63-stacked-pull-requests). The only other case is the stack of [4.9](#49-how-to-divide-the-work-in-practice), in which a third change needs two (2) that do not need each other.

### 4.9 How to divide the work in practice

The work follows these steps, before the author creates any short branch:

1. list the changes of the work, with the two (2) tests of [4.8](#48-independent-changes);
2. measure each change, as set in [4.7](#47-small-pull-requests). A change within the limit takes one (1) branch and one (1) pull request, and a change above it is split into parts, as set in [6.3](#63-stacked-pull-requests);
3. find, for each change, the changes that it needs and that are not yet merged;
4. start from `dev` each change that needs none of them, and each other change from the branch of the change that it needs. The first line of each description then gives the order of the merges, as set in [6.5](#65-description).

A branch has one (1) base. A change that needs two (2) others therefore sits on top of a stack that holds both, one (1) on top of the other, even though the two (2) do not need each other.

An AI does not divide the work while it makes it, because the person behind it may change a decision during the session, and a division made before that would be made again. It works on one (1) working branch, created from `dev` and kept on the machine, without a pull request. It commits there one (1) logical change at a time, as set in [4.1](#41-one-logical-change-per-commit), so that the division later moves whole commits.

When that person asks for the division, the AI divides the finished work by the same steps. It first folds each correction into the commit that it corrects and reorders the commits so that those of each change come together and no change sits on one that it does not need, and it builds and tests each state that the new order creates. It then creates the short branches at those commits and deletes the working branch. When the cost of a new order is out of proportion, as for a change of many commits that would each need a new build, the change stays where it is, on top of one that it does not need.

When the division changes after pull requests are open, the author keeps each pull request whose branch still holds one (1) change or one (1) part, and corrects its base, its title and its description. The author closes a pull request whose commits another now carries, with a comment that links that pull request, and deletes its branch.

## 5. Conventional Commits

[Conventional Commits 1.0.0↗](https://www.conventionalcommits.org/en/v1.0.0/) is a specification for commit messages. People and tools can both read its fixed format, which maps to [Semantic Versioning↗](https://semver.org/). Every message of finmathly follows it, where square brackets mark optional parts:

```
<type>[(<scope>)][!]: <description>

[<body>]

[<footer>]
```

The header is required and is a single line of at most 72 characters. The body and the footer are optional, each separated by one (1) blank line.

### 5.1 Type

The type states the main intent of the change, which is why it was made:

| Type | Use for |
| --- | --- |
| `feat` | A new behavior visible to users or clients of the API |
| `fix` | A bug fix |
| `refactor` | A change of structure that keeps behavior, such as a rename, an extraction or moved code |
| `test` | Adding or correcting tests only |
| `docs` | Documentation only: the README, comments, the diagrams in `docs/`, the contract of the API in `docs/api/openapi.yaml` when no code changes with it, and the project instructions in `.claude/CLAUDE.md` |
| `perf` | A performance improvement, measured before and after |
| `build` | Build system and dependencies (Maven, Yarn), and the Dockerfile of each image |
| `ci` | The workflows of the CI/CD of [README 3.7](../../../README.md#37-cicd) |
| `chore` | Maintenance that fits no other type, such as tooling, repository settings, the manifests of Kubernetes in `k8s/` and the skills in `.claude/skills/` |
| `revert` | Reverting a previous commit |
| `style` | Formatting only, with no change in meaning |

A refactoring that also fixes a bug is a `fix`, with the refactoring explained in the body. The specification defines only `feat` and `fix`; the other types follow [`@commitlint/config-conventional`↗](https://github.com/conventional-changelog/commitlint/tree/master/%40commitlint/config-conventional).

### 5.2 Scope

The scope names the part of finmathly that changed, which is where the change was made: a folder of the repository or a part that is deployed on its own. The type and the scope are chosen apart: `fix(frontend)` is a bug fix in the frontend, and `docs(backend)` is a change to comments of the backend.

The scopes are:

| Scope | Part |
| --- | --- |
| `backend` | The backend code: the registry service (write side) and the calculation service (read side) |
| `frontend` | The React frontend |
| `database` | The database migrations of the registry service, in a change made only of them, with no change to the code that uses them |
| `infra` | The manifests of Kubernetes in `k8s/`, which describe what each environment runs |
| `skills` | The skills in `.claude/skills/` |

The scope is omitted when the change spans the whole project or belongs to none of these parts, as in `docs: ...` for `README.md`, for the contract of the API in `docs/api/openapi.yaml` or for the project instructions in `.claude/CLAUDE.md`, and in `ci: ...` for a workflow. When a change to the code brings what keeps it working in another part, the commit takes the scope of the code. Three (3) cases are: (i) the contract of the API, with the code that implements it; (ii) a database migration, with the entity that needs it, as in [4.3](#43-when-to-keep-together); and (iii) a manifest, with the setting that a service starts to read. A change to the layout of a snapshot is always a change to the code of the backend, so it takes `backend`, and its description names the snapshot. A commit uses one (1) scope, because a change that needs two (2) is probably two (2) commits.

### 5.3 Description

The description says what changed, in the language of the domain, with the names of the [README](../../../README.md#28-glossary), such as `par unit price` or `day count convention`. It follows three (3) rules:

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

In finmathly, the version number does not come from commit types: builds count the merges into `dev` that change the code, and the major version goes up only when the OpenAPI comparison of [README 3.7.3](../../../README.md#373-version-numbers-of-builds-and-releases) finds a breaking change. `!` and `BREAKING CHANGE` document that change for readers; they do not set the number.

The snapshots must stay backward compatible, as explained in [README 4.3.3](../../../README.md#433-changes-to-the-layout-of-a-snapshot), so a change to them is not breaking, and `BREAKING CHANGE` is never a way around that rule.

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

A short branch holds one (1) change, or one (1) part of a change in a [stack](#63-stacked-pull-requests), and its pull request summarizes its commits for the person who decides whether to merge it.

### 6.1 Branches

finmathly follows a simplified [Git Flow↗](https://nvie.com/posts/a-successful-git-branching-model/), as explained in [README 3.7.1](../../../README.md#371-branches-pull-requests-and-rulesets), with four (4) kinds of branch:

1. `dev`, the branch of development, which receives every change through a pull request. A merge into `dev` that changes the code becomes a build, which runs in staging;
2. `main`, the branch of releases, which receives only `dev`. A merge into `main` that brings new builds becomes a release, which runs in production;
3. a short branch, which the author creates from `dev` for one (1) change, or from another short branch in a [stack](#63-stacked-pull-requests). It reaches `dev` through a pull request and is deleted after the merge, as set in [6.6](#66-merge);
4. a working branch, on which an AI makes the work of a session before the work is divided, as set in [4.9](#49-how-to-divide-the-work-in-practice). The AI creates it from `dev`, names it `work/` followed by the subject, as in `work/kubernetes-environments`, keeps it on the machine and never opens a pull request from it.

`dev` and `main` are protected branches: nobody commits on them directly, and GitHub lets a person merge a pull request into them only after the continuous integration passes.

The name of a short branch starts with the type of its change and says what is specific to finmathly, as in `feat/par-unit-price` or `chore/refine-finmathly-skills`. A later branch on the same subject as a merged one takes the same name with a number, as in `docs/readme-revision-2`. A change made only of documentation or skills, about a subject apart from any code change, goes in its own branch and pull request. Documentation that describes a code change travels with that change, as in [4.3](#43-when-to-keep-together).

A branch with an open pull request keeps its name, because GitHub [closes the pull request↗](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-branches-in-your-repository/renaming-a-branch) of a branch that is renamed. When a name no longer says what its branch holds, the author creates a branch with the new name at the same commit, opens its pull request, and closes the old one with a comment that links the new one.

### 6.2 Rewriting a short branch

Until its pull request is merged, a short branch belongs to its author, who may rewrite its history so that every commit follows this skill: the author folds a correction into the commit it corrects, reorders commits or splits one (1) in two (2), as set in [4](#4-principles). How the author rewrites it depends on where the branch is:

1. a branch that exists only on the author's machine is rewritten there, and nothing else changes;
2. a branch already on GitHub is rewritten on the machine and then pushed with [`git push --force-with-lease`↗](https://git-scm.com/docs/git-push), which replaces the history on GitHub only if nobody pushed to the branch since the author last fetched it. Anyone else with a copy of the branch then holds the old history, so the author tells them before rewriting.

Nobody rewrites `dev` or `main`, for three (3) reasons: every short branch starts from `dev`, directly or through a stack; `main` receives only `dev`; and the git tags of the builds and the releases mark their commits, as explained in [README 3.7.5](../../../README.md#375-git-tags-image-tags-and-digests). A correction reaches them as a new commit, through a short branch and a pull request like any change, and a merged change is undone with [`git revert`↗](https://git-scm.com/docs/git-revert). The ruleset of the repository also refuses a force push to them, as explained in [README 3.7.1](../../../README.md#371-branches-pull-requests-and-rulesets).

### 6.3 Stacked pull requests

A stack of pull requests is a line of pull requests in which each one depends on the one below it. The branch of each is created from the branch below, and the person who decides merges them from the bottom. The dependence has two (2) origins: (i) the pull requests are the parts of one (1) change above the limit of [4.7](#47-small-pull-requests), which build on each other, such as a first version of the frontend, whose screens need its components, which need its styles; or (ii) they are different changes, and one needs another that is not yet merged, as set in [4.8](#48-independent-changes). In both, each pull request has one (1) review. The parts of a change make sense together, because they are pieces of the pull request that the change would be if size did not matter. A change within the limit is never split into parts.

Each part has its own short branch, with a name that says the part. The author creates the branch of the lowest part from `dev`, and the branch of each other part from the branch of the part below it, as in:

1. `feat/frontend-setup`, created from `dev`;
2. `feat/frontend-components`, created from `feat/frontend-setup`;
3. `feat/frontend-screens`, created from `feat/frontend-components`.

A change that needs another starts from the branch of that change in the same way, or from the branch of its top part when that change is split into parts. What this section says of a part holds for such a change too.

A part builds on another when it needs files of that part. Two (2) parts that build on the same part, but not on each other, both start from its branch, side by side, such as the screens of the modalities and the screens of the indexes in a first version of the frontend, which both need its components below them and none of each other's files. The person who decides can then merge them in any order.

The pull request of each part takes the branch below it as its base, the branch it asks to be merged into. GitHub then shows in it only the commits of that part, and the reviewer reads the stack from the bottom, one (1) part per sitting.

The person who decides merges the stack from the bottom, one (1) pull request at a time, always into `dev`:

1. that person merges the lowest pull request into `dev`, and the repository deletes its branch, as set in [6.6](#66-merge);
2. GitHub [retargets↗](https://github.blog/changelog/2020-05-19-pull-request-retargeting) each pull request whose base was that branch, so that its base becomes `dev`;
3. that person merges each of those pull requests in turn, under the same rules as any pull request to `dev`.

Each part must therefore build and pass its tests on its own, as every commit must under [4.1](#41-one-logical-change-per-commit). Nobody merges a pull request of a stack into the branch below it, because the part below would then carry both parts into `dev`, under a review that saw only one (1).

The stack relies on the merge commit of [6.6](#66-merge), which keeps the commits of each part unchanged. When a part reaches `dev`, the commits of the parts below it are already there, so its pull request still shows only its own. A squash would replace those commits with one (1) new commit, and the next pull request would show the part below it again.

When the author rewrites a part, as set in [6.2](#62-rewriting-a-short-branch), the parts above it still start from its old commits. The author checks out the top branch of the stack, makes sure that no other worktree has a branch of the stack checked out, and runs [`git rebase -i --update-refs dev`↗](https://git-scm.com/docs/git-rebase), which moves every branch on that line of commits along with the commits it rewrites. A part side by side with another sits on a line of its own, and the author moves it with `git rebase --onto`, from the old commit of the part below it to the new one. The author then pushes each branch with `--force-with-lease`.

A stack costs least when the author plans it before the work starts, with each part one (1) subject that builds on its own. Splitting a finished branch afterwards costs little only when each part ends at a commit that already exists, as when the commits of the components of a frontend all come before the commits of its screens. A split anywhere else means building intermediate states that never existed and testing each of them.

### 6.4 Title

The title follows the format of a commit header, in Conventional Commits, as explained in [5](#5-conventional-commits), such as `docs: revise the README and the architecture diagrams`.

### 6.5 Description

The description is simple Markdown: short paragraphs and bulleted or numbered lists, with no headings, tables or diagrams. Each item of a list ends with a semicolon, and the last one with a period. It speaks in the first person of its author and opens with what the author changed, as in "I revised the README in one (1) commit per subject". It summarizes what changes and why, in one (1) short item per subject, so that the reviewer knows the whole change before opening the diff. Each item names a thing as the reviewer sees it, such as a file, a commit type or a pull request, and not by a name that only the changed document uses, such as "the table of types", and shows an abstract rule on a case, such as the pull request in which the rule applied. It also says how the change was checked, and anything the reviewer must know before merging, such as the pull request of the other service that must be merged first, in a change to the layout of a snapshot, as in [4.4](#44-order-of-the-commits). It does not list every commit or file, and it does not tell the reviewer how to read the change, because the commits already follow the order of [4.4](#44-order-of-the-commits) and each one says what it did.

Two (2) kinds of pull request start with one (1) more line, and a pull request of both kinds takes both, the line of the stack first:

1. a pull request of a [stack](#63-stacked-pull-requests) links the pull request below it, which must be merged first. A change on top of another says "After #12.". A part of a change split by the limit also says which part it is, as in "Part 2 of 3, after #12.". Its lowest part says "Part 1 of 3." when it starts from `dev`, and "Part 1 of 3, after #9." when it starts from another change. Two (2) parts side by side, as set in [6.3](#63-stacked-pull-requests), take the same number;
2. a pull request that GitHub shows above the limit only for lines that the limit does not count says so and names their files, as in "Within the limit of 1,000 lines without `national-holidays.txt`, a data file copied from its source.".

The author revises the text of the description with the `rewriter` skill and then with the `stop-slop` skill, keeping every fact. Both passes are required: when either skill is missing, the AI neither opens the pull request nor changes its description, and tells the person behind it which skill is missing.

### 6.6 Merge

A pull request is merged with a merge commit, so that its commits stay in the history and a [stack](#63-stacked-pull-requests) keeps working. The repository allows no squash and no rebase merge, as explained in [README 3.7.1](../../../README.md#371-branches-pull-requests-and-rulesets). The merge commit keeps the default message of GitHub, and changelogs read the title of the pull request, which follows Conventional Commits. The repository deletes the source branch of a pull request after the merge, and its ruleset keeps `dev` and `main` from being deleted.
