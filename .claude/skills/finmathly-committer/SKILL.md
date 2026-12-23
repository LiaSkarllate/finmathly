---
name: finmathly-committer
description: Use in the finmathly repository before creating a git commit, before creating, renaming, rewriting or deleting a branch, before dividing work into branches and pull requests, and before opening, editing, closing, reopening or merging a pull request. It decides what goes in each commit and in each pull request, how to write each message, title and description, which branch each change starts from, when changes form a stack and when one waits for others, and what the AI may do without being asked.
---

# Commits and pull requests in finmathly

The history of a repository is documentation: it tells when, what and why something changed. This skill sets how finmathly writes that history, from its commits to its branches and pull requests. It can be read from start to end, and each section can also be read on its own.

- [1. Approach: the history as documentation](#1-approach-the-history-as-documentation)
- [2. Quality requirements and what harms them](#2-quality-requirements-and-what-harms-them)
- [3. What the AI may do on its own](#3-what-the-ai-may-do-on-its-own)
- [4. Commits](#4-commits)
  - [4.1 One logical change per commit](#41-one-logical-change-per-commit)
  - [4.2 When to split](#42-when-to-split)
  - [4.3 When to keep together](#43-when-to-keep-together)
  - [4.4 Order of the commits](#44-order-of-the-commits)
  - [4.5 How to commit](#45-how-to-commit)
- [5. Commit messages](#5-commit-messages)
  - [5.1 Type](#51-type)
  - [5.2 Scope](#52-scope)
  - [5.3 Description](#53-description)
  - [5.4 Body](#54-body)
  - [5.5 Footer](#55-footer)
  - [5.6 Examples](#56-examples)
- [6. Branches](#6-branches)
  - [6.1 The four (4) kinds of branch](#61-the-four-4-kinds-of-branch)
  - [6.2 Names](#62-names)
  - [6.3 Rewriting a short branch](#63-rewriting-a-short-branch)
- [7. Division of the work into pull requests](#7-division-of-the-work-into-pull-requests)
  - [7.1 One change per pull request](#71-one-change-per-pull-request)
  - [7.2 Size of a pull request](#72-size-of-a-pull-request)
  - [7.3 Where each branch starts](#73-where-each-branch-starts)
  - [7.4 Stacks](#74-stacks)
  - [7.5 How to divide a working branch](#75-how-to-divide-a-working-branch)
  - [7.6 When the division changes](#76-when-the-division-changes)
- [8. Pull requests](#8-pull-requests)
  - [8.1 Title](#81-title)
  - [8.2 Description](#82-description)
  - [8.3 Merge](#83-merge)
  - [8.4 Releases](#84-releases)

## 1. Approach: the history as documentation

Code shows what the system does now. Only the history shows how it got there and why. A person who finds a strange line asks who changed it, when and for what reason, and a good history answers without anyone having to read the whole diff. It also lets a single change be reverted on its own.

AI tends to harm that history in three (3) ways. It finishes a request and records everything in one (1) commit, with a message that repeats the diff. It keeps adding to one (1) branch until its pull request grows past what a person can review. And when it does divide the work, it piles each branch on the one before, so that changes with nothing in common wait on each other.

This skill counters them with an adaptation of the five (5) steps that the [README](../../../README.md#1-approach-strategic-programming-with-ai) uses for good design:

1. the quality attribute that is wanted, in [2](#2-quality-requirements-and-what-harms-them);
2. the symptom that shows the attribute is missing, in the same section;
3. the cause that produces the symptom, in the same section;
4. the principle that removes the cause, in the sections that the table of the same section names;
5. the convention that offers a proven way to apply the principle, such as [Conventional Commits](#5-commit-messages) for the messages and a [stack](#74-stacks) for a change too large for one (1) review.

## 2. Quality requirements and what harms them

A good history has five (5) attributes. The first three (3) belong to its commits, and the last two (2) to its pull requests:

1. traceability, which means that a reader can find when, what and why something changed;
2. reversibility, which means that one (1) change can be undone with [`git revert`↗](https://git-scm.com/docs/git-revert) without undoing anything else;
3. integrity, which means that every commit leaves the project working, so that [`git bisect`↗](https://git-scm.com/docs/git-bisect) can search the history for the commit that introduced a bug;
4. reviewability, which means that the reviewer of a pull request can read all of it in one (1) sitting;
5. independence, which means that the user can merge or refuse one (1) change without deciding another that it does not need.

Each symptom below shows that one (1) of these attributes is missing, in the same order. After it come its cause and the section that removes the cause:

| Symptom | Cause | Removed by |
| --- | --- | --- |
| A reader needs the diff to learn what a commit did | Empty messages, which repeat the diff and leave out the reason | [5](#5-commit-messages) |
| Reverting a commit also removes something that should stay | Mixed commits, which join changes with different intents | [4.1](#41-one-logical-change-per-commit) and [4.2](#42-when-to-split) |
| A commit in the middle of the history does not build or fails its tests | Broken commits, which separate a change from what it needs to work | [4.3](#43-when-to-keep-together) |
| A reviewer approves without reading everything | Large pull requests, which bring too much into one (1) review | [7.2](#72-size-of-a-pull-request) |
| A pull request waits for another whose change it does not need | Piled changes, which start one (1) branch from another without need | [7.3](#73-where-each-branch-starts) |

## 3. What the AI may do on its own

The user stays in control. This section sets what the AI does without being asked, what it does only when asked, and what it never does. In this skill, the user is the person behind the AI, who asks for the work, reviews each pull request and decides whether to merge it.

Without being asked, the AI:

1. creates a [working branch](#61-the-four-4-kinds-of-branch) and commits its work there;
2. rewrites the commits of a branch that exists only on the machine, as set in [6.3](#63-rewriting-a-short-branch).

Only when the user asks, the AI:

1. divides the work and creates its short branches;
2. pushes a branch;
3. opens, edits, closes, reopens or merges a pull request;
4. renames or deletes a branch.

A request covers the steps that it cannot do without. To open the pull requests of a finished work, the AI divides it, creates and pushes the short branches, and deletes the working branch, as set in [7.5](#75-how-to-divide-a-working-branch). To correct a change whose pull request is open, it rewrites the short branch and pushes it again. A request never covers a merge that it does not name.

The AI never:

1. commits on `dev` or `main`, or rewrites them;
2. pushes a working branch;
3. commits a secret, a credential, an `.env` file or generated build output;
4. changes the git identity that the environment configures.

Everything in the repository is written in English: code, comments, commit messages, pull requests and documentation, even when the user talks in another language.

## 4. Commits

A commit is the smallest unit of the history. This section sets what goes in each one, in which order the commits come, and how to make them.

### 4.1 One logical change per commit

A commit is one (1) logical change: the smallest change that makes sense on its own. Three (3) tests decide whether it has the right size, and all of them must pass:

1. one (1) sentence: the header describes it without "and" joining two (2) unrelated things;
2. reverts alone: reverting it undoes exactly one (1) thing and breaks nothing that should stay;
3. works alone: after it, the project builds and every test passes.

When the commit fails one (1) of the first two (2) tests, split it. When splitting it would fail the third, keep it together. The third test therefore wins over the others.

### 4.2 When to split

Split the changes when:

1. they have different intents. A refactoring and a new feature are two (2) commits, even in the same file, and a bug fix noticed along the way gets its own `fix` commit;
2. they touch different services. The registry service and the calculation service are deployed separately, so a change to each is its own commit, and its header names the service, since both share the scope `backend`;
3. formatting is mixed with logic. Reformatting, reordering imports and whitespace changes go in a `style` commit;
4. a file is moved or renamed and its content also changes. The first commit moves it and updates every reference to its old name, so that the project still works, and the next one edits it. Git can then follow its history;
5. dependencies are upgraded. A version bump goes in its own `build` commit, apart from the code that uses the new version, unless the build needs that code to pass;
6. documentation describes something else. A change to the README about another subject is its own `docs` commit.

### 4.3 When to keep together

Keep the changes together when they are:

1. code and its tests. A `test` commit is only for tests added to, or corrected in, code that already exists;
2. a change and everything that keeps the project working, such as a renamed method and its callers, or a JPA entity and the database migration that it needs;
3. a change and the documentation of that same change, such as the section of the README or the comment that describes a behavior, or the source of a diagram in `docs/` and its generated image;
4. a change and its own corrections, until its pull request is merged. A correction is folded into the commit that it corrects, as set in [6.3](#63-rewriting-a-short-branch), and never becomes a "fix typo" commit.

### 4.4 Order of the commits

A commit comes after those that it needs. Two (2) cases have a rule of their own:

1. a refactoring comes before the feature that needs it, so that the commit of the feature only adds behavior;
2. in a change to the layout of a [snapshot](../../../README.md#432-snapshots), which both services share, the service that reads the new layout changes first. Every step stays backward compatible, as explained in [README 4.3.3](../../../README.md#433-changes-to-the-layout-of-a-snapshot).

### 4.5 How to commit

1. Read `git status` and `git diff`, and list the logical changes.
2. Stage one (1) logical change, by file or by hunk. If two (2) changes share a hunk and cannot be told apart, they are probably one (1).
3. Read `git diff --staged`, because the message must describe exactly what is staged.
4. Build and test what the change can break. A change made only of prose needs no build, but its links must resolve.
5. Write the message, as set in [5](#5-commit-messages), and commit. Repeat from step 2 for the next change.

The images of the diagrams in `docs/` are the only generated files that are committed, together with their sources.

## 5. Commit messages

[Conventional Commits 1.0.0↗](https://www.conventionalcommits.org/en/v1.0.0/) is a specification for commit messages, in a fixed format that people and tools can read. Every commit of finmathly follows it, except the merge commits of GitHub. Square brackets mark the optional parts:

```
<type>[(<scope>)][!]: <description>

[<body>]

[<footer>]
```

Each part has one (1) job: the header says what changed, the body says why, and the footer carries breaking changes and references. The header is a single line of at most 72 characters. One (1) blank line separates the body and the footer from what comes before.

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

A refactoring that also fixes a bug, when the two (2) cannot be separated, is a `fix`, with the refactoring explained in the body. The specification defines only `feat` and `fix`, and the other types follow [`@commitlint/config-conventional`↗](https://github.com/conventional-changelog/commitlint/tree/master/%40commitlint/config-conventional).

### 5.2 Scope

The scope names the part of finmathly that changed, which is where the change was made. The type and the scope are chosen apart: `fix(frontend)` is a bug fix in the frontend, and `docs(backend)` is a change to comments of the backend.

| Scope | Part |
| --- | --- |
| `backend` | The backend code: the registry service (write side) and the calculation service (read side) |
| `frontend` | The React frontend |
| `database` | The database migrations of the registry service, in a change made only of them, with no change to the code that uses them |
| `infra` | The manifests of Kubernetes in `k8s/`, which describe what each environment runs |
| `skills` | The skills in `.claude/skills/` |

The scope is omitted when the change spans the whole project or belongs to none of these parts. Examples are `docs: ...` for `README.md`, `docs/api/openapi.yaml` or `.claude/CLAUDE.md`, and `ci: ...` for a workflow.

A commit has one (1) scope. When a change to the code brings what keeps it working in another part, the commit takes the scope of the code. Three (3) cases are:

1. the contract of the API, with the code that implements it;
2. a database migration, with the entity that needs it;
3. a manifest, with the setting that a service starts to read.

### 5.3 Description

The description says what changed, in the language of the domain, with the names of the [glossary](../../../README.md#28-glossary), such as `par unit price`. It follows three (3) rules:

1. it uses the imperative mood, as if completing "If applied, this commit will...": `add` and `fix`, and not `added` or `adds`;
2. it starts with a lowercase letter;
3. it has no final period.

### 5.4 Body

The body explains why: the cause of a bug, the decision or constraint behind the change, the trade-off, and what was left out on purpose. It never explains how, because the diff shows that.

A commit has a body when it is a `fix` whose cause is not obvious from the header, when it changes behavior for a reason that the header does not give, or when a decision would otherwise be lost. It has none when the header is enough, as in a rename, a formatting change, a typo, a version bump or tests that only add coverage.

The body is a few lines of plain prose, wrapped at 72 characters. It does not repeat the header or list files, and it names the design principle that drove the change, when there is one. Its text is revised with the `rewriter` skill and then with the `stop-slop` skill, when they are available, keeping every fact.

### 5.5 Footer

The footer holds three (3) kinds of line:

1. `BREAKING CHANGE: <what breaks and how to migrate>`, always in capitals, when the change breaks the public API of a service. The header then has `!` before its colon;
2. `Refs: #<issue>`, when an issue exists;
3. attribution trailers, such as `Co-Authored-By:`, which go last and only if the environment requires them. The project settings turn them off.

These marks document a breaking change for readers and do not set the version number. Builds count the merges into `dev` that change the code, and the major version goes up only when the comparison of the contract finds a breaking change, as explained in [README 3.7.3](../../../README.md#373-version-numbers-of-builds-and-releases). A change to the layout of a snapshot must stay backward compatible, so it never takes `BREAKING CHANGE`.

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

## 6. Branches

A branch keeps a change apart until the user accepts it. This section sets the kinds of branch, their names, and when the history of a branch may be rewritten.

### 6.1 The four (4) kinds of branch

finmathly follows a simplified [Git Flow↗](https://nvie.com/posts/a-successful-git-branching-model/), as explained in [README 3.7.1](../../../README.md#371-branches-pull-requests-and-rulesets):

1. `dev`, the branch of development, which receives every change through a pull request. A merge into it that changes the code becomes a build, which runs in staging;
2. `main`, the branch of releases, which receives only `dev`. A merge into it that brings new builds becomes a release, which runs in production;
3. a short branch, which holds one (1) [change](#71-one-change-per-pull-request), or one (1) part of a change in a [stack](#74-stacks). It has a pull request and is deleted after the merge;
4. a working branch, on which the AI makes the work of a session before the work is divided. It is created from `dev`, stays on the machine and never has a pull request.

The rulesets of GitHub protect `dev` and `main`: they change only through a pull request whose continuous integration passed, with a merge commit, and nobody can force push to them or delete them.

### 6.2 Names

The name of a short branch starts with the type of its change and says what is specific to finmathly, as in `feat/par-unit-price` or `chore/refine-finmathly-skills`. In a stack that divides one (1) change, each name also says the part, as in `feat/frontend-setup` and `feat/frontend-components`. A later branch on the subject of a merged one takes the same name with a number, as in `docs/readme-revision-2`.

The name of a working branch is `work/` followed by the subject, as in `work/kubernetes-environments`.

A branch with an open pull request keeps its name, because GitHub [closes the pull request↗](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-branches-in-your-repository/renaming-a-branch) of a branch that is renamed. When the name no longer says what the branch holds, the author creates a branch with the new name at the same commit, opens its pull request, and closes the old one with a comment that links the new one.

### 6.3 Rewriting a short branch

Until its pull request is merged, a short branch may be rewritten, so that a correction goes into the commit that it corrects. After the merge, its commits are part of `dev`, and a correction is a new change with its own branch.

How to rewrite it depends on where it is:

1. a branch that exists only on the machine is rewritten there;
2. a branch on GitHub is first fetched, then rewritten on the machine, and then pushed with [`git push --force-with-lease`↗](https://git-scm.com/docs/git-push), which refuses to replace commits that the author has not fetched. If someone else works on the branch, the author tells them before.

When the branch has others on top of it, they still start from its old commits. The author checks out the top branch of the stack and runs, with `dev` up to date, [`git rebase -i --update-refs dev`↗](https://git-scm.com/docs/git-rebase), which moves every branch of that line. No other worktree may have one (1) of them checked out. A part that sits [side by side](#74-stacks) with another is on a line of its own, and is moved with `git rebase --onto`. Each branch that moved is then checked and pushed again.

`dev` and `main` are never rewritten, because every short branch starts from `dev` and the git tags of the versions mark their commits, as explained in [README 3.7.5](../../../README.md#375-git-tags-image-tags-and-digests). A merged change is undone with `git revert`, in a new pull request.

## 7. Division of the work into pull requests

The AI makes the work of a session on one (1) working branch and divides it only at the end, because the user may change a decision along the way. This section sets what goes in each pull request, how large it may be, from which branch it starts, and the steps of the division.

### 7.1 One change per pull request

A change is what one (1) pull request would carry if size did not matter: one (1) subject that the user accepts or refuses as a whole, such as a feature, a fix or a revision of a document. It has one (1) or more commits, one (1) for each logical change of [4.1](#41-one-logical-change-per-commit). Two (2) tests tell a change, and both must pass:

1. one (1) sentence: the title of its pull request describes it without "and" joining two (2) unrelated things;
2. refused alone: the user could refuse it and still merge the rest of the work, except what needs it.

For example, a correction made in both services for the same reason is one (1) change with two (2) commits. A correction of the frontend and a correction of the README, about different subjects, are two (2) changes.

### 7.2 Size of a pull request

A pull request has at most 1,000 lines, added and removed, so that its reviewer can read all of it in one (1) sitting. The limit comes from the [Google guide to small changes↗](https://google.github.io/eng-practices/review/developer/small-cls.html), for which about 100 lines is usually a reasonable size and 1,000 lines is usually too large.

The count leaves out what nobody reviews line by line: generated files, lockfiles, images, files deleted whole, and data files copied from a source, such as a list of holidays. Prose has no exception. A line of the README takes longer to review than a line of code, so a change of prose stays further below the limit.

A change within the limit is one (1) pull request and is never divided into parts. A change above it is divided into parts, in a [stack](#74-stacks).

### 7.3 Where each branch starts

A change starts from `dev` whenever it can, so that the user can merge or refuse it without deciding another. It cannot when it needs a change that is not yet merged, that is, when it edits lines that the other wrote or uses what the other adds, such as a method or the new number of a section. Editing other lines of the same file is not a need. The test is to apply the change alone on `dev`: if it applies without conflict, the project builds, the tests pass and every citation resolves, it needs no other.

When two (2) changes edit the same lines, the one that makes sense without the other comes first, and the other needs it.

What a change needs decides where its branch starts, when its pull request opens, and the first line of its description:

| The change needs | Its branch starts from | Its pull request opens | First line |
| --- | --- | --- | --- |
| No other | `dev` | At once | None |
| One (1) other | The branch of the other | At once | `After #12.` |
| Several, each of which needs the one before | The branch of the last one | At once | `After #14.`, the last one |
| Several, in any other case | `dev`, once each of them is merged or refused | After that | None |

When the other change is divided into parts, its branch is that of its top part. A change that is itself above the limit follows the same table with its lowest part, and its other parts go on top, as set in [7.4](#74-stacks).

In the last case, the change waits on the working branch, without a short branch or a pull request. The others are never put in a line only to give it a base, because they would then wait on each other without need. For example, five (5) small fixes edit lines of the README, and a revision renumbers all its sections. Each fix starts from `dev`. The user merges them in any order, or refuses one (1), and the revision starts from the `dev` that results.

### 7.4 Stacks

A stack is a line of pull requests in which each one starts from the branch of the one below it. The base of each pull request, which is the branch that it asks to be merged into, is that branch, so GitHub shows in it only its own commits. A stack has two (2) uses:

1. to divide one (1) change above the limit into parts;
2. to place a change on top of another that it needs, as set in [7.3](#73-where-each-branch-starts).

A part is one (1) subject of the change, such as the setup, the components and the screens of a first version of the frontend. Each part builds and passes its tests with only the parts below it, and its first line gives its number:

1. the lowest part says `Part 1 of 3.` when it starts from `dev`, or `Part 1 of 3, after #9.` when it starts from another change;
2. each other part names the one below it, as in `Part 2 of 3, after #12.`.

Two (2) parts that need the same part, but not each other, may start side by side from its branch. They take the same number, and the user merges them in any order. When a later part needs both, they go one (1) on top of the other instead. This is not a pile of independent changes, because the user accepts the parts of a change as a whole.

A division costs least when each part ends at a commit that already exists. Any other division creates states of the project that never existed, and each of them must be built and tested.

### 7.5 How to divide a working branch

When the user asks for the division, the AI takes these steps:

1. commit everything, and keep a reference to the last commit of the working branch, so that nothing is lost;
2. list the changes, with the tests of [7.1](#71-one-change-per-pull-request), and measure each one, as set in [7.2](#72-size-of-a-pull-request);
3. find what each change needs, and where it starts, as set in [7.3](#73-where-each-branch-starts);
4. tell the user the plan: each pull request, where it starts, the order of the merges, and what waits. If the request already asks for the pull requests, go on without waiting for an answer. Stop and ask only when these rules do not settle a point, or when the division costs too much, as when each of many commits would need a new build;
5. fold each correction into the commit that it corrects, and reorder the commits so that those of each change come together;
6. create each short branch, and build and test each state that did not exist before;
7. check that the short branches, joined with the changes that wait, give exactly the files of the reference of step 1;
8. push the branches and open the pull requests, from the bottom of each stack, if the user asked for them;
9. delete the working branch when no change waits on it, and the reference of step 1 after the last merge.

When a change waits, the AI resumes it once each of the others is merged or refused and the user asks for it. It moves the commits of the change onto the new `dev`, adapts them to what was refused, and takes steps 5 to 9 for them.

### 7.6 When the division changes

When pull requests are already open and the division must change, the author keeps each one whose branch still holds one (1) change or one (1) part, and corrects its base, its title and its description. The author closes a pull request whose commits another now carries, with a comment that links the other, and deletes its branch.

Once the user starts to merge a stack, its division stays as it is, unless the user asks to change it.

## 8. Pull requests

A pull request presents one (1) change, or one (1) part of a change, to the user, who decides whether to merge it. This section sets its title, its description and how it is merged.

### 8.1 Title

The title has the format of the header of a commit, as set in [5](#5-commit-messages), such as `docs: revise the README and its diagrams`. When the pull request has one (1) commit, the title is usually its header.

### 8.2 Description

The description lets the reviewer know the whole change before opening the diff. It has, in this order:

1. the first line of [7.3](#73-where-each-branch-starts) or [7.4](#74-stacks), when there is one;
2. when GitHub shows more than 1,000 lines only because of what the limit leaves out, a line that says so and names the files, as in "Within the limit of 1,000 lines without `national-holidays.txt`, a data file copied from its source.";
3. what the author changed and why, in the first person, as in "I turned off the check of the free disk space". Several subjects take one (1) short item each;
4. how the change was checked, and what was not checked;
5. what the reviewer must know before merging, such as a state that lasts only until the next part.

It is simple Markdown: short paragraphs and lists, with no headings, tables or diagrams. Each item of a list ends with a semicolon, and the last one with a period. Each item names a thing as the reviewer sees it, such as a file or a screen. The description does not list every commit or file. A name that starts with `@` goes in backticks, because GitHub notifies the account of that name.

The text is revised with the `rewriter` skill and then with the `stop-slop` skill, keeping every fact. Both passes are required: when one (1) of the skills is missing, the AI neither opens the pull request nor changes its description, and says which skill is missing.

### 8.3 Merge

A pull request is merged with a merge commit, which keeps its commits as they are. The repository allows no other method, as explained in [README 3.7.1](../../../README.md#371-branches-pull-requests-and-rulesets). A squash or a rebase would replace the commits, and the next pull request of a stack would show them again. The merge commit keeps the default message of GitHub.

For each pull request to `dev`, the user:

1. checks that its base is `dev`. In a stack, only the lowest one starts with that base. After its merge, the repository deletes its branch, and GitHub [retargets↗](https://github.blog/changelog/2020-05-19-pull-request-retargeting) to `dev` those that had it as their base;
2. updates the branch on GitHub, with "Update with merge commit", when `dev` has commits that the branch does not hold. The ruleset of `dev` requires it, and the update runs the continuous integration. In a stack it runs then for the first time, because it does not run while the base is another short branch;
3. merges it once the continuous integration passes.

A stack is merged from the bottom, one (1) pull request at a time. No one merges a pull request into the branch below it: its commits would then reach `dev` inside another pull request, under a review that did not see them.

### 8.4 Releases

A release is a pull request from `dev` to `main`, opened only when the user asks for it. It has no limit of lines, because each of its changes was already reviewed on the way to `dev`.

Its title says what it brings, as in `chore: publish the continuous integration on main`. Its description starts with how many pull requests it brings since the last one, as in "I bring to `main` the 6 pull requests merged into `dev` since the last publication, #117". One (1) item for each subject follows, with the numbers of its pull requests.
