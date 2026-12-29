# <img src="docs/logo.svg" alt="" height="40"> A reference system for Brazilian fixed-income securities

> This document is the result of a partnership between its author and AI. It was built over many iterations, in which the two studied each topic, drafted the text and revised it together. The author reviewed the final version in full.

> This document is a lesson and also a reference, written for a web developer who may know little of its other topics, such as fixed-income securities. It can be read from start to end, or one section at a time, because each section explains what it needs or links to where it is explained. It builds knowledge in layers: each concept is explained in one section, which comes after those that it builds on, and the other sections that use the concept link to it. Its text aims to state the concepts of finmathly, and the decisions it takes on them, faithfully and precisely, and to be understood in a single reading, because each part follows from the one before.

finmathly is a reference system for Brazilian fixed-income securities. A [security](#211-loan-and-security) is a loan divided into units that can be traded, and it is of fixed income when the rules of what it pays are set when it is issued. Government bonds, debentures (bonds issued by companies) and bank deposit certificates are examples. finmathly records securities with their contractual rules and calculates their [prices](#24-calculations), for fixed-income analysts and other professionals of the market to use as a reference in their decisions.

The system is made of two (2) services and a web frontend, which lets users work with both. The [registry service](#322-write-side-the-registry-service) receives every change to the data and keeps the source of truth, which has three (3) parts:

1. the securities, with their [events](#215-events-and-interest-periods), such as a payment of interest;
2. the [modalities](#232-modalities), each the set of rules shared by a kind of security;
3. the [indexes](#224-index-and-index-values) of the market that a security may follow, such as inflation, with the value of each on each date.

The [calculation service](#323-read-side-the-calculation-service) answers the requests for prices from its own copy of the part of that data that it needs. For now, it calculates two (2) prices of one (1) unit of a security:

1. the [par unit price](#243-par-unit-price-pu-par) (PU par), its value under the rules of the contract. It exists for every security whose contract sets how it earns, by a rate, an index or both;
2. the [unit price](#244-unit-price-pu-and-market-rate) (PU), its value for a buyer who requires a certain rate, the market rate, which the user supplies. It is calculated for the securities without an index, called [fixed-rate](#231-categories).

More calculations can join the same service as finmathly grows, and what it does not calculate is listed in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt).

finmathly is open source, released under the [Apache License 2.0](LICENSE).

This document explains, in five (5) sections, the approach behind finmathly, the business domain it works with, how it was designed and why it was designed that way:
- [1. Approach: programming with AI without vibe coding](#1-approach-programming-with-ai-without-vibe-coding)
  - [1.1 Strategic programming](#11-strategic-programming)
  - [1.2 Spec-driven development](#12-spec-driven-development)
  - [1.3 Review of the code](#13-review-of-the-code)
- [2. Business domain: fixed-income mathematics](#2-business-domain-fixed-income-mathematics)
  - [2.1 Securities](#21-securities)
    - [2.1.1 Loan and security](#211-loan-and-security)
    - [2.1.2 Dates](#212-dates)
    - [2.1.3 Face value and face value at issue (VNE)](#213-face-value-and-face-value-at-issue-vne)
    - [2.1.4 Amortizations](#214-amortizations)
    - [2.1.5 Events and interest periods](#215-events-and-interest-periods)
    - [2.1.6 Outstanding face value (VNe)](#216-outstanding-face-value-vne)
  - [2.2 Interest, rates and indexes](#22-interest-rates-and-indexes)
    - [2.2.1 Compound interest and effective annual rates](#221-compound-interest-and-effective-annual-rates)
    - [2.2.2 Day count conventions and holiday calendar](#222-day-count-conventions-and-holiday-calendar)
    - [2.2.3 Contractual rate and rate factor](#223-contractual-rate-and-rate-factor)
    - [2.2.4 Index and index values](#224-index-and-index-values)
    - [2.2.5 Index percentage and index factor](#225-index-percentage-and-index-factor)
      - [2.2.5.1 Index percentage and period factor](#2251-index-percentage-and-period-factor)
      - [2.2.5.2 Index factor application](#2252-index-factor-application)
      - [2.2.5.3 Lag, monthly anniversaries and partial months](#2253-lag-monthly-anniversaries-and-partial-months)
    - [2.2.6 Adjustment factor and monetary adjustment](#226-adjustment-factor-and-monetary-adjustment)
    - [2.2.7 Adjusted face value (VNA)](#227-adjusted-face-value-vna)
    - [2.2.8 Compounding factor of a security](#228-compounding-factor-of-a-security)
  - [2.3 Kinds of securities](#23-kinds-of-securities)
    - [2.3.1 Categories](#231-categories)
    - [2.3.2 Modalities](#232-modalities)
  - [2.4 Calculations](#24-calculations)
    - [2.4.1 Accrued interest and kept interest](#241-accrued-interest-and-kept-interest)
    - [2.4.2 Payment schedule](#242-payment-schedule)
    - [2.4.3 Par unit price (PU par)](#243-par-unit-price-pu-par)
    - [2.4.4 Unit price (PU) and market rate](#244-unit-price-pu-and-market-rate)
  - [2.5 Cut rules](#25-cut-rules)
    - [2.5.1 Rounding and truncation](#251-rounding-and-truncation)
    - [2.5.2 Input limit, intermediate cut rule and output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule)
    - [2.5.3 Difference from the official price](#253-difference-from-the-official-price)
  - [2.6 Reading a price: par, premium and discount](#26-reading-a-price-par-premium-and-discount)
  - [2.7 What finmathly calculates and what it doesn't](#27-what-finmathly-calculates-and-what-it-doesnt)
  - [2.8 Glossary](#28-glossary)
- [3. System design](#3-system-design)
  - [3.1 Quality requirements](#31-quality-requirements)
    - [3.1.1 Availability](#311-availability)
    - [3.1.2 Scalability](#312-scalability)
    - [3.1.3 Consistency](#313-consistency)
  - [3.2 CQRS](#32-cqrs)
    - [3.2.1 Commands and queries](#321-commands-and-queries)
    - [3.2.2 Write side: the registry service](#322-write-side-the-registry-service)
    - [3.2.3 Read side: the calculation service](#323-read-side-the-calculation-service)
    - [3.2.4 Synchronization: snapshots and the queue](#324-synchronization-snapshots-and-the-queue)
    - [3.2.5 Idempotency, message order and the dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue)
    - [3.2.6 Why CQRS, and its cost](#326-why-cqrs-and-its-cost)
  - [3.3 Transactional outbox](#33-transactional-outbox)
    - [3.3.1 Problem: the dual write](#331-problem-the-dual-write)
    - [3.3.2 Solution: the outbox and the relay](#332-solution-the-outbox-and-the-relay)
    - [3.3.3 Republishing routine](#333-republishing-routine)
  - [3.4 Production on AWS](#34-production-on-aws)
    - [3.4.1 Network: VPC, subnets, routes and NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway)
    - [3.4.2 Images and containers](#342-images-and-containers)
    - [3.4.3 Kubernetes: cluster, nodes, pods, deployments and Services](#343-kubernetes-cluster-nodes-pods-deployments-and-services)
    - [3.4.4 Nodes of production: Amazon EKS](#344-nodes-of-production-amazon-eks)
    - [3.4.5 Health checks and probes](#345-health-checks-and-probes)
    - [3.4.6 Load balancing and Ingress](#346-load-balancing-and-ingress)
    - [3.4.7 Autoscaling of pods and nodes](#347-autoscaling-of-pods-and-nodes)
    - [3.4.8 Databases, backups and restore](#348-databases-backups-and-restore)
    - [3.4.9 Path of a registration](#349-path-of-a-registration)
    - [3.4.10 Path of a price query](#3410-path-of-a-price-query)
  - [3.5 Staging](#35-staging)
    - [3.5.1 k3s and what staging shares with production](#351-k3s-and-what-staging-shares-with-production)
    - [3.5.2 What differs from production](#352-what-differs-from-production)
    - [3.5.3 Instance and network](#353-instance-and-network)
    - [3.5.4 Pods of staging: the services and what stands in for AWS](#354-pods-of-staging-the-services-and-what-stands-in-for-aws)
    - [3.5.5 Traefik, the ingress controller of k3s](#355-traefik-the-ingress-controller-of-k3s)
    - [3.5.6 CORS and HTTPS](#356-cors-and-https)
  - [3.6 Local environment](#36-local-environment)
    - [3.6.1 What it shares with staging](#361-what-it-shares-with-staging)
    - [3.6.2 What differs from staging](#362-what-differs-from-staging)
    - [3.6.3 Manifests, Kustomize and kubectl](#363-manifests-kustomize-and-kubectl)
    - [3.6.4 Settings: environment variables, ConfigMaps and Secrets](#364-settings-environment-variables-configmaps-and-secrets)
    - [3.6.5 Build tools: Maven, Yarn and Vite](#365-build-tools-maven-yarn-and-vite)
    - [3.6.6 How to start it](#366-how-to-start-it)
    - [3.6.7 How to use it, in the browser and from a terminal](#367-how-to-use-it-in-the-browser-and-from-a-terminal)
    - [3.6.8 How to change and test the code](#368-how-to-change-and-test-the-code)
    - [3.6.9 How to stop it](#369-how-to-stop-it)
  - [3.7 CI/CD](#37-cicd)
    - [3.7.1 Branches, pull requests and rulesets](#371-branches-pull-requests-and-rulesets)
    - [3.7.2 Workflows and their access to AWS](#372-workflows-and-their-access-to-aws)
    - [3.7.3 Version numbers of builds and releases](#373-version-numbers-of-builds-and-releases)
    - [3.7.4 Semantic Versioning](#374-semantic-versioning)
    - [3.7.5 Git tags, image tags and digests](#375-git-tags-image-tags-and-digests)
    - [3.7.6 Releases rebuilt from builds](#376-releases-rebuilt-from-builds)
    - [3.7.7 From a pull request to production](#377-from-a-pull-request-to-production)
    - [3.7.8 Updates of production and staging](#378-updates-of-production-and-staging)
    - [3.7.9 Rollback and build promotion](#379-rollback-and-build-promotion)
  - [3.8 API](#38-api)
    - [3.8.1 What an API is](#381-what-an-api-is)
    - [3.8.2 Status codes](#382-status-codes)
    - [3.8.3 The contract: OpenAPI and Swagger](#383-the-contract-openapi-and-swagger)
    - [3.8.4 Consumer first](#384-consumer-first)
    - [3.8.5 REST: resources and the names of their fields](#385-rest-resources-and-the-names-of-their-fields)
    - [3.8.6 Lists: pages, search and filters](#386-lists-pages-search-and-filters)
    - [3.8.7 Changes, optimistic locking and idempotency](#387-changes-optimistic-locking-and-idempotency)
    - [3.8.8 Errors](#388-errors)
  - [3.9 Formats of values](#39-formats-of-values)
    - [3.9.1 Values in the API and in the messages](#391-values-in-the-api-and-in-the-messages)
    - [3.9.2 Values in the frontend](#392-values-in-the-frontend)
  - [3.10 Authentication and authorization](#310-authentication-and-authorization)
    - [3.10.1 Clients and credentials](#3101-clients-and-credentials)
    - [3.10.2 OAuth 2.0 and OpenID Connect](#3102-oauth-20-and-openid-connect)
    - [3.10.3 Access token (JWT), refresh token and ID token](#3103-access-token-jwt-refresh-token-and-id-token)
    - [3.10.4 Scopes and roles](#3104-scopes-and-roles)
    - [3.10.5 Authorization code flow and PKCE](#3105-authorization-code-flow-and-pkce)
    - [3.10.6 Client credentials flow](#3106-client-credentials-flow)
    - [3.10.7 Check of the access token](#3107-check-of-the-access-token)
    - [3.10.8 Token renewal, session and sign-out](#3108-token-renewal-session-and-sign-out)
    - [3.10.9 CSRF, XSS and the BFF](#3109-csrf-xss-and-the-bff)
    - [3.10.10 Keycloak, the identity provider, and its realms](#31010-keycloak-the-identity-provider-and-its-realms)
  - [3.11 Distributed systems and microservices](#311-distributed-systems-and-microservices)
    - [3.11.1 Distributed systems and partial failure](#3111-distributed-systems-and-partial-failure)
    - [3.11.2 Microservices](#3112-microservices)
    - [3.11.3 finmathly as a distributed system with microservices](#3113-finmathly-as-a-distributed-system-with-microservices)
- [4. Data model](#4-data-model)
  - [4.1 Class diagram](#41-class-diagram)
  - [4.2 Conventions](#42-conventions)
    - [4.2.1 Tables, keys and constraints](#421-tables-keys-and-constraints)
    - [4.2.2 From classes to tables: JPA, Hibernate and migrations](#422-from-classes-to-tables-jpa-hibernate-and-migrations)
    - [4.2.3 Ids: UUID version 7](#423-ids-uuid-version-7)
    - [4.2.4 Enumerations, absent values and decimals](#424-enumerations-absent-values-and-decimals)
    - [4.2.5 Audit attributes and times](#425-audit-attributes-and-times)
    - [4.2.6 Deletion](#426-deletion)
  - [4.3 Versions and snapshots](#43-versions-and-snapshots)
    - [4.3.1 Versions](#431-versions)
    - [4.3.2 Snapshots](#432-snapshots)
    - [4.3.3 Changes to the layout of a snapshot](#433-changes-to-the-layout-of-a-snapshot)
  - [4.4 Registry tables](#44-registry-tables)
    - [4.4.1 modality](#441-modality)
    - [4.4.2 security](#442-security)
    - [4.4.3 event](#443-event)
    - [4.4.4 security_history](#444-security_history)
    - [4.4.5 index and index_value](#445-index-and-index_value)
    - [4.4.6 index_value_history](#446-index_value_history)
    - [4.4.7 Locked modalities and indexes](#447-locked-modalities-and-indexes)
    - [4.4.8 Database indexes](#448-database-indexes)
  - [4.5 Calculation tables: items, partition keys and sort keys](#45-calculation-tables-items-partition-keys-and-sort-keys)
  - [4.6 Validations](#46-validations)
    - [4.6.1 Where a rule is checked](#461-where-a-rule-is-checked)
    - [4.6.2 Rules that PostgreSQL enforces](#462-rules-that-postgresql-enforces)
    - [4.6.3 Rules of a security](#463-rules-of-a-security)
    - [4.6.4 Rules of modalities, indexes and index values](#464-rules-of-modalities-indexes-and-index-values)
    - [4.6.5 Rejected price queries and calculations](#465-rejected-price-queries-and-calculations)
  - [4.7 Transactions](#47-transactions)
    - [4.7.1 The transaction of a call](#471-the-transaction-of-a-call)
    - [4.7.2 Row locks and the isolation level](#472-row-locks-and-the-isolation-level)
- [5. Software design](#5-software-design)
  - [5.1 Quality requirements](#51-quality-requirements)
    - [5.1.1 Maintainability](#511-maintainability)
    - [5.1.2 Testability](#512-testability)
    - [5.1.3 Correctness and decimal numbers](#513-correctness-and-decimal-numbers)
    - [5.1.4 Efficiency](#514-efficiency)
  - [5.2 Complexity](#52-complexity)
  - [5.3 Principles](#53-principles)
    - [5.3.1 Deep modules and information hiding](#531-deep-modules-and-information-hiding)
    - [5.3.2 High cohesion, low coupling and behavior with its data](#532-high-cohesion-low-coupling-and-behavior-with-its-data)
    - [5.3.3 Precise and consistent names](#533-precise-and-consistent-names)
    - [5.3.4 Functions that do one thing](#534-functions-that-do-one-thing)
    - [5.3.5 Comments that say what the code cannot](#535-comments-that-say-what-the-code-cannot)
    - [5.3.6 Errors: defined out of existence, early failure and messages](#536-errors-defined-out-of-existence-early-failure-and-messages)
    - [5.3.7 SOLID](#537-solid)
      - [5.3.7.1 Single responsibility: one reason to change](#5371-single-responsibility-one-reason-to-change)
      - [5.3.7.2 Open/closed: new variants as new code](#5372-openclosed-new-variants-as-new-code)
      - [5.3.7.3 Liskov substitution: implementations that keep the contract](#5373-liskov-substitution-implementations-that-keep-the-contract)
      - [5.3.7.4 Interface segregation: interfaces shaped by their clients](#5374-interface-segregation-interfaces-shaped-by-their-clients)
      - [5.3.7.5 Dependency inversion and dependency injection: interfaces owned by the business rules](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules)
    - [5.3.8 Simplicity: simple design, KISS and YAGNI](#538-simplicity-simple-design-kiss-and-yagni)
    - [5.3.9 Refactoring protected by tests](#539-refactoring-protected-by-tests)
  - [5.4 Design patterns](#54-design-patterns)
    - [5.4.1 Strategy](#541-strategy)
    - [5.4.2 Repository](#542-repository)
    - [5.4.3 Adapter](#543-adapter)
  - [5.5 Tests](#55-tests)
    - [5.5.1 Unit tests](#551-unit-tests)
    - [5.5.2 Integration tests](#552-integration-tests)
    - [5.5.3 Clean data for each test](#553-clean-data-for-each-test)

## 1. Approach: programming with AI without vibe coding

finmathly is programmed with AI, and this section explains how. AI writes code quickly, and the easy way to use it is vibe coding: to ask for a change and accept whatever comes back. For the person behind the AI, this has two (2) risks:

1. the code may work but be badly built, so that each change makes the next one harder;
2. the code may do something other than what the person wanted, because the request left decisions open and the AI took them alone.

finmathly uses AI without vibe coding, through two (2) practices and a review:

1. strategic programming, in [1.1](#11-strategic-programming), answers the first risk: it takes care of how the code is built;
2. spec-driven development, in [1.2](#12-spec-driven-development), answers the second: it takes care of what the code does;
3. the review of the code, in [1.3](#13-review-of-the-code), checks both before a change is accepted.

Neither practice replaces the other, because code can be well built and do the wrong thing, or do the right thing and be badly built.

### 1.1 Strategic programming

Programming that only makes the current request work, and then moves on to the next one, is tactical programming. It has one (1) goal: working code now. Whatever design the code ends up with is a by-product of getting the change to work. Strategic programming has a different goal: a good design. Working code is still necessary, but it is not enough.

Every change made this way invests a little in the design, because [complexity](#52-complexity) accumulates one (1) shortcut at a time and can only be contained if every change takes care of it. The terms tactical programming and strategic programming come from [*A Philosophy of Software Design*↗](https://www.amazon.com/Philosophy-Software-Design-2nd/dp/173210221X), by John Ousterhout.

In this sense, good code keeps complexity low, so that it remains easy to understand and easy to change. finmathly reasons about its design, of the code and of the system as a whole, in five (5) steps:

1. the quality attribute that is wanted, a property that the code or the system should have, such as being easy to change;
2. the symptom that shows the attribute is missing;
3. the cause that produces the symptom;
4. the principle that removes the cause;
5. the pattern that offers a proven way to apply the principle, where the principle is applied through one.

These steps guide both the system design, in [section 3](#3-system-design), and the software design, in [section 5](#5-software-design). As an example, the end of [5.2](#52-complexity) takes one (1) rule of the code through all of them.

### 1.2 Spec-driven development

[Strategic programming](#11-strategic-programming) takes care of how the code is built, but not of what it must do. A short request leaves many decisions open, and the AI takes them while it writes the code. The person behind the AI then finds those decisions only in the finished code, where a wrong one means that the code is written again.

[Spec-driven development↗](https://martinfowler.com/articles/exploring-gen-ai/sdd-3-tools.html) brings those decisions forward. A specification, or spec, is a text in plain language that says what the software must do. It is written before the code, and the AI follows it when it writes that code.

In finmathly, the AI drafts the specification from the request, and the person refines it with the AI, in as many rounds as it needs. The AI writes the code only after the person approves the specification. If the work then shows that the specification is wrong or leaves a decision open, the AI stops, corrects it with the person and asks for approval again. A specification takes one (1) page at most, so that the person can read it in a few minutes. It says:

1. which problem the change solves, and which [quality attribute](#11-strategic-programming) it serves;
2. how finmathly behaves after the change, with one (1) case followed from start to end;
3. what changes in this README and in the [contract of the API](#383-the-contract-openapi-and-swagger);
4. how that behavior will be checked, such as by which [tests](#55-tests);
5. what the change leaves out, and which questions only the person can answer.

Each specification covers one (1) change: a new behavior, or a new decision of design, that fits in that page and works on its own once it is made. A decision of design gets a specification even when finmathly behaves as before, because the AI would otherwise take that decision alone. A change that decides nothing new, such as the correction of a typo, needs no specification.

A large feature does not fit in one (1) page, so the person and the AI first divide it into a list of changes, in order. Each change gets its specification only when its turn comes, because the change before it may show something that alters the next.

finmathly does not keep a specification after its change is made. What must last, such as a new business rule, goes into this README together with the code, and a change to the API also goes into its contract. This README is therefore the lasting specification of finmathly. When the code and this README differ, the README is right and the code is corrected, except in a detail of the implementation, and unless the person decides otherwise.

### 1.3 Review of the code

The person behind the AI reads and approves every line of code before it is merged into [`dev`](#371-branches-pull-requests-and-rulesets). This review is the second moment at which the person stays in control. The first is the approval of the [specification](#12-spec-driven-development), before the code exists, in a change that needs one.

The review asks two (2) questions:

1. does the code do what the person approved in the specification or, without one, what they asked for;
2. is its design good.

The five (5) steps of [strategic programming](#11-strategic-programming) answer the second. A line that hurts a [quality attribute](#11-strategic-programming) shows a symptom, which leads to its cause and to the principle that removes it.

Readable code is what makes this review possible. For this reason, analysability (readability), one (1) of the two (2) parts of [maintainability](#511-maintainability), is treated as a requirement rather than a preference.

## 2. Business domain: fixed-income mathematics

This section describes the business domain: the concepts of [fixed income](#211-loan-and-security), the market of loans that can be traded, and the formulas that finmathly applies to them. finmathly aims to follow the conventions of the Brazilian fixed-income market, but it has its own model, which may differ from the market and differs from it significantly in four (4) points:

1. the [index percentage](#2251-index-percentage-and-period-factor). Many [securities](#211-loan-and-security) follow an [index](#224-index-and-index-values), such as inflation, and this is the percentage of it that they pay. The market applies such a percentage to the DI rate, the rate of loans between banks. finmathly accepts it for any index, even for the [IPCA](#224-index-and-index-values), the official consumer price index;
2. the [categories](#231-categories), which group securities by how they are remunerated. They take the names of the market but draw the line between them in another place;
3. the [monthly index numbers](#224-index-and-index-values), the values of an index, such as the IPCA, that has one (1) value per month. When a calculation needs the growth of the index over only a part of a month, the market estimates it from the whole month. finmathly does not, and calculates only between dates that are whole months apart, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months);
4. the [input limit and the cut rules](#25-cut-rules), which set how many decimal places a value may have. finmathly has only three (3) stages of a calculation, with at most one (1) rule for each, while the market chooses, for each kind of security, which values are cut and how each one is.

The section builds these concepts in layers. It starts with the security itself and what happens to it, then explains the [interest and the indexes](#22-interest-rates-and-indexes) that change what is owed, and the [kinds of securities](#23-kinds-of-securities) that finmathly knows. On them it builds the two (2) [prices](#24-calculations), the [rules that cut their decimal places](#25-cut-rules) and the [reading of a price](#26-reading-a-price-par-premium-and-discount). It then says what finmathly does not calculate, in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt).

For consistency, each concept of the [glossary](#28-glossary) has exactly one (1) entry and is called by the names of that entry, or by a short form of them where the context leaves one (1) meaning. Several of these names, such as PU or VNE, are abbreviations of the Portuguese names that the Brazilian market uses, which the glossary also lists.

A rate, a percentage or a fraction that enters a calculation is written as a decimal, so $100$ per cent is written as $1.00$ and $10$ per cent as $0.10$.

### 2.1 Securities

A [security](#211-loan-and-security), such as a government bond, is described by its contract. This section explains the part of the contract that sets its dates, its [face value](#213-face-value-and-face-value-at-issue-vne), how that value is repaid and what happens on each date. It defines these concepts one (1) at a time, and ends with how much of the face value remains after each event. How a security earns interest, and how an [index](#224-index-and-index-values), such as inflation, corrects its value, are explained in [2.2](#22-interest-rates-and-indexes).

#### 2.1.1 Loan and security

The securities of finmathly are loans made to be traded, so this section starts with the loan. A loan has a borrower, who received the money and must repay it, and a lender, who has the right to receive it back. The principal is the amount the borrower must repay, without [interest](#221-compound-interest-and-effective-annual-rates), what the principal earns over time, which the borrower pays besides it.

A security is a loan divided into equal units that can be traded separately. The borrower of a security is called the issuer, and the lender, who holds its units, is called the investor. The investor may sell a unit to another investor, at a price that the two (2) agree on. The principal does not depend on that price or on who holds the unit.

The securities of finmathly are of fixed income, which means that the rules of what they pay are set when they are issued. A share of a company, by contrast, promises no payment.

#### 2.1.2 Dates

Four (4) dates of the contract frame the life of a [security](#211-loan-and-security), and a fifth, the calculation date, is chosen for each calculation:

1. the issue date, the date the security is created;
2. the compounding start date, the date from which [interest](#221-compound-interest-and-effective-annual-rates) starts to accrue. It is usually the issue date, although the contract may set another one, before or after it. A security that earns no interest has this date too;
3. the adjustment start date, the date from which an [index](#224-index-and-index-values), such as one of inflation, starts to correct the principal. This correction is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment), and only a security that has it has this date, as explained in [2.2.6](#226-adjustment-factor-and-monetary-adjustment). It is usually the compounding start date, and never after it;
4. the maturity date, the last date of the contract. On it, the [issuer](#211-loan-and-security) pays the [accrued interest](#241-accrued-interest-and-kept-interest) and repays what remains of the [principal](#211-loan-and-security), with its monetary adjustment, as explained in [2.1.5](#215-events-and-interest-periods);
5. the calculation date, the date for which [prices](#24-calculations) are calculated. It is never before the issue date or the compounding start date. It is also always before the maturity date, for the reason explained in [2.4.3](#243-par-unit-price-pu-par).

A calculation also needs values on other dates, because a price depends on what happens to the security on them. The date being calculated is the date for which a value is wanted at a given step. It is one (1) of two (2):

1. the calculation date, chosen by the user;
2. the date of an [event](#215-events-and-interest-periods) of the security, such as a payment of interest, up to the maturity date.

The issue date and the two (2) start dates can all differ. The monetary adjustment of a security may run from a date years before its issue. Its interest may run from the last [coupon date](#215-events-and-interest-periods) before issue, a date of payment of interest, although this security itself paid nothing on that date.

The [NTN-B](#232-modalities) is a concrete example. It is a bond of the National Treasury (Tesouro Nacional), which issues the debt of the Brazilian federal government, and it is indexed to the [IPCA](#224-index-and-index-values). The monetary adjustment of every NTN-B runs from the same date, 15 July 2000, whatever its issue date. The NTN-B maturing on 15 May 2031, issued on 14 January 2026, therefore has 15 July 2000 as its adjustment start date. It pays interest every 15 May and 15 November.

The last of these dates before its issue, 15 November 2025, is its compounding start date, because its first coupon, like every other, pays the interest of a whole period of six (6) months. The buyer pays for the interest of the time before the issue in the price, as explained in [2.1.5](#215-events-and-interest-periods).

The two (2) start dates may also fall after the issue date, when the money of the [investors](#211-loan-and-security) comes in later than the issue date. Interest and monetary adjustment then usually run from the day that money comes in. A debenture, a bond issued by a company, is a concrete example: its contract may start both its interest and its monetary adjustment on the first date the investors pay for it, days or weeks after its issue date.

#### 2.1.3 Face value and face value at issue (VNE)

The face value is the [principal](#211-loan-and-security) of one (1) [unit](#211-loan-and-security) of a [security](#211-loan-and-security), that is, the amount to be repaid for it. The interest and the prices of the security are calculated from it.

The face value at issue (VNE) is the face value set in the contract, and it never changes. In some securities, an [index](#224-index-and-index-values), such as one of inflation, corrects the face value over time, which is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). The face value at issue (VNE) is stated without that correction.

In a security without monetary adjustment, the face value at issue (VNE) is the face value on the [issue date](#212-dates). In a security with it, the two (2) are equal on the [adjustment start date](#212-dates). From that date on, the correction changes the face value as the index grows or falls. For every [NTN-B](#232-modalities), for example, the face value at issue (VNE) is R$ 1,000.00, the face value on 15 July 2000, even when the bond is issued years later.

The face value itself may change over the life of a security, and finmathly measures it in two (2) ways: (i) the [outstanding face value](#216-outstanding-face-value-vne) (VNe), without monetary adjustment; and (ii) the [adjusted face value](#227-adjusted-face-value-vna) (VNA), with it.

The abbreviations VNE and VNe differ only in the case of their last letter. The market does not keep the two apart, and either abbreviation can mean the face value at issue (VNE) or the outstanding face value (VNe), so this distinction is a convention of finmathly.

#### 2.1.4 Amortizations

The [face value](#213-face-value-and-face-value-at-issue-vne) is repaid through amortizations: each intermediate amortization repays part of it, and the final amortization repays what remains. The contract defines two (2) things about the intermediate ones:

1. the amortization fraction, the fraction repaid on each date;
2. the amortization base, the value to which that fraction applies. It is one (1) of two (2) values. The [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) never changes. The [outstanding face value](#216-outstanding-face-value-vne) (VNe) is what remains to be repaid.

The amortized face value is the part of the face value that an amortization repays. In some [securities](#211-loan-and-security), an [index](#224-index-and-index-values), such as one of inflation, corrects the face value over time, which is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). The amortized face value is stated without that correction. In an intermediate amortization, it is the amortization fraction of the amortization base:

$$\text{amortized face value} = \text{amortization fraction} \cdot \text{amortization base}$$

For example, an amortization fraction of $0.20$ of a face value at issue (VNE) of $1000$ gives an amortized face value of $200$. The final amortization has no amortization fraction, because it repays all that remains: its amortized face value is the whole outstanding face value (VNe).

An amortization in the [event schedule](#215-events-and-interest-periods) comes before maturity and is an intermediate amortization. The final amortization, on the [maturity date](#212-dates), is implicit: the schedule does not list it.

#### 2.1.5 Events and interest periods

The event schedule of a [security](#211-loan-and-security) lists what its contract sets to happen on certain dates: interest is paid, the [face value](#213-face-value-and-face-value-at-issue-vne) is repaid, or interest is added to the face value. The calculation of a price reads from it what the security pays and when. Each event has an event date and one (1) of three (3) event types:

1. an interest payment, also called a coupon payment or a coupon, in which the [accrued interest](#241-accrued-interest-and-kept-interest) is paid;
2. an [intermediate amortization](#214-amortizations), in which part of the face value is repaid before maturity. The event schedule calls it an amortization;
3. an interest capitalization, in which the accrued interest is not paid but added to the [outstanding face value](#216-outstanding-face-value-vne) (VNe), without its [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment) when there is one.

Some amounts below also carry a correction. In some securities, an [index](#224-index-and-index-values), such as one of inflation, corrects the face value over time, which is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). It is not an event of the schedule, because it changes the face value over time, and not on the date of an event.

finmathly does not list maturity in the schedule, because the same two (2) implicit events always happen on the [maturity date](#212-dates), in this order:

1. an interest payment, in which the [issuer](#211-loan-and-security) pays all the accrued interest, if any;
2. a [final amortization](#214-amortizations), which repays the whole outstanding face value (VNe) that remains, with its monetary adjustment, that is, the [adjusted face value](#227-adjusted-face-value-vna) (VNA).

In a security without a [source of interest](#228-compounding-factor-of-a-security), there is no interest, and the implicit interest payment pays nothing.

Each interest payment and each interest capitalization settles the interest accrued until then, and the next interest starts from zero. The stretch of time over which interest accrues until it is paid or capitalized is the interest period. It starts on the [compounding start date](#212-dates) or on an interest payment or interest capitalization, and it ends on the next interest payment or interest capitalization, or on the maturity date.

The [NTN-B](#232-modalities) shows how the coupon dates set these periods. Every NTN-B pays its coupons every six (6) months. The year of its maturity sets the dates: 15 May and 15 November in an odd year, and 15 February and 15 August in an even year. The NTN-B that matures on 15 May 2031, issued on 14 January 2026, therefore pays every 15 May and 15 November.

Each coupon pays the interest of a whole interest period, here six (6) months, even when the security is issued in the middle of one. The compounding start date of that NTN-B is therefore 15 November 2025, the last coupon date before its issue. A buyer on the [issue date](#212-dates) therefore pays, in the price, the interest accrued from 15 November 2025 to the purchase, and receives it back in the first coupon, so no interest is paid on money not yet lent.

The payments of a schedule do not have to start soon after the issue. An initial stretch without interest payments, without amortizations, or without both, is called a grace period. It needs no rule of its own, because it is only a stretch of the event schedule without those events.

The payment on a date is the amount paid per [unit](#211-loan-and-security) on that date: the interest paid plus the part of the face value repaid, with its monetary adjustment.

The list of payments is the [payment schedule](#242-payment-schedule), which differs from the event schedule. The event schedule comes from the contract and says what happens on each date. The payment schedule is calculated from the event schedule and says how much is paid on each date, including the payment at maturity.

#### 2.1.6 Outstanding face value (VNe)

The outstanding face value (VNe) says how much of the [face value](#213-face-value-and-face-value-at-issue-vne) is still to be repaid on a given date, and the calculation of a price starts from it. In some [securities](#211-loan-and-security), an [index](#224-index-and-index-values), such as one of inflation, corrects the face value over time, which is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). The outstanding face value (VNe) is stated without that correction.

It starts equal to the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) and, before maturity, changes in two (2) ways:

1. each [interest capitalization](#215-events-and-interest-periods) adds the [accrued interest](#241-accrued-interest-and-kept-interest) to the face value instead of paying it. That interest was calculated on the corrected face value, so it carries the correction too. It is first divided by the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment), which takes the correction out, as explained in [2.4.2](#242-payment-schedule);
2. each [intermediate amortization](#214-amortizations) subtracts its [amortized face value](#214-amortizations), the part of the face value that it repays.

For example, a face value at issue (VNE) of $1000$ with an amortized face value of $200$ leaves an outstanding face value (VNe) of $800$.

### 2.2 Interest, rates and indexes

What the issuer of a [security](#211-loan-and-security) owes can change with time even when nothing is paid. The security may earn interest, and an [index](#224-index-and-index-values), such as an inflation index, may correct its [face value](#213-face-value-and-face-value-at-issue-vne). Both are calculated with factors, numbers that multiply a value to carry it from one date to another. This section builds these factors in an order in which none uses one that comes later:

1. [compound interest](#221-compound-interest-and-effective-annual-rates) gives the factor of any rate over any number of years;
2. the [day count convention](#222-day-count-conventions-and-holiday-calendar) turns the days between two (2) dates into those years;
3. the [rate factor](#223-contractual-rate-and-rate-factor) is the factor of the rate set in the contract;
4. the index has a value published for each month or each business day, and the [index factor](#225-index-percentage-and-index-factor) turns these values into one (1) factor;
5. the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment) is the index factor when it corrects the face value, which gives the [adjusted face value](#227-adjusted-face-value-vna) (VNA);
6. the [compounding factor of a security](#228-compounding-factor-of-a-security) is the rate factor, multiplied in some securities by the index factor, and gives the interest of that security.

#### 2.2.1 Compound interest and effective annual rates

Interest is what a value earns over a term, the time between two (2) dates. The present value is the value at the start of the term, and the future value is the value at the end of it: the present value plus the interest. Interest is compound when it accrues on the present value and also on the interest already accrued.

Take $1000$ at a rate of $10$ per cent a year. After one (1) year there are the $1000$ and $1000 \cdot 0.10 = 100$ of interest. One (1) multiplication gives both, $1000 \cdot (1 + 0.10) = 1000 \cdot 1.10 = 1100$, in which the $1$ keeps the value itself and the $0.10$ adds its interest. Subtracting the $1$ leaves the interest alone.

The second year earns interest on $1100$, and not only on $1000$, so after two (2) years it is $1000 \cdot 1.10 \cdot 1.10 = 1000 \cdot 1.10^2 = 1210$. Each year multiplies the value by $1.10$ once more, so the exponent is the number of years.

Half a year has the exponent $1/2$, because two (2) halves in a row must grow the value as much as one (1) year does: $1.10^{1/2} \cdot 1.10^{1/2} = 1.10$.

The compounding factor is the number that multiplies the present value, $1.21$ in the case of two (2) years. Compounding carries a value forward in time by multiplying it by that factor:

$$\text{future value} = \text{present value} \cdot \text{compounding factor}$$

$$\text{compounding factor} = (1 + \text{rate})^{\text{term in years}}$$

Discounting brings a value back in time by multiplying it by the discounting factor, which is the inverse of the compounding factor. In the same case, $1210$ received in two (2) years has a present value of $1210 / 1.21 = 1000$:

$$\text{present value} = \text{future value} \cdot \text{discounting factor}$$

$$\text{discounting factor} = \frac{1}{(1 + \text{rate})^{\text{term in years}}}$$

Every rate in finmathly is an effective annual rate: it is quoted for one (1) year and compounded once in that year, as the $10$ per cent above. So no rate needs to record whether it is quoted per month or per year. This holds for the three (3) kinds of rate:

1. the [contractual rate](#223-contractual-rate-and-rate-factor), set in the contract;
2. the [market rate](#244-unit-price-pu-and-market-rate), which a buyer requires;
3. the [daily rate](#224-index-and-index-values) of an index, such as the DI rate, which is published for each business day but quoted for a year.

The term in years is the number of days of the term converted into years. The [day count convention](#222-day-count-conventions-and-holiday-calendar) of the rate is the rule that converts them: it says which days are counted and how many of them make a year.

Several factors combine by multiplication. Over one (1) term after another, as in the two (2) years above, the product of the factors is the factor of the whole time. Over the same term, as when a rate and an index both make a value grow, the product is the factor of both together.

finmathly calculates all interest as compound interest, because the Brazilian fixed-income market that it follows does so. So do the [Treasury](#212-dates), in the methodology cited in [2.4.4](#244-unit-price-pu-and-market-rate), and ANBIMA, the Brazilian Financial and Capital Markets Association, in the guide cited in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule).

#### 2.2.2 Day count conventions and holiday calendar

Rates are quoted per year, but the terms between dates are counted in days, so a calculation that uses such a rate needs a rule that turns days into years. That rule is the day count convention. It defines two (2) things together: (i) the type of day that is counted; and (ii) the base, the number of those days that make a year.

The days can be business days, which exclude weekends and holidays, or calendar days, which count every day. In both cases the start date is counted and the end date is not. The [term in years](#221-compound-interest-and-effective-annual-rates) is the number of days divided by the base:

$$\text{term in years} = \frac{\text{days}}{\text{base}}$$

finmathly supports four (4) conventions. Three (3) of them have a fixed base, the same for every term: (i) business days over $252$, the number of business days that the Brazilian market takes for a year; (ii) calendar days over $365$; and (iii) calendar days over $360$.

The fourth, business days over 2 times the semiannual interest period, has a period base: its base is taken from the current [interest period](#215-events-and-interest-periods). As its name says, the base is the business days of the whole interest period multiplied by $2$. The $2$ is the number of interest periods of six (6) months that make a year. The days are counted from the start of the interest period:

$$\text{term in years} = \frac{\text{business days since the start of the interest period}}{\text{business days of the whole interest period} \cdot 2}$$

A whole interest period is therefore always exactly half a year, whatever its number of business days. This convention serves [securities](#211-loan-and-security) that pay interest twice a year and whose payment, called a [coupon](#215-events-and-interest-periods), is always the interest of exactly half a year. Examples are two (2) bonds of the [Treasury](#212-dates), the [NTN-B](#232-modalities) and the [NTN-F](#232-modalities).

Take a [contractual rate](#223-contractual-rate-and-rate-factor) of $10$ per cent. One (1) year multiplies a value by $1 + 0.10 = 1.10$, and a term in years is the exponent of that number, as explained in [2.2.1](#221-compound-interest-and-effective-annual-rates). Half a year therefore multiplies it by $1.10^{1/2}$, and the interest is that number minus the $1$ that stands for the value itself. The coupon is therefore $1.10^{1/2} - 1$ of the value on which the interest is calculated, about $4.88$ per cent. With business days over $252$, an interest period of $124$ business days would pay $1.10^{124/252} - 1$ of it instead, about $4.80$ per cent.

The methodology of the Treasury defines only the coupon, at the end of an interest period. finmathly also needs the interest inside the period, because it calculates what the issuer owes on dates between two (2) coupons, the [par unit price](#243-par-unit-price-pu-par) (PU par). The term on such a date is a choice of finmathly: it grows in proportion to the business days elapsed, and reaches exactly half a year on the date of the coupon.

Because the convention takes every interest period as half a year, whatever its length, a period of three (3) months or of one (1) year would accrue the interest of half a year. Every interest period of a security with this convention must therefore last exactly six (6) months, a rule validated as listed in [4.6.3](#463-rules-of-a-security).

To count business days, finmathly must know which days are holidays. Every count of business days and every check of whether a date is a business day take the holidays from one (1) list, the holiday calendar. finmathly packages with its code the [list of national holidays of ANBIMA↗](https://www.anbima.com.br/feriados/), the Brazilian Financial and Capital Markets Association. The list covers the years from 2001 to 2099, that is, from 1 January 2001 to 31 December 2099.

Outside those years, finmathly cannot tell a business day from a holiday, and a holiday counted as a business day would change a price without any warning. It therefore refuses whatever needs to know whether a date outside them is a holiday: the date of an [index value](#224-index-and-index-values) published by business day, as listed in [4.6.4](#464-rules-of-modalities-indexes-and-index-values), and a calculation, as listed in [4.6.5](#465-rejected-price-queries-and-calculations). A security may still be registered with a date before 2001, because its registration counts no business day, but a calculation that needs a business day before 2001 is refused. This is the early failure explained in [5.3.6](#536-errors-defined-out-of-existence-early-failure-and-messages).

#### 2.2.3 Contractual rate and rate factor

The contractual rate is the [interest](#221-compound-interest-and-effective-annual-rates) rate set in the contract of a [security](#211-loan-and-security), and it does not change with the market. finmathly applies it through a multiplier, the rate factor. Like every rate in finmathly, it is an [effective annual rate](#221-compound-interest-and-effective-annual-rates).

The rate factor is the [compounding factor](#221-compound-interest-and-effective-annual-rates), with the contractual rate as its rate:

$$\text{rate factor} = (1 + \text{contractual rate})^{\text{term in years}}$$

The [term in years](#221-compound-interest-and-effective-annual-rates) runs to the [date being calculated](#212-dates). It starts with the current [interest period](#215-events-and-interest-periods). The [day count convention](#222-day-count-conventions-and-holiday-calendar) of the contractual rate turns its days into years. With a contractual rate of $10$ per cent and a term of half a year, for example, the rate factor is $1.10^{1/2}$, about $1.0488$.

A security without a contractual rate has a rate factor of $1$, which changes nothing that it multiplies.

The contractual rate may be negative, which makes the rate factor less than $1$ once the term is greater than $0$, but not without limit. A contractual rate less than or equal to $-1$ is rejected when the security is registered, as listed in [4.6.2](#462-rules-that-postgresql-enforces). The rate factor is a power of $1 + \text{contractual rate}$, and it is a real number greater than $0$ for every term only when that sum is greater than $0$.

#### 2.2.4 Index and index values

Many [securities](#211-loan-and-security) are tied to an index, which either corrects their value, such as for inflation, or sets the interest that they earn. In finmathly, an index is a market reference indicator whose values meet two (2) conditions:

1. the contract of a security depends on them but does not set them, and neither does the [issuer](#211-loan-and-security);
2. they are known only later, when they are published, usually by a third party.

Four (4) examples are used in [section 2](#2-business-domain-fixed-income-mathematics):

1. the IPCA, a consumer price index;
2. the IGP-M, a general price index;
3. the DI rate, the rate at which banks lend to each other for one (1) day;
4. the Selic rate, the average rate of the loans of one (1) day that are backed by government bonds and recorded in Selic, a system of the Central Bank of Brazil.

The DI and the Selic are, by nature, rates published for each business day, which the market also uses as indexes. finmathly treats them as indexes too, like the IPCA, because their values meet both conditions: no contract sets them, and they are known only when published.

Each value of an index, published for a reference date, is an index value. The index value type of an index is one (1) of two (2):

1. a monthly index number, as for the IPCA and the IGP-M, is one (1) index number per month, with the first day of that month as its reference date;
2. a daily rate, as for the DI and the Selic, is one (1) annual rate per [business day](#222-day-count-conventions-and-holiday-calendar), written as a decimal, with that business day as its reference date.

An index grows one (1) index period at a time, and each index period starts where the previous one ends. The index value type sets its length: (i) one (1) month for a monthly index number; and (ii) one (1) business day for a daily rate. An index period belongs to the index, and is not the [interest period](#215-events-and-interest-periods), which belongs to the security.

The variation of an index period is how much the index grew in it, written as a decimal. A monthly index number is a level that accumulates every variation since the index began, so the variation of a month comes from dividing its index value by that of the month before it. The $1$ that is subtracted stands for the earlier level itself:

$$\text{monthly variation} = \frac{\text{index value of the month}}{\text{index value of the previous month}} - 1$$

If the index value goes from $5000$ to $5100$, for example, the variation of the month is $5100 / 5000 - 1 = 0.02$, or $2$ per cent. Which months a date uses is set by the [lag](#2253-lag-monthly-anniversaries-and-partial-months).

For a daily rate, the index value is an annual rate, and the variation is what that rate makes a value grow in one (1) business day. It comes from the [compounding factor](#221-compound-interest-and-effective-annual-rates) of the rate, $(1 + \text{rate})^{\text{term in years}}$, over a term of one (1) business day out of the $252$ in a year, minus the $1$ that stands for the value itself:

$$\text{daily variation} = (1 + \text{index value})^{1/252} - 1$$

#### 2.2.5 Index percentage and index factor

The index factor is the multiplier that an [index](#224-index-and-index-values) contributes to a calculation between two (2) dates. It says how much the index grew between them: with an [index percentage](#2251-index-percentage-and-period-factor) of $100$ per cent, which counts the whole growth of the index, an index factor of $1.05$ means that the index rose $5$ per cent.

The time between the two (2) dates, of which the start date counts and the end date does not, is made of [index periods](#224-index-and-index-values), each of them a month or a business day. Each index period contributes a [period factor](#2251-index-percentage-and-period-factor): a month in which the index grew $2$ per cent contributes $1.02$ when all of that growth counts. An index period grows a value that already contains the growth of the one before it, as each year of [compound interest](#221-compound-interest-and-effective-annual-rates) does, so the index factor is the product of the period factors:

$$\text{index factor} = \prod \text{period factor}$$

A [fixed-rate](#231-categories) [security](#211-loan-and-security) is a security without an index, so its index factor is $1$.

The three (3) parts below explain how each period factor is made, where the index factor enters the calculation, and which dates it accepts.

##### 2.2.5.1 Index percentage and period factor

The index percentage is the percentage of an [index](#224-index-and-index-values) that remunerates a [security](#211-loan-and-security). It exists in the [floating-rate](#231-categories) and the [hybrid](#231-categories) securities, the two (2) categories of securities with an index, and is often $100$ per cent.

The percentage applies to one (1) [index period](#224-index-and-index-values) at a time, which is a month or a business day. How much the index grew in that period is its [variation](#224-index-and-index-values). The market applies the percentage in this way to the [DI rate](#224-index-and-index-values), day by day, and finmathly does the same for every index, the [IPCA](#224-index-and-index-values) included.

The period factor of an index period is the number by which that period multiplies a value. The index percentage multiplies the variation before the $1$ that stands for the value itself is added:

$$\text{period factor} = 1 + \text{index percentage} \cdot \text{variation}$$

Take two (2) months with variations of $0.02$ and $0.01$, and an index percentage of $100$ per cent, which changes no variation. The period factors are $1.02$ and $1.01$. The second month grows a value that the first already made grow, so the two (2) factors are multiplied. Their product, $1.02 \cdot 1.01 = 1.0302$, is the [index factor](#225-index-percentage-and-index-factor), the growth of the index over the two (2) months.

With an index percentage of $50$ per cent, only half of each variation counts. The period factors are then $1.01$ and $1.005$, and the index factor is $1.01 \cdot 1.005 = 1.01505$.

A period factor less than or equal to $0$ is rejected, as listed in [4.6.5](#465-rejected-price-queries-and-calculations).

##### 2.2.5.2 Index factor application

The [index factor](#225-index-percentage-and-index-factor) enters the calculation in one (1) of two (2) places. The index factor application is the rule that says which one. It belongs not to the [index](#224-index-and-index-values) but to the [modality](#232-modalities). The index factor multiplies one (1) of two (2) things:

1. the [outstanding face value](#216-outstanding-face-value-vne) (VNe) without the correction of an index. Inflation indexes such as the [IPCA](#224-index-and-index-values) usually work this way. So does the Selic rate, a rate of loans of one (1) day, in the [LFT](#232-modalities);
2. the [rate factor](#223-contractual-rate-and-rate-factor). The DI rate, the rate at which banks lend to each other for one (1) day, usually works this way.

The place decides what the growth of the index is. In the first one, it corrects the [face value](#213-face-value-and-face-value-at-issue-vne), which is called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment), as explained in [2.2.6](#226-adjustment-factor-and-monetary-adjustment), and in the second one it is interest, as explained in [2.2.8](#228-compounding-factor-of-a-security).

##### 2.2.5.3 Lag, monthly anniversaries and partial months

A [monthly index number](#224-index-and-index-values), such as the [IPCA](#224-index-and-index-values), has one (1) value a month, but the dates of a [security](#211-loan-and-security) fall on any day. Something must therefore say which months lie between two (2) dates, which values those months use, and what to do with a part of a month. Three (3) rules answer these questions, in this order: the monthly anniversaries, the lag and the rule of partial months.

The rules serve the [index factor](#225-index-percentage-and-index-factor) between two (2) dates. They are not needed for a [daily rate](#224-index-and-index-values), such as the DI rate, which has one (1) value for each [business day](#222-day-count-conventions-and-holiday-calendar) and always compounds by business day, out of the $252$ in a year.

The first rule is where the months start. They are counted from a date of the security, which depends on what the growth of the index does, as explained in [2.2.5.2](#2252-index-factor-application):

1. when it corrects the [face value](#213-face-value-and-face-value-at-issue-vne), the months start on the [adjustment start date](#212-dates);
2. when it counts as interest, they start on the [compounding start date](#212-dates).

A month counted from 15 January ends on 15 February, and the next one on 15 March. When the day does not exist, as 31 February, the last day of that calendar month takes its place. The dates that start or end these months are the monthly anniversaries of the date from which the months are counted, and that date is the first of them.

The second rule is the lag, the distance between a date and the month whose [index value](#224-index-and-index-values) it uses. finmathly applies to every monthly index number the lag that the Treasury uses for the [NTN-B](#232-modalities): each date uses the index value of the month before its own. For example, the month from 15 January to 15 February uses the index values of December and January, so its [variation](#224-index-and-index-values) is the index value of January divided by that of December, minus $1$.

The third rule is about a partial month, which two (2) dates may have between them. The market prorates the index, that is, takes only a part of the variation of the month: it raises $1$ plus the variation of the month to the fraction of the month elapsed. While that variation is not yet published, the market uses a projection of it.

finmathly does not prorate a partial month, so only whole months are accepted. Both the start and the end of the index factor of a monthly index number must therefore fall on a monthly anniversary. A date that does not is rejected, as listed in [4.6.3](#463-rules-of-a-security) for the registration of a security and in [4.6.5](#465-rejected-price-queries-and-calculations) for a calculation. A security indexed to a monthly index number therefore has a [par unit price](#243-par-unit-price-pu-par) (PU par) only on those anniversaries.

#### 2.2.6 Adjustment factor and monetary adjustment

Monetary adjustment corrects the [principal](#211-loan-and-security) by an [index](#224-index-and-index-values). With an inflation index, such as the [IPCA](#224-index-and-index-values), it keeps the value of the principal over time. With an interest rate, it is what the investor earns. That is the case of the [LFT](#232-modalities), a bond of the Brazilian government whose principal grows by the Selic rate, a rate of loans of one (1) day.

The index enters a calculation as a multiplier, the [index factor](#225-index-percentage-and-index-factor). It makes the correction when it multiplies the [outstanding face value](#216-outstanding-face-value-vne) (VNe). The index factor is then called the adjustment factor, measured from the [adjustment start date](#212-dates) to the [date being calculated](#212-dates). The change that the adjustment factor makes to the outstanding face value (VNe) is the monetary adjustment.

When the index factor multiplies the [rate factor](#223-contractual-rate-and-rate-factor) instead, it keeps its name and becomes part of the [compounding factor of the security](#228-compounding-factor-of-a-security). Only a [security](#211-loan-and-security) whose index factor multiplies the outstanding face value (VNe) has monetary adjustment, and only such a security has an adjustment start date.

The adjustment factor is therefore $1$, and changes nothing, in every other security: one without an index, and one whose index factor multiplies the rate factor.

One (1) security shows a limit of finmathly in this calculation. The Selic rate has a value for each [business day](#222-day-count-conventions-and-holiday-calendar), so the adjustment factor of an LFT needs to know which days since its adjustment start date were [business days](#222-day-count-conventions-and-holiday-calendar). finmathly takes the holidays from a calendar that starts in 2001, and the monetary adjustment of the LFT runs from 1 July 2000. An LFT can be registered, because its registration counts no business day, but its price is not calculated.

#### 2.2.7 Adjusted face value (VNA)

The adjusted face value (VNA) is the [face value](#213-face-value-and-face-value-at-issue-vne) on a given date, with its [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). It is the amount on which [interest](#221-compound-interest-and-effective-annual-rates) is calculated, and what the issuer would repay on that date. Its formula starts from the [outstanding face value](#216-outstanding-face-value-vne) (VNe), what is still to be repaid, without the correction. The [adjustment factor](#226-adjustment-factor-and-monetary-adjustment), which carries the correction of the index since the adjustment started, multiplies that value:

$$\text{adjusted face value} = \text{outstanding face value} \cdot \text{adjustment factor}$$

An outstanding face value (VNe) of $1000$ and an adjustment factor of $1.05$, for example, give an adjusted face value (VNA) of $1050$. In a security without monetary adjustment, the adjustment factor is $1$, so the two (2) values are equal.

An [amortization](#214-amortizations) repays its part of the face value with the same correction. The adjusted amortized face value is the [amortized face value](#214-amortizations), the part that the amortization repays, with its monetary adjustment, and it is the amount that the amortization pays:

$$\text{adjusted amortized face value} = \text{amortized face value} \cdot \text{adjustment factor}$$

The [final amortization](#214-amortizations) repays the whole outstanding face value (VNe), so its adjusted amortized face value is the adjusted face value (VNA).

#### 2.2.8 Compounding factor of a security

The [compounding factor](#221-compound-interest-and-effective-annual-rates) of a [security](#211-loan-and-security) is the number that multiplies its [adjusted face value](#227-adjusted-face-value-vna) (VNA) to add to it the [interest](#221-compound-interest-and-effective-annual-rates) that this value earned. It always includes the [rate factor](#223-contractual-rate-and-rate-factor). A security may also have an [index](#224-index-and-index-values), such as inflation, from which an [index factor](#225-index-percentage-and-index-factor) comes. The [index factor application](#2252-index-factor-application) says whether the compounding factor of that security includes the index factor. The compounding factor therefore has two (2) forms:

1. for a security without an index, or whose index factor multiplies the [outstanding face value](#216-outstanding-face-value-vne) (VNe), it is the rate factor alone, $\text{compounding factor} = \text{rate factor}$;
2. for a security whose index factor multiplies the rate factor, it is the product of the two (2), $\text{compounding factor} = \text{rate factor} \cdot \text{index factor}$.

In the first form, the index of a security is not lost. Its index factor is the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment), which already enters the adjusted face value (VNA), as explained in [2.2.7](#227-adjusted-face-value-vna).

The compounding factor is measured over the current [interest period](#215-events-and-interest-periods). It runs from the start of that period to the [date being calculated](#212-dates), so it is $1$ when the period starts, and what it includes makes it change along the period. The adjustment factor does not follow the interest periods: it runs from the [adjustment start date](#212-dates) to the date being calculated.

A source of interest is what can make the compounding factor of a security differ from $1$, so that interest accrues. There are two (2) sources of interest: (i) a [contractual rate](#223-contractual-rate-and-rate-factor); and (ii) an index factor that multiplies the rate factor. A security without either has a compounding factor of $1$, so no interest accrues.

### 2.3 Kinds of securities

finmathly groups [securities](#211-loan-and-security) in two (2) ways: the [categories](#231-categories) group them by how they are remunerated, and the [modalities](#232-modalities) hold the rules shared by a kind of security, its category included.

#### 2.3.1 Categories

finmathly classifies [securities](#211-loan-and-security) into three (3) categories by how they are remunerated. The category decides what finmathly asks of a security, such as whether it has an [index](#224-index-and-index-values), and comes from the [modality](#232-modalities) of the security. The categories are:

1. a fixed-rate security is a security without an [index](#224-index-and-index-values), so all its [payments](#215-events-and-interest-periods) are known at issue. It is remunerated only by its [contractual rate](#223-contractual-rate-and-rate-factor), if it has one, or by the difference between its [price](#24-calculations) and the [face value](#213-face-value-and-face-value-at-issue-vne) it repays;
2. a floating-rate security is remunerated by a percentage of an index, often $100$ per cent, without a contractual rate;
3. a hybrid security is remunerated by a percentage of an index, often $100$ per cent, and by a contractual rate. How the two (2) combine is explained in [2.2.5.2](#2252-index-factor-application).

The names follow those of the Brazilian market, prefixado, pós-fixado and híbrido, but the line between them is a convention of finmathly. In the market, a hybrid security is usually one indexed to inflation plus a rate. A security that pays the [DI rate](#224-index-and-index-values) plus a rate is usually called a floating-rate security with a spread, the name of that added rate. finmathly calls hybrid every security with both an index and a contractual rate.

The contractual remuneration of a security is what its contract sets to remunerate it: a contractual rate, an index or both. Every security without an index is fixed-rate, so the only security without a contractual remuneration is a fixed-rate security without a contractual rate, such as the [LTN](#232-modalities), a bond of the Brazilian government that makes no payment before maturity. The contract of such a security sets the face value that it repays, and nothing that makes that value grow.

#### 2.3.2 Modalities

A modality holds the rules shared by a kind of [security](#211-loan-and-security). For example, the NTN-B is a kind of bond of the Brazilian [Treasury](#212-dates). Every NTN-B follows the same modality, and each NTN-B, such as the one maturing in 2031, is a security of that modality. A modality defines six (6) things:

1. the [category](#231-categories), how its securities are remunerated;
2. the [index factor application](#2252-index-factor-application), that is, where the [index factor](#225-index-percentage-and-index-factor) applies, when its securities have an index;
3. whether there is a [contractual rate](#223-contractual-rate-and-rate-factor);
4. the [day count conventions](#222-day-count-conventions-and-holiday-calendar);
5. the [input limit and the cut rules](#25-cut-rules), which set how many decimal places a value may have;
6. which [event types](#215-events-and-interest-periods) are allowed.

Four (4) bonds of the Treasury, each with a modality of its own, serve as examples in [section 2](#2-business-domain-fixed-income-mathematics):

1. the LTN is [fixed-rate](#231-categories), without a contractual rate, and makes no payment before maturity;
2. the NTN-F is fixed-rate, with a contractual rate, and pays a coupon, a payment of [interest](#221-compound-interest-and-effective-annual-rates), every six (6) months;
3. the LFT is [floating-rate](#231-categories), indexed to the [Selic rate](#224-index-and-index-values), and makes no payment before maturity;
4. the NTN-B is hybrid, indexed to the [IPCA](#224-index-and-index-values) and with a contractual rate, and pays a coupon every six (6) months.

A modality sets up to two (2) day count conventions, of the four (4) of [2.2.2](#222-day-count-conventions-and-holiday-calendar):

1. the convention of the contractual rate, which can be any of them and exists only when the modality has a contractual rate;
2. the convention of the [market rate](#244-unit-price-pu-and-market-rate). It can be any of the three (3) that count a year as a fixed number of days. It exists only for fixed-rate modalities, the only ones whose price at the market rate finmathly calculates.

The event types that a modality allows depend on whether its securities have a [source of interest](#228-compounding-factor-of-a-security). There are two (2): a contractual rate, and an [index](#224-index-and-index-values) whose growth counts as interest, and not as a correction of the [face value](#213-face-value-and-face-value-at-issue-vne). A modality without one allows no [interest payment](#215-events-and-interest-periods) and no [interest capitalization](#215-events-and-interest-periods) in the [event schedule](#215-events-and-interest-periods), because there is no interest to pay or to add. Two (2) kinds of modality have no source of interest:

1. a fixed-rate modality without a contractual rate, whose securities also have no index, as that of the LTN. Its securities earn only the difference between their price and the face value they repay;
2. a floating-rate modality in which the index corrects the face value, as that of the LFT. The growth of the index is then [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment), the name of that correction, and not interest. Its securities are remunerated only by the growth of their face value.

Being without a contractual rate is therefore not the same as being without a source of interest. A floating-rate modality whose securities are indexed to the [DI rate](#224-index-and-index-values) is without a contractual rate too, but the growth of that index usually counts as interest, so the index is its source of interest. [2.2.5.2](#2252-index-factor-application) explains the two (2) places where an index may enter.

A fixed-rate modality without a contractual rate is also without a [contractual remuneration](#231-categories), which is a contractual rate, an index or both. Such a modality allows no [intermediate amortization](#214-amortizations) either: its securities repay their [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) whole at maturity.

### 2.4 Calculations

finmathly calculates two (2) prices of one (1) [unit](#211-loan-and-security) of a [security](#211-loan-and-security). The [par unit price](#243-par-unit-price-pu-par) (PU par) is its value under the rules of its contract. The [unit price](#244-unit-price-pu-and-market-rate) (PU) is its value at the rate that a buyer requires. Not every security has both. This section builds them step by step, in this order:

1. the [accrued interest](#241-accrued-interest-and-kept-interest) is the interest that the security has earned and that was neither paid nor added to the [face value](#213-face-value-and-face-value-at-issue-vne) yet;
2. the [payment schedule](#242-payment-schedule) says how much the security pays on each date, that interest included;
3. the par unit price (PU par) is what the issuer owes on a date: what remains of the face value, and that interest;
4. the unit price (PU) is the sum of the future payments, each converted to what it is worth on the date of the price at the rate that the buyer requires.

#### 2.4.1 Accrued interest and kept interest

The accrued interest is all the [interest](#221-compound-interest-and-effective-annual-rates) that a [security](#211-loan-and-security) has earned and that has been neither paid nor capitalized, that is, added to the [face value](#213-face-value-and-face-value-at-issue-vne), yet. It is measured from the start of the current [interest period](#215-events-and-interest-periods), that is, from the last date on which interest was paid or capitalized, or from the [compounding start date](#212-dates) when it never was. On the date of an [interest payment](#215-events-and-interest-periods), it is what that payment pays, and on the [calculation date](#212-dates) it is included in the [par unit price](#243-par-unit-price-pu-par) (PU par). It comes from the face value that is still owed and, sometimes, from a part of it already repaid.

The interest of the face value still owed accrues on the [adjusted face value](#227-adjusted-face-value-vna) (VNA). Some securities follow an [index](#224-index-and-index-values), such as inflation, that corrects this value, and the adjusted face value (VNA) already includes that correction, called [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). Multiplying it by the [compounding factor of the security](#228-compounding-factor-of-a-security) gives that value with its interest. The interest alone is what the multiplication adds, so the formula subtracts $1$, which stands for the value itself, from the factor:

$$\text{interest on the adjusted face value} = \text{adjusted face value} \cdot (\text{compounding factor} - 1)$$

For example, an adjusted face value (VNA) of $1000$ and a compounding factor of $1.05$ give an interest of $50$. When the security has monetary adjustment, that correction is not counted as interest, because it changes the principal, as explained in [2.2.6](#226-adjustment-factor-and-monetary-adjustment). The interest is still calculated on the corrected value, so it grows with the correction too.

What happens to this interest on the date of an [event](#215-events-and-interest-periods) depends on the event:

1. an interest payment pays it;
2. an [interest capitalization](#215-events-and-interest-periods) adds it, without its monetary adjustment, to the [outstanding face value](#216-outstanding-face-value-vne) (VNe), as shown in [2.4.2](#242-payment-schedule);
3. an [intermediate amortization](#214-amortizations) does neither, so the interest keeps accruing until the end of its interest period.

The third case creates a problem. The amortization repays only its [adjusted amortized face value](#227-adjusted-face-value-vna), the part of the face value that it repays, with monetary adjustment. When no interest payment or interest capitalization falls on the same date, nothing settles the interest that this part has earned. The next interest payment or interest capitalization is calculated on the adjusted face value (VNA) that remains, which no longer includes the part repaid, so the interest of that part would be lost.

finmathly solves this with a rule of its own. On the amortization date, it splits the interest of the interest period in two (2) parts:

1. the kept interest, the interest that the amortized part accrued from the start of the interest period up to the amortization date;
2. the interest on the adjusted face value (VNA) that remains, which keeps accruing from the start of the interest period, as before.

The kept interest is calculated as any interest is, on the value that earned it, which is the adjusted amortized face value. On the amortization date it is:

$$\text{kept interest} = \text{adjusted amortized face value} \cdot (\text{compounding factor} - 1)$$

The kept interest remains part of the debt, which is what the [issuer](#211-loan-and-security) still owes, so it grows like the rest of the debt until it is settled. On a later date, it is multiplied by the growth of the compounding factor and by that of the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment). The adjustment factor is the multiplier of the monetary adjustment, and it is $1$ in a security without it. The growth of a factor is its value on that date divided by its value on the amortization date. Both values are measured from the same start, so the division leaves only what the factor grew after the amortization:

$$\text{kept interest on a date} = \text{kept interest on the amortization date} \cdot \text{growth of the compounding factor} \cdot \text{growth of the adjustment factor}$$

Take a security without monetary adjustment, with an adjusted face value (VNA) of $1000$. Its compounding factor is $1$ at the start of the interest period and grows with time: it is $1.05$ on the date of an amortization and $1.10$ on a later date, some months after it.

The amortization repays $200$. Up to that date, this part earned $200 \cdot (1.05 - 1) = 10$, which is the kept interest. From the amortization to the later date, the factor goes from $1.05$ to $1.10$, a growth of $1.10 / 1.05$, about $1.0476$. The kept interest on the later date is therefore $10 \cdot 1.0476$, about $10.48$.

When several amortizations fall in the same interest period, each one keeps its own interest, grown from its own date, and the kept interest is their sum.

The accrued interest is then the sum of the two (2) parts, and the kept interest is $0$ when there is none:

$$\text{accrued interest} = \text{interest on the adjusted face value} + \text{kept interest}$$

In the same case, the $800$ that remain have earned $800 \cdot (1.10 - 1) = 80$, so the accrued interest is about $90.48$. The next interest payment pays all of it, or the next interest capitalization capitalizes all of it, and a new interest period then starts with no accrued interest.

When an amortization falls on the same date as an interest payment or an interest capitalization, no interest is kept. The interest payment or interest capitalization is processed first, and the amortization after it. The interest of that date therefore accrues on the adjusted face value (VNA) before the amortization, and all of it is paid or capitalized, that of the amortized part included.

finmathly does not accept an interest payment and an interest capitalization on the same date, as listed in [4.6.3](#463-rules-of-a-security). Each one settles all the accrued interest and starts a new interest period, so the two (2) would give opposite instructions for the same interest, and the second would find none to settle.

Interest can also be negative. When the compounding factor is less than $1$, the interest on the adjusted face value (VNA) is negative, and so is the accrued interest, unless a positive kept interest makes up for it. A negative interest payment means that the [investor](#211-loan-and-security) pays the issuer. Two (2) things can bring the compounding factor below $1$, unless the other factor makes up for them:

1. a negative [contractual rate](#223-contractual-rate-and-rate-factor), which makes the [rate factor](#223-contractual-rate-and-rate-factor) less than $1$;
2. an [index factor](#225-index-percentage-and-index-factor) less than $1$ that multiplies the rate factor. The index factor follows the growth of an index, and an index may fall. One published as a [daily rate](#224-index-and-index-values) may have a negative rate, as long as it is greater than $-1$. One published as a monthly number may have a lower number than in the month before.

#### 2.4.2 Payment schedule

The payment schedule is the list of the [payments](#215-events-and-interest-periods) of a [security](#211-loan-and-security), which says how much one (1) unit pays on each date. The contract does not give these amounts: its [event schedule](#215-events-and-interest-periods) only says what happens on each date. finmathly calculates the payments by processing the [events](#215-events-and-interest-periods) in date order, and each event starts from the [outstanding face value](#216-outstanding-face-value-vne) (VNe), the [face value](#213-face-value-and-face-value-at-issue-vne) without [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment), left by the previous one. Monetary adjustment is the correction of the face value by an [index](#224-index-and-index-values), such as an inflation index, as explained in [2.2.6](#226-adjustment-factor-and-monetary-adjustment). The result of a calculation of the [unit price](#244-unit-price-pu-and-market-rate) (PU) shows only the payments after the [calculation date](#212-dates), since they alone enter that price.

The events of a date form a single payment: the interest paid, if any, plus the [adjusted amortized face value](#227-adjusted-face-value-vna), if any, the part of the face value repaid, with its monetary adjustment:

$$\text{payment} = \text{interest paid} + \text{adjusted amortized face value}$$

The interest paid is all the [accrued interest](#241-accrued-interest-and-kept-interest) of that date, the interest earned and neither paid nor added to the face value yet.

The next event needs to know what remains of the face value after this one. An amortization subtracts from the outstanding face value (VNe) its [amortized face value](#214-amortizations), the part that it repays. An [interest capitalization](#215-events-and-interest-periods) adds to it the interest of that date, divided by the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment):

$$\text{new outstanding face value} = \text{outstanding face value} + \frac{\text{capitalized interest}}{\text{adjustment factor}} - \text{amortized face value}$$

The division removes the monetary adjustment from the capitalized interest. That interest is calculated on the [adjusted face value](#227-adjusted-face-value-vna) (VNA), the outstanding face value (VNe) already multiplied by the adjustment factor, so its amount is multiplied by that factor too. The outstanding face value (VNe) is kept without the adjustment, and the adjustment factor adds it back on every date. With an adjustment factor of $1.05$, for example, a capitalized interest of $52.50$ adds $50$ to the outstanding face value (VNe).

A date that has only an interest capitalization pays nothing, so it is not in the payment schedule. Its event is still processed, and it changes the outstanding face value (VNe) for the events after it. Positive interest raises that value, and negative interest, which a negative rate can cause, lowers it, as explained in [2.4.1](#241-accrued-interest-and-kept-interest).

At maturity, the two (2) implicit events of [2.1.5](#215-events-and-interest-periods), which the event schedule does not list, settle the whole debt: the [interest payment](#215-events-and-interest-periods) pays the accrued interest, and the [final amortization](#214-amortizations) repays the adjusted face value (VNA). The outstanding face value (VNe) then reaches zero.

Some schedules cannot be calculated. An [intermediate amortization](#214-amortizations) repays only part of the face value, but the values of a calculation can make it leave a zero or negative outstanding face value (VNe), or a negative debt. The security is still registered, and the [calculation service](#323-read-side-the-calculation-service) rejects a calculation that processes such an amortization, as listed in [4.6.5](#465-rejected-price-queries-and-calculations). The usual causes are three (3):

1. an interest capitalization in the schedule, with which an amortization may repay all that remains, or more;
2. a [compounding factor](#228-compounding-factor-of-a-security) less than $1$. This factor is what a value is multiplied by to include its interest, so below $1$ the interest is negative. What this amortization adds to the [kept interest](#241-accrued-interest-and-kept-interest) is then negative too, and may make the kept interest negative. When its size exceeds the rest of the debt, the two (2) together are below zero;
3. the [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule). It can have this effect with any compounding factor and without an interest capitalization.

The first cause depends on the [amortization base](#214-amortizations). An amortization on the outstanding face value (VNe) repays a fraction less than $1$ of it, so, before its amortized face value is cut, it never repays all of it. An amortization on the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) repays a fixed part of it, while an interest capitalization changes the outstanding face value (VNe) from which that part is subtracted: positive interest raises it, and negative interest lowers it.

In a schedule without an interest capitalization, the [amortization fractions](#214-amortizations) on the face value at issue (VNE) must add up to less than $1$, as listed in [4.6.3](#463-rules-of-a-security), because the whole is repaid only by the final amortization, at maturity. With an interest capitalization, positive interest can raise the outstanding face value (VNe), so that limit does not apply. Whether such an amortization finds enough outstanding face value (VNe) left then depends on the interest capitalized before it.

#### 2.4.3 Par unit price (PU par)

The par unit price (PU par) is what the [issuer](#211-loan-and-security) of a [security](#211-loan-and-security) owes for one (1) [unit](#211-loan-and-security) on the [calculation date](#212-dates), under the rules of the contract. When the security also has a [unit price](#244-unit-price-pu-and-market-rate) (PU), the two (2) are compared, as explained in [2.6](#26-reading-a-price-par-premium-and-discount).

What the issuer owes changes with time, even when nothing is paid, through [interest](#221-compound-interest-and-effective-annual-rates), [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment) or both. The interest accrues along each [interest period](#215-events-and-interest-periods). That period starts on the [compounding start date](#212-dates), or when interest is paid or added to the [face value](#213-face-value-and-face-value-at-issue-vne), and ends the next time that this happens, or at maturity. The monetary adjustment corrects the face value by an [index](#224-index-and-index-values). Each payment to the [investor](#211-loan-and-security) then takes out of the price what was paid.

On the calculation date, the issuer owes two (2) things for each unit:

1. the [adjusted face value](#227-adjusted-face-value-vna) (VNA), which is what remains of the face value, with its monetary adjustment when there is one;
2. the [accrued interest](#241-accrued-interest-and-kept-interest), which was earned in the current interest period and has been neither paid nor added to the face value yet.

One (1) part of that interest comes from the adjusted face value (VNA) itself. The [compounding factor](#228-compounding-factor-of-a-security) of the security is the number that adds this interest to it: a factor of $1.10$ means a growth of $10\%$. Multiplying the adjusted face value (VNA) by the compounding factor therefore gives, at once, that value and its interest. In a security that earns no interest, the factor is $1$.

The other part comes from what was already repaid. An [amortization](#214-amortizations) repays a part of the face value. When no interest is paid or added to the face value on the same date, the interest of that part is left to be paid, or added to the face value, later. This is the [kept interest](#241-accrued-interest-and-kept-interest). The adjusted face value (VNA) no longer includes the part repaid, so its interest must be added separately, and it is $0$ when there is none:

$$\text{par unit price} = \text{adjusted face value} \cdot \text{compounding factor} + \text{kept interest}$$

An example shows the two (2) parts of the interest. The compounding factor is not a fixed number: it is $1$ at the start of each interest period and changes along it. Take a unit with an adjusted face value (VNA) of $1000$, without monetary adjustment, and an amortization of $200$ on a date with no other [event](#215-events-and-interest-periods). The factor is $1.05$ on that date and $1.10$ on the calculation date, some months later in the same interest period.

Up to the amortization, the $200$ repaid earned $200 \cdot (1.05 - 1) = 10$. The $1$ is subtracted because it stands for the value itself, and the rest of the factor for its interest. The issuer still owes these $10$, so they grow like the rest of the debt, but only from the amortization on.

Both values of the factor are measured from the start of the interest period, so dividing one by the other leaves only the growth between the two (2) dates: $1.10 / 1.05$, about $1.0476$. The kept interest is then $10 \cdot 1.0476$, about $10.48$.

The adjusted face value (VNA) is now $800$, since $200$ were repaid. The par unit price (PU par) is therefore $800 \cdot 1.10 + 10.48 = 890.48$: $800$ of face value, $80$ of its interest and $10.48$ of kept interest.

Not every security has this price. The contract must set how the security earns, by a [contractual rate](#223-contractual-rate-and-rate-factor), an index or both. The contract of an [LTN](#232-modalities) sets only the face value that it repays at maturity, and nothing that makes that value grow until then. Such a security has no par unit price (PU par), and its unit price (PU) is compared instead with its [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE).

The calculation date may also be the date of an event, such as an [interest payment](#215-events-and-interest-periods) or an amortization. The par unit price (PU par) is then the value after the events of that date. On the date of an interest payment, for example, the interest just paid is no longer in the price. The unit price (PU) follows the same rule, and counts only the payments after the calculation date.

For the same reason, the calculation date is never the [maturity date](#212-dates): nothing remains after the payments of that date, so both prices would be $0$.

When the security has an index, the growth of that index is part of the price: it enters through the adjusted face value (VNA) or through the compounding factor, as explained in [2.2.5.2](#2252-index-factor-application).

finmathly refuses to calculate this price in some cases. A security that follows a [monthly index number](#224-index-and-index-values), for example, has it only when the calculation date falls on a [monthly anniversary](#2253-lag-monthly-anniversaries-and-partial-months). All the cases are listed in [4.6.5](#465-rejected-price-queries-and-calculations).

With the price, the [API](#38-api) also returns its components, so that the user can check the calculation. They are the three (3) values that the formula joins, and those from which the adjusted face value (VNA) and the compounding factor come. The kept interest is returned as a single number, without the amortizations that produced it.

#### 2.4.4 Unit price (PU) and market rate

The unit price (PU) is the value of one (1) [unit](#211-loan-and-security) on the [calculation date](#212-dates) at a given market rate, the yearly rate that a buyer requires to earn on the money paid. It says how much the unit is worth to that buyer. The market rate is not part of the contract and may change from one trade to the next, so finmathly does not record it: the user supplies it with each calculation of this price. Like every other rate, it is an [effective annual rate](#221-compound-interest-and-effective-annual-rates).

The unit price (PU) is the sum of the present values of the future [payments](#215-events-and-interest-periods), those after the calculation date, where $j$ numbers the payments:

$$\text{unit price} = \sum_j \text{present value}_j$$

The [present value](#221-compound-interest-and-effective-annual-rates) of a payment is what that payment is worth on the calculation date. It is the payment discounted at the market rate, that is, divided by the [compounding factor](#221-compound-interest-and-effective-annual-rates) of that rate, the number by which money grows at it from the calculation date to the date of the payment. The factor is the denominator below:

$$\text{present value}_j = \frac{\text{payment}_j}{(1 + \text{market rate})^{\text{term in years}_j}}$$

The [term in years](#221-compound-interest-and-effective-annual-rates) of a payment runs from the calculation date to the date of that payment, and is given by the [day count convention](#222-day-count-conventions-and-holiday-calendar) of the market rate, the rule that turns days into years. The [modality](#232-modalities) sets it.

That convention is always one whose year has a fixed number of days, such as $252$ [business days](#222-day-count-conventions-and-holiday-calendar). The only other one, [business days over 2 times the semiannual interest period](#222-day-count-conventions-and-holiday-calendar), takes its year from the current [interest period](#215-events-and-interest-periods), so it measures only the time inside that period. A payment may come several interest periods after the calculation date, and that convention could not give its term.

The [contractual rate](#223-contractual-rate-and-rate-factor) can use it, because its interest is calculated inside one (1) interest period at a time. A [security](#211-loan-and-security) may therefore count the days of its two (2) rates by different conventions. The [NTN-F](#232-modalities), for example, uses business days over 2 times the semiannual interest period for its contractual rate and $252$ business days a year for its market rate.

A [fixed-rate](#231-categories) security is one without an index, and some of them have no contractual rate either, only an amount to repay. Such a security has a single payment: the [final amortization](#214-amortizations), which repays the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) at maturity. Its modality allows no other payment, as explained in [2.3.2](#232-modalities). The sum has only one (1) term, so the same formula becomes shorter: the unit price (PU) is the face value at issue (VNE) discounted from the [maturity date](#212-dates) to the calculation date:

$$\text{unit price} = \frac{\text{face value at issue}}{(1 + \text{market rate})^{\text{term in years}}}$$

With an [index](#224-index-and-index-values), the future payments depend on [index values](#224-index-and-index-values) not yet published, so they cannot be calculated from the contract alone. Only fixed-rate securities have every future payment known in advance, as explained in [2.3.1](#231-categories), and they are the only ones whose unit price (PU) finmathly calculates.

The market prices a security with an index by rules that differ for each index. The [Treasury](#212-dates), in its [calculation methodology↗](https://cdn.tesouro.gov.br/sistemas-internos/apex/producao/sistemas/thot/arquivos/publicacoes/26310_1658601/Metodologia%20de%20Calculo%20-%20290424.pdf), for example, prices its bonds with an index in ways such as these:

1. an [NTN-B](#232-modalities), indexed to inflation, from a rate that the buyer requires above inflation;
2. an [LFT](#232-modalities), indexed to the Selic rate, the rate of loans of one (1) day backed by government bonds, from a rate over or under it.

It turns that rate into a quote, which is a percentage. It then multiplies the quote by the [adjusted face value](#227-adjusted-face-value-vna) (VNA).

finmathly does not define these rules: leaving out the unit price (PU) of a security with an index is a limit that finmathly chose, which keeps the model small, as listed in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt).

The market rate may be negative. The [calculation service](#323-read-side-the-calculation-service) rejects a market rate less than or equal to $-1$, as listed in [4.6.5](#465-rejected-price-queries-and-calculations). The formula divides by $(1 + \text{market rate})^{\text{term in years}}$, and that power is a real number greater than $0$ for every term only when $1 + \text{market rate}$ is greater than $0$.

### 2.5 Cut rules

A calculation produces numbers with more decimal places than a price needs, so finmathly can cut them to a fixed number of places. Cutting at every step and cutting only at the end give different results, so it also matters at which point of the calculation a value is cut. A cut rule therefore says three (3) things: (i) whether a value is rounded, truncated or left uncut; (ii) at how many places, when it is cut; and (iii) where the rule applies.

This section explains the two (2) ways to cut a value, the stages of a calculation at which finmathly limits or cuts the decimal places, and why a price may then differ from the official one.

#### 2.5.1 Rounding and truncation

A price needs a fixed number of decimal places, and a calculation gives more. The cut brings a number to that fixed number of places, in one (1) of two (2) ways:

1. rounding, which keeps the nearest value and, in a tie, the one farther from zero. At two (2) places, $2.6789$ becomes $2.68$, and the tie $2.675$ also becomes $2.68$;
2. truncation, which drops the extra places. At two (2) places, $2.6789$ becomes $2.67$.

A value may also be left uncut, with every place that the calculation gives it.

The methodologies of the [Treasury](#212-dates) and of ANBIMA, the Brazilian Financial and Capital Markets Association, cited in [2.4.4](#244-unit-price-pu-and-market-rate) and in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), also round and truncate. These documents do not name the rule for a tie, so this one is a choice of finmathly.

#### 2.5.2 Input limit, intermediate cut rule and output cut rule

finmathly cuts values by [cut rules](#25-cut-rules), which say how a value is cut, at how many places and where. The point of the calculation at which a value is cut changes the result, so finmathly divides a calculation into three (3) stages, from what the user types to the price. Each stage has at most one (1) rule, set by the [modality](#232-modalities):

1. the input is every decimal that the user types, when registering a [security](#211-loan-and-security) or asking for a price: the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE), the [contractual rate](#223-contractual-rate-and-rate-factor), the [index percentage](#2251-index-percentage-and-period-factor), the [amortization fraction](#214-amortizations) and the [market rate](#244-unit-price-pu-and-market-rate). Its rule is the input limit, a maximum number of decimal places, above which a value is refused. The limit refuses a value instead of cutting it, so it is not a cut rule. When the modality sets no limit, only the maximum length of a number in the API, explained in [3.9.1](#391-values-in-the-api-and-in-the-messages), limits its places;
2. the intermediate stage is every value calculated on the way to a price. Examples are the [term in years](#221-compound-interest-and-effective-annual-rates), the [variations](#224-index-and-index-values), the factors, the [outstanding face value](#216-outstanding-face-value-vne) (VNe), the [adjusted face value](#227-adjusted-face-value-vna) (VNA), the interest and the [present values](#221-compound-interest-and-effective-annual-rates), what each payment is worth on the date of the price. All of them are cut by the same rule, the intermediate cut rule: rounded or truncated at a number of decimal places, or left uncut;
3. the output is the [par unit price](#243-par-unit-price-pu-par) (PU par) and the [unit price](#244-unit-price-pu-and-market-rate) (PU). Both are cut by the same rule, the output cut rule: rounded or truncated at a number of decimal places, or left uncut.

The paragraphs below detail the three (3) stages in this order.

At every stage, the places are counted in the decimal form in which every rate, percentage and fraction is written, as explained in [2](#2-business-domain-fixed-income-mathematics), so $0.135678$ has six (6) places. The input limit, when set, is at least two (2) places, because a whole percentage, such as $13\%$, has two (2) places in the decimal form, $0.13$, and a smaller limit would refuse it.

A value of the input keeps the places that it has in that form. The input limit only refuses a value with more places, and nothing completes it with zeros, so a market rate of $0.105$ under an input limit of six (6) places stays $0.105$. The zeros that the user types at the end count as places, so $0.1050000$ has seven (7) places and that limit refuses it.

[Index values](#224-index-and-index-values) are outside the input limit: they are accepted with the places that they are given, and keep them. An index serves securities of many modalities, each with its own input limit, and its values come from the source that publishes them.

At the intermediate stage, the cut rule reaches every value on the way to the price, the payments and their present values included. A rule with few places can cut a small value to $0$, such as a factor of $0.98$ truncated at zero (0) places. A calculation that would then divide by that value is rejected, as listed in [4.6.5](#465-rejected-price-queries-and-calculations), because the [calculation service](#323-read-side-the-calculation-service) never answers with a division by zero.

Some values of this stage take more than one (1) operation, so it matters at which point they are cut. A variation, how much an index grew in one (1) [index period](#224-index-and-index-values), is one (1) value, though its formula has two (2) steps. The growth of the index is calculated first, as a ratio or as a power, and $1$ is then subtracted from it. The variation is cut once, after the subtraction. Nothing inside its first step is cut on its own, not even the term in years of one (1) business day, $1/252$, that the power may have.

The [index factor](#225-index-percentage-and-index-factor) is the product of the [period factors](#2251-index-percentage-and-period-factor), one (1) for each month or business day. The product is cut each time a period factor enters it, so the next period factor multiplies a value that already has the places of the rule. ANBIMA, the Brazilian association of the financial and capital markets, does the same in its [guide for debentures↗](https://www.anbima.com.br/data/files/D2/D4/4C/72/BE46D6100FB0C4D6192BA2A8/Guia_Padronizacao_Debentures.pdf), the bonds that companies issue. It accumulates in this way the daily factors of the DI rate, the rate of loans between banks.

The intermediate cut rule can also make an [intermediate amortization](#214-amortizations) repay all that remains of the [face value](#213-face-value-and-face-value-at-issue-vne), or more. The calculation is then rejected, as explained in [2.4.2](#242-payment-schedule).

Each of these amortizations repays a fraction of a value, the [amortization base](#214-amortizations), and what it repays is the [amortized face value](#214-amortizations). That amount is subtracted from the outstanding face value (VNe), what remains to be repaid. The problem comes from the way these values are cut, and it depends on the amortization base:

1. in an amortization on the outstanding face value (VNe), the cut can bring the amortized face value up to all that remains. A fraction of $0.999996$ of an outstanding face value (VNe) of $1000.00$ gives $999.996$, which rounding at two (2) places makes $1000.00$;
2. in amortizations on the face value at issue (VNE), the cut can also bring the amortized face values above all that remains. Fractions of $0.333335$, $0.333335$ and $0.333329$ of a face value at issue (VNE) of $1000$ add up to less than $1$. Their amortized face values are $333.335$, $333.335$ and $333.329$. Rounded at two (2) places, with each tie taken away from zero as explained in [2.5.1](#251-rounding-and-truncation), they become $333.34$, $333.34$ and $333.33$, which leave an outstanding face value (VNe) of $-0.01$.

A price that is a sum, such as the unit price (PU) as the sum of the present values, adds the values already cut at the intermediate stage, and the sum is then cut by the output cut rule.

A value of the intermediate stage or of the output is never typed: it is calculated, and, when a cut rule cuts it, it is completed with zeros up to the places of that rule. A value of the intermediate stage under an intermediate cut rule of fourteen (14) places has fourteen (14) places, and a unit price (PU) under an output cut rule of six (6) places has six (6). The zeros keep the reader from taking $1004.57$ for a price cut at two (2) places when it was cut at six (6): $1004.570000$ says so.

A cut rule cuts at thirty-four (34) places at most. finmathly takes this limit from its working precision, $34$ significant digits, as explained in [5.1.3](#513-correctness-and-decimal-numbers). It is the precision of the decimal128 format of the IEEE 754 standard, which Java offers ready. A value left uncut keeps the places that the calculation gives it.

#### 2.5.3 Difference from the official price

A price calculated by finmathly may differ from the official price of the same [security](#211-loan-and-security), the one calculated by the methodology that the market publishes for it, in its last decimal places. The reason is that the methodologies of the market choose, for each kind of security, which values are cut and how each one is. finmathly has at most two (2) [cut rules](#25-cut-rules): one (1) for every value calculated on the way to the price, and one (1) for the price, as explained in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule). The Treasury methodology cited in [2.4.4](#244-unit-price-pu-and-market-rate), for example, truncates the [term in years](#221-compound-interest-and-effective-annual-rates) of an [LTN](#232-modalities), its [business days](#222-day-count-conventions-and-holiday-calendar) divided by $252$, at fourteen (14) places, and its [unit price](#244-unit-price-pu-and-market-rate) (PU) at six (6).

Having only two (2) cut rules is a choice of finmathly. Modeling a cut rule for each value would make every [modality](#232-modalities) hold as many cut rules as its calculation has values. One (1) cut rule for all the values on the way to the price keeps the model small. finmathly therefore does not promise the official price down to the last decimal place when the methodology of a security cuts each value with its own rule. Such a divergence follows from that choice, and is not a defect of the calculation.

An example shows where that difference comes from. Take a security with these rules:

1. it pays interest every six (6) months, under [business days over 2 times the semiannual interest period](#222-day-count-conventions-and-holiday-calendar), so that the term in years of a whole [interest period](#215-events-and-interest-periods) is exactly $0.5$;
2. it is without [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment);
3. its [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) is $1000$, and its [contractual rate](#223-contractual-rate-and-rate-factor) is $10\%$ a year;
4. its [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) truncates at fourteen (14) places, and its [output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) truncates at six (6).

The first value is the [rate factor](#223-contractual-rate-and-rate-factor) of an interest period, the number that carries a value over that period at the contractual rate. One (1) year multiplies a value by $1 + 0.10 = 1.10$, and the term in years is the exponent of that number, so the rate factor is $1.10^{0.5}$, which truncated at fourteen (14) places is $1.04880884817015$.

The coupon is the payment of the interest of that period. The $1$ in the rate factor stands for the face value itself, so it is subtracted, and the coupon is $1000 \cdot (1.04880884817015 - 1) = 48.80884817015000$, with zeros up to fourteen (14) places. Every other value on the way to the price is truncated at fourteen (14) places too, and only the price at six (6).

The [NTN-F](#232-modalities) follows the first three (3) of these rules, but the Treasury cuts its values by others. In the column of the NTN-F in Table 3 of the Treasury methodology cited above, the values on the way from the payments to the price are cut as follows. The Treasury:

1. rounds the semiannual interest at five (5) places, so the same coupon is $48.80885$;
2. rounds each [present value](#221-compound-interest-and-effective-annual-rates) at nine (9) places;
3. truncates the term in years from the calculation date to each payment, the business days divided by $252$, at fourteen (14) places;
4. truncates the unit price (PU) at six (6) places.

finmathly has one (1) cut rule for all the values on the way to the price, so it cannot cut each kind of value at its own number of places, as the Treasury does. The unit price (PU) of an NTN-F may therefore differ from the official one in its last decimal places.

An intermediate cut rule of five (5) places would make the gap larger. It would also cut the rate factor, to $1.04880$ if truncated, and the coupon would be $1000 \cdot (1.04880 - 1) = 48.80$, farther from the $48.80885$ of the Treasury than before.

### 2.6 Reading a price: par, premium and discount

A price alone does not say whether a [security](#211-loan-and-security) is priced above or below what its contract promises. finmathly therefore reads each [unit price](#244-unit-price-pu-and-market-rate) (PU) against a reference, a value with which it compares the price, and returns that reading with the price. The security is priced: (i) at par, when the unit price (PU) equals the reference; (ii) at a premium, when it is higher; or (iii) at a discount, when it is lower.

finmathly calculates the unit price (PU) only for [fixed-rate](#231-categories) securities, those without an [index](#224-index-and-index-values), as explained in [2.4.4](#244-unit-price-pu-and-market-rate). The reference depends on which of two (2) kinds the security is:

1. a fixed-rate security with a [contractual rate](#223-contractual-rate-and-rate-factor) is the only one with both prices, so its reference is its [par unit price](#243-par-unit-price-pu-par) (PU par);
2. a fixed-rate security without a contractual rate has no par unit price (PU par), so its reference is its [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE). It is the only amount that such a security pays, whole, at maturity, as explained in [2.3.2](#232-modalities).

For a security of the first kind, the reading depends on two (2) rates. Under the contract, the value owed grows at the contractual rate, and the payments come from that growth. The unit price (PU) brings them back to the [calculation date](#212-dates) at the [market rate](#244-unit-price-pu-and-market-rate), dividing each payment by the growth of money at that rate.

When the two (2) rates are equal, the division undoes the growth, and the price is about the reference. A market rate clearly lower divides by less, so the price is higher, a premium. One clearly higher divides by more, a discount. When the growth at the market rate is a factor of $1$ for every payment, as when the rate counts [business days](#222-day-count-conventions-and-holiday-calendar) and none is left before maturity, the division changes nothing and the rate does not move the price.

Equal rates do not always give equal prices. They depend on the [day count conventions](#222-day-count-conventions-and-holiday-calendar) of the two (2) rates, the rules that turn days into years. Before any value is cut, the prices are equal when both conventions turn the same days into the same [term in years](#221-compound-interest-and-effective-annual-rates).

The [NTN-F](#232-modalities) shows the difference. It pays interest every six (6) months, and its contractual rate takes each such period as exactly half a year. Its market rate counts the business days of that period and divides them by $252$, which is rarely exactly half. The two (2) prices therefore usually differ slightly even at equal rates.

The [cut rules](#25-cut-rules), which set how many decimal places each value keeps, can also move the two (2) prices apart, in either direction. The two (2) prices come from different calculations, each of which cuts its values on the way by the [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) and its result by the [output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule). The gap tends to grow as the intermediate cut rule keeps fewer places. It may reach more than the last decimal place of the price, because a small difference in a factor is multiplied by the [face value](#213-face-value-and-face-value-at-issue-vne) and then added up over the payments. A small premium or discount may therefore come from the cut rules or from the conventions, and not from the rates.

For a security of the second kind, the only payment is the face value at issue (VNE), which the unit price (PU) divides by the [compounding factor](#221-compound-interest-and-effective-annual-rates) of the market rate, $(1 + \text{market rate})^{\text{term in years}}$. The reading therefore follows the sign of that rate:

1. at a positive market rate, the factor is greater than $1$, so the unit price (PU) is below the face value at issue (VNE), a discount;
2. at a market rate of $0$, the factor is $1$, and the two (2) are equal;
3. at a negative market rate, the factor is less than $1$, so the unit price (PU) is above the face value at issue (VNE), a premium.

This reading supposes that the cut rules keep every decimal place of the face value at issue (VNE). When they drop a digit other than zero, the cut changes it, and the two (2) would differ even at a market rate of $0$.

Two (2) things can also make the unit price (PU) equal to the face value at issue (VNE) at a market rate other than $0$:

1. a cut. It happens when the cut brings the factor to $1$, or brings the price to the face value at issue (VNE), as a price of $999.999726$ rounded to $1000.00$;
2. a term in years of $0$, which makes the factor $1$. It happens under a [convention of business days](#222-day-count-conventions-and-holiday-calendar) when no business day is left before maturity, or when a cut brings the term to $0$.

### 2.7 What finmathly calculates and what it doesn't

This section says what finmathly calculates and what it leaves out, so that a reader knows whether it serves a given [security](#211-loan-and-security). For now, the [calculation service](#323-read-side-the-calculation-service) offers two (2) calculations:

1. the [par unit price](#243-par-unit-price-pu-par) (PU par). It exists for every security whose contract sets how it earns: by a rate, by an [index](#224-index-and-index-values), or by both. finmathly does not calculate it in the cases listed in [4.6.5](#465-rejected-price-queries-and-calculations), such as when it needs the [business days](#222-day-count-conventions-and-holiday-calendar) before 2001, as in the [LFT](#232-modalities);
2. the [unit price](#244-unit-price-pu-and-market-rate) (PU), the value of one (1) unit for a buyer who requires a certain rate, the [market rate](#244-unit-price-pu-and-market-rate), which the user supplies. It is calculated only for [fixed-rate](#231-categories) securities, those without an index. Even for them, finmathly does not calculate it in the cases listed in [4.6.5](#465-rejected-price-queries-and-calculations).

Some securities cannot be registered at all, so finmathly calculates no price for them. An example is a security that follows a [monthly index](#224-index-and-index-values) and matures in the middle of one of the months counted from its start date. The rules are listed in [4.6.3](#463-rules-of-a-security).

The market also prices the securities with an index. Leaving out their unit price (PU) is a limit that finmathly chose, as explained in [2.4.4](#244-unit-price-pu-and-market-rate). More calculations can join the same service as finmathly grows.

finmathly also does not:

1. model the primary market, where new securities are issued, the secondary market, where existing ones are traded, or broker fees. It only calculates, as a reference, the price that the contract of a security implies on a date and, when it applies, at a market rate. It records no trade and no fee;
2. model contract changes such as a rate renegotiation, which would need to know from which date each version of a contract applies. Correcting a security in the [registry service](#322-write-side-the-registry-service) is not such a change: the corrected contract replaces the old one for every date, as if it had always been the contract;
3. calculate the growth of a monthly index over a part of a month. An index such as the [IPCA](#224-index-and-index-values), the official inflation index, has one (1) value a month, and the market estimates from it the growth up to any day. finmathly does not. For a security that follows such an index, it calculates the par unit price (PU par) only on the dates that start or end the months counted from one (1) of its start dates, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months);
4. calculate simple interest, in which interest accrues on the initial amount alone and never on interest already accrued, because the Brazilian fixed-income market that it follows uses [compound interest](#221-compound-interest-and-effective-annual-rates), as explained in [2.2.1](#221-compound-interest-and-effective-annual-rates);
5. support the 30/360 [day count convention](#222-day-count-conventions-and-holiday-calendar), one of the rules that turn the days between two (2) dates into years. It counts every month as 30 days and every year as 360, and has its own end-of-month rules. The four (4) conventions that finmathly supports count instead the actual calendar days or business days between two (2) dates;
6. set more than one (1) [cut rule](#25-cut-rules) for the values on the way to a price. It may therefore not reproduce, down to the last decimal place, the official price of a security whose methodology cuts each value with its own rule, such as the [NTN-F](#232-modalities), as explained in [2.5.3](#253-difference-from-the-official-price);
7. project an [index value](#224-index-and-index-values) that is not yet published, as explained in [4.6.4](#464-rules-of-modalities-indexes-and-index-values);
8. use, for a monthly index, any lag but that of the [NTN-B](#232-modalities). The lag is the distance between a date and the month whose index value it uses, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months).

Items 2 and 5 follow the principle of [simplicity](#538-simplicity-simple-design-kiss-and-yagni): finmathly builds no feature before it is needed. What 30/360 would change in the code is explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

### 2.8 Glossary

Each row of the table below is one (1) concept of the domain, with its English name and its Portuguese name. Within the domain, the name of an entry is used for that concept. The one (1) exception is a short form. Where the context leaves one (1) meaning, the text may shorten a name, even to the name of another entry. Examples are "compounding factor" for the compounding factor of a security and "base" for the amortization base.

When finmathly uses more than one (1) name in English or in Portuguese for the same concept, all of them are listed in its entry. The English term links to the section that defines the concept. The last two (2) columns say what the concept is called in the code and in the database.

Name in code is the name that the backend gives the concept: a variable, field or method in `camelCase`, a type in `PascalCase`, or a value of an enumeration in `UPPER_SNAKE_CASE`. It is usually the English term. A field may add to that term what the concept applies to, as `contractualRateDayCountConvention` does with the day count convention of the contractual rate. A concept that is one (1) of the options of an enumeration has the name of that option, such as `OUTSTANDING_FACE_VALUE`, one (1) of the two (2) amortization bases.

Some concepts have more than one (1) name in code, such as `PriceReading` and `reading`. When a type and a field differ only in the first letter, as `Category` and `category`, the table lists only the field.

The names of the [cut rule](#25-cut-rules) each hold only a part of it. It says how a value is cut, at how many decimal places and where the rule applies. The code names the first two (2) apart: the enumeration `CutRule` and the fields `intermediateCutRule` and `outputCutRule` hold the cut alone, and the decimal places are in fields of their own. `IntermediateCut`, a class of the calculation service, joins the two (2) for the intermediate cut rule.

Where the rule applies is in the name of each field, intermediate or output.

Name in database is the table or column, in `snake_case`, where the registry service stores the concept, derived from the [class diagram](#41-class-diagram), as explained in [4.2.2](#422-from-classes-to-tables-jpa-hibernate-and-migrations). A column may also hold the concept as one (1) of the values of the column, as `modality.category` holds `FIXED_RATE`.

A dash in Name in code means that the backend gives the concept no name of its own. A dash in Name in database means that the [registry service](#322-write-side-the-registry-service), the service that records the data, keeps the concept in no table or column, for reasons such as these four (4):

1. the [calculation service](#323-read-side-the-calculation-service), the service that calculates the prices, calculates it, as the unit price (PU);
2. the [price query](#323-read-side-the-calculation-service), the call that asks for a price, carries it, as the market rate;
3. the code holds it, as the holiday calendar;
4. finmathly does not record it, as the issuer.

The rows follow the alphabetical order of the English term. When a concept has more than one (1) name, the row is at the first of them, as the coupon is at interest payment.

| English term | Portuguese term | Name in code | Name in database |
| --- | --- | --- | --- |
| [Accrued interest](#241-accrued-interest-and-kept-interest) | Juros acumulados | `interest` | — |
| [Adjusted amortized face value](#227-adjusted-face-value-vna) | Valor nominal amortizado atualizado | `adjustedAmortizedFaceValue` | — |
| [Adjusted face value](#227-adjusted-face-value-vna) (VNA) | Valor nominal atualizado (VNA) | `adjustedFaceValue` | — |
| [Adjustment factor](#226-adjustment-factor-and-monetary-adjustment) | Fator de atualização | `adjustmentFactor` | — |
| [Adjustment start date](#212-dates) | Data de início da atualização monetária, data-base | `adjustmentStartDate` | `security.adjustment_start_date` |
| [Amortization base](#214-amortizations) | Base de amortização | `amortizationBase` | `security.amortization_base` |
| [Amortization fraction](#214-amortizations) | Fração de amortização | `amortizationFraction` | `event.amortization_fraction` |
| [Amortized face value](#214-amortizations) | Valor nominal amortizado | `amortizedFaceValue` | — |
| [At par](#26-reading-a-price-par-premium-and-discount) | Ao par | `AT_PAR` | — |
| [Base](#222-day-count-conventions-and-holiday-calendar) | Base | `base` | — |
| [Borrower](#211-loan-and-security) | Devedor | — | — |
| [Business days](#222-day-count-conventions-and-holiday-calendar) | Dias úteis | `businessDays` | — |
| [Business days over 2 times the semiannual interest period](#222-day-count-conventions-and-holiday-calendar) | Dias úteis sobre 2 vezes o período de juros semestral | `BUSINESS_SEMIANNUAL` | `modality.contractual_rate_day_count_convention` |
| [Business days over 252](#222-day-count-conventions-and-holiday-calendar) | Dias úteis sobre 252 | `BUSINESS_252` | `modality.contractual_rate_day_count_convention`, `modality.market_rate_day_count_convention` |
| [Calculation date](#212-dates) | Data do cálculo | `calculationDate` | — |
| [Calendar days](#222-day-count-conventions-and-holiday-calendar) | Dias corridos | `calendarDays` | — |
| [Calendar days over 360](#222-day-count-conventions-and-holiday-calendar) | Dias corridos sobre 360 | `ACTUAL_360` | `modality.contractual_rate_day_count_convention`, `modality.market_rate_day_count_convention` |
| [Calendar days over 365](#222-day-count-conventions-and-holiday-calendar) | Dias corridos sobre 365 | `ACTUAL_365` | `modality.contractual_rate_day_count_convention`, `modality.market_rate_day_count_convention` |
| [Category](#231-categories) | Classe | `category` | `modality.category` |
| [Components of the par unit price](#243-par-unit-price-pu-par) (PU par) | Componentes do PU ao par | `parUnitPriceComponents` | — |
| [Compound interest](#221-compound-interest-and-effective-annual-rates) | Juros compostos | `CompoundInterest` | — |
| [Compounding](#221-compound-interest-and-effective-annual-rates) | Capitalizar | — | — |
| [Compounding factor](#221-compound-interest-and-effective-annual-rates) | Fator de capitalização | `compoundingFactor` | — |
| [Compounding factor of a security](#228-compounding-factor-of-a-security) | Fator de capitalização do título | `compoundingFactor` | — |
| [Compounding start date](#212-dates) | Data de início da rentabilidade | `compoundingStartDate` | `security.compounding_start_date` |
| [Contractual rate](#223-contractual-rate-and-rate-factor) | Taxa do contrato | `contractualRate` | `security.contractual_rate` |
| [Contractual remuneration](#231-categories) | Remuneração do contrato | — | — |
| [Cut](#251-rounding-and-truncation) | Corte | `CutRule` | `modality.intermediate_cut_rule`, `modality.output_cut_rule` |
| [Cut rule](#25-cut-rules) | Regra de corte | `intermediateCutRule` with `intermediateDecimalPlaces`, `outputCutRule` with `outputDecimalPlaces` | `modality.intermediate_cut_rule` with `modality.intermediate_decimal_places`, `modality.output_cut_rule` with `modality.output_decimal_places` |
| [Daily rate](#224-index-and-index-values) | Taxa diária | `DAILY_RATE` | `index.value_type` |
| [Date being calculated](#212-dates) | Data sendo calculada | `date` | — |
| [Day count convention](#222-day-count-conventions-and-holiday-calendar) | Convenção de contagem de dias | `DayCountConvention`, `contractualRateDayCountConvention`, `marketRateDayCountConvention` | `modality.contractual_rate_day_count_convention`, `modality.market_rate_day_count_convention` |
| [Debt](#241-accrued-interest-and-kept-interest) | Dívida | `debt` | — |
| [Discount](#26-reading-a-price-par-premium-and-discount) | Deságio | `DISCOUNT` | — |
| [Discounting](#221-compound-interest-and-effective-annual-rates) | Descontar | `discounted` | — |
| [Discounting factor](#221-compound-interest-and-effective-annual-rates) | Fator de desconto | — | — |
| [Effective annual rate](#221-compound-interest-and-effective-annual-rates) | Taxa efetiva anual | — | — |
| [Event](#215-events-and-interest-periods) | Evento | `event` | `event` |
| [Event date](#215-events-and-interest-periods) | Data do evento | `eventDate` | `event.event_date` |
| [Event schedule](#215-events-and-interest-periods) | Agenda de eventos | `eventSchedule`, `events` | `event`, `event.security_id` |
| [Event type](#215-events-and-interest-periods) | Tipo de evento | `eventType` | `event.event_type` |
| [Face value](#213-face-value-and-face-value-at-issue-vne) | Valor nominal | — | — |
| [Face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) | Valor nominal de emissão (VNE) | `faceValueAtIssue`, `FACE_VALUE_AT_ISSUE` | `security.face_value_at_issue`, `security.amortization_base` |
| [Final amortization](#214-amortizations) | Amortização final | — | — |
| [Fixed base](#222-day-count-conventions-and-holiday-calendar) | Base fixa | `DaysOverFixedBase` | — |
| [Fixed-rate](#231-categories) | Prefixado | `FIXED_RATE` | `modality.category` |
| [Floating-rate](#231-categories) | Pós-fixado | `FLOATING_RATE` | `modality.category` |
| [Future value](#221-compound-interest-and-effective-annual-rates) | Montante | — | — |
| [Grace period](#215-events-and-interest-periods) | Carência | — | — |
| [Growth of a factor](#241-accrued-interest-and-kept-interest) | Crescimento do fator | `compoundingGrowth`, `adjustmentGrowth` | — |
| [Holiday calendar](#222-day-count-conventions-and-holiday-calendar) | Calendário de feriados | `HolidayCalendar` | — |
| [Hybrid](#231-categories) | Híbrido | `HYBRID` | `modality.category` |
| [Index](#224-index-and-index-values) | Indexador | `index` | `index` |
| [Index factor](#225-index-percentage-and-index-factor) | Fator do indexador | `indexFactor` | — |
| [Index factor application](#2252-index-factor-application) | Incidência do fator do indexador | `indexFactorApplication` | `modality.index_factor_application` |
| [Index percentage](#2251-index-percentage-and-period-factor) | Percentual do indexador | `indexPercentage` | `security.index_percentage` |
| [Index period](#224-index-and-index-values) | Período do indexador | — | — |
| [Index value](#224-index-and-index-values) | Valor do indexador | `indexValue`, `value` | `index_value`, `index_value.value` |
| [Index value type](#224-index-and-index-values) | Tipo de valor do indexador | `valueType`, `indexValueType` | `index.value_type` |
| [Input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) | Limite de entrada | `inputDecimalPlaces` | `modality.input_decimal_places` |
| [Interest](#221-compound-interest-and-effective-annual-rates) | Juros | `interest` | — |
| [Interest capitalization](#215-events-and-interest-periods) | Incorporação de juros | `INTEREST_CAPITALIZATION` | `event.event_type` |
| [Interest payment, coupon payment, coupon](#215-events-and-interest-periods) | Pagamento de juros, pagamento de cupom, cupom | `INTEREST_PAYMENT` | `event.event_type` |
| [Interest period](#215-events-and-interest-periods) | Período de juros | `InterestPeriod` | — |
| [Intermediate amortization](#214-amortizations), amortization in the event schedule | Amortização intermediária, amortização na agenda de eventos | `AMORTIZATION` | `event.event_type` |
| [Intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) | Regra de corte intermediária | `IntermediateCut`, `intermediateCutRule`, `intermediateDecimalPlaces` | `modality.intermediate_cut_rule`, `modality.intermediate_decimal_places` |
| [Investor](#211-loan-and-security) | Investidor | — | — |
| [Issue date](#212-dates) | Data de emissão | `issueDate` | `security.issue_date` |
| [Issuer](#211-loan-and-security) | Emissor | — | — |
| [Kept interest](#241-accrued-interest-and-kept-interest) | Juros retidos | `keptInterest` | — |
| [Lag](#2253-lag-monthly-anniversaries-and-partial-months) | Defasagem | — | — |
| [Lender](#211-loan-and-security) | Credor | — | — |
| [Loan](#211-loan-and-security) | Empréstimo | — | — |
| [Market rate](#244-unit-price-pu-and-market-rate) | Taxa de mercado | `marketRate` | — |
| [Maturity date](#212-dates) | Data de vencimento | `maturityDate` | `security.maturity_date` |
| [Modality](#232-modalities) | Modalidade | `modality` | `modality` |
| [Monetary adjustment](#226-adjustment-factor-and-monetary-adjustment) | Atualização monetária, correção monetária | — | — |
| [Monthly anniversary](#2253-lag-monthly-anniversaries-and-partial-months) | Aniversário mensal | `MonthlyAnniversaries` | — |
| [Monthly index number](#224-index-and-index-values) | Número-índice mensal | `MONTHLY_INDEX_NUMBER` | `index.value_type` |
| [Output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) | Regra de corte de saída | `outputCutRule`, `outputDecimalPlaces` | `modality.output_cut_rule`, `modality.output_decimal_places` |
| [Outstanding face value](#216-outstanding-face-value-vne) (VNe) | Saldo do valor nominal (VNe) | `outstandingFaceValue`, `OUTSTANDING_FACE_VALUE` | `modality.index_factor_application`, `security.amortization_base` |
| [Par unit price](#243-par-unit-price-pu-par) (PU par) | Preço unitário ao par (PU par), PU ao par | `parUnitPrice` | — |
| [Payment](#215-events-and-interest-periods) | Pagamento | `payment` | — |
| [Payment schedule](#242-payment-schedule) | Fluxo de pagamentos | `paymentSchedule` | — |
| [Period base](#222-day-count-conventions-and-holiday-calendar) | Base do período | `DaysOverPeriodBase` | — |
| [Period factor](#2251-index-percentage-and-period-factor) | Fator do período | `periodFactor` | — |
| [Premium](#26-reading-a-price-par-premium-and-discount) | Ágio | `PREMIUM` | — |
| [Present value](#221-compound-interest-and-effective-annual-rates) | Capital | `presentValue` | — |
| [Price](#24-calculations) | Preço | `price` | — |
| [Principal](#211-loan-and-security) | Principal | — | — |
| [Rate factor](#223-contractual-rate-and-rate-factor) | Fator da taxa | `rateFactor`, `RATE_FACTOR` | `modality.index_factor_application` |
| [Reading](#26-reading-a-price-par-premium-and-discount) | Leitura | `PriceReading`, `reading` | — |
| [Reference date](#224-index-and-index-values) | Data de referência | `referenceDate` | `index_value.reference_date` |
| [Rounding](#251-rounding-and-truncation) | Arredondamento | `ROUND` | `modality.intermediate_cut_rule`, `modality.output_cut_rule` |
| [Security](#211-loan-and-security) | Título | `security` | `security` |
| [Source of interest](#228-compounding-factor-of-a-security) | Fonte de juros | `hasSourceOfInterest` | — |
| [Term](#221-compound-interest-and-effective-annual-rates) | Prazo | — | — |
| [Term in years](#221-compound-interest-and-effective-annual-rates) | Prazo em anos | `termInYears` | — |
| [Truncation](#251-rounding-and-truncation) | Truncamento | `TRUNCATE` | `modality.intermediate_cut_rule`, `modality.output_cut_rule` |
| [Uncut](#251-rounding-and-truncation) | Sem corte | `NONE` | `modality.intermediate_cut_rule`, `modality.output_cut_rule` |
| [Unit](#211-loan-and-security) | Unidade | — | — |
| [Unit price](#244-unit-price-pu-and-market-rate) (PU) | Preço unitário (PU) | `unitPrice` | — |
| [Variation](#224-index-and-index-values) | Variação | `variation` | — |

## 3. System design

System design deals with how finmathly runs as a whole: on which machines, databases and networks, and how its two (2) services communicate. The [registry service](#322-write-side-the-registry-service) receives every change to the data, and the [calculation service](#323-read-side-the-calculation-service) calculates the prices from its own copy of the part of that data that it needs.

This section has five (5) parts, in this order:

1. what production must guarantee, its three (3) [quality requirements](#31-quality-requirements), and the two (2) architecture patterns that help to meet them, [CQRS](#32-cqrs) and the [transactional outbox](#33-transactional-outbox);
2. the three (3) environments in which finmathly runs: [production](#34-production-on-aws), [staging](#35-staging) and the [local environment](#36-local-environment);
3. the [CI/CD](#37-cicd), the automation that tests every change to the code, builds it for staging, and builds each release again for production;
4. the [API](#38-api), through which the frontend and other programs call the services: its [contract](#383-the-contract-openapi-and-swagger), the [formats](#39-formats-of-values) in which each value is written, such as a decimal or a date, and how each call is [authenticated and authorized](#310-authentication-and-authorization);
5. the two (2) concepts of the market that describe a system made of separate programs, [distributed systems and microservices](#311-distributed-systems-and-microservices), and what finmathly has of each.

Production runs on [Amazon Web Services (AWS)↗](https://docs.aws.amazon.com/whitepapers/latest/aws-overview/introduction.html), the cloud of Amazon, as explained in [3.4](#34-production-on-aws). Staging also runs on AWS, and is where each change is tried before it reaches production, as explained in [3.5](#35-staging). The local environment is finmathly on the machine of the developer, where a change runs first, before staging, as explained in [3.6](#36-local-environment).

Three (3) things hold for all of them:

1. each environment has its own copy of the system: its frontend calls its own API, and its services use their own databases, and their own queue, which carries the data from the registry service to the calculation service. The frontend of staging never calls the API of production, and the other way round. Production and staging share a few things outside that copy, such as the accounts of the users, as explained in [3.5.1](#351-k3s-and-what-staging-shares-with-production);
2. they run the same code. The code of the services holds no address and no password of any environment: each environment hands its services their [settings](#364-settings-environment-variables-configmaps-and-secrets), values such as the address of a database, when it starts them;
3. the two (2) services run in [containers](#342-images-and-containers), programs isolated from the others of the same machine. [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) is the program that keeps the containers running.

### 3.1 Quality requirements

A quality requirement says not what a system does, but how well it must do it. finmathly has three (3) for the system as a whole: [availability](#311-availability), [scalability](#312-scalability) and [consistency](#313-consistency). They decide most of the structure of production. Each one is described below through the five (5) steps of [strategic programming](#11-strategic-programming):

1. the quality attribute that is wanted, the property that the requirement asks for;
2. the symptom of its absence;
3. the cause of that symptom;
4. the principle that removes the cause;
5. the architecture pattern, [CQRS](#32-cqrs) or [transactional outbox](#33-transactional-outbox), named only where the principle is applied through one.

These requirements apply to production. Staging gives up the first two (2) in full and consistency in part. It can give them up because it serves only to try a change, and it does so because one (1) machine costs much less than the structure of production, as explained in [3.5.2](#352-what-differs-from-production). The local environment gives them up in the same way, as explained in [3.6.2](#362-what-differs-from-staging).

#### 3.1.1 Availability

Availability means that the system answers when someone needs it. Its absence shows as a system that is down. The usual cause is a single point of failure: a component without a substitute, such as one (1) database running in a single data center.

The principle that removes this cause is redundancy, which gives each component a substitute. Production runs on Amazon Web Services (AWS), the cloud of Amazon, whose data centers are grouped in [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway), so that a failure of one zone does not reach the others. Production uses two (2) of them.

finmathly is made of a web frontend and two (2) services, each with its database. The [registry service](#322-write-side-the-registry-service) records the data, and the [calculation service](#323-read-side-the-calculation-service) calculates the prices. The pieces listed below run in both zones, as explained in [3.4](#34-production-on-aws), so that one zone can take the place of the other:

1. the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of both services, which are their running copies, run in both zones;
2. the [database](#348-databases-backups-and-restore) of the registry service has a standby in the second zone, a second instance with a synchronized copy of the data. AWS calls this arrangement a Multi-AZ deployment;
3. the [Application Load Balancer](#346-load-balancing-and-ingress), which spreads the calls of the API among the pods, runs on a machine in each zone;
4. each zone has its own [NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway), through which its pods reach the Internet.

Among the other components are four (4) services that AWS itself spreads over availability zones:

1. [DynamoDB](#348-databases-backups-and-restore) keeps every table in several of them;
2. [SQS](#324-synchronization-snapshots-and-the-queue) stores each message in several of them;
3. [Amazon EKS](#344-nodes-of-production-amazon-eks) (Amazon Elastic Kubernetes Service), which runs the pods, keeps what controls them in three (3);
4. [Amazon S3](#34-production-on-aws), which stores the files of the frontend, keeps each file in several of them.

An update could also take the system down. In production, a new version of a service replaces the running one through a zero-downtime update, during which the service keeps answering, as explained in [3.7.8](#378-updates-of-production-and-staging).

#### 3.1.2 Scalability

Scalability means handling more load without worse answers. In finmathly, the load that is expected to grow is that of the [price queries](#323-read-side-the-calculation-service) made by analysts and by [bank systems](#3101-clients-and-credentials). finmathly expects many more of them than changes to its data. Those changes come only from the people who register the data: the [securities](#211-loan-and-security), the rules that they follow and the values of the indexes, such as inflation, on which some of them depend.

The absence of scalability shows as slow answers or errors when the price queries grow. Its cause is fixed capacity: resources that cannot grow with the load. The principle that removes this cause is elasticity, by which the resources follow the load.

Three (3) resources of production are examples:

1. the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of each service, its running copies, which go from a minimum to a maximum number as the load of the service grows. The [calculation service](#323-read-side-the-calculation-service) answers the price queries, so its minimum and its maximum are twice those of the [registry service](#322-write-side-the-registry-service), which receives the changes, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes);
2. the EC2 instances, the machines on which the pods run. An instance is added when a pod no longer fits in the existing ones, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes);
3. [DynamoDB](#348-databases-backups-and-restore), which scales by itself.

The database of the registry service is not elastic: one (1) instance answers all its calls, and its size, which finmathly chose, does not change with the load. The second instance only waits to replace the first, as explained in [3.1.1](#311-availability), and takes no load from it. The price queries must therefore stay away from it, and the pattern that keeps them away is [CQRS](#32-cqrs). The price queries and the changes are handled by different services, each with its own database, so the price queries never reach the registry service and its database.

#### 3.1.3 Consistency

The [calculation service](#323-read-side-the-calculation-service) does not read the database of the [registry service](#322-write-side-the-registry-service). It stores a copy of the data that it needs from there, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue). Consistency means that the two (2) services agree on that data.

Two (2) kinds of record are copied. One is the [security](#211-loan-and-security). The other is the [value of an index](#224-index-and-index-values), such as inflation, that some securities follow. Each change to one of them gives it a new [version](#431-versions), a number that rises by one (1). A queue then carries to the calculation service a message with a [snapshot](#432-snapshots).

The absence of consistency can show in ways such as these three (3):

1. a change confirmed in the registry service never reaches the calculation service;
2. a change that was rolled back, that is, undone before it was confirmed, reaches it anyway;
3. an old snapshot arrives late, or a second time, and replaces a newer one.

These symptoms have causes such as these three (3):

1. a [dual write](#331-problem-the-dual-write), which writes to the database and publishes to the queue as two (2) separate steps, so that one can fail without the other. It causes the first two (2) symptoms;
2. a message that fails every time it is processed, which also causes the first symptom;
3. messages that are processed more than once or out of order, which cause the third.

The last cause has sources such as these, explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue):

1. the queue may deliver a message twice or out of order;
2. the [relay](#332-solution-the-outbox-and-the-relay) may publish a message again, or two (2) of its copies may publish two (2) versions of one (1) record out of order;
3. the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the calculation service, its running copies, process messages in parallel.

Three (3) principles answer the first cause and the last. The first principle answers the dual write, and the other two (2) answer the messages processed more than once or out of order:

1. atomicity, applied through the [transactional outbox](#33-transactional-outbox), records the change and its message in one (1) [transaction](#47-transactions), so either both are recorded or neither is. The relay then publishes each recorded message until the queue accepts it;
2. idempotency makes a message that is processed again change nothing;
3. ordering by version keeps an old snapshot from replacing a newer one.

One (1) condition gives both idempotency and ordering by version: a snapshot is written only if none is stored or its version is higher than the stored one, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

The consistency obtained is [eventual↗](https://en.wikipedia.org/wiki/Eventual_consistency): the two (2) services may disagree right after a change, and the calculation service catches up once it processes the message of that change.

The second cause is left to a person. A message that keeps failing goes to a [dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue). In production, before the message expires there, a person corrects the cause of the failure and moves the message back to the first queue, from which the calculation service receives it again.

### 3.2 CQRS

CQRS is the first of the two (2) architecture patterns of finmathly. It divides the work between the two (2) services: the [registry service](#322-write-side-the-registry-service) receives the changes, and the [calculation service](#323-read-side-the-calculation-service) answers the price queries from a copy of the data. It is there for the [price queries](#323-read-side-the-calculation-service), which finmathly expects to far outnumber the changes. They must not weigh on the database of the registry service, whose size is fixed, as explained in [3.1.2](#312-scalability). This section explains what CQRS is, the role of each service in it, how the changes reach that copy, and what the pattern costs.

It holds for the three (3) environments, because they run the same code. The text names the queue and the databases of production, which are services of AWS. Staging and the local environment run other programs in their place, each in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), as explained in [3.5.2](#352-what-differs-from-production) and in [3.6.1](#361-what-it-shares-with-staging).

#### 3.2.1 Commands and queries

A system often receives far more reads than changes, and CQRS lets each of the two (2) grow without weighing on the other. A call to a system either changes data, and is then a command, or reads it, and is then a query. [CQRS↗](https://martinfowler.com/bliki/CQRS.html), or Command Query Responsibility Segregation, separates the model that changes data from the model that reads it. In finmathly, each of these models is a service with its own database.

What finmathly separates from the changes are the [price queries](#323-read-side-the-calculation-service), and not every read. The [calculation service](#323-read-side-the-calculation-service) answers them. The [registry service](#322-write-side-the-registry-service), which receives the changes, also answers the reads of the registry screens. finmathly expects the price queries to far outnumber the changes, and uses CQRS so that they never reach the registry service, as explained in [3.2.6](#326-why-cqrs-and-its-cost).

#### 3.2.2 Write side: the registry service

The registry service is the write side of [CQRS](#32-cqrs). It receives the commands, the calls that change data:

1. creating and changing [securities](#211-loan-and-security), each with the list of what it pays and when;
2. creating, changing and deleting [modalities](#232-modalities), each the set of rules shared by a kind of security;
3. creating, changing and deleting [indexes](#224-index-and-index-values), such as one of inflation, and adding or correcting their values.

It validates the data it receives, as listed in [4.6](#46-validations), and stores it in a [relational database](#348-databases-backups-and-restore). It is the source of truth of the system. The [calculation service](#323-read-side-the-calculation-service), which answers the price queries, keeps a copy of a part of this data, made from it.

The tables of the records are in normalized form: each fact is stored once in them. The history tables repeat data of those tables: they keep a [snapshot](#432-snapshots) of each version of a security and of an [index value](#224-index-and-index-values), as explained in [3.3.2](#332-solution-the-outbox-and-the-relay).

The registry service also answers the reads of the registry screens of the frontend: a record, the version history of a security or of an index value, the lists of securities, modalities and indexes, and the values of an index. How a list comes in pages, and how it is searched and filtered, is explained in [3.8.6](#386-lists-pages-search-and-filters).

These reads stay with the registry service because they need three (3) things that only it has:

1. the history of every version;
2. the modalities and indexes as records of their own;
3. the data just saved, which the calculation service receives only later.

#### 3.2.3 Read side: the calculation service

The calculation service is the read side of [CQRS](#32-cqrs). The changes go to the [registry service](#322-write-side-the-registry-service), which sends here a copy of the data that the calculation needs. The calculation service answers two (2) kinds of query:

1. the price query, which asks for the [par unit price](#243-par-unit-price-pu-par) (PU par), the [unit price](#244-unit-price-pu-and-market-rate) (PU) or both of a [security](#211-loan-and-security) on a given date;
2. the list of the securities that it has received, which the price calculation screen of the frontend shows. Each one comes with the rules of its [modality](#232-modalities) that the calculation needs, and with its [index](#224-index-and-index-values) of the market, such as inflation, if it has one. A newly saved security enters that list only once its copy arrives, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue).

Of the two (2) databases, it reads only [its own](#348-databases-backups-and-restore), and it never calls the API of the registry service. Its own database holds the latest [snapshot](#432-snapshots) of each security and of each [index value](#224-index-and-index-values). A snapshot is a complete copy, in one (1) record, so a query finds together all the data that it needs of the security, and reads besides it only the index values, as explained in [3.2.6](#326-why-cqrs-and-its-cost).

Prices are not stored. Each price is calculated and returned on request, so no stored price can become outdated.

#### 3.2.4 Synchronization: snapshots and the queue

The [calculation service](#323-read-side-the-calculation-service) keeps a copy of part of the data of the [registry service](#322-write-side-the-registry-service), so each change to that data must reach the copy too. This section explains four (4) things, in this order:

1. what is sent, and the path that it takes;
2. how the calculation service reads the queue;
3. for how long the copy is behind;
4. what the two (2) services share.

What is sent is a [snapshot](#432-snapshots): a complete copy of a [security](#211-loan-and-security) or of an [index value](#224-index-and-index-values) at one (1) [version](#431-versions), with everything the calculation needs from it. An index value is the number that an index of the market, such as inflation, has on one (1) date.

Only two (2) kinds of change produce a snapshot: (i) the creation or change of a security, which includes its [event schedule](#215-events-and-interest-periods); and (ii) the creation or correction of an index value. A change to the record of an index or to a [modality](#232-modalities) produces none. The calculation needs them only through a security or an index value, and once one of these uses them, they are locked and cannot change, as explained in [4.4.7](#447-locked-modalities-and-indexes).

A snapshot reaches the copy in three (3) steps:

1. the registry service saves the snapshot in the same transaction as its change;
2. the registry service publishes the snapshot as one (1) message to an SQS queue;
3. the calculation service reads the queue and stores the snapshot in [DynamoDB](#348-databases-backups-and-restore), its database.

The first two (2) steps are the [transactional outbox](#33-transactional-outbox), the second architecture pattern of finmathly. In the third, a newer snapshot replaces the stored one, so the calculation service keeps only the latest snapshot of each security and of each index value. The history of the versions stays in the registry service, in the history tables, as explained in [3.3.2](#332-solution-the-outbox-and-the-relay).

The queue of production is [Amazon SQS↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html) (Amazon Simple Queue Service), a service that AWS manages in full. SQS is a message queue: each message exists to be processed once and then deleted, and the consumers, the programs that read the queue, compete for the messages, in the [competing consumers↗](https://www.enterpriseintegrationpatterns.com/patterns/messaging/CompetingConsumers.html) pattern. It differs from an event streaming platform, such as [Apache Kafka↗](https://kafka.apache.org/intro), which keeps the messages in a log after they are read, so that every group of consumers reads all of them. finmathly needs only a queue: no service other than the calculation service reads the messages, and the history of the versions already stays in the registry service.

The queue consumer is the part of the calculation service that reads the queue. It runs in every [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), that is, in every running copy of the service. The queue hands a message to a pod and hides it from the others for a time, and the pod deletes the message after processing it. If its [visibility timeout↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html), the time for which it stays hidden, expires first, as when the pod stops, the message becomes visible again for another pod. A queue of this kind may also, now and then, hand one (1) message to two (2) pods, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

While a message is hidden, the other messages stay visible, so the pods process different messages in parallel and the queue never waits for a hidden message. Two (2) pods may still handle the same security or index value at the same time, with a repeated message or with two (2) of its versions. How the copy stays right even so is explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

Even when nothing fails, there is a short interval, usually under a second, between the write in the registry service and the arrival of the message in the calculation service. It is longer after a failure, such as a pod of the calculation service that stops while it holds a message, as explained above. During this interval, the calculation service still uses the previous copy: if the [contractual rate](#223-contractual-rate-and-rate-factor) of a security has just been corrected, a price requested at that instant still uses the old contractual rate. Both sides agree again shortly after the message is processed.

This is eventual consistency, as explained in [3.1.3](#313-consistency), and it is part of the cost of keeping the two (2) databases separate, as explained in [3.2.6](#326-why-cqrs-and-its-cost).

The snapshots are also one (1) of the few things that the two (2) services share. They share no code. Apart from the files that build both, explained in [3.6.5](#365-build-tools-maven-yarn-and-vite), the code of each depends on three (3) things that both use:

1. the [layout of the snapshots](#433-changes-to-the-layout-of-a-snapshot);
2. the [contract of the API](#383-the-contract-openapi-and-swagger), from which the build of each service generates the interfaces of its controllers and the classes of its bodies;
3. the list of national holidays of the [holiday calendar](#222-day-count-conventions-and-holiday-calendar), one (1) file that the build copies into both.

#### 3.2.5 Idempotency, message order and the dead-letter queue

The [queue](#324-synchronization-snapshots-and-the-queue) carries each [snapshot](#432-snapshots) from the [registry service](#322-write-side-the-registry-service) to the [calculation service](#323-read-side-the-calculation-service). A message may arrive twice, late or not at all, and the copy that the calculation service keeps must stay right even so. This section explains, in this order: (i) how a repeated or a late message does no harm; (ii) why the queue is not one that keeps the order; and (iii) what happens to a message that keeps failing.

finmathly uses [SQS](#324-synchronization-snapshots-and-the-queue), which offers two (2) kinds of queue. That of finmathly is an [SQS standard queue↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html), which may deliver a message more than once, or out of order. Without a check, an old snapshot could therefore replace a newer one.

The version of each snapshot makes repeated and late messages harmless. The [version](#431-versions) starts at $1$ and increases by $1$ on every change: that of a [security](#211-loan-and-security) snapshot numbers the versions of its security, and that of an [index value](#224-index-and-index-values) snapshot numbers the versions of its index value. The [queue consumer](#324-synchronization-snapshots-and-the-queue) writes a snapshot only if none is stored or its version is higher than the stored one. This condition applies two (2) of the principles of [3.1.3](#313-consistency):

1. idempotency: a repeated message fails the condition, so repeating it changes nothing;
2. ordering by version: an older, delayed message fails it too, so it never replaces a newer snapshot.

A message that fails the condition is therefore taken as an old or a repeated one, so it is discarded and not treated as an error.

The condition is evaluated by [DynamoDB](#348-databases-backups-and-restore), and not by an `if` in the code. The queue consumer runs in every [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), that is, in every running copy of the service. Two (2) pods holding two (2) versions of the same security could both read the stored version and both pass the check, and the older version could be written last, replacing the newer. In a [DynamoDB conditional write↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/WorkingWithItems.html#WorkingWithItems.ConditionalUpdate), DynamoDB evaluates the condition and writes as one (1) atomic operation, so no other write comes between the two. It is sent by the method `putIfNewer`, part of which is shown in [5.3.5](#535-comments-that-say-what-the-code-cannot).

SQS also has a kind of queue that keeps the order of the messages of each group, such as the versions of one (1) security: the [SQS FIFO queue↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html). It also drops a message that enters the queue twice within a few minutes. It would not make the version unnecessary, because the messages may already enter the queue out of order. Two (2) [relays](#332-solution-the-outbox-and-the-relay) may publish two (2) versions of one (1) record at the same time, and a version whose publication failed may be published again only after newer ones. A FIFO queue would also add a limit: each group is processed one (1) message at a time and waits behind a message that fails. finmathly therefore uses a standard queue.

A message may also fail every time it is delivered, and SQS deletes any message after a retention period, which is four (4) days in the queue of finmathly. A message that keeps failing is therefore moved to a [dead-letter queue↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html), a second queue, where, in production, alarms watch the number of its messages and the age of its oldest one.

In production, the dead-letter queue has a retention period of fourteen (14) days, the [longest that SQS allows↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html). SQS counts that period from the moment when the message entered the first queue, so it stays in the second for at least ten (10) days. In that time, a person corrects the cause of the failure and [moves the message back↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-dead-letter-queue-redrive.html) to the first queue, from which the calculation service receives it again.

A message that expires there never reaches the calculation service. A person then has the latest snapshot of that record published again, as explained in [3.3.3](#333-republishing-routine).

#### 3.2.6 Why CQRS, and its cost

[CQRS](#32-cqrs) gives the changes to the data to one (1) service and the price queries to another, each with its own database. finmathly uses it for [scalability](#312-scalability): the [price queries](#323-read-side-the-calculation-service) read only the database of the [calculation service](#323-read-side-the-calculation-service), so in production each service grows with its own load, and no price query reaches the [registry database](#348-databases-backups-and-restore), whose size is fixed. This section explains the alternative that finmathly set aside, what the copy gains and gives up, and what the pattern costs.

Another way to keep the price queries away from the registry database would be [Amazon RDS read replicas↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_ReadRepl.html), read-only copies of it that RDS, the service of [AWS](#34-production-on-aws) that runs that database, offers. They would leave two (2) problems:

1. each replica is a database server of fixed capacity, as the registry database is. The calculation service instead keeps its copy in DynamoDB, which grows with the requests, as explained in [3.4.8](#348-databases-backups-and-restore);
2. each replica keeps the tables of the records in normalized form, with each fact stored once, as explained in [3.2.2](#322-write-side-the-registry-service), so a price calculated from those tables would still join four (4) of them: [`security`](#442-security), [`event`](#443-event), [`modality`](#441-modality) and [`index`](#445-index-and-index_value).

The copy of the calculation service has the shape of the queries instead. It is made of [snapshots](#432-snapshots), and a [security](#211-loan-and-security) snapshot holds, in one (1) [item](#45-calculation-tables-items-partition-keys-and-sort-keys), the record of DynamoDB, what the calculation needs from those four (4) tables. A price query reads that item and then, for a security with an index, the [index values](#224-index-and-index-values) that the calculation needs.

Each side also uses the database that fits it. The [registry service](#322-write-side-the-registry-service), which receives the changes, needs integrity across tables, [transactions](#47-transactions) and varied queries, such as the search and the filters of its [lists](#386-lists-pages-search-and-filters), which call for a relational database. The calculation service needs none of the three (3): each snapshot is a complete copy, written as one (1) item, and its reads are few and always the same, as explained in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys).

DynamoDB grows by itself, but in exchange it limits how data is read. It reads an item by its key and joins nothing, and any other read of the tables of the calculation service goes through a whole table. The calculation service accepts that limit, because every read except one (1) goes by a key, as listed in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys).

That one, the list of the securities that it has received, goes through a whole table. The price calculation screen loads that list whole, so that the user can choose a security by typing, and finmathly takes the list to be small enough to come whole. If the list grows much larger, it will need pages, as explained in [3.8.6](#386-lists-pages-search-and-filters).

The cost of CQRS is a second copy of the data, which must agree with the first, and which agrees only after a short interval, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue). Keeping the two (2) in agreement is the [consistency](#313-consistency) requirement, met through the [transactional outbox](#33-transactional-outbox) and the version of each snapshot. It brings four (4) pieces of its own:

1. the [queue](#324-synchronization-snapshots-and-the-queue), which carries the changes from one service to the other;
2. the [dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue), where the messages that keep failing go, and, in production, its alarms;
3. the [outbox and its relay](#332-solution-the-outbox-and-the-relay), which publish to the queue each change that the calculation needs;
4. the republication of the snapshots when the copy loses data, as explained in [3.3.3](#333-republishing-routine).

### 3.3 Transactional outbox

The transactional outbox is the second of the two (2) architecture patterns of finmathly. It makes sure that every change saved in the [registry service](#322-write-side-the-registry-service) that the [calculation service](#323-read-side-the-calculation-service) needs is also sent to it. This section explains the problem that the pattern solves, how finmathly applies it, and how the data of the calculation service is rebuilt when some of it is lost. It holds for the three (3) environments, and calls the queue between the two (2) services by its name in production, [SQS](#324-synchronization-snapshots-and-the-queue).

#### 3.3.1 Problem: the dual write

The [registry service](#322-write-side-the-registry-service) records the data, and the [calculation service](#323-read-side-the-calculation-service) calculates prices from a copy of it. For each change that the copy needs, the registry service must do two (2) things: write to its database, PostgreSQL, and publish a message to the queue that carries the change, SQS, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue). This is called a dual write. Its problem is that one of the two (2) may succeed and the other fail, which leaves the two (2) services with different data.

Inside one (1) database, a [transaction](#47-transactions) would solve the problem: it applies a group of writes as a whole or not at all. No transaction covers these two (2) writes, though. That of PostgreSQL covers only its own database, and SQS takes part in none.

Either of them can therefore fail without the other, whatever their order:

1. if the registry service publishes before committing and the commit then fails, the calculation service receives a [version](#431-versions) that never existed;
2. if it publishes after committing and the publication then fails, the calculation service never learns about the new version.

#### 3.3.2 Solution: the outbox and the relay

The [registry service](#322-write-side-the-registry-service) must save each change and also send it, in a message, to the [calculation service](#323-read-side-the-calculation-service), and one of the two (2) may fail without the other, as explained in [3.3.1](#331-problem-the-dual-write). The [transactional outbox↗](https://microservices.io/patterns/data/transactional-outbox) removes that problem. It writes the message into the database itself, in an outbox table, in the same [transaction](#47-transactions) as the change, and publishes it later. The change and its message are therefore saved together or not at all, and neither failure leaves the two (2) services apart:

1. a change that is rolled back takes its message with it, so the message is never published;
2. a message whose publication fails stays in the outbox and is published in a later attempt.

Every change that the calculation service needs, once committed, is therefore published at least once, and no rolled-back change is.

The message carries a [snapshot](#432-snapshots). Each change gives the record a new [version](#431-versions), a number that rises by one (1). In finmathly, the outboxes are the two (2) history tables, which keep one (1) row per version:

1. [`security_history`](#444-security_history) holds the [security snapshot](#432-snapshots) of each version of each [security](#211-loan-and-security);
2. [`index_value_history`](#446-index_value_history) holds the [index value snapshot](#432-snapshots) of each version of each [index value](#224-index-and-index-values).

Each history row already holds the snapshot that the message carries, and it is written in the same transaction as the change, so a separate outbox table would only repeat it. To serve as outboxes, the two (2) tables have a column for the publication time, empty when a row is written and filled once the row is published. A row without that date is pending.

The relay is the part of the registry service that publishes the rows. It works in rounds: a round is one (1) transaction in which the relay selects up to fifty (50) pending rows of each outbox, oldest first, publishes each one to the queue and marks it as published. The relay starts a new round half a second after the previous one ends.

A change therefore reaches the calculation service in three (3) steps:

1. in one (1) transaction, the registry service writes the change and inserts a row for the new version, without a publication time, in the history table of the security or of the index value;
2. the relay, in a round, publishes the row to the queue and fills its publication time;
3. the queue delivers the message to the calculation service, which writes the snapshot to its own database. The queue may repeat a message or change the order, so the service writes a snapshot only if none is stored or its version is higher than the stored one, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

The relay runs in every [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the registry service, that is, in every running copy of it, so the relays split the pending rows among themselves. Each one takes a [row lock](#472-row-locks-and-the-isolation-level) on the rows it selects, and the others skip them, through [`FOR UPDATE SKIP LOCKED`↗](https://www.postgresql.org/docs/current/sql-select.html#SQL-FOR-UPDATE-SHARE) of PostgreSQL. The lock keeps two (2) relays from taking the same row at the same time, as the queue hides a message from the other pods of the calculation service while one (1) processes it, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue).

To find the pending rows quickly, each outbox has a [partial index](#448-database-indexes), a database index that contains only some of the rows of a table: here, those without a publication time, ordered by their creation date. The relay reads the pending rows from it without going through the published ones, and the partial index stays small, because almost every row has already been published.

The outbox can publish a message more than once, in ways such as these two (2):

1. a publication fails, and the round is undone. The rows that it had already published, of both outboxes, stay pending and are published again in a later round;
2. the relay publishes a message, and its round ends without committing the publication time, because the pod stops or the commit fails. The row stays pending in the same way.

The calculation service tolerates repeated messages through the version of each snapshot, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

#### 3.3.3 Republishing routine

The [calculation service](#323-read-side-the-calculation-service) calculates prices from a copy of the data that the [registry service](#322-write-side-the-registry-service) records. That copy can lose data in ways that the [relay](#332-solution-the-outbox-and-the-relay) does not repair by itself. The republishing routine rebuilds it from the [registry database](#348-databases-backups-and-restore). This section holds for the three (3) environments, which run the same code.

A change that the calculation needs reaches the copy in a message, which the relay publishes to the [queue](#324-synchronization-snapshots-and-the-queue). A message that was published can still fail to arrive, in ways such as these two (2):

1. in production, it expires in the [dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue), where the messages that keep failing go, before a person handles it;
2. in staging and in the local environment, the queue is a program that keeps its messages in memory, so it loses them when it restarts, as explained in [3.5.4](#354-pods-of-staging-the-services-and-what-stands-in-for-aws).

The relay does not publish such a message again, because it publishes only what is pending. Each message is a row of an [outbox](#332-solution-the-outbox-and-the-relay), a table of the registry database, and a row is pending while it has no publication time. That of a published message already has one. The whole copy could also be lost, or, in production, become newer than the registry after a restore of the registry database, as explained in [3.4.8](#348-databases-backups-and-restore).

A person then runs the routine. After a restore, the routine alone is not enough, as explained in [3.4.8](#348-databases-backups-and-restore). The routine clears the publication time of the latest [version](#431-versions) of every [security](#211-loan-and-security) and of every [index value](#224-index-and-index-values), and only of the latest, since the calculation service holds no other. Those rows become pending again, and the relay publishes their [snapshots](#432-snapshots) in its next rounds, as it publishes any other. A snapshot that had already arrived does no harm, because the calculation service discards one that is not newer than its own, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

The routine is a SQL script that a person runs against the registry database. It is kept beside the [migrations](#422-from-classes-to-tables-jpa-hibernate-and-migrations) of the registry service, in `backend/registry-service/src/main/resources/db/routine`. An integration test runs it, so a change to the outboxes that breaks it fails the integration tests, which the continuous integration runs on each pull request to `dev` or to `main` that changes the code, as explained in [3.7.7](#377-from-a-pull-request-to-production).

### 3.4 Production on AWS

Production is the environment that must meet the [quality requirements](#31-quality-requirements). It runs on Amazon Web Services (AWS), the cloud of Amazon, which offers machines, databases and other services in data centers of its own. A region is a part of the world where AWS has data centers. Production runs in the region `us-east-1` and uses two (2) of its [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway), separate groups of those data centers.

The two (2) services of finmathly run there. The [registry service](#322-write-side-the-registry-service) records the data, and the [calculation service](#323-read-side-the-calculation-service) calculates the prices. Each running copy of a service is called a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services).

Two (2) of the requirements explain most of the structure of production:

1. [availability](#311-availability) asks that every piece has a substitute, so each zone holds pods of both services and an instance of the [registry database](#348-databases-backups-and-restore);
2. [scalability](#312-scalability) asks that the capacity follows the load, so the number of pods changes with it, and so does the number of [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), the machines that run them.

The third, [consistency](#313-consistency), asks that the two (2) services agree on the data that both hold. It comes mostly from their code, and also from SQS, the queue that carries data from the [registry service](#322-write-side-the-registry-service) to the [calculation service](#323-read-side-the-calculation-service). SQS stores each message in several availability zones, as explained in [3.1.1](#311-availability), and keeps it for up to four (4) days, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

The diagram below shows the production environment of finmathly on AWS and the two (2) paths that cross it: the [path of a registration](#349-path-of-a-registration) and the [path of a price query](#3410-path-of-a-price-query). The numbers mark the steps of each path, and their color tells the two (2) paths apart. How the network lets each step through is explained in [3.4.1](#341-network-vpc-subnets-routes-and-nat-gateway).

The diagram has two (2) kinds of arrow. A solid arrow is a request or a flow of data, such as a call, a write to a database or a message of the queue. A dashed arrow is a delivery of the software: how the code reaches the place where it runs, such as an [image](#342-images-and-containers) that the [CI/CD](#37-cicd) publishes or that a node downloads.

The diagram also has two (2) kinds of box, and the legend names each box:

1. a box with a solid line is a resource that someone creates and that has a boundary. The largest is the [VPC](#341-network-vpc-subnets-routes-and-nat-gateway), the private network of production, and inside it are its parts, the subnets, and the machines and pods that they hold. The small box with the name of a service, beside the [load balancer](#346-load-balancing-and-ingress), is its [target group](#346-load-balancing-and-ingress), the list of the pods among which the load balancer spreads the calls of that service;
2. a box with a dashed line is a place or a group, and not a resource. The region and an availability zone are places where the resources stay. The box of the [node pool](#344-nodes-of-production-amazon-eks) stands for the nodes of the [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services) created from it, a group that grows and shrinks with the load, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes).

The outer box, of the AWS Cloud, is an exception: it has a solid line, but it is not a resource. It holds what runs in AWS.

![Architecture of the production environment of finmathly on AWS](docs/architecture-production.svg)

Read from the outside in, the diagram has three (3) groups of pieces. The first is outside AWS. Besides those who call finmathly, the users and the bank systems, it has two (2) pieces:

1. [GitHub Actions](#372-workflows-and-their-access-to-aws) runs the CI/CD, the automation that puts each release into production, as explained in [3.7.7](#377-from-a-pull-request-to-production);
2. [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), hosted by a third party, is the [identity provider](#310-authentication-and-authorization), the system that checks who calls finmathly. A person signs in there, and the program of a bank obtains there its [access token](#3103-access-token-jwt-refresh-token-and-id-token), the proof that it presents to the API.

The second group is in AWS but outside the VPC. This section explains six (6) of its pieces, all of them services that AWS manages in full, so finmathly keeps no machine for them. The diagram draws the first five (5) and leaves out the last:

1. [Amazon S3↗](https://docs.aws.amazon.com/AmazonS3/latest/userguide/Welcome.html), a store of files, holds those of the frontend, which is a React application;
2. [Amazon CloudFront↗](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Introduction.html) delivers these files to the browsers from [edge locations↗](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/HowCloudFrontWorks.html), data centers of AWS close to the users. It is the only piece of AWS outside the region of production, because its edge locations are spread around the world;
3. [DynamoDB](#348-databases-backups-and-restore) is the database of the [calculation service](#323-read-side-the-calculation-service);
4. [SQS](#324-synchronization-snapshots-and-the-queue) is the queue between the two (2) services;
5. [Amazon ECR](#342-images-and-containers) stores the images that the CI/CD builds;
6. the [control plane](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of [Amazon EKS](#344-nodes-of-production-amazon-eks) is the set of programs that command the nodes.

The third group is inside the VPC, in two (2) availability zones. For the redundancy of [3.1.1](#311-availability), both zones hold the same kinds of pieces, each zone in two (2) [subnets](#341-network-vpc-subnets-routes-and-nat-gateway), the parts into which the VPC is divided:

1. the public subnet, which the Internet reaches, holds the machine of the load balancer, which receives the API calls. It also holds a [NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway), through which the pods call the Internet;
2. the private subnet, which the Internet does not reach, holds an instance of the registry database and the nodes, with pods of both services.

Two (2) more pieces stand at the edge of the VPC. The [Internet Gateway](#341-network-vpc-subnets-routes-and-nat-gateway) connects it to the Internet. The [gateway endpoint](#341-network-vpc-subnets-routes-and-nat-gateway) takes the calls of the pods to DynamoDB, without the NAT Gateway.

The diagram is simpler than the network in five (5) points:

1. it draws the path to SQS and [ECR](#342-images-and-containers) from the NAT Gateway straight to them, without the [Internet Gateway](#341-network-vpc-subnets-routes-and-nat-gateway), the door between the VPC and the Internet, through which that traffic also goes;
2. it leaves out the paths from the nodes to the control plane of [EKS](#344-nodes-of-production-amazon-eks) and from the pods to the identity provider;
3. it draws the load balancer once, between the zones, although it runs on at least one (1) machine in the public subnet of each zone;
4. it draws the cluster with its nodes only, inside the VPC, without its control plane, which is outside it and receives the call that starts the rollouts;
5. it leaves out the router of the VPC, explained in [3.4.1](#341-network-vpc-subnets-routes-and-nat-gateway).

It also draws the download of the images and some steps of the paths in one (1) zone only, but the nodes and the pods of both zones do the same.

#### 3.4.1 Network: VPC, subnets, routes and NAT Gateway

Production runs its two (2) services in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), their running copies, which must not be called from the Internet, and neither must the [registry database](#348-databases-backups-and-restore). The pods must still call what is outside their network, such as the queue between the two (2) services. The network of production allows the second without the first. This section explains how: it starts with the network and its subnets, goes on to the gateways that connect it to what lies outside, and ends with the routes that decide where each piece of traffic goes.

AWS has data centers in several parts of the world, each part called an [AWS Region↗](https://docs.aws.amazon.com/global-infrastructure/latest/regions/aws-regions.html), and production runs in the region `us-east-1`. A region is divided into [availability zones↗](https://docs.aws.amazon.com/whitepapers/latest/aws-fault-isolation-boundaries/availability-zones.html), each a group of one (1) or more data centers with power and network of its own, so that a failure of one zone does not reach another. Production uses two (2) of them, called zone a and zone b below.

An [Amazon VPC↗](https://docs.aws.amazon.com/vpc/latest/userguide/what-is-amazon-vpc.html) (Virtual Private Cloud) is a private network in AWS, with a range of IP addresses of its own. The VPC of production spans both zones, and holds the machines that run the pods, the registry database and the [load balancer](#346-load-balancing-and-ingress), which receives the calls of the API from the Internet and passes each one to a pod.

A [subnet↗](https://docs.aws.amazon.com/vpc/latest/userguide/configure-subnets.html) is a part of the addresses of a VPC, inside one (1) zone. Each zone has two (2): (i) a public subnet, which can be reached from the Internet; and (ii) a private subnet, which cannot. The machines of the pods and the registry database are in the private subnets, and nothing there has a [public IP address↗](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-ip-addressing.html), an address that is valid on the Internet. The public subnets hold only the load balancer, which the Internet must reach, and the NAT Gateways, explained below.

The private subnets exist for security. Only the load balancer has to receive calls from the Internet, so the pods and the registry database stay where such a call cannot arrive. The guide of AWS for a production environment does the same, and puts the servers in private subnets [for additional security↗](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-private-subnets-nat.html).

Three (3) kinds of gateway connect the VPC to what lies outside it:

1. the [Internet Gateway↗](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Internet_Gateway.html) connects the VPC to the Internet, in both directions;
2. the [NAT Gateway↗](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html) (Network Address Translation) lets the machines of a private subnet call the Internet, but not be called from it. Each zone has one (1), in its public subnet;
3. the [gateway endpoint↗](https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-ddb.html) takes the traffic from the private subnets straight to [DynamoDB](#348-databases-backups-and-restore) without the NAT Gateway.

The gateways are the exits, and the VPC chooses one of them for each piece of traffic that leaves it. It has a router, which sends each packet, a piece of the traffic, on its way, and which the diagram of [3.4](#34-production-on-aws) leaves out because it is implicit. The router decides by a [route table↗](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Route_Tables.html), a list of routes. Each route pairs a destination, written as a range of IP addresses, with a target, such as a gateway. A range is written in CIDR (Classless Inter-Domain Routing) notation: 10.0.0.0/16 covers every address that starts with 10.0, and 10.0.1.0/24 every address that starts with 10.0.1.

For each packet, the router applies the route table of the subnet that the packet leaves from. Among the routes whose destination contains the address to which the packet goes, it picks the most specific one, which is the one with the smallest range. Two (2) routes show how this works:

1. every route table has the route `local` to 10.0.0.0/16, the range of the VPC, so traffic between subnets stays inside the VPC. A call that the load balancer passes to a pod takes this route;
2. the route to 0.0.0.0/0 contains every address, so it applies only when no more specific route does, which in practice means traffic to the Internet.

The route table is what makes a subnet public or private:

1. a public subnet has a route to 0.0.0.0/0 whose target is the Internet Gateway, so what it holds with a public IP address can reach the Internet and be reached from it;
2. a private subnet has no route to the Internet Gateway. Its route to 0.0.0.0/0 targets the NAT Gateway of its zone, which sits in the public subnet.

The NAT Gateway replaces the private address of the machine that calls with its own public IP address, and sends the traffic on, through the route table of its public subnet, to the Internet Gateway. The answers return through the NAT Gateway, but a connection started from the Internet does not reach the machine.

The two (2) public subnets, 10.0.1.0/24 in zone a and 10.0.3.0/24 in zone b, share one (1) route table. Each private subnet, 10.0.2.0/24 in zone a and 10.0.4.0/24 in zone b, has its own route table, so that its traffic to the Internet leaves through the NAT Gateway of the same zone. Losing one (1) zone therefore never cuts off the other.

DynamoDB is outside the VPC, but the traffic to it does not need the NAT Gateway. The private route tables also have a route whose target is the gateway endpoint and whose destination is the DynamoDB [prefix list↗](https://docs.aws.amazon.com/vpc/latest/userguide/managed-prefix-lists.html), a set of IP ranges that AWS keeps with the addresses of DynamoDB in the region. This route is more specific than the route to 0.0.0.0/0, so traffic to DynamoDB goes straight to the gateway endpoint, which delivers it to DynamoDB without leaving the network of AWS.

Everything else that the pods and their machines call outside the VPC matches only the route to 0.0.0.0/0, so it leaves through the NAT Gateway. Examples of such destinations are:

1. SQS, the [queue](#324-synchronization-snapshots-and-the-queue) between the two (2) services;
2. [ECR](#342-images-and-containers), the store of their [images](#342-images-and-containers);
3. the [control plane](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the cluster, the programs that tell the machines of the pods what to run;
4. the [identity provider](#310-authentication-and-authorization). The services fetch from it the public key with which they check the proof that each call carries, as explained in [3.10.7](#3107-check-of-the-access-token).

The [path of a registration](#349-path-of-a-registration) and the [path of a price query](#3410-path-of-a-price-query) show the network at work, step by step.

The table below lists all the routes.

<details>
<summary>Route tables</summary>

| Route table | Subnets | Destination | Target |
| --- | --- | --- | --- |
| Public | 10.0.1.0/24, 10.0.3.0/24 | 10.0.0.0/16 | local |
| | | 0.0.0.0/0 | Internet Gateway |
| Private a | 10.0.2.0/24 | 10.0.0.0/16 | local |
| | | DynamoDB prefix list | DynamoDB gateway endpoint |
| | | 0.0.0.0/0 | NAT Gateway a |
| Private b | 10.0.4.0/24 | 10.0.0.0/16 | local |
| | | DynamoDB prefix list | DynamoDB gateway endpoint |
| | | 0.0.0.0/0 | NAT Gateway b |

</details>

#### 3.4.2 Images and containers

A service of finmathly must run in the same way on every machine that runs it: that of the developer, that of staging and each of those of production. Images and containers make it so, in the three (3) environments. This section explains what each one is.

A service needs more than its own code to run. The services are built with [Spring Boot↗](https://spring.io/projects/spring-boot), a Java framework, so each one also needs the Java runtime, the program that executes Java code. An image is a package of files that holds a program and what it needs to run. That of a service holds its code and the Java runtime, so that it runs the same way on any machine with the family of processors for which it was built.

[Docker↗](https://docs.docker.com/engine/) is the program that builds the images of finmathly. It follows a [`Dockerfile`↗](https://docs.docker.com/build/concepts/dockerfile/), a text file, kept with the code of each part of finmathly, that says what goes into the image. In the local environment, the developer builds the images, which stay on that machine, as explained in [3.6.2](#362-what-differs-from-staging). For staging and production, the [CI/CD](#37-cicd) builds them and publishes them in [Amazon ECR↗](https://docs.aws.amazon.com/AmazonECR/latest/userguide/what-is-ecr.html) (Amazon Elastic Container Registry), the image registry of AWS: a store of images, from which the machines of staging and production download them.

An image registry is not to be confused with the [registry service](#322-write-side-the-registry-service), which records [securities](#211-loan-and-security).

An image is only a set of files, and a [container↗](https://docs.docker.com/learn/content/what-is-a-container/) is an image in execution. It is the program of the image, running on a machine but isolated from the other programs there: it sees the files of the image in place of those of the machine. The container stops when its program stops.

The image never changes, whatever the program does while it runs. What the program writes stays inside its container, unless the container is given a disk from outside, and a new container starts again from the files of the image. The two (2) services keep their data in their databases, outside the container, so one container of a service can take the place of another at any time.

A container is not a virtual machine. A virtual machine starts a whole operating system of its own, while a container uses the kernel, the core of the operating system, of the machine that runs it.

#### 3.4.3 Kubernetes: cluster, nodes, pods, deployments and Services

finmathly runs the [containers](#342-images-and-containers) of its services on more than one (1) machine in production, so something must decide where each one runs and replace those that fail. [Kubernetes↗](https://kubernetes.io/docs/concepts/overview/), an open-source container orchestrator, does that work. The three (3) environments of finmathly run their containers on it, so the names explained below mean the same in production, in [staging](#35-staging) and in the [local environment](#36-local-environment).

This section starts with the machines and what runs on them, and goes on to how Kubernetes keeps, updates and reaches what runs. It ends with the files in which a person describes all of it, and with the program that starts the containers.

A [cluster↗](https://kubernetes.io/docs/concepts/architecture/) is a set of machines that Kubernetes treats as one. It has two (2) parts: (i) the nodes, the machines that run the containers; and (ii) the control plane, the programs that command the nodes. The control plane keeps what was asked of the cluster, decides what runs on each node, and corrects what differs from what was asked.

A [pod↗](https://kubernetes.io/docs/concepts/workloads/pods/) is what Kubernetes runs on a node. It holds the containers that run inside it, and has a name and an address of its own. In finmathly, each pod holds one (1) container, so a pod of the [registry service](#322-write-side-the-registry-service) is one (1) running copy of that service.

A [deployment↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/) asks Kubernetes to run a service as pods. It has two (2) main parts:

1. the description of a pod, with the [image](#342-images-and-containers) of the service, the package from which its containers start, its [settings](#364-settings-environment-variables-configmaps-and-secrets), the memory that it reserves and the port that it listens on;
2. the number of replicas, which is how many pods of that description should run.

The deployment keeps that number: if it asks for two (2) pods and one (1) is lost, as when its node fails, it creates another.

A [rollout↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/#updating-a-deployment) is how a change to the description of the pod reaches the pods that are running. When the description changes, as when it names the image of a new version, Kubernetes replaces the pods of the deployment with pods made from the new description, as explained in [3.7.8](#378-updates-of-production-and-staging).

Kubernetes also follows a change to the number of replicas, but without a rollout, because no pod needs to be replaced. If the number goes from two (2) to four (4), the two (2) pods that are running stay, and Kubernetes creates two (2) more from the same description. If the number goes down, it stops the pods in excess.

A [Service↗](https://kubernetes.io/docs/concepts/services-networking/service/) solves a problem that these changes create: each new pod has a new address. The Service gives the pods of a deployment one (1) name and one (1) address inside the cluster, which stay the same, and it routes each call to a pod that is available.

A Service, written here with a capital letter, is not the same as a service of finmathly, written here with a lowercase letter. Each service of finmathly has exactly one (1) deployment, which keeps its pods running, and one (1) Service, which groups those pods.

Kubernetes also chooses the node of each pod, among those that have free what the pod reserves: memory and, in production, a share of a processor too, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes). Several pods can run on one (1) node, and the same node can run pods of both services. These pods share the memory of the node with its operating system and with Kubernetes. Each pod therefore reserves an amount of memory, its [memory request↗](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/), which the description of the pod in its deployment sets, and Kubernetes places it only on a node where that amount is still free of other requests. The same amount is the memory limit of the pod, the most that it may use, so a pod never takes memory that another one reserved.

All of this has to be asked of the cluster in writing. Kubernetes calls each thing that a cluster keeps, such as a deployment or a Service, an object, and a [manifest↗](https://kubernetes.io/docs/concepts/overview/working-with-objects/) is the written description of one (1) object. The manifest of a deployment, for example, specifies the image that its pods run. Once a manifest is handed to the cluster, Kubernetes works to keep the cluster as it describes.

The manifests of finmathly are text files, in the folder `k8s/` of the repository, as explained in [3.6.3](#363-manifests-kustomize-and-kubectl). One (1) file can hold several manifests: each service has a file of its own, with the manifest of its deployment and that of its Service.

Kubernetes decides which containers each node runs, but another program of the node runs them, its [container runtime↗](https://kubernetes.io/docs/setup/production-environment/container-runtimes/). It downloads each image that the node does not have yet, stores it on the disk of the node and starts the containers from it. The container runtime of production and of staging is [containerd↗](https://containerd.io/). That of the local environment is Docker itself, as explained in [3.6.2](#362-what-differs-from-staging). Docker, the program with which finmathly builds its images, and containerd, which runs them, are different programs, but they work together because the images follow the [OCI↗](https://opencontainers.org/) standard, a format that both programs read.

#### 3.4.4 Nodes of production: Amazon EKS

The [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of production is a group of machines of two (2) kinds. Those of the control plane command the cluster, and the [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) run the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services). Someone must create, update and replace these machines. This section explains who does it, which machines the nodes are and how a pod is reached there, and then follows a new version of a service from its [image](#342-images-and-containers) to its pods.

In production, the cluster belongs to [Amazon EKS↗](https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html), the service of AWS that runs [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services). EKS runs the control plane, on machines that finmathly does not manage, and [spreads it over three (3) availability zones↗](https://docs.aws.amazon.com/eks/latest/userguide/disaster-recovery-resiliency.html).

The nodes also need someone to take care of them. finmathly leaves that to AWS too, through [EKS Auto Mode↗](https://docs.aws.amazon.com/eks/latest/userguide/automode.html), which takes on jobs that would otherwise fall to the owner of the cluster, such as these three (3):

1. it adds and removes nodes as the pods need them, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes);
2. it keeps the operating system of the nodes up to date. Each node lives at most twenty-one (21) days. Auto Mode then replaces it with a new one, whose operating system is up to date, and the pods of the old node start again on other nodes;
3. it runs the ingress controller, the program that creates the [load balancer](#346-load-balancing-and-ingress), as explained in [3.4.6](#346-load-balancing-and-ingress).

The nodes are [Amazon EC2 instances↗](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/Instances.html), virtual machines rented from AWS. They are in the two (2) [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway) that production uses, so that the failure of one zone does not stop it, and in subnets that the Internet does not reach.

A [node pool↗](https://docs.aws.amazon.com/eks/latest/userguide/create-node-pool.html) describes the instances that Auto Mode may create. That of finmathly allows only [`t4g.medium`↗](https://docs.aws.amazon.com/ec2/latest/instancetypes/instance-types.html) instances: `t4g` is the family, a line of machines with the same kind of processor, and `medium` is the size, the smallest of that family that Auto Mode [creates↗](https://docs.aws.amazon.com/eks/latest/userguide/automode-learn-instances.html). Their processors are [AWS Graviton↗](https://aws.amazon.com/ec2/graviton/), of the ARM architecture rather than x86, so the images are built for ARM, as explained in [3.7.2](#372-workflows-and-their-access-to-aws).

A pod on one of these machines must also be reached from outside it. In EKS, each pod receives an [IP address of the VPC↗](https://docs.aws.amazon.com/eks/latest/best-practices/networking.html), taken from the [subnet](#341-network-vpc-subnets-routes-and-nat-gateway) of its node. A VPC is a [private network in AWS](#341-network-vpc-subnets-routes-and-nat-gateway). The load balancer, which receives the calls of the API, can therefore send each one straight to a pod. Two (2) pods of the same service can also run on the same node, each listening on the same port, because their addresses differ.

A new version of the [registry service](#322-write-side-the-registry-service) shows how these pieces work together. The [CI/CD](#37-cicd) builds its image and publishes it in [ECR](#342-images-and-containers), the store of the images. The [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the service is the object that describes its pods, and that description names the image that they run. The CI/CD changes it to name the new image, by its [digest](#375-git-tags-image-tags-and-digests).

The description of the pods has changed, so Kubernetes replaces them with new ones, in a [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services), as explained in [3.7.8](#378-updates-of-production-and-staging). It chooses a node for each new pod, and [containerd](#343-kubernetes-cluster-nodes-pods-deployments-and-services) downloads the image and starts the container.

That download goes from ECR to the node through the [NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway) of its zone, the exit of its network to the Internet.

#### 3.4.5 Health checks and probes

A [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) can stop working while its machine still runs, and no call should reach it then. [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) looks for such pods by asking the service at intervals. When needed, it restarts the [container](#342-images-and-containers) of the pod, the process of the service with its files. This section explains, for the three (3) environments: (i) the call that asks; (ii) how Kubernetes makes it, and what each kind of answer causes; and (iii) which part of Kubernetes notices a failure.

The process of a service may exist and still not answer, as when the service is starting. A health check is a call that asks a service only whether it can answer. Each service receives it at the path `/actuator/health`. That path comes from [Spring Boot Actuator↗](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html), a part of [Spring Boot](#342-images-and-containers). A service that is up answers `{"status":"UP"}`.

The pods run on machines called [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services). On each node, the program that calls the health check is the [kubelet↗](https://kubernetes.io/docs/concepts/architecture/#kubelet), the part of Kubernetes that takes care of the pods of that node. The [control plane](#343-kubernetes-cluster-nodes-pods-deployments-and-services) decides which pods the node runs, and the kubelet carries that out. It has the [container runtime](#343-kubernetes-cluster-nodes-pods-deployments-and-services) start their containers, checks that they keep working, and reports their state to the control plane.

The kubelet calls the health check through [probes↗](https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/). A probe is a check that the kubelet repeats on a pod at a fixed interval. It fails when no answer arrives in time or the answer is an error, and the kubelet reacts only after a number of failures in a row. Each pod of the two (2) services has three (3) probes, which make the same call and differ in when they run or in what a failure causes:

1. the startup probe waits for the service to start. The other two (2) begin only after it passes, and if the service does not start, the kubelet restarts the container;
2. the readiness probe says whether the pod can receive calls. A pod that fails it receives none until it passes again;
3. the liveness probe says whether the service still answers. If it does not, the kubelet restarts the container.

The health check leaves out the state of what the service depends on, such as its database. If it failed whenever the database is down, the liveness probe would restart containers that work, and the readiness probe would take every pod out of use at once. Neither would bring the database back.

The probes of each service are set in its [manifest](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The three (3) environments share that manifest, so the probes are the same in all of them.

A pod can fail in ways such as these three (3):

1. the process of the service ends. The kubelet sees it at once, without a probe, and restarts the container, which stays in the same pod, with the same name and address;
2. the process still runs, but no longer answers. The probes notice it, as above;
3. the whole node fails, and its kubelet with it. In production, the reports that this kubelet sent at regular intervals stop, and the control plane notices the failure by that silence. The [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services), which keeps the number of pods of a service, then creates new pods, with new addresses, which start on another node. Staging and the local environment have one (1) node only, on which the control plane also runs, so there everything stops with it.

#### 3.4.6 Load balancing and Ingress

Each service of production runs in several [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copies. [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) places them on the machines of a cluster, in two (2) [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway), separate groups of data centers. Each call must therefore reach one (1) of them, and one that can answer it. The [Application Load Balancer↗](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/introduction.html), a service of AWS, makes that choice: it receives every API call and spreads the calls among the healthy pods. This section explains how it finds the healthy pods, how it is created from a description kept in the cluster, and how a new version replaces the pods without dropping calls.

The load balancer runs on machines of its own, which AWS manages, at least one (1) in each [public subnet](#341-network-vpc-subnets-routes-and-nat-gateway). AWS calls each of these machines a node of the load balancer, and it is not a node of the cluster, a machine that runs pods.

The load balancer keeps the pods in lists, called target groups. A [target group↗](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-target-groups.html) is made for one (1) kind of call. It holds its targets, the addresses to which the load balancer may send that call, and the way to test their health. In finmathly, each target is a pod, by its own IP address, as explained in [3.4.4](#344-nodes-of-production-amazon-eks).

finmathly has one (1) target group per service, because each service receives a different kind of call. When a call arrives, a rule of the load balancer picks the target group by the URL path: a path that starts with `/calculation`, for example, leads to the [calculation service](#323-read-side-the-calculation-service). The load balancer then spreads the calls among the healthy pods of that target group, in either zone.

The load balancer does not ask Kubernetes whether a pod is healthy. It tests each pod of a target group with [health checks↗](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-health-checks.html) of its own, at the same path as the [probes](#345-health-checks-and-probes) and, while at least one passes, sends calls only to those that pass. It therefore stops sending calls to a pod that no longer answers even before the pod leaves its target group, as when the node of the pod fails.

The load balancer and its target groups are created from a description kept in the cluster. A [Service](#343-kubernetes-cluster-nodes-pods-deployments-and-services) gives its pods an address only inside the cluster, so a call from outside needs an entry to reach them. An [Ingress↗](https://kubernetes.io/docs/concepts/services-networking/ingress/) is the object of Kubernetes that describes that entry: it says which Service receives the calls of each URL path. It names Services and never a pod, and each Service leads to its own pods.

An Ingress is only a description, and it receives no call. An [ingress controller↗](https://kubernetes.io/docs/concepts/services-networking/ingress-controllers/) is the program that carries out what an Ingress describes. It keeps watching the Ingress, so what it built changes whenever the Ingress changes.

In production, the ingress controller is part of [EKS Auto Mode](#344-nodes-of-production-amazon-eks), and AWS manages it. It receives no call either. From the Ingress of finmathly, it creates the Application Load Balancer, its rules and one (1) target group for each Service, and the load balancer receives the calls.

The load balancer is thus created from an object of the cluster, but it is not part of the cluster. It is a resource of AWS, with its own nodes in the public subnets, while the nodes of the cluster run in the private subnets.

The ingress controller also keeps each target group up to date, with the pods that its Service groups. It adds a pod once the pod passes its readiness probe, the check by which Kubernetes knows that a pod can receive calls, and removes it when the pod fails that probe or is about to stop. The load balancer then sends that pod no new call and lets the calls in progress finish.

In production, a Service is therefore used for the pods that it groups, and not for its address. The load balancer sends each call straight to the address of a pod, as explained in [3.4.4](#344-nodes-of-production-amazon-eks). No part of finmathly calls the address of a Service either. The databases and the queue of production are outside the cluster, as drawn in [3.4](#34-production-on-aws). The two (2) services never call each other, since the data goes from one to the other through the queue, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue).

Kubernetes and the load balancer each judge a pod on their own, so one may take a pod as ready, or as stopped, before the other does. A [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services) that replaces the pods without dropping calls therefore needs two (2) more protections. The [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of production, the texts that describe the pods to Kubernetes, ask for both:

1. a [pod readiness gate↗](https://kubernetes-sigs.github.io/aws-load-balancer-controller/v3.1/deploy/pod_readiness_gate/), a condition that the controller adds to each new pod and fulfills only once the load balancer finds the pod healthy. Without it, Kubernetes could take a new pod as ready, and stop an old one, before the load balancer sends the new pod any call. The controller of [EKS Auto Mode adds it too↗](https://aws.amazon.com/blogs/containers/how-to-build-highly-available-kubernetes-applications-with-amazon-eks-auto-mode);
2. a short wait before a pod stops, in a [preStop hook↗](https://kubernetes.io/docs/concepts/containers/container-lifecycle-hooks/), which keeps the pod answering while the load balancer stops sending it new calls. Without it, the pod could stop while the load balancer still sends it calls, and those calls would fail.

#### 3.4.7 Autoscaling of pods and nodes

Production must handle more load without worse answers, as explained in [3.1.2](#312-scalability). Its services run in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), their running copies. The machines on which the pods run are the [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), and together they form the cluster, which [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) commands. Production scales horizontally: it adds pods and nodes as the load grows and removes them as it falls, and never makes a pod or a node larger.

This happens at two (2) levels. The number of pods follows the load, and the number of nodes follows the number of pods, so that each pod has where to run. The pods are explained first below, and then the nodes.

A [HorizontalPodAutoscaler↗](https://kubernetes.io/docs/concepts/workloads/autoscaling/horizontal-pod-autoscale/) is an object of Kubernetes that changes by itself the number of pods of a service, between a minimum and a maximum. It does so in the [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the service, the object that sets how many pods should run. Each service has its own:

1. the [registry service](#322-write-side-the-registry-service) runs from two (2) to four (4) pods;
2. the [calculation service](#323-read-side-the-calculation-service) runs from four (4) to eight (8), twice as many, because finmathly expects it to receive far more calls, as explained in [3.1.2](#312-scalability).

The HorizontalPodAutoscaler decides by how much processor the pods use. Each pod reserves a share of a processor through a processor request, as it reserves memory through its [memory request](#343-kubernetes-cluster-nodes-pods-deployments-and-services). For both services, the HorizontalPodAutoscaler keeps the average use of the pods near $70$ per cent of that share: it adds pods when the use is higher, and removes them when it is lower. It reads that use from the [Metrics Server↗](https://docs.aws.amazon.com/eks/latest/userguide/metrics-server.html), an add-on of the cluster that collects the processor and memory use of each pod.

Production uses two (2) [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway), separate groups of data centers, so that the failure of one does not stop it. The pods of each service must therefore be in both, as explained in [3.1.1](#311-availability). Each deployment asks Kubernetes to spread its pods evenly over the two (2) zones, through a [topology spread constraint↗](https://kubernetes.io/docs/concepts/scheduling-eviction/topology-spread-constraints/). When they are spread evenly, each zone has one (1) or two (2) pods of the registry service and two (2) to four (4) of the calculation service.

That constraint is a preference, so the zones may be uneven. When only one (1) zone has room for a new pod, the pod runs there rather than wait for room in the other. Kubernetes also applies the constraint only when it places a pod. It does not move a running pod to restore the balance, so the zones may stay uneven after a zone recovers.

A new pod needs a node with room for it: one that still has free both the memory and the share of a processor that the pod reserves. Kubernetes places pods only on the nodes that exist, and creates none. When no node has room, the pod waits, in the state that Kubernetes calls pending.

[Karpenter↗](https://karpenter.sh/docs/) is the program that creates the missing node. The HorizontalPodAutoscaler is part of Kubernetes, and Karpenter is not: it is a separate open-source program, made to run in a cluster of Kubernetes. finmathly does not install it, because it comes with [EKS Auto Mode](#344-nodes-of-production-amazon-eks), and AWS runs it.

Karpenter watches the cluster for pods that wait for room, and creates a node where they fit, in the zone that keeps the pods spread. The node is a new EC2 instance, a virtual machine of AWS, of a type that the [node pool](#344-nodes-of-production-amazon-eks) allows. Kubernetes then places the pod on it.

Karpenter also removes the nodes that are no longer needed. When the load falls, the HorizontalPodAutoscaler removes pods first, and Karpenter then removes the nodes that these pods left empty. It may also empty a node that is little used, by having its pods start again on the other nodes, as long as the pods stay spread over both zones.

A growth of the price queries shows the two (2) levels at work:

1. with the lowest load, each service runs its minimum number of pods, two (2) of the registry service and four (4) of the calculation service. They are spread over two (2) nodes, one (1) in each zone, and each node has room for its three (3) pods;
2. the price queries grow, and the pods of the calculation service use more than $70$ per cent of the processor that they reserve. The HorizontalPodAutoscaler raises the number of pods, and Kubernetes creates the new pods;
3. the new pods that do not fit in the two (2) nodes wait, and Karpenter creates nodes for them;
4. the price queries fall. The HorizontalPodAutoscaler removes pods, and Karpenter removes the nodes that are left empty.

With the highest load, each service runs its maximum number of pods, twelve (12) in all. How many nodes they need depends on the memory and on the share of a processor that each pod reserves, which the [manifest](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of each service sets. These nodes do not stay running all the time, because AWS charges for each node while it runs, and a node that the load does not use would cost without serving.

Karpenter also creates nodes when the load does not grow, in cases such as these two (2):

1. when a zone fails, its pods run in the other, which then needs nodes for the pods of both;
2. when a node reaches the end of its lifetime, another takes its place, as explained in [3.4.4](#344-nodes-of-production-amazon-eks).

An update to a new version replaces the pods and does not raise their number, as explained in [3.7.8](#378-updates-of-production-and-staging).

#### 3.4.8 Databases, backups and restore

Each service of production has a database of its own, and production must not lose its data or stop when a machine fails. The [registry service](#322-write-side-the-registry-service) records the data, so its database has a second instance and backups. The database of the [calculation service](#323-read-side-the-calculation-service) is DynamoDB, which keeps each table in several availability zones, as explained in [3.1.1](#311-availability). It holds only a copy of a part of that data, which reaches it through a queue. Each message of the queue carries a [snapshot](#432-snapshots), the copy of one (1) record, with its [version](#431-versions), a number that rises with each change to that record.

This section explains the two (2) databases, and then how the copy is built again when the first database is restored.

The registry service uses [Amazon RDS for PostgreSQL↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_PostgreSQL.html), a PostgreSQL database managed by [Amazon RDS↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html) (Amazon Relational Database Service), on instances of the type `db.t4g.micro`. The type sets how much memory and processing each instance, which is one (1) database server, has.

An instance runs in one (1) [availability zone](#341-network-vpc-subnets-routes-and-nat-gateway), a group of data centers. On its own, it would therefore be a component without a substitute, as explained in [3.1.1](#311-availability). The registry database is therefore a [Multi-AZ deployment↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Concepts.MultiAZ.html) of two (2) instances in different zones: (i) the primary, which the registry service uses; and (ii) the standby, which receives no calls and keeps a copy of the data.

RDS copies each write to the standby before confirming it. When the primary fails, RDS switches to the standby on its own, in a [failover↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Concepts.MultiAZ.Failover.html). A failover therefore loses no confirmed change of the registry service, the source of truth of the system, as explained in [3.2.2](#322-write-side-the-registry-service).

The registry database has no public IP address. It belongs to a [DB subnet group↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_VPC.WorkingWithRDSInstanceinaVPC.html), the set of subnets in which RDS may place its instances. They are the two (2) [private subnets](#341-network-vpc-subnets-routes-and-nat-gateway), which the Internet does not reach.

The [backups of the registry database are automatic↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_WorkingWithAutomatedBackups.html) and kept for seven (7) days, and a [restore↗](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_PIT.html) creates another database as it was at any moment of those days.

The calculation service uses [Amazon DynamoDB↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Introduction.html), a key-value database that AWS manages in full: it finds each record by a key, and finmathly has no instance of it to choose or to manage. It runs in [on-demand mode↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/on-demand-capacity-mode.html), in which DynamoDB follows the number of requests by itself and finmathly sets no capacity beforehand. An RDS instance, by contrast, keeps its size until someone changes it.

DynamoDB holds two (2) tables, `security_snapshot` and `index_value_snapshot`, explained in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys). The [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the calculation service, its running copies, reach it by a direct path of the network, as explained in [3.4.1](#341-network-vpc-subnets-routes-and-nat-gateway). The registry service also has the data of these tables, so they need no backups of their own.

When only that copy is lost, the [republishing routine](#333-republishing-routine), which publishes the latest version of every [security](#211-loan-and-security) and of every [index value](#224-index-and-index-values) to the queue again, rebuilds it. After a restore of the registry database, that routine alone is not enough, because the restore loses the versions written after the moment that it brings back, but DynamoDB may still hold them. Its [conditional write](#325-idempotency-message-order-and-the-dead-letter-queue), which accepts a snapshot only when none is stored or its version is higher than the stored one, would then refuse the restored versions as old. For example, if a security was at version 3 at that moment and reached version 5 afterwards, DynamoDB holds version 5. The next change of the security, which the restored database numbers 4, is refused.

The copy is therefore emptied and built again from the restored data, in four (4) steps:

1. both services are stopped, so that nothing writes in the meantime;
2. the queue and its [dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue), which holds the messages that kept failing, are [purged↗](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_PurgeQueue.html), so that no message of the lost versions arrives later;
3. both DynamoDB tables are emptied, so that every restored version is accepted;
4. the services start again, the registry service with the address of the restored database, and the republishing routine runs, at least sixty (60) seconds after the purge. A purge takes up to sixty (60) seconds, and a message sent to the queue in that time may be deleted with the others.

#### 3.4.9 Path of a registration

A registration is a call that changes the data of finmathly, such as one that registers a [security](#211-loan-and-security). This section follows it through the pieces of production, to show what each one does. The call reaches the [registry service](#322-write-side-the-registry-service), which saves the change. When the calculation of the prices needs that change, as with a security, a copy of it then goes through a queue to the [calculation service](#323-read-side-the-calculation-service), which calculates the prices from it.

Both services run in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), their running copies. The pods are inside the [VPC](#341-network-vpc-subnets-routes-and-nat-gateway). The queue, SQS, and the database of the calculation service, DynamoDB, are outside it. A pod reaches SQS by the general exit to the Internet, the [NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway). It reaches DynamoDB by a direct path, the [gateway endpoint](#341-network-vpc-subnets-routes-and-nat-gateway).

The registration of a security takes seven (7) steps, numbered as in the diagram of [3.4](#34-production-on-aws):

1. the browser calls the API;
2. the call enters the VPC through its door to the Internet, the [Internet Gateway](#341-network-vpc-subnets-routes-and-nat-gateway). It then reaches the [load balancer](#346-load-balancing-and-ingress);
3. the load balancer picks a healthy pod of the registry service, in either of the two (2) [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway) of production, its groups of data centers, and forwards the call to the address of that pod;
4. the registry service checks the [access token](#3103-access-token-jwt-refresh-token-and-id-token) of the call, which says who makes it, as explained in [3.10.7](#3107-check-of-the-access-token). It then writes the new [version](#431-versions) of the security to its database, [RDS](#348-databases-backups-and-restore). In the same [transaction](#47-transactions), it writes a [snapshot](#432-snapshots). The response returns along the same path, without waiting for the next steps;
5. the [relay](#332-solution-the-outbox-and-the-relay) sends the snapshot to the queue, through the NAT Gateway;
6. the calculation service reads the snapshot from the queue, also through the NAT Gateway;
7. the calculation service writes the snapshot to DynamoDB, through the gateway endpoint. It discards a snapshot that is not newer than the one that it already holds, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

The same steps apply when a security is changed, and when an [index value](#224-index-and-index-values) is created or corrected.

#### 3.4.10 Path of a price query

A [price query](#323-read-side-the-calculation-service) is a call that asks the [calculation service](#323-read-side-the-calculation-service) for the prices of a [security](#211-loan-and-security). This section follows it through the pieces of production, by the numbers of the diagram of [3.4](#34-production-on-aws). It shares the first two (2) steps with the [path of a registration](#349-path-of-a-registration), which takes the numbers from 3 to 7, so its own steps are 8 and 9:

1. in steps 1 and 2, the browser or the program of a bank calls the API. The call enters the [VPC](#341-network-vpc-subnets-routes-and-nat-gateway). It reaches there the [load balancer](#346-load-balancing-and-ingress), which spreads the calls;
2. in step 8, the load balancer picks a healthy [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) and forwards the call to it;
3. in step 9, the calculation service reads the data that it needs from its database, [DynamoDB](#348-databases-backups-and-restore). The database is outside the VPC, and the read goes by a direct path to it, the [gateway endpoint](#341-network-vpc-subnets-routes-and-nat-gateway).

Before the read, the service checks the [access token](#3103-access-token-jwt-refresh-token-and-id-token) of the call, which says who makes it. What it reads are [snapshots](#432-snapshots), complete copies of records: that of the security and, when an [index](#224-index-and-index-values) such as inflation affects it, those of the values of that index that the calculation needs. It calculates the prices from them, and the response returns along the same path.

### 3.5 Staging

Staging is the environment where each change to the code is tried before it reaches production. As in production, [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) runs the services there, in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services). Two (2) things make staging smaller than production:

1. it has one (1) machine, an EC2 instance of AWS, and runs [k3s](#351-k3s-and-what-staging-shares-with-production);
2. on that machine, pods also take the place of the services of AWS that production uses for the databases, the queue, the [load balancer](#346-load-balancing-and-ingress) and the frontend. What remains on AWS is, above all, the virtual machine, its network and the store of the [images](#342-images-and-containers).

Staging therefore gives up the three (3) [quality requirements](#31-quality-requirements) of production, as explained in [3.5.2](#352-what-differs-from-production). It gives up availability in full, since nothing answers in the place of a piece that fails, and scalability too, since its capacity does not grow with the load. It gives up in part consistency, the agreement between the data of the [registry service](#322-write-side-the-registry-service) and that of the [calculation service](#323-read-side-the-calculation-service), since the queue that carries the changes from one to the other can lose messages.

The diagram below shows staging. Its arrows and its boxes mean what they mean in the diagram of [3.4](#34-production-on-aws).

![Architecture of the staging environment of finmathly on AWS](docs/architecture-staging.svg)

#### 3.5.1 k3s and what staging shares with production

[Staging](#35-staging) is the environment where each change is tried before it reaches [production](#34-production-on-aws), and the trial is worth only as much as the two (2) have in common. This section goes through what they share, such as the code, the program that runs the services, which in staging is k3s, and the accounts of the users.

Staging runs each [build](#373-version-numbers-of-builds-and-releases), a version made whenever the code changes. Production usually runs a release, a version built again from the code of a build that staging ran, as explained in [3.7.6](#376-releases-rebuilt-from-builds). The [images](#342-images-and-containers) of the services, the packages from which they run, and the files of the frontend that reach production therefore come from code that staging tried.

Both environments run the two (2) services on [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), the program that keeps the services running on a cluster, the group of machines that it commands. What differs is who packages Kubernetes. In staging, it is [k3s↗](https://docs.k3s.io/), one (1) program for a small machine that brings Kubernetes with what a cluster needs. In production, it is [EKS](#344-nodes-of-production-amazon-eks).

What Kubernetes calls each thing therefore means the same in both. A [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) is a running copy of a service, and a deployment is the object that keeps the pods of a service running. The others are explained in [3.4.3](#343-kubernetes-cluster-nodes-pods-deployments-and-services).

k3s comes with a [container runtime](#343-kubernetes-cluster-nodes-pods-deployments-and-services). It is [containerd](#343-kubernetes-cluster-nodes-pods-deployments-and-services), as in production. Docker, the program that builds the images, is therefore not installed on the machine of staging, which only receives images already built.

Staging and production describe the deployment of each service in the same [manifest](#343-kubernetes-cluster-nodes-pods-deployments-and-services), a text file that every environment shares, as explained in [3.6.3](#363-manifests-kustomize-and-kubectl). That manifest sets, for example, how much memory each pod reserves and how Kubernetes checks that the pod works, through its [probes](#345-health-checks-and-probes).

The services receive their [settings](#364-settings-environment-variables-configmaps-and-secrets), the values that change from one environment to another, in the same way in both: the deployment hands them to the service when it starts.

Outside the cluster, production and staging also share things such as these two (2):

1. the store from which both download the images of finmathly, [ECR](#342-images-and-containers);
2. the accounts of the users. They are kept in the [identity provider](#310-authentication-and-authorization), the system that checks who signs in, in one (1) space of it, called a [realm](#31010-keycloak-the-identity-provider-and-its-realms). Each environment has there its own [clients](#3101-clients-and-credentials).

The two (2) environments are also served over HTTPS, as explained in [3.5.6](#356-cors-and-https).

#### 3.5.2 What differs from production

[Staging](#35-staging), where each change is tried, costs much less than [production](#34-production-on-aws), because it runs on one (1) machine and does without what production has to stay up and to grow. What differs says what a trial in staging cannot show. In both, [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) keeps the services running. Each service runs as one (1) or more [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copies, and the machines that run them are the [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services).

The main differences are eight (8):

1. the machines. Staging has one (1) node, a virtual machine of AWS in a single [availability zone](#341-network-vpc-subnets-routes-and-nat-gateway), one of the groups of data centers of AWS. Production has nodes in two (2) zones. The programs that command the nodes, the control plane, also run on that one machine, and in production [EKS](#344-nodes-of-production-amazon-eks) keeps them apart, in three (3) zones;
2. the number of pods. Each service keeps one (1), and the numbers of pods and of nodes never change. Production adds and removes both with the load, as explained in [3.4.7](#347-autoscaling-of-pods-and-nodes). The [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of staging therefore leave out what serves only that growth or the spread of the pods over two (2) zones, such as the object that changes the number of pods;
3. the databases and the queue. In production they are services of AWS. In staging, three (3) programs take their place, each in a pod: PostgreSQL, [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) and the queue [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), as explained in [3.5.4](#354-pods-of-staging-the-services-and-what-stands-in-for-aws). PostgreSQL has no second instance ready to replace it, and ElasticMQ keeps its messages in memory;
4. the frontend and what receives the calls. The frontend is a pod with a web server, and in production two (2) services of AWS store and deliver its files, as explained in [3.4](#34-production-on-aws). The calls enter through [Traefik](#355-traefik-the-ingress-controller-of-k3s), a program that comes with [k3s](#351-k3s-and-what-staging-shares-with-production), the packaging of Kubernetes that staging uses, in place of the [load balancer](#346-load-balancing-and-ingress). The two (2) protections that production needs because of its load balancer, explained in [3.4.6](#346-load-balancing-and-ingress), are therefore left out;
5. the network. It is one (1) [subnet](#341-network-vpc-subnets-routes-and-nat-gateway), and the Internet reaches the machine in it by a public address, while the nodes and the registry database of production are in subnets that it does not reach. That network is apart from the one of production, as explained in [3.5.3](#353-instance-and-network);
6. the update of a service. Staging stops the old pod before it starts the new one, and production replaces its pods a few at a time, as explained in [3.7.8](#378-updates-of-production-and-staging);
7. how the update arrives. The [CI/CD](#37-cicd) sends a command to the machine of staging through a service of AWS, as explained in [3.5.3](#353-instance-and-network). In production, it calls the control plane, which AWS offers as a service;
8. the values of the [settings](#364-settings-environment-variables-configmaps-and-secrets), such as the addresses of the pods of item 3 and the domains of staging.

These differences give up the three (3) [quality requirements](#31-quality-requirements) of production, the first two (2) in full and the third in part:

1. staging does not meet the [availability](#311-availability) requirement, because nothing has a substitute. It does not answer when the machine or its zone fails, and each service is down while it is updated;
2. it does not meet the [scalability](#312-scalability) requirement, because its capacity is fixed. One (1) pod of each service answers every call, however many arrive;
3. it meets the [consistency](#313-consistency) requirement only in part. The queue carries the changes from the [registry service](#322-write-side-the-registry-service), which records the data, to the copy from which the [calculation service](#323-read-side-the-calculation-service) calculates the prices. Messages are lost when ElasticMQ, the queue of staging, restarts. The copy then lacks the change of a lost message until the record changes again or a person runs the [republishing routine](#333-republishing-routine), which sends the records again.

Staging can give them up because it only tries changes. A stop of staging interrupts a trial, and nothing in production, because each environment is complete, with services, databases and a queue of its own, as explained in [3](#3-system-design).

Staging therefore cannot show things such as these four (4):

1. how the pieces behave with several pods, such as two (2) pods of the calculation service that receive two (2) changes to the same [security](#211-loan-and-security) at once;
2. an update that replaces the pods a few at a time;
3. the growth with the load;
4. the services of AWS that its pods replace, such as the load balancer and the databases.

The [integration tests](#552-integration-tests) cover part of them, such as two (2) [transactions](#47-transactions) of the registry service that look for changes to publish at the same time, and production shows the rest.

#### 3.5.3 Instance and network

[Staging](#35-staging) runs whole on one (1) machine of AWS. That machine must be reached from the Internet, receive each new version and have no access to the data of production. This section explains how its network and its permissions do it.

On that machine, each program of finmathly runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copy. What keeps the pods running is [k3s](#351-k3s-and-what-staging-shares-with-production). The machine with its pods is the cluster.

The machine is an EC2 instance, a virtual machine rented from AWS. Its type, `t4g.medium`, is that of the machines of production, with a processor of the ARM family, as explained in [3.4.4](#344-nodes-of-production-amazon-eks). It is in a [VPC](#341-network-vpc-subnets-routes-and-nat-gateway) that only staging uses, with the addresses 10.1.0.0/16, that is, those that start with 10.1.

That network has one (1) part, the subnet 10.1.1.0/24, which is public, and the instance in it has a public IP address, valid on the Internet. The routes of the subnet are two (2). One keeps the traffic to the addresses of the VPC inside it. The other sends all the rest to the [Internet Gateway](#341-network-vpc-subnets-routes-and-nat-gateway). The instance therefore reaches the Internet, and is reached from it, without any other piece.

Staging therefore has no [NAT Gateway](#341-network-vpc-subnets-routes-and-nat-gateway), which lets machines without a public address call the Internet. It has no [load balancer](#346-load-balancing-and-ingress) either, the piece that in production receives the calls and spreads them among the pods. [Traefik](#355-traefik-the-ingress-controller-of-k3s) receives the calls at the public IP address of the instance, and the pods keep addresses only inside the cluster.

Two (2) things keep staging away from the data of production:

1. the VPC of staging is apart from that of production, and the registry database of production has no address outside its own VPC, as explained in [3.4.8](#348-databases-backups-and-restore). Nothing in staging can therefore reach it;
2. the permissions of the instance give no access to the data of production that is outside any VPC, such as that in DynamoDB, a [database](#348-databases-backups-and-restore), and in SQS, the [queue](#324-synchronization-snapshots-and-the-queue). In AWS, the instance has these permissions through its [Identity and Access Management (IAM) role↗](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html), and only they keep staging away from that data.

The instance downloads the [images](#342-images-and-containers) of its pods, the packages from which they run, through the Internet Gateway. Those of the pieces of finmathly come from two (2) stores, called image registries:

1. the images of finmathly come from [ECR](#342-images-and-containers), the registry of AWS, whose credentials last twelve (12) hours. A plugin installed on the instance, the [ECR credential provider↗](https://docs.k3s.io/cli/agent), asks for new credentials whenever they are needed, with the IAM role of the instance;
2. the images of the databases and of the queue of staging, listed in [3.5.4](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), are public, and come from [Docker Hub↗](https://hub.docker.com/), the public image registry of Docker.

The updates come from the [CI/CD](#37-cicd). To update a service, it changes the description of the service in the cluster, so that it names the new image, as explained in [3.7.8](#378-updates-of-production-and-staging). The part of k3s that receives such a change, the control plane, runs inside the instance. To call it directly, the CI/CD would need a port of the instance open to the Internet, and through it anyone could try to command the cluster.

The CI/CD therefore sends that change as a command through [AWS Systems Manager↗](https://docs.aws.amazon.com/systems-manager/latest/userguide/what-is-systems-manager.html), a service of AWS. An agent, a program installed on the instance, fetches the command over the Internet and runs it, so the instance needs no open port for the CI/CD. Production needs no such service, because its control plane is itself a service of AWS, [EKS](#344-nodes-of-production-amazon-eks), which the CI/CD calls with its credentials of AWS.

#### 3.5.4 Pods of staging: the services and what stands in for AWS

[Staging](#35-staging) runs on one (1) machine of [AWS](#34-production-on-aws). In production, services of AWS hold the databases and the queue and deliver the frontend. In staging, ordinary programs do that work on the same machine, which costs less. Everything of finmathly therefore runs on that machine. The one exception is the [identity provider](#310-authentication-and-authorization), the system that checks who signs in, which a third party hosts, as explained in [3.10.10](#31010-keycloak-the-identity-provider-and-its-realms).

The programs of finmathly run in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), on [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), which [k3s](#351-k3s-and-what-staging-shares-with-production) brings to that machine. Some pods come with k3s, such as [Traefik](#355-traefik-the-ingress-controller-of-k3s), which receives the calls in place of the [load balancer](#346-load-balancing-and-ingress) of production. Those of finmathly are these, each with a [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) that keeps it running:

1. the frontend, in a web server, as detailed below;
2. the [registry service](#322-write-side-the-registry-service) and the [calculation service](#323-read-side-the-calculation-service), with one (1) pod each;
3. PostgreSQL, the database of the registry service, in place of [RDS](#348-databases-backups-and-restore), the service of AWS that runs it in production;
4. [DynamoDB local↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html), the database of the calculation service. It is the version of [DynamoDB](#348-databases-backups-and-restore) that AWS distributes to run on any machine;
5. [ElasticMQ↗](https://github.com/softwaremill/elasticmq), the queue that carries the changes from the registry service to the calculation service. It is an open-source program that answers the calls that finmathly makes to [SQS](#324-synchronization-snapshots-and-the-queue), the queue of production.

The web server of the frontend is [nginx↗](https://nginx.org/en/), an open-source program that answers the requests of a browser with files. The frontend needs no other program on a server, because its React files run in the browser, which downloads them. The [image](#342-images-and-containers) of the frontend, the package from which its pod runs, therefore starts from the image of nginx and adds only those files and the settings of nginx.

Each service reaches the pods of PostgreSQL, DynamoDB local and ElasticMQ that it uses by the name of the [Service](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of each, such as `postgres`. The name of a Service stays the same when its pod is replaced. In production, by contrast, no part of finmathly calls the address of a Service, as explained in [3.4.6](#346-load-balancing-and-ingress).

PostgreSQL and DynamoDB local keep their data on the disk of the machine. Each asks Kubernetes for that storage through a [PersistentVolumeClaim↗](https://kubernetes.io/docs/concepts/storage/persistent-volumes/), an object of Kubernetes that outlives the pods that use it, so the data stays when a pod is replaced.

ElasticMQ keeps its messages in memory, so a message not yet consumed is lost if the pod of ElasticMQ restarts. SQS, in production, stores each message in several [availability zones](#341-network-vpc-subnets-routes-and-nat-gateway), so the failure of one does not lose it, as explained in [3.1.1](#311-availability). The calculation service keeps a copy of part of the data of the registry service, which these messages update, so the copy then lacks the change of a lost message. Nothing signals the loss in staging. A person who notices it runs the republishing routine of [3.3.3](#333-republishing-routine), which sends the data again.

#### 3.5.5 Traefik, the ingress controller of k3s

[Staging](#35-staging) runs on one (1) machine with [k3s](#351-k3s-and-what-staging-shares-with-production), and each of its programs runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services). A pod has an address only inside the cluster, which is the machine with its pods, so a call from outside cannot reach it by itself: it needs an entry. In staging, that entry is Traefik, a program that receives every call from outside and passes each one to the right pod.

What Traefik must do is written in an [Ingress](#346-load-balancing-and-ingress). The program that reads the Ingress and puts it into practice is called an ingress controller.

In production, the ingress controller creates a [load balancer](#346-load-balancing-and-ingress) and receives no call itself, since the load balancer receives them, as explained in [3.4.6](#346-load-balancing-and-ingress). In staging, [Traefik↗](https://docs.k3s.io/networking/networking-services), which comes with k3s, does both: it reads the Ingress and also receives the calls, at the public IP address of the machine.

Traefik is a [reverse proxy↗](https://en.wikipedia.org/wiki/Reverse_proxy), a server that passes a call on to another server and returns its answer. It picks that server in two (2) steps:

1. the domain of the call tells the frontend from the API;
2. in a call to the API, the first part of the URL path names the service, as it does in production. `/registry` leads to the [registry service](#322-write-side-the-registry-service), which records the data. `/calculation` leads to the [calculation service](#323-read-side-the-calculation-service), which calculates the prices.

The frontend and the API have a domain each, in staging as in production. The browser finds the server of a domain through the [DNS↗](https://developer.mozilla.org/en-US/docs/Glossary/DNS) (Domain Name System), which translates a domain into an IP address. In production, the two (2) domains lead to two (2) different places: [CloudFront](#34-production-on-aws), which delivers the files of the frontend, and the load balancer. In staging, both lead to the IP address of the one (1) machine, so the DNS does not separate them. Traefik does, because every call says which domain it is for, such as in the [`Host`↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Host) [header](#381-what-an-api-is) of HTTP/1.1.

Traefik and the frontend are two (2) pods because each does one (1) thing. Traefik routes the calls and ends HTTPS: it receives each call encrypted and passes it on to its pod without encryption, over HTTP. It holds no file, and it is the entry of the frontend and of both services. The pod of the frontend only serves its files.

The web server of that pod, [nginx](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), could also route, but k3s brings Traefik ready, and Traefik reads its routes from an Ingress, so the routes of staging are described as those of production are.

With these pieces, staging answers the same calls that production does. What changes is the piece that takes each step, as two (2) kinds of call show:

1. in a call that changes data, such as one that registers a [security](#211-loan-and-security), Traefik passes the call to the pod of the registry service, which writes the change to the pod of PostgreSQL. When the calculation of the prices needs that change, the registry service then sends a copy of it to [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws). The calculation service reads it from there and stores it in [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), its database;
2. in a call that asks for a price, Traefik passes the call to the pod of the calculation service, which reads what it needs from DynamoDB local.

All these pieces are on one (1) machine, so these steps never leave it. In production, the queue and the database of the calculation service are outside the network of the pods, and the steps to them cross its gateways, as explained in [3.4.9](#349-path-of-a-registration).

#### 3.5.6 CORS and HTTPS

The frontend runs in the browser, and calls the API from there, at a domain that is not its own. This section explains two (2) things that this requires, in this order: (i) how the API allows calls from the page of the frontend; and (ii) why both are served over HTTPS. The first holds for the three (3) environments, each with values of its own. The second holds for production and staging, and the [local environment](#36-local-environment) needs no HTTPS, as explained in [3.6.2](#362-what-differs-from-staging).

The frontend calls the API from another origin. An origin is the protocol, the domain and the port of an address, taken together, and the domains of the frontend and of the API differ, as explained in [3.5.5](#355-traefik-the-ingress-controller-of-k3s). By a rule of the browser, the [same-origin policy↗](https://developer.mozilla.org/en-US/docs/Web/Security/Defenses/Same-origin_policy), the code of a page cannot read the response to a call to another origin. The rule protects the user: without it, the page of a malicious site could call the site of a bank, with the session that the user has open there, and read the balance of the user.

A server lifts that rule for the origins that it chooses through [CORS↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/CORS) (cross-origin resource sharing), a set of headers in its responses that tell the browser what it allows. The API of finmathly allows one (1) origin in each environment, that of its frontend. The local environment allows one (1) more, that of the server from which a developer tries a change to the frontend, as explained in [3.6.8](#368-how-to-change-and-test-the-code).

Only a browser applies the same-origin policy, so CORS does not protect the API from other programs. What protects the API is the [access token](#3103-access-token-jwt-refresh-token-and-id-token), as explained in [3.10.7](#3107-check-of-the-access-token).

Before a call to another origin, the browser asks the API whether it allows that call, unless it still holds a recent answer for that call or the call is a simple request, which goes straight to the API. A [simple request↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/CORS#simple_requests) is a `GET`, a `HEAD` or a `POST` that carries only a few basic headers, such as `Accept`. If it has a body, the body is in a format that an HTML form sends, which JSON is not. No call of the frontend to the API is a simple request, not even a `GET`, because every one carries the `Authorization` header.

The browser asks in a [preflight request↗](https://developer.mozilla.org/en-US/docs/Glossary/Preflight_request), a call with the method `OPTIONS` that names the origin of the page, the method of the call to come and those of its headers that are not basic. The browser makes that call only when the API allows all of them.

The API is answered by two (2) services. The [calculation service](#323-read-side-the-calculation-service) calculates prices and lists the [securities](#211-loan-and-security) that it has received, which changes nothing, so it allows one (1) method, `GET`, and one (1) header, `Authorization`, which carries the access token. The [registry service](#322-write-side-the-registry-service) reads and changes the data, so it allows the methods `GET`, `POST`, `PUT` and `DELETE`, and four (4) headers:

1. `Authorization`, as in the calculation service;
2. `Content-Type`, which says that the body of a `POST` or a `PUT` is JSON;
3. `If-Match`, which carries the version of the record that a change expects, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency);
4. `If-None-Match`, which makes the addition of a record fail when the record already exists. Only the addition of an [index value](#224-index-and-index-values), such as the value of an inflation index in a month, uses it, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency).

The registry service also exposes two (2) headers of its responses, which the browser would otherwise hide from the code of another origin:

1. `ETag`, which carries the version of a record, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency);
2. `Location`, which carries the path of the record that a `POST`, or the `PUT` that adds an index value, created.

In production and in staging, both the frontend and the API are served over HTTPS, each for a reason of its own:

1. the frontend needs it for the sign-in. A part of it, [PKCE](#3105-authorization-code-flow-and-pkce), uses cryptography that a browser offers only to a [secure page↗](https://developer.mozilla.org/en-US/docs/Web/Security/Defenses/Secure_Contexts). A secure page is one received over HTTPS or from the machine itself;
2. the API needs it because a browser does not let a page received over HTTPS call an API without HTTPS.

The piece that receives the calls ends the HTTPS connection, which means that it decrypts them. In production, that piece is [CloudFront](#34-production-on-aws) for the frontend and the [load balancer](#346-load-balancing-and-ingress) for the API. In staging, it is [Traefik](#355-traefik-the-ingress-controller-of-k3s) for both, as explained in [3.5.5](#355-traefik-the-ingress-controller-of-k3s).

### 3.6 Local environment

The local environment is finmathly on the machine of the developer. It is the first place where a change runs, before it reaches [staging](#35-staging), and it uses neither [AWS](#34-production-on-aws) nor the [CI/CD](#37-cicd): the developer starts it and stops it by commands on that machine.

It is staging brought to the machine of the developer. It runs the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of staging and one (1) more, that of [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), where the users sign in. As in staging, what keeps them running is [k3s](#351-k3s-and-what-staging-shares-with-production). The local environment changes only what that machine, outside AWS, lacks or needs, as explained in [3.6.2](#362-what-differs-from-staging).

Because the pieces are the same, a problem between two (2) of them can show up on that machine, before the CI/CD builds anything. An example is a message that the [registry service](#322-write-side-the-registry-service) sends and that the [calculation service](#323-read-side-the-calculation-service) cannot read.

Three (3) things of the local environment have a section of their own:

1. the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services), the descriptions of its pieces that [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) reads, as explained in [3.6.3](#363-manifests-kustomize-and-kubectl);
2. the settings, which the pieces receive when they start, as explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets);
3. the build tools, which turn the code into what runs in the [containers](#342-images-and-containers) and in the browser, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite).

How to start, use, change and stop the environment is in the last four (4) sections, from [3.6.6](#366-how-to-start-it) to [3.6.9](#369-how-to-stop-it), which are about the local environment alone. The three (3) sections above hold for staging and production too, and each one says what changes there.

The diagram below shows the seven (7) pods of finmathly in the local environment and the calls between them. [Traefik](#355-traefik-the-ingress-controller-of-k3s), which comes with k3s and receives the calls to the frontend and to the API, as in staging, is drawn apart from them.

Its arrows and its boxes mean what they mean in the diagram of [3.4](#34-production-on-aws). It leaves out the calls by which the services fetch from Keycloak, the [identity provider](#310-authentication-and-authorization), the key with which they check who calls, explained in [3.10.7](#3107-check-of-the-access-token). The developer uses finmathly in the browser, as a test user, or calls the API directly, as the [test client](#362-what-differs-from-staging).

![Architecture of the local environment of finmathly on the machine of the developer](docs/architecture-local.svg)

The three (3) environments run the containers of the two (2) services on Kubernetes, and differ in what surrounds them. The names of AWS in the column of production are explained in [3.4](#34-production-on-aws) and in its subsections:

| | Production | Staging | Local environment |
| --- | --- | --- | --- |
| The Kubernetes | [Amazon EKS](#344-nodes-of-production-amazon-eks) | [k3s](#351-k3s-and-what-staging-shares-with-production) | k3s |
| The nodes | EC2 instances that EKS adds and removes | one (1) EC2 instance | the machine of the developer |
| The [container runtime](#343-kubernetes-cluster-nodes-pods-deployments-and-services) | containerd | containerd | Docker |
| The pods of each service | two (2) to four (4) of the registry service and four (4) to eight (8) of the calculation service | one (1) | one (1) |
| What receives the calls to the API | the Application Load Balancer, which the [ingress controller](#346-load-balancing-and-ingress) of EKS creates | [Traefik](#355-traefik-the-ingress-controller-of-k3s) | Traefik |
| The protocol of the calls | HTTPS | HTTPS | HTTP |
| The frontend | S3 and CloudFront | a pod with a web server | the same pod |
| The databases | [RDS and DynamoDB](#348-databases-backups-and-restore) | [pods of PostgreSQL and DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) | the same pods |
| The queue | [SQS](#324-synchronization-snapshots-and-the-queue) | a [pod of ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) | the same pod |
| The identity provider | Keycloak at a third party | Keycloak at a third party | a pod of Keycloak |
| The images of the services | built by the CI/CD and stored in ECR | built by the CI/CD and stored in ECR | built and stored on the machine of the developer |
| An update of a service | the CI/CD replaces the pods a few at a time | the CI/CD stops the old pod and then starts the new one | the developer asks for it, and the old pod stops before the new one starts |

#### 3.6.1 What it shares with staging

The [local environment](#36-local-environment) is finmathly on the machine of the developer, where a change runs first. The more it has in common with [staging](#35-staging), the next environment of the change, the fewer problems appear only there.

Both run [k3s](#351-k3s-and-what-staging-shares-with-production), in which [Traefik](#355-traefik-the-ingress-controller-of-k3s) receives the calls to the frontend and to the API. On it, each program runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copy, and the local environment has the pods of staging, as explained in [3.5.4](#354-pods-of-staging-the-services-and-what-stands-in-for-aws):

1. the frontend, in [nginx](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) with its React files;
2. the [registry service](#322-write-side-the-registry-service) and the [calculation service](#323-read-side-the-calculation-service), with one (1) pod each;
3. PostgreSQL, the database of the registry service;
4. [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the database of the calculation service;
5. [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the queue between the two (2) services.

These pods come from the same [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services), as explained in [3.6.3](#363-manifests-kustomize-and-kubectl). The local environment therefore gives them much of what staging gives them, such as the routes of Traefik, the memory of each pod, the [probes](#345-health-checks-and-probes) and the addresses of the databases and of the queue. An update also stops the old pod before it starts the new one, as explained in [3.7.8](#378-updates-of-production-and-staging).

PostgreSQL, DynamoDB local and ElasticMQ run from the same [images](#342-images-and-containers) as in staging, the packages that hold each program. The images of the services and of the frontend are built from the same Dockerfiles, the text files that say what goes into each image, but on the machine and from the code being changed, as explained in [3.6.2](#362-what-differs-from-staging).

PostgreSQL and DynamoDB local keep their data on the disk of the machine, as in staging: each asks [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) for that storage by a [PersistentVolumeClaim](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), so the data stays when a pod is replaced. ElasticMQ keeps its messages in memory, as in staging.

#### 3.6.2 What differs from staging

The [local environment](#36-local-environment) is [staging](#35-staging) on the machine of the developer. What differs between them says what each change still has to prove in staging. The main differences are nine (9):

1. [k3s](#351-k3s-and-what-staging-shares-with-production) runs on the machine of the developer, in place of a virtual machine of AWS;
2. the [images](#342-images-and-containers) of the services and of the frontend are built on that machine, and do not come from [ECR](#342-images-and-containers);
3. the [container runtime](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of k3s is [Docker](#342-images-and-containers), in place of [containerd](#343-kubernetes-cluster-nodes-pods-deployments-and-services);
4. the domains are `finmathly.localhost`, of the frontend, and `api.finmathly.localhost`, of the API, without HTTPS;
5. [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms) runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the machine, with users of its own, and is not hosted by a third party;
6. four (4) pods can be called from outside k3s without passing through [Traefik](#355-traefik-the-ingress-controller-of-k3s);
7. PostgreSQL holds a second database, which only the [integration tests](#552-integration-tests) use;
8. some [settings](#364-settings-environment-variables-configmaps-and-secrets) have other values, such as the domains of item 4;
9. the developer hands the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) to k3s, in place of the [CI/CD](#37-cicd).

The developer builds the images of item 2 with Docker, from the code that is on the machine and for its processor. These images are the reason for item 3. Docker and containerd each store their images in a place of their own, and containerd looks for an image only there and in a store of images, such as ECR. The images built on the machine are in neither, while Docker finds them, because it stored them when it built them.

The domains of item 4 need no [DNS](#355-traefik-the-ingress-controller-of-k3s). `localhost` is the name by which a machine calls itself, and a name that ends in `.localhost` leads to that machine too. For the same reason, a browser treats their pages as [secure pages](#356-cors-and-https), so the sign-in works without HTTPS.

The image of the Keycloak of item 5 is not built on the machine. It comes from [Quay↗](https://quay.io/repository/keycloak/keycloak), the store in which the Keycloak project publishes it.

The pods of item 6 are Keycloak, PostgreSQL, [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) and [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws). Each of them answers at a port of `localhost`, which only the machine itself can call. The browser calls Keycloak there, to sign in, and the integration tests call the other three (3).

PostgreSQL creates the database of item 7 once, on its first start, and keeps it from then on. The tests remove the rows that they save, as explained in [5.5.3](#553-clean-data-for-each-test), and never the database.

None of these differences brings back the [quality requirements](#31-quality-requirements) that staging gives up: to stay up when a piece fails, to grow with the load and, in part, to keep the two (2) services in agreement, as explained in [3.5.2](#352-what-differs-from-production). The local environment also has one (1) [node](#343-kubernetes-cluster-nodes-pods-deployments-and-services), one (1) pod of each service and a [queue](#324-synchronization-snapshots-and-the-queue) that keeps its messages in memory, so it loses them when it restarts. It can give up the same requirements for the same reason: it only tries changes, and what stops there interrupts nothing in production.

The local environment therefore cannot show what staging cannot either, such as the scaling. It also cannot show what depends on the differences above, which staging shows before the change reaches production, such as:

1. the work of the CI/CD, which builds the images of each version and updates the pods with them;
2. those images running in containerd, on the processor of the machine of staging;
3. the calls over HTTPS, to domains that the DNS translates;
4. the Keycloak that the third party hosts.

The Keycloak of item 5 has a [realm](#31010-keycloak-the-identity-provider-and-its-realms) of its own, apart from the one that production and staging share. A file of the repository describes it, `k8s/overlays/local/finmathly-realm.json`, which Keycloak reads when it starts with no data. The [scopes](#3104-scopes-and-roles) have the same names in the two (2) realms, because the services run the same code in every environment and check those names. The [roles](#3104-scopes-and-roles) have the same names too.

The users and the [clients](#3101-clients-and-credentials) belong by contrast to one (1) realm, so those of the local environment exist only there. Its users are three (3) test users, one (1) for each role, each with the name of its role: `calculator`, who only calculates prices, `reader`, who also reads the data of the [registry service](#322-write-side-the-registry-service), and `registrar`, who also changes it.

Its clients are the frontend and the test client, named `finmathly-test-client`. The test client stands for a [bank system](#3101-clients-and-credentials), because no real one calls the local environment. With its [client ID and client secret](#3101-clients-and-credentials), the developer obtains an [access token](#3103-access-token-jwt-refresh-token-and-id-token) and calls the API with it, as such a program does, with no user and no sign-in page. The test client has the role `registrar`, so the developer can try any call this way.

The developer can create other users, or change the roles of these, in the administration console of Keycloak. In the local environment, what is done in the console lasts only as long as the [container](#342-images-and-containers) of Keycloak, which keeps its data inside it, and not on a disk that outlives it. The container that takes its place starts with no data and reads the file again.

#### 3.6.3 Manifests, Kustomize and kubectl

[Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) runs only what someone describes to it, in [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The environments of finmathly run many of the same pieces, and a copy of each manifest for each environment would have to change in every place at once. This section explains what the manifests describe, how each one is written only once, and how the developer hands them to the [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services).

The manifests are organized in the same way for the three (3) environments, [production](#34-production-on-aws), [staging](#35-staging) and the [local one](#36-local-environment), although each of them has some manifests of its own. Only in the local environment does the developer hand the manifests to the cluster. In staging and in production, the [CI/CD](#37-cicd) hands them over, as explained in [3.7.8](#378-updates-of-production-and-staging).

A manifest states a result, and not the steps that lead to it. The one for the [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of PostgreSQL, for example, asks for one (1) [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) that runs from the [image](#342-images-and-containers) of PostgreSQL. Kubernetes compares what the manifests ask for with what is running, and corrects what differs.

The manifests are in the folder `k8s/`. They are written in [YAML↗](https://yaml.org/), a text format of names and values.

The local environment has seven (7) pieces, each in a pod of its own: the frontend, the [registry service](#322-write-side-the-registry-service), the [calculation service](#323-read-side-the-calculation-service), PostgreSQL, [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) and [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms). To run them, the folder `k8s/` gives Kubernetes these objects:

1. a deployment for each piece, which keeps its pod running;
2. a [Service](#343-kubernetes-cluster-nodes-pods-deployments-and-services) for each piece, which gives its pod a name that stays the same;
3. one (1) [Ingress](#346-load-balancing-and-ingress), which says where the calls to the domains of finmathly go;
4. the [ConfigMaps and the Secret](#364-settings-environment-variables-configmaps-and-secrets), which hold the settings of the pieces;
5. two (2) [PersistentVolumeClaims](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), which ask for the storage of PostgreSQL and of DynamoDB local;
6. one (1) [namespace↗](https://kubernetes.io/docs/concepts/overview/working-with-objects/namespaces/), `finmathly`, which groups all the objects above.

The namespace keeps the objects of finmathly apart from those that [k3s](#351-k3s-and-what-staging-shares-with-production) runs for itself, such as [Traefik](#355-traefik-the-ingress-controller-of-k3s).

To write each manifest only once, the folder `k8s/` is divided into layers, each built on the one before. A manifest is in the lowest layer whose environments all use it:

1. `k8s/base` holds what every environment runs: the registry service, the calculation service and the namespace;
2. `k8s/k3s` adds the pieces that staging and the local environment run on k3s: the frontend, PostgreSQL, DynamoDB local, ElasticMQ, and the Ingress;
3. `k8s/overlays/local` adds what only the local environment has, such as Keycloak and the domains of that environment, as listed in [3.6.2](#362-what-differs-from-staging).

The layers also hold the settings: `k8s/k3s` those that staging and the local environment share, and `k8s/overlays/local` those of the local environment alone.

An overlay is a layer made to go on top of another. Each of the other environments has its own overlay in the place of the third layer. That of staging goes on top of `k8s/k3s`. That of production, which does not run on k3s, goes straight on top of `k8s/base`.

A layer can also complete a manifest of a lower one. The Ingress shows it: `k8s/k3s` holds its routes, which are the same in staging and in the local environment, but not the domains, which differ. The overlay of each of these two (2) environments adds its own domains to those routes.

The cluster knows nothing of these layers: it receives one (1) complete set of manifests. [Kustomize↗](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/kustomization/) is the program that builds that set. Each layer has a file named `kustomization.yaml`, which lists what the layer holds and names the layer below it, if any. For the local environment, Kustomize starts from `k8s/overlays/local`, goes from there to `k8s/k3s` and then to `k8s/base`, and joins what the three (3) describe.

[kubectl↗](https://kubernetes.io/docs/reference/kubectl/) is the program with which a person commands a cluster from a terminal. It takes each request to the [control plane](#343-kubernetes-cluster-nodes-pods-deployments-and-services) and shows the answer. k3s installs kubectl, and kubectl has Kustomize built in. In the local environment, one (1) command therefore builds the set and hands it to the cluster, as shown in [3.6.6](#366-how-to-start-it).

Three (3) names that look alike therefore do three (3) different jobs: (i) Kustomize builds the set of manifests; (ii) kubectl takes it to the cluster; and (iii) Kubernetes keeps running what it describes.

#### 3.6.4 Settings: environment variables, ConfigMaps and Secrets

A setting is a value that changes from one (1) environment to another, such as the address of a database, its password or the address of the [identity provider](#310-authentication-and-authorization). The code of the services holds no address and no password of any environment, because each service receives its settings when it starts. The [image](#342-images-and-containers) of a service therefore holds nothing of one (1) environment. [The Twelve-Factor App↗](https://12factor.net/config) describes this practice.

A setting reaches a service in the same way in the three (3) environments. This section explains, in this order:

1. how a setting reaches a service, through environment variables, ConfigMaps and Secrets;
2. which settings the services receive, in the local environment and then in the other two;
3. where the values that stay out of the repository are, with the path of one (1) password from its file to the service;
4. the settings that arrive in a file, such as those of the frontend;
5. what happens when a setting changes.

A setting reaches a service as an [environment variable↗](https://en.wikipedia.org/wiki/Environment_variable), a named value that a program receives from whoever starts it. The setting is the value, and the environment variable is the way in which the value arrives.

Inside the service, [Spring Boot](#342-images-and-containers) reads its configuration from a file, `application.properties`, which travels in the image. That file holds the values that every environment shares, such as the port of the service. Where the value is a setting, the file names an environment variable in its place, as in `spring.datasource.password=${JDBC_DATABASE_PASSWORD}`, and Spring Boot puts the value of that variable there when the service starts.

Whoever starts a [container](#342-images-and-containers) sets its variables. In the three (3) environments, the services run on [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), and what says which variables a container receives is a [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services). It takes the values from two (2) other kinds of object, which it names:

1. a [ConfigMap↗](https://kubernetes.io/docs/concepts/configuration/configmap/) is a list of names and values that are not secret, such as the address of a database;
2. a [Secret↗](https://kubernetes.io/docs/concepts/configuration/secret/) is a list of names and values that are secret, such as a password.

The deployments of the two (2) services are in `k8s/base`, the folder with the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) that every environment uses. They therefore hold no setting of any environment, only the names of the ConfigMaps and of the Secret that each environment provides.

Some settings have a default value in the code, which an environment may leave as it is. In the local environment, the two (2) services receive settings of kinds such as these:

1. the address of PostgreSQL, the database of the [registry service](#322-write-side-the-registry-service), with its user and its password, for that service;
2. the address of the [queue](#324-synchronization-snapshots-and-the-queue) that joins the two (2) services, which the program [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) holds, for both;
3. the address of [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the database of the [calculation service](#323-read-side-the-calculation-service), for that service;
4. the values with which both services check an [access token](#3103-access-token-jwt-refresh-token-and-id-token), as detailed below;
5. the [origins](#356-cors-and-https) of the frontend that the API allows, for both services.

The values of item 4 are three (3), and [3.10.7](#3107-check-of-the-access-token) explains how the services use them:

1. the address of the public key of the identity provider, with which a service checks the signature of the token;
2. the token issuer, the address of the provider that issued the token;
3. the audience, the API for which the token was issued.

The calculation service also receives the instruction to create its two (2) [tables](#45-calculation-tables-items-partition-keys-and-sort-keys) when it starts, if they are not there yet, because nothing else creates them in DynamoDB local.

The files that hold these settings, except for the user and the password of PostgreSQL, are among the manifests. They are in folders, called layers, by the environments that use them, as explained in [3.6.3](#363-manifests-kustomize-and-kubectl). The addresses of PostgreSQL, the queue and DynamoDB local are in `k8s/k3s`, the layer of staging and of the local environment, because both run these three (3) pieces in pods. The values that check a token and the origins belong to the local environment alone, so they are in `k8s/overlays/local`, its own layer.

Staging and production hand their services the same kinds of setting, and what differs is this:

1. in staging, the addresses of PostgreSQL, the queue and DynamoDB local are those of the local environment, because the two (2) share the layer `k8s/k3s`, and the calculation service also creates its tables. The public key and the token issuer are those of the identity provider that staging shares with production. The audience and the origin of the frontend belong to staging alone;
2. in production, services of [AWS](#34-production-on-aws) hold the databases and the queue. The addresses of PostgreSQL and of the queue are those of these services. The calculation service receives no address of its database, and without one it calls the [DynamoDB](#348-databases-backups-and-restore) of AWS. It does not create the tables either, because a person creates the databases of production, as explained in [3.7.2](#372-workflows-and-their-access-to-aws). The audience and the origin of the frontend belong to production alone.

In both, a person creates the Secret with the user and the password of PostgreSQL once, in the [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the environment. These two (2) values therefore never enter the repository.

Five (5) values of the local environment stay out of the repository:

1. the user of PostgreSQL;
2. the password of PostgreSQL;
3. the password of the administrator of [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms);
4. the password that the [test users](#362-what-differs-from-staging) share;
5. the client secret of the [test client](#362-what-differs-from-staging), which is the password of a program that stands for that of a bank.

The developer writes them in a file named `.env`, in `k8s/overlays/local`, with one (1) line such as `NAME=value` for each. Git ignores that file, so it exists only on the machine of the developer. The repository holds a model of it, `.env.example`, with the same names and a value for each one, among them passwords to replace. The name `.env` comes from the environment variables, and not from the three (3) environments of finmathly.

The password of PostgreSQL shows the path of these values. The developer writes it in `.env`. [Kustomize](#363-manifests-kustomize-and-kubectl), the program that joins the manifests of the layers, [builds↗](https://kubernetes.io/docs/tasks/configmap-secret/managing-secret-using-kustomize/) a Secret from that file. The deployment of the registry service names that Secret, so the service starts with the password in an environment variable.

The settings above arrive in environment variables. A setting can also arrive in a file. A ConfigMap then holds the whole file, and the container finds it among its own files when it starts. Four (4) pieces of the local environment receive a file this way:

1. the frontend receives `config.js`, with the address of the API, the address of the identity provider and the [client ID](#3101-clients-and-credentials) of the frontend;
2. Keycloak receives `finmathly-realm.json`, which describes its [realm](#31010-keycloak-the-identity-provider-and-its-realms), as explained in [3.6.2](#362-what-differs-from-staging);
3. ElasticMQ receives `elasticmq.conf`, with the queues that it creates when it starts;
4. PostgreSQL receives `create-test-database.sql`, which creates the database of the integration tests on its first start.

The frontend receives `config.js` in the three (3) environments, each with its own. In staging and in the local environment, it comes from a ConfigMap, as the other files do. In production, the frontend has no container, and `config.js` is stored with its other files in [Amazon S3](#34-production-on-aws). ElasticMQ receives its file in staging too. The other two (2) files belong to the local environment alone.

The frontend needs a file because its code runs in the browser and not in a container. What serves the frontend only delivers the files of the frontend to the browser, where no environment variable of a container reaches. `config.js` is one of the files delivered, so the settings reach the browser together with the code. None of its three (3) values is a secret.

`config.js` is the only file of the frontend that belongs to an environment. The others hold nothing of any environment, so the same files can run in staging and in production, as a [build promotion](#379-rollback-and-build-promotion) needs when it takes the files of staging to production. `config.js` itself stays in place when the files of another version reach production. It is also served without cache, that is, the browser asks for it again on each visit, so a change reaches the browser on the next visit after the frontend starts to serve it.

The file of the realm describes the test users, who have a password, and the test client, which has a client secret. The file is in the repository, so it cannot hold these two (2) values. In the place of each, it holds the name of an environment variable, as in `${KEYCLOAK_TEST_CLIENT_SECRET}`. The value itself is in `.env` and reaches Keycloak in that variable, by the same path as the password of PostgreSQL. When Keycloak reads the file, it puts the value in the place of the name.

A container receives its environment variables only when it starts, so a container that is already running does not see a setting that changes. In the local environment, after changing a value, the developer runs `kubectl apply` again, the command that hands the manifests to the cluster, as shown in [3.6.6](#366-how-to-start-it). Kustomize ends the name of each ConfigMap and of the Secret with a mark calculated from its content, so a new value gives the object a new name. The deployments that use it then hold that new name, which changes the description of their pods, and Kubernetes replaces those pods with new ones, which start with the new value.

In staging and in production, a changed manifest arrives with the update explained in [3.7.8](#378-updates-of-production-and-staging). The Secret is in no manifest there, so that update does not change it. To change the password of PostgreSQL, a person therefore takes three (3) steps: (i) changes it in the database; (ii) updates the Secret; and (iii) restarts the registry service, which then receives the new value.

The `config.js` of production is in no manifest either. When one of its values changes, a person puts the new file in Amazon S3. [CloudFront](#34-production-on-aws) delivers that file to the browsers, as it does with the others of the frontend, but keeps no copy of it, so the next visit already receives the new values.

For the password of PostgreSQL in the local environment, `kubectl apply` is not enough. PostgreSQL reads the password from its environment variable only on its first start, when it creates its data, and stores it with that data. From then on, it checks the connection of the registry service against the stored password. If the developer changes the password in `.env`, the registry service starts with the new one, PostgreSQL still expects the old one, and the connection fails. The same happens with the user of PostgreSQL.

The developer can solve this in two (2) ways: (i) make the same change inside PostgreSQL; or (ii) remove the environment with its data, as shown in [3.6.9](#369-how-to-stop-it), and start it again, so that PostgreSQL has a first start with the new password.

#### 3.6.5 Build tools: Maven, Yarn and Vite

The code that a developer writes is not yet what the [containers](#342-images-and-containers) execute. The Java code of a service must first be compiled, which is to translate it into the form that Java executes, and packed with the libraries that it uses. The code of the frontend must become files that a browser can read. A build tool is the program that does this work.

The developer runs the build tools on the machine, for the local environment. The [CI/CD](#37-cicd) runs the same ones to build what staging and production run, as explained in [3.7.7](#377-from-a-pull-request-to-production). This section therefore holds for the three (3) environments, except for two (2) points. The command `yarn dev` is for the local environment alone, and production serves the files of the frontend from a service of [AWS](#34-production-on-aws), and not from an [image](#342-images-and-containers).

[Maven↗](https://maven.apache.org/what-is-maven.html) builds the backend and [Vite↗](https://vite.dev/guide/) builds the frontend, with the help of [Yarn↗](https://classic.yarnpkg.com/en/docs). The backend comes first below, and then the frontend.

Maven starts from `pom.xml`, the file that describes a project to it. That file names the libraries that the code uses, such as Spring Boot, and Maven downloads them. The backend has three (3) of these files: one (1) for each service, and one (1) in the folder `backend/`, which holds what the two (2) services share and names both. A command run in `backend/` therefore builds the two (2) services.

Every command of Maven below starts with `./mvnw`, and not with `mvn`, the command of a Maven installed on the machine. `mvnw` is the [Maven Wrapper↗](https://maven.apache.org/tools/wrapper/), a script that the repository holds in `backend/`. On its first run, it downloads the version of Maven that the repository names, and it runs that version from then on. Every developer therefore builds with the same Maven, and the machine needs only Java. The `./` tells the terminal to run the script of the current folder, so these commands run in `backend/`.

The build of a service ends in a jar, one (1) file that holds the compiled code of the service and the libraries that it uses. The [registry service](#322-write-side-the-registry-service) shows the path from the code to the [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The command `./mvnw package` compiles its code, runs its [unit tests](#551-unit-tests) and writes its jar. [Docker](#342-images-and-containers) then builds the image of the service with that jar inside, as shown in [3.6.6](#366-how-to-start-it), and the pod runs that image.

A command of Maven says how far the build goes. Maven builds in a fixed sequence of steps, called phases, which together form a [lifecycle↗](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html). The command names one (1) phase, and Maven runs every phase of the sequence up to that one. finmathly uses three (3) of them, in this order:

1. `test` compiles the code and runs the unit tests, which need nothing else running;
2. `package` also writes the jar of each service;
3. `verify` also runs the [integration tests](#552-integration-tests), which need the databases of the two (2) services and the [queue](#324-synchronization-snapshots-and-the-queue) between them running, in the programs listed in [3.6.1](#361-what-it-shares-with-staging).

Maven tells the two (2) groups of tests apart by the name of the class, which ends in `Test` in a unit test and in `IT` in an integration test.

What Maven builds stays in a folder named `target/`, inside the folder of each service. The command `./mvnw clean` deletes it. `clean` is a phase of another sequence, so it can also come first in the same command: `./mvnw clean verify` deletes that folder, and then builds and tests the backend from nothing.

The frontend is written in [TypeScript↗](https://www.typescriptlang.org/), a language that adds to JavaScript the type of each value. A browser runs JavaScript, and not TypeScript, so the build translates one into the other.

The tools of the frontend run on [Node.js↗](https://nodejs.org/en/about), a program that runs JavaScript outside a browser. The frontend itself does not need it once it is built: a web server, [nginx](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) in staging and in the local environment, delivers the files that the build wrote, and the browser runs their code.

In the frontend, two (2) tools share the work that Maven does alone in the backend: Yarn downloads the libraries, and Vite builds.

Yarn is the package manager of the frontend. The file `package.json` lists the libraries that the frontend uses, such as React, and the file `yarn.lock` records the exact version of each. The command `yarn install` downloads them into the folder `node_modules/`. The same `package.json` holds the scripts of the project, each one a name for a command, and `yarn` followed by that name runs the script.

Among these scripts, two (2) run Vite during the work and for the images:

1. `yarn dev` is for the time when the code is changing. It starts the development server of Vite, which serves the frontend from its code and shows each change on the screen as soon as the file is saved;
2. `yarn build` is for the image of the frontend. It checks the types of the code and writes, in the folder `dist/`, the HTML, the CSS and the JavaScript that the browser reads. Docker then builds the image with these files inside, as shown in [3.6.6](#366-how-to-start-it).

Two (2) other scripts help to keep the code correct:

1. `yarn generate` writes the TypeScript types of the data of the API from its [contract](#383-the-contract-openapi-and-swagger). Yarn runs it by itself before `yarn dev` and `yarn build`, so the frontend always follows the contract of its own commit;
2. `yarn lint` runs [ESLint↗](https://eslint.org/docs/latest/use/core-concepts/), the linter of the frontend: a program that checks the code without running it and reports what its rules forbid, such as a variable that is never used.

#### 3.6.6 How to start it

This section goes from a machine without finmathly to the environment running on it, in three (3) parts: (i) prepare the machine, which is done once; (ii) build the images and start the environment; and (iii) find the cause when something does not work. The sections after it use the environment, as shown in [3.6.7](#367-how-to-use-it-in-the-browser-and-from-a-terminal), change its code, as shown in [3.6.8](#368-how-to-change-and-test-the-code), and stop it, as shown in [3.6.9](#369-how-to-stop-it).

The instructions of these four (4) sections are for the local environment alone. In staging and in production, the [CI/CD](#37-cicd) builds the images and updates the environment, as explained in [3.7.7](#377-from-a-pull-request-to-production).

Each block of commands starts at the root folder of the repository.

The first part prepares the machine. It must run Linux, the [operating system that k3s needs↗](https://docs.k3s.io/installation/requirements), and, besides a copy of the repository and the program `curl`, it needs four (4) things:

1. [Docker](#342-images-and-containers), which builds the images and runs the [containers](#342-images-and-containers);
2. [k3s](#351-k3s-and-what-staging-shares-with-production), the packaging of [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) that runs finmathly on the machine;
3. Java 21, which the [Maven Wrapper](#365-build-tools-maven-yarn-and-vite) needs to build the services;
4. [Node.js and Yarn](#365-build-tools-maven-yarn-and-vite), which build the frontend.

This section installs k3s only, and assumes that the machine already has the other three (3). The command below installs it, through its [installer↗](https://docs.k3s.io/quick-start), a script that the k3s project publishes:

```sh
curl -sfL https://get.k3s.io | sh -s - --docker --write-kubeconfig-mode 644
```

The command has two (2) halves, and the bar between them hands what the first one writes to the second:

1. `curl -sfL https://get.k3s.io` downloads the script. [`curl`↗](https://curl.se/docs/manpage.html) makes a call to an address from a terminal and writes the answer. `-sfL` joins three (3) options: `-s` hides the progress of the download, `-f` writes nothing when the address answers with an error, so that `sh` never receives the page of an error, and `-L` follows the address if it has moved;
2. `sh -s -` runs the script. `sh` is the program that runs the commands of a terminal, and `-s` tells it to read them from what it receives, and not from a file. The `-` alone ends the options of `sh`, so what comes after it goes to the script, which hands it to k3s.

`--docker` and `--write-kubeconfig-mode 644` are therefore options of k3s, and not of `sh`:

1. `--docker` makes k3s [run its containers with Docker↗](https://docs.k3s.io/advanced#using-docker-as-the-container-runtime), so that it finds the images built on the machine, as explained in [3.6.2](#362-what-differs-from-staging);
2. `--write-kubeconfig-mode 644` is for [kubectl](#363-manifests-kustomize-and-kubectl), which k3s also installs. k3s writes a file that tells kubectl where the [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services) is, which here is the machine itself. With `644`, every user of the machine can read that file, so kubectl works without the rights of the administrator.

The script may ask for a password while it runs, because only the administrator of the machine can install k3s.

Once installed, k3s is running, and it starts again every time the machine starts. A developer who prefers to start it only when needed turns that off, once:

```sh
sudo systemctl disable k3s
```

`sudo` runs the rest of the line as the administrator, and may ask for a password first. [`systemctl`↗](https://www.freedesktop.org/software/systemd/man/latest/systemctl.html) controls the programs that a Linux machine keeps running in the background. `disable` takes `k3s` out of the programs that start with the machine, and does not stop the one that is running now.

From then on, the developer starts k3s before using the environment. `start` starts it now, and changes nothing about the next time that the machine starts:

```sh
sudo systemctl start k3s
```

The last thing to prepare is `.env`, the file of the values that stay out of the repository, as explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets). The repository holds a model of it, `.env.example`, and the command below makes the copy that the environment reads:

```sh
cp k8s/overlays/local/.env.example k8s/overlays/local/.env
```

`cp` copies a file: the first path is that of the model, and the second is that of the copy. The command is run only once, because a second run would replace the values already chosen with those of the model. The developer then opens `.env` and chooses its five (5) values, which are listed in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets).

The second part builds the [images](#342-images-and-containers) and then starts the environment. An image takes two (2) steps, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite): the build tool turns the code into the files that the image holds, and Docker builds the image with them.

For the services, the build tool is Maven:

```sh
cd backend
./mvnw package
cd ..
```

`cd backend` enters the folder of the backend, and `cd ..` returns to the folder above it. Between them, `./mvnw package` runs the unit tests of the two (2) services and writes the jar of each one, the file with its compiled code and its libraries, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite).

Docker then builds one (1) image for each service:

```sh
docker build -t finmathly/registry-service:local backend/registry-service
docker build -t finmathly/calculation-service:local backend/calculation-service
```

`docker build` builds an image, and each command tells it two (2) things:

1. `-t` gives the image its name and, after the colon, its [tag](#375-git-tags-image-tags-and-digests), a label that tells apart the images of the same name. The tag `local` marks the images built on the machine, and the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) ask for the images with it;
2. the folder at the end, such as `backend/registry-service`, is where Docker finds the jar and the [`Dockerfile`](#342-images-and-containers).

The frontend takes the same two (2) steps, with Yarn and Vite in the place of Maven:

```sh
cd frontend
yarn install
yarn build
cd ..
docker build -t finmathly/frontend:local frontend
```

`yarn install` downloads the libraries of the frontend, and `yarn build` writes the files that the browser reads, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite). `yarn install` is needed only the first time, and again when the libraries change.

With the three (3) images built, the command below starts the environment:

```sh
kubectl apply -k k8s/overlays/local
```

kubectl takes the manifests to the cluster. `apply` asks the cluster to run what the manifests describe: it creates what is missing, changes what differs and leaves the rest as it is. The same command therefore also updates an environment that is already running, when a manifest or a setting has changed. `-k` tells kubectl to build the manifests first with [Kustomize](#363-manifests-kustomize-and-kubectl), a program that it has built in and that joins the manifests of several folders. `k8s/overlays/local` is the folder from which Kustomize starts.

Each piece of finmathly now runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copy. The next command lists the pods, which shows whether the environment is ready:

```sh
kubectl -n finmathly get pods
```

`get` asks the cluster for a list, and `pods` is the kind of object to list. `-n` gives the [namespace](#363-manifests-kustomize-and-kubectl) in which the command acts, here `finmathly`, the name that groups the objects of the system. Without it, kubectl looks in a namespace named `default`, where finmathly has no pod. `kubectl apply` needs no `-n`, because the manifests already say their namespace.

The answer has one (1) line for each pod. There are seven (7): the six (6) listed in [3.6.1](#361-what-it-shares-with-staging) and that of [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), the [identity provider](#310-authentication-and-authorization). The environment is ready when each one shows `1/1` under `READY`, which means that one (1) container is ready, of the one (1) that the pod has. The first start takes longer, because the machine downloads the images of the four (4) pods that it did not build: PostgreSQL, [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) and Keycloak.

Until then, the column `RESTARTS` may show that some containers restarted, which is no sign of a problem. Kubernetes starts the pods in no set order, so a service may start before its database. The service then stops, and Kubernetes restarts its container, after a longer wait each time, until the database answers.

When something does not work as expected, the list of the pods shows which piece has the problem, such as a pod that does not reach `1/1`. Two (2) more commands then help to find the cause. The first shows what that piece wrote while it ran, such as an error:

```sh
kubectl -n finmathly logs deployment/registry-service
```

`logs` asks for that text, and `deployment/registry-service` names the piece, by the kind of the object and its name. A [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) is the object that keeps the pod of a piece running.

The second shows the processor and the memory that each pod uses, which tells whether one of them uses too much:

```sh
kubectl -n finmathly top pods
```

`top` asks for that use, and `pods` is the kind of object to measure.

#### 3.6.7 How to use it, in the browser and from a terminal

Once the environment is running, as shown in [3.6.6](#366-how-to-start-it), the developer uses finmathly in two (2) ways: (i) in the browser, as a user; and (ii) from a terminal, as the program of a bank does.

In the browser, finmathly opens at `http://finmathly.localhost`. Its sign-in page is that of [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), the [identity provider](#310-authentication-and-authorization). The developer signs in as one (1) of the [test users](#362-what-differs-from-staging), `calculator`, `reader` or `registrar`, with the password chosen for them in `.env`, the file of the values that stay out of the repository, as explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets).

Keycloak also has an [administration console](#31010-keycloak-the-identity-provider-and-its-realms), where the developer sees and changes the users and the [clients](#3101-clients-and-credentials). It opens at `http://localhost:8090`, for the user `admin`, with the password of the administrator chosen in `.env`.

The developer can also call the API from a terminal, without the browser, as the program of a bank does. The API answers only a call that carries an [access token](#3103-access-token-jwt-refresh-token-and-id-token), which shows what the caller may do. Two (2) calls are therefore needed: one (1) to Keycloak, to obtain the token, and one (1) to the API, with the token.

The call to Keycloak is made in the name of the [test client](#362-what-differs-from-staging), which stands for the program of a bank in this environment. The client secret chosen in `.env` takes the place of `<client secret>`:

```sh
curl -d grant_type=client_credentials -d client_id=finmathly-test-client -d client_secret=<client secret> -d scope=calculation:read http://localhost:8090/realms/finmathly/protocol/openid-connect/token
```

[`curl`](#366-how-to-start-it) makes a call to an address from a terminal. The address at the end is the one at which Keycloak gives tokens. Each `-d` sends one (1) value in the body of the call:

1. `grant_type` is the way to obtain the token, here the [client credentials flow](#3106-client-credentials-flow), in which a program presents credentials of its own, without a user;
2. `client_id` is the name of the test client;
3. `client_secret` is its secret, which proves that the call comes from it;
4. `scope` is the [scope](#3104-scopes-and-roles) asked for, a permission that the token will carry. `calculation:read` lets the caller use the [calculation service](#323-read-side-the-calculation-service), which calculates the prices.

The answer holds the access token, in the field `access_token`. The call to the API carries it in the place of `<access token>`:

```sh
curl -H "Authorization: Bearer <access token>" http://api.finmathly.localhost/calculation/securities
```

`-H` adds a header to the call, here `Authorization`, in which the API expects the word `Bearer` followed by the token, as explained in [3.10.7](#3107-check-of-the-access-token). The address is that of the [securities](#211-loan-and-security), so the answer is their list. The list is empty at first. A security appears in it after someone registers it in the [registry service](#322-write-side-the-registry-service), which sends a copy to the calculation service. The token is valid for a few minutes, and after that the call to Keycloak obtains another.

#### 3.6.8 How to change and test the code

This section is about the daily work on the code of finmathly, with the local environment running, as shown in [3.6.6](#366-how-to-start-it): first how a change reaches the environment, and then how the developer tests it. Each block of commands starts at the root folder of the repository.

How a change reaches the environment depends on what changed: (i) the code of a service; (ii) a [manifest](#343-kubernetes-cluster-nodes-pods-deployments-and-services), which describes a piece to Kubernetes, or a setting; or (iii) the code of the frontend. A change to the [contract of the API](#383-the-contract-openapi-and-swagger) reaches the two (2) services and the frontend when they are built again, because a part of their code is generated from it.

After a change to the code of a service, the developer builds it again with the commands of [3.6.6](#366-how-to-start-it). They produce its jar, the file with its compiled code, and then its [image](#342-images-and-containers). The new image has the same name and the same tag, the label after the name, as the old one. No manifest changes, so [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) sees nothing to do and keeps the [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), the copy of the service that runs from the old image.

The command below therefore asks Kubernetes to replace that pod, which is called a [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The new pod starts from the new image:

```sh
kubectl -n finmathly rollout restart deployment/registry-service
```

[kubectl](#363-manifests-kustomize-and-kubectl) is the program that commands the [cluster](#343-kubernetes-cluster-nodes-pods-deployments-and-services), and `-n finmathly` names the group of objects in which it acts, as explained in [3.6.6](#366-how-to-start-it). `rollout restart` asks for the rollout, although nothing changed in the [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services), the object that keeps the pod running. `deployment/registry-service` says which one, by the kind of the object and its name. For another piece, its name takes the place of `registry-service`, as in `deployment/calculation-service`.

After a change to a manifest or to a setting, no image is built. The developer runs again the `kubectl apply` that started the environment, and Kubernetes replaces only the pods that the change reaches. The user and the password of PostgreSQL need one (1) more step, as explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets).

While the code of the frontend changes, the developer sees it in the development server of Vite, which needs no image and shows each change as soon as the file is saved, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite):

```sh
cd frontend
yarn dev
```

That server answers at `http://localhost:3000`, and delivers only the files of the frontend. The API is still that of the environment, at `http://api.finmathly.localhost`, so the environment must be running. A page that comes from the server of Vite has an address of its own, and a browser lets the frontend call an API at another address only when the API allows it. The API of the local environment allows this one, as explained in [3.5.6](#356-cors-and-https). When the change is finished, the developer builds the image of the frontend again and asks for its rollout, as for a service.

The developer then tests the change. The frontend has no tests, and what checks its code is explained in [3.6.5](#365-build-tools-maven-yarn-and-vite). The tests of the backend are in two (2) groups, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite). The [unit tests](#551-unit-tests), which check one (1) class or a few, need nothing else running:

```sh
cd backend
./mvnw test
```

The [integration tests](#552-integration-tests), which check a whole service, need three (3) pieces of the environment, which they reach at ports of the machine. In each one they use something of their own, apart from what the services use:

1. a database in PostgreSQL;
2. tables in [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the other database;
3. queues in [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the program that holds the queue between the services.

Each of these tests starts the service that it checks, and that service needs its settings, such as the addresses of the pieces that it uses and, for the [registry service](#322-write-side-the-registry-service), the user and the password of PostgreSQL. In a pod, the deployment gives the service these settings in [environment variables](#364-settings-environment-variables-configmaps-and-secrets). The tests run in the terminal, and not in a pod, so no deployment does it.

The script `integration-test-variables.sh` takes the place of the deployment: it sets the variables in the terminal, and the tests read them from there. It asks for no new value. The user and the password come from the same `.env` that the developer filled when preparing the machine, the file of the [settings](#364-settings-environment-variables-configmaps-and-secrets) that stay out of the repository. The addresses, which are not secret, are written in the script. The first command below runs the script, and the last runs the tests:

```sh
. k8s/overlays/local/integration-test-variables.sh
cd backend
./mvnw verify
```

The `.` before the path runs the script in the current terminal, and not in a program apart, whose variables would end with it. The variables last until that terminal is closed, so another terminal needs the script again. `./mvnw verify` runs the two (2) groups of tests, as explained in [3.6.5](#365-build-tools-maven-yarn-and-vite).

The integration tests do not use the other four (4) pods. A developer who only runs these tests may stop them, to spare the memory of the machine:

```sh
kubectl -n finmathly scale deployment registry-service calculation-service frontend keycloak --replicas=0
```

`scale` changes the number of replicas, the pods of the same kind that a deployment keeps running. `deployment` is the kind of object to change, the four (4) names say which ones, and `--replicas=0` asks each one for no pod. The deployments themselves stay in the cluster, and `kubectl apply` starts their pods again.

#### 3.6.9 How to stop it

The [local environment](#36-local-environment), finmathly on the machine of the developer, uses the memory of that machine while it runs, so the developer stops it when it is not needed. Each piece of finmathly runs in a [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services), and [k3s](#351-k3s-and-what-staging-shares-with-production), a packaging of [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services), keeps the pods running.

The developer stops it in one (1) of three (3) ways: (i) only the pods stop; (ii) k3s stops too; or (iii) the environment is removed with its data. Each block of commands starts at the root folder of the repository.

The first stops every pod of finmathly, and k3s keeps running:

```sh
kubectl -n finmathly scale deployment --all --replicas=0
```

[kubectl](#363-manifests-kustomize-and-kubectl) is the program that commands k3s, and `-n finmathly` names the namespace, the group that holds all the objects of finmathly. `scale` with `--replicas=0` asks a deployment, the object that keeps a pod running, for no pod, as explained in [3.6.8](#368-how-to-change-and-test-the-code). `--all` takes every deployment of the namespace. `kubectl apply -k k8s/overlays/local`, the command that hands the descriptions of the pieces to k3s, starts the pods again, as explained in [3.6.6](#366-how-to-start-it).

What a piece keeps of its data while it is stopped depends on where its data is. PostgreSQL and [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the two (2) databases, keep theirs, which is on the disk. [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws), the queue, loses its messages, which are in memory, as explained in [3.5.4](#354-pods-of-staging-the-services-and-what-stands-in-for-aws). [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), the [identity provider](#310-authentication-and-authorization), whose data is in its container, loses the users created in its console and goes back to those of its file, as explained in [3.6.2](#362-what-differs-from-staging).

The second stops k3s too, and what is kept and what is lost are the same. It takes two (2) commands, because each pod is made of [containers](#342-images-and-containers), which on this machine are run by Docker. When k3s stops, it leaves them running in Docker. `sudo systemctl`, explained in [3.6.6](#366-how-to-start-it), controls the programs that Linux runs in the background:

```sh
sudo systemctl stop k3s
docker stop $(docker ps -q --filter name=k8s_)
```

`systemctl stop` stops k3s, and the second line stops the containers that it left. The terminal runs first the part inside `$( )`, and puts what it writes in its place:

1. `docker ps` lists the running containers. `-q` writes only the identifier of each one, and `--filter name=k8s_` keeps only those with `k8s_` in the name, the mark of the containers of Kubernetes;
2. `docker stop` stops each container of that list.

When k3s starts again, as explained in [3.6.6](#366-how-to-start-it), it starts every pod that was running.

The third removes the environment with its data, and k3s keeps running:

```sh
kubectl delete namespace finmathly
```

`delete` removes an object, here the one of the kind `namespace` with the name `finmathly`. A namespace takes with it everything that it groups, so the pods, the settings and the data of PostgreSQL and of DynamoDB local are lost. The [images](#342-images-and-containers) stay on the machine, and `kubectl apply` creates the environment again, with no data.

### 3.7 CI/CD

CI/CD, continuous integration and continuous delivery, is the automation that takes each change to the code from the repository to [staging](#35-staging), where it is tried, and to [production](#34-production-on-aws). Without it, a person would test, build and install every change by hand. It produces two (2) kinds of version: a build, which is made for staging, and a release, which goes to production, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases). The continuous integration tests every change to the code. The continuous delivery builds each change to the code for staging, builds each release again for production, and updates both environments. finmathly runs its CI/CD on [GitHub Actions↗](https://docs.github.com/en/actions/get-started/understand-github-actions), the automation service of GitHub.

The CI/CD serves staging and production. The local environment does not use it: the developer builds its images and updates it, as shown in [3.6.6](#366-how-to-start-it).

The sections below explain it in this order:

1. how a change moves through the [branches](#371-branches-pull-requests-and-rulesets) of the repository, and the files that describe the automation, its [workflows](#372-workflows-and-their-access-to-aws);
2. how each version gets its [number](#373-version-numbers-of-builds-and-releases), how these numbers differ from the [convention of the market](#374-semantic-versioning), and how [tags and digests](#375-git-tags-image-tags-and-digests) lead from that number to its code and to its [images](#342-images-and-containers);
3. why a release is [built again](#376-releases-rebuilt-from-builds), the steps [from a change to production](#377-from-a-pull-request-to-production), how the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) are [updated](#378-updates-of-production-and-staging), and how production [returns to an earlier version](#379-rollback-and-build-promotion).

#### 3.7.1 Branches, pull requests and rulesets

Every change to finmathly passes through the branches of its repository on GitHub, which take its code first to staging and later to production. This section explains, in this order: (i) the branches and the pull requests that join them; (ii) the settings of GitHub that protect them; and (iii) the model that they follow.

The repository has two (2) long-lived branches: `dev`, whose versions run in [staging](#35-staging), where they are tried, and `main`, whose versions, called [releases](#373-version-numbers-of-builds-and-releases), run in [production](#34-production-on-aws). Each change is made in a short branch created from `dev`, such as `feat/...` or `fix/...`, and goes back to `dev` through a [pull request↗](https://docs.github.com/en/pull-requests/reference/pull-requests). A pull request, called a merge request in GitLab, is a request to merge one (1) branch into another, its base branch. It shows the changes and, when its base branch is `dev` or `main`, runs the [continuous integration](#377-from-a-pull-request-to-production).

The merge is done when the pull request is accepted. It adds the commits of the short branch to `dev` through a [merge commit↗](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/about-merge-methods-on-github), a commit that joins the two (2) branches. `dev` goes to `main` through a pull request too, merged the same way. That merge makes a release when it brings a new version of `dev`, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases).

A short branch is created from another short branch in one (1) case only: a stack of pull requests. The base branch of the lowest one is `dev`, and that of each other one is the branch of the pull request below it. The stack is merged from the lowest one up. It serves two (2) things:

1. to split a change too large for one (1) review into parts;
2. to place a change on top of another that it needs and that is not yet merged.

The settings of the repository on GitHub hold this flow in place. `dev` and `main` are [protected branches↗](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches): two (2) [rulesets↗](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/about-rulesets), named sets of rules for branches, protect them, one (1) for both branches and one (1) for `dev` alone. Together, they do it in five (5) ways:

1. a change reaches them only through a pull request;
2. the pull request is merged only after the checks of the continuous integration pass. For a pull request to `dev`, its branch must also hold the latest commit of `dev`, so that those checks tested the result of the merge;
3. a merge commit is the only method of merge;
4. nobody can force push to them, that is, replace their history with one that drops commits already there;
5. nobody can delete them.

GitHub has two (2) other methods of merge, and the repository allows neither of them, because neither keeps the commits of a pull request as they were:

1. a squash merge joins them into one (1) new commit;
2. a rebase merge copies them, as new commits, onto the base branch.

After a merge, the repository deletes the branch of the pull request. That branch may be the base branch of other open pull requests, such as the next part of a stack. Each of them then takes the base branch of the merged pull request, which GitHub calls [retargeting↗](https://github.blog/changelog/2020-05-19-pull-request-retargeting): when the lowest part of a stack is merged into `dev`, the base branch of the next part becomes `dev`.

This decides when the continuous integration runs on a stack. It runs only on a pull request to `dev` or to `main`, so it does not run on an upper part while its base branch is another short branch. After the part below is merged, the base branch of the upper part is `dev`. The second of the five (5) ways above then asks the upper part to receive the new commits of `dev`, and their arrival starts the continuous integration.

In a release, the branch of the pull request is `dev` itself, and the rule against deletion keeps it after the merge into `main`.

The branches follow a simplified [Git Flow↗](https://nvie.com/posts/a-successful-git-branching-model/), a common model of branches. finmathly keeps the two (2) long-lived branches of that model, one (1) for development, called `develop` in Git Flow, and one (1) for releases, as well as its short branches of features. It leaves out the two (2) other kinds of short branches:

1. a release branch, created from development to prepare each release, with its version number and its last fixes. finmathly needs none, because `dev` goes to `main` directly and the number of each release comes from the tags that mark the earlier versions, as explained in [3.7.5](#375-git-tags-image-tags-and-digests);
2. a hotfix branch, created from `main` to fix a release. finmathly needs none, because a fix goes through `dev` like any change. The fix may also reach production through a build promotion, an alternative flow explained in [3.7.9](#379-rollback-and-build-promotion).

In Git Flow, each release and each hotfix is also merged back into the branch of development. In finmathly, `main` receives only `dev`, so nothing has to be merged back.

#### 3.7.2 Workflows and their access to AWS

GitHub Actions, the automation service of GitHub, does nothing by itself: it runs what the workflows of the repository describe. This section explains, in this order: (i) what a workflow is; (ii) which ones finmathly has; and (iii) how they reach AWS.

A [workflow↗](https://docs.github.com/en/actions/concepts/workflows-and-actions/workflows) is a file, in the folder `.github/workflows/`, that says what to do and when. Its trigger is what starts it, such as a pull request or a merge, and each time that it starts is a run. A workflow has one (1) or more jobs, and a job is a sequence of steps, each one a command or a ready-made action, that run one after the other on the same machine. That machine is a runner, which GitHub provides for the job and discards after it.

The continuous integration is an example. Its trigger is a pull request, and it has one (1) job that tests the backend and one (1) that checks the frontend, each on a runner of its own. Neither waits for the other, so they run at the same time. Both wait for a third job, which finds whether the pull request changes the code, the contract of the API or a workflow. When it changes none of them, both are skipped.

By what starts them, the workflows are of four (4) kinds:

1. a pull request to `dev` or to `main` starts the [continuous integration](#377-from-a-pull-request-to-production);
2. a merge into [`dev`](#371-branches-pull-requests-and-rulesets) that changes the code or the contract of the API starts the one that makes a [build](#373-version-numbers-of-builds-and-releases) and updates [staging](#35-staging), where the change is tried;
3. a merge of `dev` into `main`, the branch of the releases, that brings a new build starts the one that makes a [release](#373-version-numbers-of-builds-and-releases) and updates production;
4. a person starts a rollback, which takes production back to an earlier version, or a build promotion, which takes a build to production, as explained in [3.7.9](#379-rollback-and-build-promotion). A person may also start the workflow of item 2, to apply a change to the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) alone, which makes no build, as explained in [3.7.8](#378-updates-of-production-and-staging).

Some jobs build the [images](#342-images-and-containers). An image runs only on the family of processors for which it was built, and finmathly builds each one on a machine of that family. The machines of production and of staging have processors of the ARM family, as explained in [3.4.4](#344-nodes-of-production-amazon-eks) and in [3.5.3](#353-instance-and-network), so these jobs run on [ARM runners↗](https://docs.github.com/en/actions/reference/runners/github-hosted-runners), machines of the same family.

Every workflow but the continuous integration needs access to [AWS](#34-production-on-aws). It gets this access through OpenID Connect, a standard by which one (1) system proves to another who is calling. [GitHub Actions supports it↗](https://docs.github.com/en/actions/concepts/security/openid-connect) to reach AWS, where the caller is a run and not a person. finmathly also uses the standard for the sign-in of its users, as explained in [3.10.2](#3102-oauth-20-and-openid-connect).

On each of these runs, GitHub issues a token, a signed text, that names the repository and the branch of the run. finmathly tells AWS which repository and which branches have access, and AWS refuses a token that names any other. To a token that it accepts, it gives back credentials that expire, by default, after one (1) hour, so no AWS key is stored in GitHub.

The workflows create no resource of AWS. A person creates resources such as the networks of the environments, the machine of staging and the databases of production. That person does it in the [AWS Management Console↗](https://docs.aws.amazon.com/awsconsolehelpdocs/latest/gsg/what-is.html), the website on which AWS shows and changes the resources of an account.

#### 3.7.3 Version numbers of builds and releases

Each version of finmathly has a number, such as 0.2.3. The number leads to the code of the version, and that of a release also tells the programs that call the API whether it can break them.

[Staging](#35-staging) runs the versions called builds. Production usually runs those called releases, as explained in [3.7.9](#379-rollback-and-build-promotion). Both kinds of version take their numbers from one (1) sequence. The images of the local environment have no such number, as explained in [3.7.5](#375-git-tags-image-tags-and-digests).

This section explains three (3) things, in this order: (i) what a version covers and what its number says; (ii) how each build and each release gets its number; and (iii) why the frontend, the backend and the API share one (1) number.

One (1) version covers the whole system. Everything in it is built from the same commit:

1. the [jar](#365-build-tools-maven-yarn-and-vite) of each service, the file that holds its compiled code;
2. the [images](#342-images-and-containers) of the [registry service](#322-write-side-the-registry-service) and of the [calculation service](#323-read-side-the-calculation-service), the packages from which they run;
3. the files of the frontend;
4. the image of the frontend, which only a build makes, for staging. Production serves the files of the frontend without an image, as explained in [3.4](#34-production-on-aws).

The API has no version of its own: its version is that of the system. The [CI/CD](#37-cicd) writes it into the [contract of the API](#383-the-contract-openapi-and-swagger) when it builds the code.

The number of a version has three (3) parts:

1. the first part is the major version, which goes up in a release that breaks the API, as when it removes a field or an [endpoint](#381-what-an-api-is);
2. the second is the minor version, which goes up in every other release;
3. the third counts the builds since the latest release: 0.2.3 is the third build after the release 0.2.0.

A release therefore always ends in 0, such as 0.2.0, and a build ends in 1 or more.

The two (2) long-lived [branches](#371-branches-pull-requests-and-rulesets) of the repository are `dev`, which receives every change, and `main`, which receives `dev` in a release. A merge into `dev` produces the next build, adding $1$ to the third part, when it changes `backend/`, `frontend/` or the contract of the API, `docs/api/openapi.yaml`. The contract counts because a part of the code of both services and of the frontend is generated from it when they are built. A merge that changes nothing there, such as a change to the rest of the documentation, produces no build. When merges come close together, one (1) build may hold several of them, as explained in [3.7.5](#375-git-tags-image-tags-and-digests).

A merge of `dev` into `main` produces a release when it brings at least one (1) build since the latest release. The release is built again from the code of `main`, as explained in [3.7.6](#376-releases-rebuilt-from-builds).

The number of a release depends on whether it breaks the API. To find out, the [workflow](#372-workflows-and-their-access-to-aws) that makes the release compares the contract of the API with the contract of the latest release, read from the commit that the [git tag](#375-git-tags-image-tags-and-digests) of that release marks. The comparison uses a tool such as [oasdiff↗](https://github.com/oasdiff/oasdiff), set to count as breaking every change it reports as an error or a warning:

1. if the comparison shows a change that breaks the API, the release adds $1$ to the major version and sets the other two (2) parts to 0: after the build 0.2.3, the release is 1.0.0;
2. otherwise, it adds $1$ to the minor version and sets the third part to 0: after the build 0.2.3, the release is 0.3.0.

The first release has no earlier contract to compare with, so it adds $1$ to the minor version.

Only the API decides the major version. The registry service also sends the calculation service [snapshots](#432-snapshots), copies of the data that the calculation needs, whose layout is the list of their fields. A change to that layout breaks neither service, because every change to it is compatible in both directions, as explained in [4.3.3](#433-changes-to-the-layout-of-a-snapshot). The API also returns one (1) kind of snapshot, that of a [security](#211-loan-and-security). A change to its layout raises the major version when the comparison finds that it breaks the API.

The number of a build never changes once the build is made, and the number of a release exists only once the release is made. finmathly starts at 0.0.0, before any build or release. For example:

1. three (3) merges into `dev` produce the builds 0.0.1, 0.0.2 and 0.0.3, which run in staging;
2. a merge into `main` produces the first release, 0.1.0, which runs in production;
3. two (2) more merges into `dev` produce 0.1.1 and 0.1.2, and the next merge into `main` produces 0.2.0;
4. three (3) more merges into `dev` produce 0.2.1, 0.2.2 and 0.2.3, of which 0.2.2 breaks the API. The next merge into `main` produces 1.0.0, so the new major version is carried by the release, not by the build 0.2.2.

The frontend and the backend do not have separate versions because two (2) numbers are useful only when the two (2) parts are released independently, and here they are not. Both live in the same repository, are built from the same commit and are released together, so each version has exactly one (1) frontend and one (1) backend that work with each other. Separate numbers would add a table of which frontend works with which backend, to be kept and checked, with nothing to gain while the system is released as a whole. What can break a client is the API, and the major version already tracks it, except after a [build promotion](#379-rollback-and-build-promotion).

The [bank systems](#3101-clients-and-credentials) are clients of the API that finmathly does not release. They already call the API, and a release that breaks it can also break them, since no earlier version of the API keeps running beside the new one. finmathly accepts this: the major version tells them of the break.

The decision to keep one (1) number would be reviewed in cases such as these two (2): (i) if the frontend started to be released on its own, at a different pace from the backend; or (ii) if the bank systems had to keep working across releases. In both cases, the API would need a version of its own before the frontend would, since the API is what can break a client.

#### 3.7.4 Semantic Versioning

finmathly follows an adapted form of [Semantic Versioning↗](https://semver.org/), the convention of the market for version numbers, so a reader who knows the convention needs the main differences. finmathly has two (2) kinds of version, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases): a build, made after changes to the code and tried in staging, and a release, which runs in production. It keeps the three (3) parts and their order, and differs in what makes each part go up:

1. the major version goes up, in both, in a release that breaks the API. Semantic Versioning makes one (1) exception, which finmathly does not make: while the major version is 0, any change may break the API without raising it;
2. the minor version goes up, in Semantic Versioning, in a release that adds a feature without breaking the API. In finmathly, it goes up in every release that does not break the API, even one that only fixes errors;
3. the third part is the patch version in Semantic Versioning, where it goes up in a release that only fixes errors. In finmathly, it counts the builds since the latest release, whether they bring a feature or a fix: 0.2.3 is the third build after 0.2.0.

The third part resembles the way [`git describe`↗](https://git-scm.com/docs/git-describe) names a commit by the nearest earlier [tag](#375-git-tags-image-tags-and-digests) and the number of commits after it, except that finmathly counts builds, not commits.

In finmathly, a fix to a release reaches production in the next release: a fix to 0.3.0, tried in staging as 0.3.1, goes to production as 0.4.0. In an alternative flow, the build promotion, the build 0.3.1 itself may go to production, as explained in [3.7.9](#379-rollback-and-build-promotion). When that fix does not break the API, the promoted build matches a patch of Semantic Versioning: a fix on top of a release, running in production.

#### 3.7.5 Git tags, image tags and digests

A version number must lead to the code and to the [images](#342-images-and-containers) of that version, the packages from which its services run. Two (2) kinds of name make that link, tags and digests. finmathly has two (2) kinds of version, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases): a build, made from the branch `dev` for staging, and a release, made from the branch `main` for production.

A tag is a name attached to something. Each build and each release has its number in two (2) kinds of tag:

1. a [git tag↗](https://git-scm.com/book/en/v2/Git-Basics-Tagging), such as `v0.2.3`, marks the commit from which the version was built;
2. an image tag, such as `0.2.3`, names the images of that version in [ECR](#342-images-and-containers), the image registry explained in [3.4.2](#342-images-and-containers).

Two (2) other image tags of ECR are not versions. Each is named after an environment, and moves from the images of one (1) version to those of another:

1. `staging` moves to the images of each new build, and so names the images that [staging](#35-staging) must run;
2. `production` moves to the images of each release, and so names the images that production must run. A build can also be promoted, that is, taken to production as it is, and the tag then moves to its images. It moves back to the images of an earlier version in a rollback, as explained in [3.7.9](#379-rollback-and-build-promotion).

A tag may move from one (1) image to another, so it does not say for certain which image an environment runs. A [digest↗](https://docs.docker.com/reference/cli/docker/image/pull/#pull-an-image-by-digest-immutable-identifier) does: it is a fingerprint calculated from the content of an image, so it names that image and no other, and never moves.

In staging and in production, no [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the services or of the frontend names an image by a tag. At each update, the [workflow](#372-workflows-and-their-access-to-aws) finds the image that the tag names, reads its digest and writes that digest in the deployment, as explained in [3.7.8](#378-updates-of-production-and-staging).

The git tags form one (1) sequence for the whole repository, such as `v0.3.0`, `v0.3.1`, `v0.3.2` and `v0.4.0`. The tags of the releases mark commits of `main`, and those of the builds mark commits of `dev`, the two (2) long-lived [branches](#371-branches-pull-requests-and-rulesets).

The files of the repository hold no version number, only a placeholder, which serves when the developer builds the code on the own machine, so changing the number needs no commit. The images of the local environment, built on that machine, carry the tag `local` in the place of a number, as shown in [3.6.6](#366-how-to-start-it). In the CI/CD, the number comes from the git tags, in two (2) steps:

1. the workflow finds the next number from all the git tags of the repository, not from the history of a branch. For a build, it takes the highest version and adds $1$ to its third part. For a release, it takes the highest release and applies the comparison of the API, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases);
2. it passes the number to the build step, which writes it in three (3) places: (i) the [jars](#365-build-tools-maven-yarn-and-vite); (ii) the files of the frontend; and (iii) the [contract of the API](#383-the-contract-openapi-and-swagger). In the jars, it uses the [CI-friendly versions↗](https://maven.apache.org/guides/mini/guide-maven-ci-friendly.html) of Maven, the build tool of the backend.

The merge commit of a release is in `main`, and the history of `dev` does not hold it. The builds that follow the release still count from it, because the first step reads the tags of the whole repository: after the release 1.0.0, the next build of `dev` is 1.0.1, and no branch has to be changed.

Two (2) versions must never take the same number, so the workflows that produce a version run [one (1) at a time↗](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/control-workflow-concurrency), and the others wait. GitHub would cancel a run that waits when a newer one arrives, and the option `queue: max` keeps it waiting instead. GitHub does not guarantee the order of the runs, so the run of a newer commit may come before that of an older one. A run whose commit is already contained in the latest version of its branch therefore stops without producing a version.

#### 3.7.6 Releases rebuilt from builds

[Staging](#35-staging), where each change to the code is tried, runs a version called [build](#373-version-numbers-of-builds-and-releases). [Production](#34-production-on-aws) usually runs a version called [release](#373-version-numbers-of-builds-and-releases), made from code that was already built for staging. That code is nevertheless built a second time, into other [images](#342-images-and-containers), and this section explains why.

finmathly builds that code again because of the number of the release. A release gets a number of its own, and that number enters the [jars](#365-build-tools-maven-yarn-and-vite) and the files of the frontend when they are built, as explained in [3.7.5](#375-git-tags-image-tags-and-digests). The images of a build hold the number of that build, so a release is built again from the code of the latest build.

The same code then carries two (2) versions: the release 0.3.0, for example, may have the code of the build 0.2.7, which was tried in staging. The number goes from 0.2.7 to 0.3.0 because a release that breaks nothing in the API raises the second part and takes the third back to 0, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases).

GitHub keeps a page for each release, also called a release, to which the [workflow](#372-workflows-and-their-access-to-aws) attaches the jars and the files of the frontend, as explained in [3.7.7](#377-from-a-pull-request-to-production). The page of 0.3.0 names the build 0.2.7, so the number of the release leads to that of the build.

The images that reach production are not the very ones that ran in staging. They are built from the same code, by the same steps, and that code is tested again before they are published. Only a build promotion, an alternative flow explained in [3.7.9](#379-rollback-and-build-promotion), takes images of staging to production.

The images of a release therefore have [digests](#375-git-tags-image-tags-and-digests) of their own, different from those of the builds tried in staging.

The images of a release may also differ from those tried in staging in what does not come from the code. The `Dockerfile` of each service is the file that says what goes into its image. It starts from another image, the base image, which already holds what runs Java code. It names that base image by a tag, which its publisher may move to a newer image between the build and the release. A release may therefore run on a newer base image than the build that staging tried.

#### 3.7.7 From a pull request to production

This section follows one (1) change from its pull request to production, through the branches of [3.7.1](#371-branches-pull-requests-and-rulesets). Along this path, three (3) triggers start [workflows](#372-workflows-and-their-access-to-aws), the files that describe the automation: a pull request, a merge into `dev` and a merge of `dev` into `main`.

What travels along these steps is a set of files. The code of each service becomes a jar, the file with its compiled code. The jar goes into an [image](#342-images-and-containers).

In staging and in production, the running copies of a service, its [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), are kept by a [deployment](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The deployment names their image by its [digest](#375-git-tags-image-tags-and-digests). When the digest changes, a [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services) replaces the pods with new ones.

The change takes five (5) steps, of which the second and the third lead to [staging](#35-staging), and the last two (2) to production:

1. a pull request to `dev` or to `main` runs the continuous integration when it changes `backend/`, `frontend/`, the contract of the API or a workflow. It builds both services and runs their [tests](#55-tests), and it builds the frontend and runs its [linter](#365-build-tools-maven-yarn-and-vite). A pull request that changes none of them skips these checks, and GitHub counts a skipped check as passed. A pull request to `dev` runs it again whenever its branch receives the new commits of `dev`, which the [rulesets](#371-branches-pull-requests-and-rulesets) require after each merge;
2. a merge into `dev` that changes `backend/`, `frontend/` or the contract of the API produces the next build, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases). The workflow builds the jar of each service and the files of the frontend, and from them one (1) image per service and one (1) image of the frontend for staging. It publishes the images to [ECR](#342-images-and-containers), the store of the images, with two (2) [tags](#375-git-tags-image-tags-and-digests): the number of the version, and `staging`, which says which images staging must run. It marks the commit with the number too. It also attaches the jars and the files of the frontend to a [pre-release of GitHub↗](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases), a page of that version marked as not yet for production. A build promotion takes the files of the frontend from there, as explained in [3.7.9](#379-rollback-and-build-promotion);
3. the same workflow updates staging. It asks AWS Systems Manager, the service that runs commands on the machine of staging, to write the digest of each new image in the deployments of the services and of the frontend, as explained in [3.5.3](#353-instance-and-network). That change starts their rollouts. Each rollout stops the old pod before it starts the new one, which downloads the new image, as explained in [3.7.8](#378-updates-of-production-and-staging);
4. a merge of `dev` into `main` that brings at least one (1) build since the latest release produces a release, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases). The workflow runs the tests again and builds, from the code of `main`, the jar of each service, the files of the frontend and one (1) image per service. It publishes the images to ECR with the number of the version and the tag `production`, which says which images production must run, and marks the commit with the number. It also attaches the jars and the files of the frontend to a release of GitHub, the page of that version, from which a rollback takes them;
5. the same workflow updates production, the services first and then the frontend, so that a newer frontend never calls an [endpoint](#381-what-an-api-is) that an older API lacks. It starts a rollout of the deployment of each service, a rolling update explained in [3.7.8](#378-updates-of-production-and-staging), whose new pods download the new images. Once every deployment runs the new version, the workflow copies the files of the frontend to S3, where production stores them. It leaves in place `config.js`, the file with the settings of production, explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets). It then tells CloudFront, which delivers those files to the browsers, to drop the files it keeps from the previous version, through an [invalidation↗](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Invalidation.html).

#### 3.7.8 Updates of production and staging

An update replaces the running version of a service with a new one, and in production it must do so without stopping the service. The service runs in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), its running copies. A deployment is the object that describes them and keeps them running on the machines, called [nodes](#343-kubernetes-cluster-nodes-pods-deployments-and-services). The update is a [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services), in which [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services) replaces the pods of a deployment with pods made from its new description.

This section holds for production and for [staging](#35-staging). Both are updated by the [CI/CD](#37-cicd). They differ in how the pods are replaced. The local environment replaces its pods as staging does, but the developer asks for the update, as shown in [3.6.8](#368-how-to-change-and-test-the-code).

The section explains three (3) things, in this order: (i) what starts a rollout; (ii) how production replaces its pods without stopping the service; and (iii) how staging replaces its own.

A rollout starts when the description of the pods of a deployment changes. In an update, what changes is the [image](#342-images-and-containers). An image has two (2) kinds of name, as explained in [3.7.5](#375-git-tags-image-tags-and-digests). A tag is a label that can move from one image to another: at each new version, the [workflow](#372-workflows-and-their-access-to-aws) of the CI/CD moves the tag `production`, or `staging`, to the new image. A digest is a fingerprint, which never moves.

After moving the tag, the workflow reads the digest of the image that the tag names. It then hands the [manifests](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of the environment to the cluster, with that digest written in the deployment of the service. A changed manifest therefore arrives with the same update as a new image. In staging, a person can also run the workflow by hand, for a change to the manifests alone, which makes no build. A digest names [one (1) image only↗](https://kubernetes.io/docs/concepts/containers/images/), so every pod of that deployment, including those that [scaling](#347-autoscaling-of-pods-and-nodes) adds later, runs that image.

Moving the tag therefore changes nothing in an environment until the workflow writes the new digest, so every change of version in production, those of [3.7.9](#379-rollback-and-build-promotion) included, has that step for each deployment that it updates.

Kubernetes names two (2) opposite [strategies↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/#strategy) for a rollout. Production follows the first and staging the second:

1. a [rolling update↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/#rolling-update-deployment) replaces the old pods a few at a time, so that some of them always keep answering;
2. a [recreate↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/#recreate-deployment) stops all the old pods before it starts the new ones, so that the service is down in between.

The rolling update of production is a zero-downtime update: the new version replaces the old one without taking the service down. Kubernetes stops old pods and starts pods of the new version within two (2) limits of the deployment:

1. its maximum unavailable, the share of its pods that may be out of use at once, is $50$ per cent, so at least half of its pods stay running and ready;
2. its maximum surge, the pods that it may run beyond the number that it asks for, is zero (0), so it asks for no pod beyond that number.

A pod that is stopping is not counted in these limits, and [keeps its memory until it ends↗](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/#terminating-pods). On full nodes, a new pod therefore waits for that memory, or for a node that [Karpenter](#347-autoscaling-of-pods-and-nodes) creates.

Two (2) protections, both explained in [3.4.6](#346-load-balancing-and-ingress), keep calls from being lost while the pods change. A new pod counts as ready only after two (2) checks: that of Kubernetes, the [readiness probe](#345-health-checks-and-probes), and that of the [load balancer](#346-load-balancing-and-ingress), the piece that spreads the calls among the pods. An old pod waits before it stops, so that the load balancer stops sending it calls first. The service therefore keeps answering throughout the update, for a few minutes with fewer pods, but never with fewer than half of them.

The database must also serve two (2) versions. During a rolling update, pods of the old and of the new version use the same PostgreSQL database, and a rollback, explained in [3.7.9](#379-rollback-and-build-promotion), brings the old version back to the schema that the new one left behind. Every change to the schema of the [registry tables](#44-registry-tables) must therefore also work with the previous version, the same rule that the [snapshots](#432-snapshots) follow, as explained in [4.3.3](#433-changes-to-the-layout-of-a-snapshot).

A change that only adds something that the previous version can ignore, such as an optional column, already does. One that would break the previous version, such as renaming a column, follows the [expand and contract↗](https://martinfowler.com/bliki/ParallelChange.html) pattern, which divides it into three (3) phases, spread over more than one (1) release:

1. expand adds what the new code needs, such as the new column, beside what the old code uses;
2. migrate takes the data and the code from the old column to the new one. While a version that uses the old column may still run, the service keeps the two (2) columns with the same values;
3. contract removes the old column, once no version that may run uses it, not even after a rollback.

In staging, each deployment has one (1) pod, and the recreate strategy stops the old pod before it starts the new one. Each service of staging is therefore down while its new pod starts, which staging accepts, because it does not have the quality requirements of production, as explained in [3.5.2](#352-what-differs-from-production).

#### 3.7.9 Rollback and build promotion

Production usually receives a [release](#373-version-numbers-of-builds-and-releases), a version built for it from the branch `main`. Sometimes production must change without waiting for one, and two (2) flows do it without building anything: a rollback and a build promotion. A rollback answers a version that fails in production: it goes back to an earlier one. A build promotion answers a fix that should not wait for the next release: it takes to production a [build](#373-version-numbers-of-builds-and-releases), a version made from the branch `dev` for [staging](#35-staging), the environment where each change is tried.

In both, a person starts a [manual run↗](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow) of a [workflow](#372-workflows-and-their-access-to-aws) and gives it the number of a version. The workflow then takes every step by itself. 

The workflow changes the two (2) parts of a version. The services run from [images](#342-images-and-containers), which are kept in [ECR](#342-images-and-containers), the store of the images, and the [tag](#375-git-tags-image-tags-and-digests) `production` names those that production must run. The files of the frontend are stored in S3, and [CloudFront](#34-production-on-aws) delivers them to the browsers and keeps copies of them, except of `config.js`, the file with the settings of production, as explained in [3.6.4](#364-settings-environment-variables-configmaps-and-secrets). In a release, the services change first and the frontend last, because a newer frontend must not call a part of the API that the older services lack.

A rollback goes back to a version that ran before, usually the previous release. It leaves the tables of the [registry service](#322-write-side-the-registry-service) as the newer version changed them. Each change to those tables is made to work with the version before it, as explained in [3.7.8](#378-updates-of-production-and-staging), but a version older than that may not work with it. The workflow takes three (3) steps:

1. it copies the files of the frontend of that version to S3, and CloudFront drops the files of the newer one. The `config.js` of production stays in place, as in a release. The workflow takes the files from the page of that version on GitHub, to which they were attached when the version was built, as explained in [3.7.7](#377-from-a-pull-request-to-production). The frontend goes back first, the opposite of a release, so that a new visit does not bring the newer frontend to the older services;
2. it moves the tag `production` back to the images of that version, which ECR keeps;
3. it starts a [rollout](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of each service, the replacement of its running copies, with the images that the tag now names.

A build promotion is the alternative to a release for a fix: the fixed build goes to production as it is, without being built again. The build must hold only the fix on top of the latest release. If that release is 0.3.0, the first build made after it is 0.3.1, because the third part of the number counts the builds since the latest release. A fix that is the first change after the release is therefore in 0.3.1. Every change enters a build through `dev`, so the person who runs the promotion checks that no other change reached `dev` between that release and the build.

The workflow updates production as a release does, in this order:

1. it moves the tag `production` to the images of that build;
2. it starts a rollout of each service;
3. once every service runs the new version, it copies to S3 the files of the frontend of that build, taken from its page on GitHub, except `config.js`. CloudFront then drops its copies of the files of the previous version.

The workflow of a promotion does not compare the [contract of the API](#383-the-contract-openapi-and-swagger) with that of the version before. A fix that breaks the API therefore reaches production without raising the major version, the first part of the number. That part goes up only at the next release, whose comparison with the latest release finds the break, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases).

In the example above, a promotion makes no release, so the latest release is still 0.3.0. The next one is 0.4.0 if nothing breaks the API, because each such release raises the second part and takes the third back to 0. It includes the fix and compares its API with that of 0.3.0.

### 3.8 API

The API is how other programs use finmathly: the frontend calls it for the data of its screens, and a bank system calls it to get prices. This section explains what an API is, the statuses with which it answers, how that of finmathly is described in a contract, how that contract was written, and the conventions that its operations follow. The contract is the document [`docs/api/openapi.yaml`](docs/api/openapi.yaml), which describes each operation, and this section explains its decisions.

The section holds for the three (3) environments, which run the same code. The piece that receives the calls in front of the services is the [load balancer](#346-load-balancing-and-ingress) in production, and [Traefik](#355-traefik-the-ingress-controller-of-k3s) in staging and in the [local environment](#36-local-environment). Who may call the API, and how a call proves it, is explained in [3.10](#310-authentication-and-authorization).

#### 3.8.1 What an API is

An API (application programming interface) is the set of operations that a program offers to other programs, with the rules for calling each of them. A screen is made for a person, and an API is made for a program. The API of finmathly is the set of operations of its two (2) services. The [registry service](#322-write-side-the-registry-service) records the data, and the [calculation service](#323-read-side-the-calculation-service) calculates prices from it. The frontend calls both on behalf of a user, and a bank system calls the calculation service on its own behalf, as explained in [3.10.1](#3101-clients-and-credentials).

Most of the examples below are about a [security](#211-loan-and-security), which in finmathly is a tradable loan, such as a government bond, and has nothing to do with protection.

The API works over [HTTP↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Overview), the protocol of the web. Each call is a request, which the client sends, followed by a response, which the service returns. A request has:

1. a method, the verb that says what the call does, such as `GET`, which reads, or `PUT`, which replaces;
2. a path, which names what the call acts on, such as `/registry/securities/{securityId}`, in which `{securityId}` stands for the id of one (1) security;
3. a query string, an optional part after the path that starts with `?` and carries named values, the query parameters, such as `?calculationDate=2026-11-30`;
4. headers, named values that travel with the request, such as `Authorization`, which carries the [access token](#3103-access-token-jwt-refresh-token-and-id-token), as explained in [3.10.7](#3107-check-of-the-access-token);
5. a body, when the call sends data, such as the security that it saves.

A response has a [status↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status), a number of three (3) digits that says how the call ended, such as 200 when it succeeded and 404 when nothing exists at that path, as listed in [3.8.2](#382-status-codes). It also has headers and, most of the time, a body.

Every body that an operation of the API receives or returns is written in [JSON↗](https://www.rfc-editor.org/rfc/rfc8259), a text format for data, following the formats of [3.9.1](#391-values-in-the-api-and-in-the-messages). A header names the format of each body by its media type, such as `application/json`.

A method on a path, such as `GET /registry/securities`, which lists the securities, is an operation, also called an endpoint.

#### 3.8.2 Status codes

The status of a response is a number that HTTP defines, together with a name, and its first digit gives its class. The API of finmathly uses three (3) classes:

1. 2xx, the call succeeded;
2. 4xx, the service refused the request, because of what it says or of what it asks for, such as a record that does not exist;
3. 5xx, the call failed on the side of the server.

The examples below come from the records of finmathly. A [security](#211-loan-and-security) is a tradable loan, such as a government bond. Its rules come from its [modality](#232-modalities), which all the securities of one (1) kind share. It may also follow an [index](#224-index-and-index-values), such as one of inflation, which has a value for each month or for each business day.

The [contract](#383-the-contract-openapi-and-swagger) lists twelve (12) statuses, which the two (2) services answer:

1. [200 OK↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/200), the call succeeded, and the body holds its result. It answers every read, every calculation and every `PUT` that replaces a record that exists;
2. [201 Created↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/201), the call created a record. It answers the `POST` that registers a security, a modality or an index, and the `PUT` that adds a value of an index;
3. [204 No Content↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/204), the call succeeded, and the response has no body. It answers the `DELETE` of a modality or of an index;
4. [400 Bad Request↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/400), the request is malformed, such as a date in another format;
5. [401 Unauthorized↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401), the call did not prove who makes it. Despite its name, it is about [authentication](#310-authentication-and-authorization). The [access token](#3103-access-token-jwt-refresh-token-and-id-token) is missing or invalid;
6. [403 Forbidden↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/403), the service knows who calls, and that caller may not do this: the access token lacks the [scope](#3104-scopes-and-roles) of the operation. A call from an [origin](#356-cors-and-https) that the API does not allow also gets it;
7. [404 Not Found↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/404), nothing exists at that path, such as a security with an id that no record has;
8. [409 Conflict↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409), the change conflicts with the data that the service holds, such as a code that another record already has;
9. [412 Precondition Failed↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/412), the request carried a condition, and the condition did not hold. In finmathly, the condition is that the record is still at the version that the user read, or, when a value of an index is added, that no value exists yet for its date. It fails, for example, when someone else saved the record in the meantime, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency);
10. [422 Unprocessable Content↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/422), the request is well formed, and the service understood it, but it breaks a rule of the domain, such as a payment of a security dated after the end of its contract;
11. [428 Precondition Required↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/428), the service demands a condition, and the request carried none. It answers a `PUT` that carries no condition, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency);
12. [500 Internal Server Error↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/500), the service failed for a reason that the request did not cause, such as a defect.

A client may also receive [502 Bad Gateway↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/502), [503 Service Unavailable↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/503) or [504 Gateway Timeout↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/504), when a service does not answer. These three do not come from the services, but from what receives the calls in front of them: the [load balancer](#346-load-balancing-and-ingress) in production, and [Traefik](#355-traefik-the-ingress-controller-of-k3s) in staging and in the local environment. The contract describes them together as `5XX`, with no format for their body.

A call that the contract does not describe may receive three (3) more statuses, which [Spring Boot](#342-images-and-containers) answers on its own:

1. [405 Method Not Allowed↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/405), the path exists and does not take that method;
2. [406 Not Acceptable↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/406), the client accepts only a media type other than JSON;
3. [415 Unsupported Media Type↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/415), the request declares a body in a format other than JSON.

The body of each follows [Problem Details](#388-errors). It has no `type`, the field that names an error, so the status alone names it. The contract leaves these three out, because a client that follows it never receives them.

The statuses of a change, with its condition, are explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency), and the statuses of an error, with the body that comes with each, in [3.8.8](#388-errors).

#### 3.8.3 The contract: OpenAPI and Swagger

The contract of an API is the document that describes each operation exactly: its method and its path, its parameters, its bodies, its responses, its errors and the permission that it needs. It is the agreement between the services, which answer the calls, and the clients, which make them: while both follow it, each side can change its own code without breaking the other.

[OpenAPI↗](https://spec.openapis.org/oas/v3.1.0.html) is the specification of a format for such a contract, written in YAML or in JSON, which both people and tools read. finmathly writes its contract in OpenAPI 3.1, whose schemas, the parts that describe the data, are written in [JSON Schema↗](https://json-schema.org/).

Swagger is the name that the same specification had up to its version 2.0. Today it names a family of tools that read OpenAPI documents, such as [Swagger UI↗](https://swagger.io/tools/swagger-ui/), which turns a document into a page where each operation can be tried. OpenAPI is therefore the format, and Swagger is its former name and a set of tools.

The code follows the contract through generators, programs that write code from it:

1. the backend generates, with [OpenAPI Generator↗](https://openapi-generator.tech/docs/generators/spring/), the Java interfaces of its controllers, which are the classes that receive the calls, and the classes of the bodies of those calls;
2. the frontend generates its TypeScript types with [openapi-typescript↗](https://openapi-ts.dev/).

A controller that lacks an operation of the contract, or gives it other parameters, therefore does not compile. The compiler does not check the status and the headers with which the controller answers. The generated code is not committed, because the build produces it again from the contract.

One (1) document covers the two (2) services. Its paths carry no version number, because the API has one (1) version, the version of the system, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases): a release that breaks the API raises the [major version](#373-version-numbers-of-builds-and-releases) of the system.

Each path starts with the name of the service that answers it: `/registry` or `/calculation`. What receives the calls reads that first part of the path to know which service each call is for. In production, the receiver is the [load balancer](#346-load-balancing-and-ingress), which sends the call to one (1) of the running copies of that service, as explained in [3.4.6](#346-load-balancing-and-ingress). In staging and in the local environment, it is [Traefik](#355-traefik-the-ingress-controller-of-k3s), a program that does the same work, as explained in [3.5.5](#355-traefik-the-ingress-controller-of-k3s).

#### 3.8.4 Consumer first

The [contract](#383-the-contract-openapi-and-swagger) of the API, the document that describes each of its operations, has to be designed from something: from the services that answer the calls, or from the clients that make them. The choice decides whether the API gives its clients what they need, or only what the services happen to have. There are three (3) ways, which differ in what comes first:

1. in code first, the services are written first, and a tool generates the contract from their code;
2. in contract first, also called design first, the contract is written before any code, and the code of the services and of the clients then follows it;
3. in consumer first, a client of the API comes first, and the contract is designed from what that client needs, before the code of the services.

finmathly designed its API consumer first. Its frontend came first, and its screens set the data that the contract delivers. Two (2) examples show it:

1. the list of the [securities](#211-loan-and-security), for example, holds for each item only the id and the fields that the screen shows, as explained in [3.8.6](#386-lists-pages-search-and-filters);
2. the result of a price calculation carries two (2) rules that belong to another record, the [modality](#232-modalities). One (1) says whether the growth of an [index](#224-index-and-index-values) of the market, such as inflation, corrects the value of the security or counts as interest, the [index factor application](#2252-index-factor-application). The other says how to count the days when the price is calculated at the [market rate](#244-unit-price-pu-and-market-rate). The screen of the price shows each step of the calculation, and these rules decide which steps there are and how the days are counted.

The second example comes from one (1) screen, the landing page, which opens before the sign-in. It shows a price with its calculation, and a visitor who has not signed in cannot call the API to read the modality. The page therefore shows a result saved from an earlier response, which must hold all that the screen shows.

The contract is written before the code of the services for two (2) reasons:

1. once the contract exists, the two (2) services can be built at the same time, each against it, while the frontend, which already follows it, keeps changing. None of them waits for another;
2. a change to the API is reviewed as a change to the contract, in a small diff that shows what the clients will see, before the code of the services is written.

The contract must also always describe the API exactly, because the release compares it with the contract of the latest release to decide the [major version](#373-version-numbers-of-builds-and-releases), as explained in [3.7.3](#373-version-numbers-of-builds-and-releases).

#### 3.8.5 REST: resources and the names of their fields

The API follows [REST↗](https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm), a style of API in which the paths name things and the methods of HTTP say what to do with them. A client that knows one (1) path of such an API can therefore guess how the others work. A resource is a thing with its own path, such as a security. `GET` reads it and, where the API allows it, `PUT` replaces it as a whole, `POST` creates it and `DELETE` deletes it. A path names the resource with a plural noun, never with a verb.

This section explains, in this order, the paths of the two (2) services, how the fields of the API are named, and what a resource of the [registry service](#322-write-side-the-registry-service) returns besides its data. Each operation also needs a permission, a [scope](#3104-scopes-and-roles).

The registry service answers these paths:

1. `/registry/modalities` and `/registry/modalities/{modalityId}`, the [modalities](#232-modalities), each the set of rules shared by a kind of [security](#211-loan-and-security);
2. `/registry/indexes` and `/registry/indexes/{indexId}`, the [indexes](#224-index-and-index-values), such as an inflation index;
3. `/registry/indexes/{indexId}/values` and `/registry/indexes/{indexId}/values/{referenceDate}`, the [index values](#224-index-and-index-values), each published for a date, its [reference date](#224-index-and-index-values);
4. `/registry/indexes/{indexId}/values/{referenceDate}/versions`, the history of each index value;
5. `/registry/securities` and `/registry/securities/{securityId}`, the securities, such as government bonds. One (1) security comes with its [event schedule](#215-events-and-interest-periods), and the list leaves it out;
6. `/registry/securities/{securityId}/versions` and `/registry/securities/{securityId}/versions/{version}`, the history of each security.

The [calculation service](#323-read-side-the-calculation-service) answers two (2) paths: (i) `/calculation/securities`, the securities that it has received, as explained in [3.2.3](#323-read-side-the-calculation-service); and (ii) `/calculation/securities/{securityId}/prices`, the [par unit price](#243-par-unit-price-pu-par) (PU par) and the [unit price](#244-unit-price-pu-and-market-rate) (PU) of a security on a date.

The first of these prices is the value of a security under the rules of its contract, and the second is its value at the [market rate](#244-unit-price-pu-and-market-rate), the rate that a buyer requires. A price calculation is a query, which changes nothing and stores nothing, so it is a `GET`, a [safe↗](https://www.rfc-editor.org/rfc/rfc9110#name-safe-methods) method, with the [calculation date](#212-dates) and the market rate in its query string. A client can therefore repeat it at will, and its address, which names the security, the date and the market rate, can be shared.

The market rate is optional, because only the unit price (PU) depends on it: without it, the request asks only for the par unit price (PU par). It is accepted only for a [fixed-rate](#231-categories) security, one without an index, since finmathly calculates the unit price (PU) of no other. When the contract of such a security sets no rate either, the security earns nothing under its contract, so it has no par unit price (PU par). Its request then needs the market rate, as listed in [4.6.5](#465-rejected-price-queries-and-calculations).

The result also carries the two (2) rules of the modality that a reader needs to follow the calculation, so it can be read without the modality, as explained in [3.8.4](#384-consumer-first).

An index value has no id of its own in the API. The pair of its index and its reference date identifies it, as it does in the databases of the two (2) services, as explained in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys), so that pair forms its path. The same `PUT` both adds a value and corrects it, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency).

The event schedule belongs to its security: it is versioned with the security, as explained in [4.3.1](#431-versions), so it travels inside the body of the security and has no path of its own. A change to an event is a `PUT` of the whole security.

The fields of a JSON body that hold data of the domain, except those of an [error](#388-errors), take their names mostly from two (2) sources: (i) the [glossary](#28-glossary); and (ii) the attributes of the tables of the registry service, explained in [4.4](#44-registry-tables). A field that is not simply an attribute of its own record, such as one copied from another record, has a name built in ways such as these five (5):

1. a field that refers to another record takes the name of that record followed by `Id`. The `modalityId` of a security, for example, is the id of its modality, stored in the column `modality_id`;
2. a field copied from another record, and that describes only that record, takes the name of that record before its own. Examples are `modalityCode`, the `code` of the modality of a security, and `indexValueType`, the `valueType` of its index;
3. a field copied from another record, and that also describes the record that receives it, keeps its own name. An example is the `category` of the modality in a [security snapshot](#432-snapshots), because it is also the category of the security;
4. the list of securities of the calculation service groups the fields of the modality of each security in an object named `modality`, and those of its index in an object named `index`. Inside each object, the fields keep their own names. The result of a price calculation and a security snapshot instead carry the fields of another record side by side, named as in items 1 to 3, such as `securityId`, `securityCode` and `securityVersion` in a result;
5. a field that the service computes is named after what it computes, in the words of the README. Examples are `latestReferenceDate`, the most recent `referenceDate` among the values of an index, and `locked`, explained below.

Whatever its origin, a name in the API never takes the `snake_case` of a column, such as `modality_id`. Most names take one (1) of three (3) forms:

1. a field or a query parameter is written in `camelCase`;
2. a value of an enumeration keeps its name in code, in `UPPER_SNAKE_CASE`, such as `FIXED_RATE`;
3. the `type` of an [error](#388-errors) joins lowercase words with hyphens, such as `/problems/version-conflict`.

The [scopes](#3104-scopes-and-roles) take another form: each is named after the service it opens and what it allows there, such as `registry:read`.

A resource of the registry service returns, besides its data, its [version](#431-versions) and its four (4) [audit attributes](#425-audit-attributes-and-times), which say when and by whom it was created and last changed. The lists of modalities, of indexes and of securities are shorter: each item returns no version, and only the two (2) audit attributes of the last change, `updatedAt` and `updatedBy`. An index also returns its `latestReferenceDate`, the reference date of its latest value.

Outside those lists, a modality and an index also return `locked`, which tells the frontend whether the record can still be changed or deleted: it cannot while other records refer to it, as explained in [4.4.7](#447-locked-modalities-and-indexes).

A version in the history of a security or of an index value returns its `publishedAt`, the time at which it was sent to the [queue](#324-synchronization-snapshots-and-the-queue) that leads to the calculation service, or `null` while it waits to be sent. It returns only two (2) of the four (4) audit attributes, `createdAt` and `createdBy`, which say when and by whom the version was saved. The other two (2), `updatedAt` and `updatedBy`, are left out because they record the change that fills its `publishedAt`, as explained in [4.4.4](#444-security_history) and [4.4.6](#446-index_value_history). One (1) version of a security, read on its own, also returns its security snapshot.

#### 3.8.6 Lists: pages, search and filters

A list may hold more records than a screen shows, so the API gives the long ones in pages, parts with a limited number of records, and lets the client search them. This section explains how the pages work, how a list is searched and filtered, and which lists come whole instead.

The [registry service](#322-write-side-the-registry-service), which records the data, has four (4) lists that come in pages:

1. the [securities](#211-loan-and-security), such as government bonds;
2. the [modalities](#232-modalities), each the set of rules shared by a kind of security, such as [NTN-B](#232-modalities), a bond of the [Treasury](#212-dates);
3. the [indexes](#224-index-and-index-values) of the market that a security may follow, such as the [IPCA](#224-index-and-index-values), the inflation index. They are not to be confused with a database index, explained below;
4. the values of one (1) index, each published for a date, its [reference date](#224-index-and-index-values).

A page has at most fifty (50) records, and the parameter `limit` can ask for fewer. A screen that shows a list asks for the next page when the user scrolls near the end of it.

An item of the first three (3) lists holds only its id and the fields that the list shows, such as the code, the name and the last change of the record, so that a page stays small. The whole record comes from its own path. An item of a list of [index values](#224-index-and-index-values) is the whole value.

The lists of securities, modalities and indexes come in the order of the code. Each page starts after the code of the last record of the previous one, a method called [keyset pagination↗](https://use-the-index-luke.com/no-offset). The registry service asks for one (1) row more than the page holds, which tells whether another page follows. The method takes the place of an offset, which would skip a number of records to reach the page, and it has two (2) advantages:

1. without a search or a filter, PostgreSQL goes straight to the first row of the page, and does not read the rows of the pages before. It does so through the database index of the unique code, a structure with which PostgreSQL finds rows without reading the whole table, as explained in [4.4.8](#448-database-indexes);
2. a page never repeats or skips a record when another one is added or deleted between two (2) pages.

There is one (1) exception to the second advantage: a record whose code changes between two (2) pages. In the order of the list, it may move to the other side of the point where the page already read ended, so it may appear twice or not at all. A new search corrects it.

The cost of the method is that a client cannot jump to a page by its number. The frontend never needs to, since it reads the pages in order, from the first one.

The values of an index come from the most recent reference date backwards: each page starts before the reference date of the last value of the previous one. The parameter `referenceDate` finds the value of one (1) date. Both use the database index of the unique combination of index and reference date, as explained in [4.4.8](#448-database-indexes).

Each page holds its records, in `items`, and a cursor, the point from which the next page starts. The cursor is: (i) `nextAfter`, the code of the last record, in a list of securities, modalities or indexes; or (ii) `nextBefore`, the reference date of the last value, in a list of index values. The client passes that cursor back as `after` or `before` to read the next page, and the cursor is `null` on the last page.

The lists of securities, modalities and indexes also take a search. The parameter `search` finds the records whose code starts with the text typed, without regard to case. The registry service searches the code alone: the code is unique and short and follows the way the market writes it, such as NTN-B, while a name is free text that two (2) users may write differently. It applies the search before it splits the list into pages, so that it also finds the records of pages not yet loaded.

A code holds only capital letters, digits and hyphens, as listed in [4.6.2](#462-rules-that-postgresql-enforces). The registry service therefore puts the text typed in capital letters and compares it with the code as stored, through a second database index on the code, apart from the unique one, as explained in [4.4.8](#448-database-indexes). For the same reason, the uniqueness of the code already ignores case: two (2) codes that differ only in case cannot both exist, because one (1) of them would hold a lowercase letter.

The list of securities can also be filtered by modality and by index, with the parameters `modalityId` and `indexId`, alone or together with the search. The filters use the database indexes on the modality and on the index of a security. The check of whether a modality or an index is [locked](#447-locked-modalities-and-indexes) uses the same ones, as explained in [4.4.8](#448-database-indexes).

A search or a filter that finds nothing returns an empty page with the status 200, not an error.

Three (3) lists come whole, without pages. The first is the list of the securities that the [calculation service](#323-read-side-the-calculation-service) has received. It comes whole because the price calculation screen loads it whole, so that the user can choose a security by typing, and finmathly takes that list to be small enough to come whole, as explained in [3.2.6](#326-why-cqrs-and-its-cost).

The other two (2) are the version histories of [3.8.5](#385-rest-resources-and-the-names-of-their-fields), of a security and of an index value, which come with the latest version first. They come whole because a history gains one (1) version only when a user saves a change, so it stays short. Each item of a history holds only the fields that the history shows.

#### 3.8.7 Changes, optimistic locking and idempotency

A change of data can go wrong in ways that a read cannot: two (2) users may change the same record at once, and a client may send the same change twice. The changes of finmathly all go to the [registry service](#322-write-side-the-registry-service). Its main records are the [securities](#211-loan-and-security).

This section explains five (5) things, in this order:

1. what the service answers to each kind of change;
2. how finmathly keeps one (1) user from overwriting the change of another;
3. how the headers of HTTP carry that protection;
4. the order in which the service checks a change;
5. what happens when a client sends the same change again.

A `POST` creates a record and answers with the status 201, the record created and its path in the `Location` header. A `PUT` replaces the whole record with the body it carries, and answers with the status 200 and the record. A field that does not apply is sent as `null`, never omitted, as in the tables of [4.4](#44-registry-tables). A `DELETE` answers with the status 204 and no body.

Two (2) users can open the same record at the same time, change it on their own screens and save it. Since a `PUT` replaces the whole record, the second save would undo the first without anyone noticing, a problem called a lost update. finmathly prevents it with [optimistic locking↗](https://martinfowler.com/eaaCatalog/optimisticOfflineLock.html).

A `PUT` changes four (4) kinds of record:

1. a security;
2. a [modality](#232-modalities);
3. an [index](#224-index-and-index-values), such as inflation;
4. an [index value](#224-index-and-index-values), the value of an index on one (1) date.

Each of these records has a version number, which starts at $1$ and increases by $1$ with each change saved. A `PUT` is accepted only while the record is still at the version that the user read. Otherwise it is refused, and the user decides what to do. A `DELETE` carries no version, so it is accepted at any version of a record that can still be deleted.

A `PUT` may carry the values already stored, and so change nothing. When it passes the other checks, it then makes no new version of the record, as explained in [4.3.1](#431-versions), and is answered with the status 200 and the same version, and the frontend tells the user that nothing changed.

The locking is called optimistic because it locks nothing while the user edits. It assumes that two (2) users rarely change the same record at once, and it only checks, when the change arrives, whether that happened.

The check uses the conditional requests of HTTP, requests that carry in a header a condition that the service checks before it applies the change, as set in [RFC 9110↗](https://www.rfc-editor.org/rfc/rfc9110#name-conditional-requests). It takes three (3) steps:

1. every response that carries the current state of a single record sends its version in the `ETag` header, written between quotes, such as `"3"`. The name is short for entity tag, which is what HTTP calls the version of what it sends. The list of the values of an index carries many records, so each value brings its version in a field, `version`;
2. the `PUT` that changes the record sends that version back in the `If-Match` header, which means "apply this change only if the record is still at version 3";
3. when the stored version is different, because someone saved the record after the user read it, the service refuses the change with the status 412, Precondition Failed. The body of the error names the version that the user read, the current version, and who saved it and when, so that the frontend can tell the user what happened.

The `If-Match` header carries exactly one (1) version. HTTP also allows `*`, which matches any version, and a list of versions, but either would let a change skip the check. The service therefore refuses both as a malformed request, with the status 400 of [3.8.8](#388-errors).

An index value is added with the same `PUT` that corrects it, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields). A value that does not exist yet has no version to send, so the request that adds one carries another condition, the header `If-None-Match: *`. It means "apply this change only if no value exists yet for this date", and the answer is the status 201. When one already exists, because someone added it after the user looked, the service refuses the change with the status 412 as well, and the body names no version read, because the user read none.

A correction fails in the opposite case: by RFC 9110, the condition of an `If-Match` never holds for a value that does not exist, so the change gets the status 412 too, and the body names no current version. Only a defect of the client can cause it, since a value is never deleted, as explained in [4.2.6](#426-deletion).

A `PUT` without its condition is refused with the status 428, Precondition Required, so that no change can skip the check by accident.

A modality and an index have a version only for this check. A locked one, which other records refer to, cannot be changed at all, as explained in [4.4.7](#447-locked-modalities-and-indexes), but while one is not locked, two (2) users can change it at the same time.

The version of a modality or of an index keeps no history and produces no [snapshot](#432-snapshots), the copy of a security or of an index value that the registry service sends to the [calculation service](#323-read-side-the-calculation-service), which calculates the prices. A modality and an index reach that service only as copies inside the snapshots of other records, as explained in [4.4.7](#447-locked-modalities-and-indexes). No earlier state exists that the number of their version could name, so the frontend never shows it, and it tells the user of a conflict on one (1) of them by who saved the record and when.

A change can fail for more than one (1) reason, and the order of the checks decides which error it gets. After the [check of the access token](#3107-check-of-the-access-token), which answers 401 or 403, the service checks a change in this order, which the steps of [4.7.1](#471-the-transaction-of-a-call) follow:

1. a malformed path, body or header, with the status 400 of [3.8.8](#388-errors), because the service checks them as it reads them against the [contract](#383-the-contract-openapi-and-swagger);
2. a missing condition, with the status 428. Only a `PUT` needs one, so a `POST` and a `DELETE` skip this check;
3. a record that does not exist, with the status 404. An index value that does not exist is the exception: only its index is checked here, and the value itself falls under the condition of item 5;
4. a modality or an index to be changed or deleted that is locked, with the status 409;
5. a condition that does not hold, with the status 412;
6. the rules of [4.6](#46-validations) that the contract does not carry, such as a payment dated after the end of the security, which compares two (2) fields, with the status 422, and a code already taken, with the status 409. A security, a modality and an index each have a code, such as `IPCA`, and no two (2) records of one of these kinds have the same.

A change to a locked modality therefore answers with the status 409 even when it carries an old version. A change that carries an old version answers with the status 412 even when its body breaks one (1) of the rules of the last step.

RFC 9110 puts [before the condition↗](https://www.rfc-editor.org/rfc/rfc9110#name-when-to-evaluate) a failure that does not depend on the content of the request, such as a locked record, and after it one that does. finmathly departs from it in two (2) cases:

1. a request whose content breaks the contract is refused before the other checks;
2. the rules on the date of an index value are checked after the condition, although they do not depend on the content.

A client may send a change again, such as after its response was lost on the way. The changes of the API are therefore idempotent, the principle explained in [3.1.3](#313-consistency): doing one twice leaves the records as doing it once, when nobody changed them in between. [RFC 9110↗](https://www.rfc-editor.org/rfc/rfc9110#name-idempotent-methods) defines `PUT` and `DELETE` as idempotent, but not `POST`.

When nobody changed or [locked](#447-locked-modalities-and-indexes) the record between the two (2) tries, finmathly refuses the repeat of a try that changed something, and the client learns from the refusal that the first try went through. The answer depends on the change:

1. a `PUT` that was saved raised the version of the record, and its repeat carries the same condition, so the repeat is refused with the status 412. The error names the user as the one who saved, so that the user recognizes the first try;
2. a `PUT` that changed nothing changes nothing again, and is answered with the status 200 as before;
3. a `PUT` that added an index value is refused with the status 412 too, because its repeat finds the value that the first try added;
4. a `POST` is refused because the code is already taken, with the status 409. This error too names who saved the record that has the code, and when;
5. a `DELETE` finds no record and is refused with the status 404, as explained in [3.8.8](#388-errors).

When someone changed the record in the meantime, the repeat meets the new state. If the code of the record of a `POST` was changed, or the record deleted, for example, the code is free again, and the repeat creates another record.

The discarded alternative was the `Idempotency-Key` header of an [IETF draft↗](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/). With it, the client sends a new key with each change, by which the service recognizes a repeat. finmathly does not need it, because the unique code of a record and the condition of a `PUT` already refuse a repeat.

#### 3.8.8 Errors

Every error of the operations of a service is a [Problem Details↗](https://www.rfc-editor.org/rfc/rfc9457) object, a JSON object in the format that RFC 9457 sets for the errors of an API, with the media type `application/problem+json`. A program that calls finmathly can therefore treat every error in the same way. Its `type` names the error, such as `/problems/calculation-date-not-before-maturity`, and decides which other fields come with it. These fields hold the values that the error speaks of, such as `maturityDate`. Only the errors with the status 405, 406 or 415 have no `type`, as explained in [3.8.2](#382-status-codes).

The frontend writes the message that the user reads from the `type` and these fields, in the language of the user and in three (3) parts, as explained in [5.3.6](#536-errors-defined-out-of-existence-early-failure-and-messages). The `title` and the `detail` of the object are in English and serve the logs and the bank systems, never the screen. The [contract](#383-the-contract-openapi-and-swagger) lists every `type` and its fields.

The errors of the services are the same in production, in staging and in the local environment. What changes is the piece in front of the services, which answers with errors of its own, such as those explained at the end of this section.

A call from an [origin](#356-cors-and-https) that the API does not allow is refused before the operations, and has another form: it gets the status 403 with a plain text.

The status of the response, explained in [3.8.2](#382-status-codes), tells which kind of error it is, and most of the statuses have their own `type` or their own group of them. Some of them name records of finmathly. A [security](#211-loan-and-security) is a tradable loan, and the securities of one (1) kind share their rules, kept in a [modality](#232-modalities). An [index](#224-index-and-index-values) is an indicator of the market, such as inflation, whose values are published over time.

The statuses and their types are:

1. 400 has `/problems/invalid-request`, for every malformed request;
2. 401 has `/problems/unauthenticated`, and 403 has `/problems/forbidden`;
3. 404 has `/problems/not-found`: no record has that id, no [index value](#224-index-and-index-values) has that [reference date](#224-index-and-index-values), no version has that number, or no resource has that path;
4. 409 has two (2). With `/problems/code-taken`, the code is already taken, and the body names the record that holds it, and who saved that record last and when. With `/problems/locked`, the modality or the index is [locked](#447-locked-modalities-and-indexes): other records already use it, so it can no longer change;
5. 412 has `/problems/version-conflict`, and 428 has `/problems/precondition-required`, both explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency);
6. 422 has a group of types, which name the rules of [4.6](#46-validations) that the contract does not carry and that get this status, as explained in [4.6.1](#461-where-a-rule-is-checked);
7. 500 has `/problems/internal-error`.

The difference between 400 and 422 follows whether the contract carries the rule. A 400 breaks the contract, a mistake that a correct client never makes, because the contract tells it every rule that a 400 checks. A 422 breaks a rule of [4.6](#46-validations) that the contract does not carry. An example is a payment dated after the end of the security, a rule that compares two (2) fields.

The causes of a 400 include:

1. a missing field;
2. a date in another format;
3. a decimal written as a JSON number;
4. a value that breaks a rule of [4.6](#46-validations) that the contract also carries, such as a code in lowercase.

The body of a 400 lists each wrong field and why. Any of the first three (3) causes stops the reading of the request, so the body then lists that field alone.

The `type` of a 422 names one (1) of two (2) things:

1. a rule of the [registry service](#322-write-side-the-registry-service), which records the data, such as `/problems/event-out-of-term` for that payment;
2. a reason for which the [calculation service](#323-read-side-the-calculation-service), which calculates the prices, rejects a calculation, such as `/problems/calculation-date-not-before-maturity` for a price asked for a date on which the security has already ended.

One (1) `type` can come from either service, `/problems/date-outside-holiday-calendar`, because both need the [holiday calendar](#222-day-count-conventions-and-holiday-calendar), a list of holidays that covers only certain years, to tell a [business day](#222-day-count-conventions-and-holiday-calendar). The date that they had to check is outside those years.

Each rule usually has a `type` of its own. The exception is the contradictions between the rules of one (1) modality. A modality may say, for example, that its securities earn only what an index gives, and also ask them for a [contractual rate](#223-contractual-rate-and-rate-factor). The two (2) cannot both hold. All such contradictions share one (1) `type`, `/problems/modality-rule-inconsistent`, and the body names the field in which the rules contradict each other.

A 5xx comes from one (1) of two (2) places:

1. a 500, `/problems/internal-error`, comes from the service, such as from a defect. It says nothing of the cause, which goes only to the logs, so that the response never shows the inside of the service;
2. a 502, 503 or 504 comes from what receives the calls in front of the service, when the service does not answer: the [load balancer](#346-load-balancing-and-ingress) in production, or [Traefik](#355-traefik-the-ingress-controller-of-k3s) in staging and in the local environment. Its body is not Problem Details, so a client reads only the status.

After a 5xx, a client may send a `GET` again, because it changes nothing. What happens to a change sent again is explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency).

### 3.9 Formats of values

A value is written in more than one way: ten per cent is `0.10` in a message and `10%` on a screen. A format is how a value is written, and each part of finmathly must expect the format that the others use. The formats are in two (2) groups:

1. those of the values that the parts of finmathly exchange, through the API and the messages of the [queue](#324-synchronization-snapshots-and-the-queue), as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages);
2. those in which the frontend shows the values and accepts them typed, as explained in [3.9.2](#392-values-in-the-frontend).

This section does not say which fields carry those values. The fields of the API are set in its [contract](#383-the-contract-openapi-and-swagger), and those of a [snapshot](#432-snapshots) in its [layout](#433-changes-to-the-layout-of-a-snapshot).

#### 3.9.1 Values in the API and in the messages

The programs that call the API, and the two (2) services between them, must read a number, a date or a time in the same way, or one would change the value that the other wrote. This section sets how each is written in the API. The same formats hold for the [snapshots](#432-snapshots), the copies of records that go from one service to the other.

Every rate, percentage and fraction is a decimal in the code, the databases, the messages and the API, as explained in [2](#2-business-domain-fixed-income-mathematics). For example, $10$ per cent is written as $0.10$. The only exception is what the user types and reads in the frontend, as explained in [3.9.2](#392-values-in-the-frontend).

Every JSON of finmathly, in the API and in the snapshots, carries every decimal as a JSON string, such as `"1004.567891"`. The string holds a plain decimal number: an optional minus, the digits of the integer part, with no zero at the left of another digit, and, when there are decimal places, a point followed by them. It has no thousands separator and no exponent. The [market rate](#244-unit-price-pu-and-market-rate) of a price query, which travels in the URL, follows the same format.

A decimal travels as a string, and not as a JSON number, for two (2) reasons:

1. JavaScript would read a JSON number as a binary floating-point number, which can lose digits;
2. the JSON standard gives a number no places of its own, so a reader that takes it as a binary floating-point number, such as JavaScript, drops the zeros at the end. `1004.570000` would arrive as `1004.57`, and those zeros count as places, as explained in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule).

Both reasons hold for the security snapshots too, because the API returns the snapshot of each version of a [security](#211-loan-and-security), which the frontend reads.

A decimal of the API has at most 1000 characters, and a longer one gets the status 400.

The API keeps each value of the input, which the user types, with the places it was sent with, after checking it against the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), when the [modality](#232-modalities) sets one. The values of an index are outside that limit. The [registry service](#322-write-side-the-registry-service) stores each value that way, and the [calculation service](#323-read-side-the-calculation-service) returns the market rate that way. The values that the calculation service calculates follow instead a [cut rule](#25-cut-rules), which says at which place a value is rounded or truncated. They usually come with that number of places, completed with zeros, or, when the rule leaves them uncut, with the places that the calculation gives.

A date follows [ISO 8601↗](https://www.iso.org/iso-8601-date-and-time-format.html) as `YYYY-MM-DD`, the `full-date` of [RFC 3339↗](https://www.rfc-editor.org/rfc/rfc3339), such as `"2026-10-21"`. A date with a time, such as the moment in which a record was created, explained in [4.2.5](#425-audit-attributes-and-times), follows the `date-time` of RFC 3339 in UTC, ending in `Z`, such as `"2026-10-21T14:30:15.123456Z"`.

A time has at most six (6) decimal places of a second, which are microseconds, because PostgreSQL keeps a time in microseconds, as explained in [4.2.5](#425-audit-attributes-and-times). The clock of each service ticks in microseconds too, so that every time of the API has the same precision.

#### 3.9.2 Values in the frontend

The frontend shows each value in the format that its user reads, and converts what the user types into the format of the API. This section sets its languages first, then how it shows a date, a number and a time, and last how it changes a value between the screen and the API.

The frontend has two (2) languages, identified by [BCP 47↗](https://www.rfc-editor.org/info/bcp47) tags: Portuguese (`pt-BR`) and English (`en-US`). In each language, it uses the term of each concept in that language in the [glossary](#28-glossary), and it shows each value in the format of that language: `pt-BR` shows `1004,567891` and `21/10/2026`, and `en-US` shows `1004.567891` and `10/21/2026`.

A month, such as that of an [inflation value](#224-index-and-index-values), shows in one (1) of two (2) forms, by where it appears:

1. by its name, such as on the price calculation screen, as `outubro de 2026` in `pt-BR` and `October 2026` in `en-US`;
2. by its number, such as in the table of the values of an index, as `10/2026` in both languages.

Numbers have no thousands separator in either language, because the thousands separator of one (1) language is the decimal separator of the other: `1,040` is one thousand and forty in `en-US`, but reads as one point zero four in `pt-BR`. The only mark in a number is therefore its decimal separator. The frontend refuses a number typed with the mark of the other language, so that a user never sends one thousand and forty when meaning one point zero four.

The frontend shows a date with a time in the time zone of the browser, such as `America/Sao_Paulo`, which the language tag does not determine. It shows the time in hours and minutes, on the 24-hour clock in `pt-BR` and on the 12-hour clock with AM or PM in `en-US`, followed by the offset of the time zone from UTC.

For example, the time `"2026-10-21T14:30:15.123456Z"` shows as 11:30 (GMT-3) to a user in São Paulo and as 10:30 (GMT-4) to a user in Manaus, both in `pt-BR`. The two (2) users see different clock times for the same moment, and the offset tells each one how the clock time relates to UTC.

Rates, percentages and [amortization fractions](#214-amortizations), which are decimals in the API, appear in the frontend as percentages, the format that the market reads. Below the field in which the user types one, the frontend also shows the decimal that the API will receive, as in `Decimal = 0.105`.

The user types a date in the order of the language, as in `21/10/2026` in `pt-BR`, and a month as `10/2026`. The frontend sends the date as `2026-10-21`, and the month as its first day, `2026-10-01`.

The frontend changes the form of a value and never the value. It keeps every decimal place that the user types, zeros at the end included. The [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) counts those zeros too. When the [modality](#232-modalities) sets that limit, the frontend checks it before sending, so that the user learns at once of a number with too many places. To a number typed, it does only five (5) things:

1. it removes the spaces before and after the number;
2. it writes the minus sign `−` as the hyphen `-`, the only sign that the API takes before a negative number;
3. it writes the decimal separator as a point;
4. it moves the point two (2) places to the left in a rate, a percentage or a fraction, so that `10,50` typed in `pt-BR` goes as `"0.1050"`, with two (2) places more than typed;
5. it drops each zero at the left of another digit of the integer part, which carries no value and which the API refuses, so that `007,50` typed in `pt-BR` goes as `"7.50"`.

In the other direction, the frontend shows each decimal that the API returns with every digit it comes with. It only writes the decimal separator of the language. In a rate, a percentage or a fraction, it also moves the point two (2) places to the right. Outside a field to type in, it adds `%`, and a rate then takes the words "per year" in short, `p.a.` in `en-US` and `a.a.` in `pt-BR`. So a [market rate](#244-unit-price-pu-and-market-rate) of `"0.105"` shows as `10.5% p.a.` in `en-US`, with two (2) places less than its decimal form.

The frontend calculates nothing. Every price, and every value on the way to it, totals included, comes ready from the API. A calculated value has more places than a price needs, so the service usually cuts it, that is, rounds or truncates it at a set place, by one (1) of two (2) [cut rules](#25-cut-rules):

1. the [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) cuts a value from which a price is calculated, such as each future payment of a [security](#211-loan-and-security), a tradable loan, and what that payment is worth on the date of the price;
2. the [output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) cuts the price itself, such as the [unit price](#244-unit-price-pu-and-market-rate) (PU), which the screen shows as the total of what those payments are worth on that date.

### 3.10 Authentication and authorization

In production and in staging, the API of finmathly is on the Internet, so anyone can call it. Each service must therefore find out, for every call, who makes it and what that caller may do. Every call to an operation of the API passes two (2) checks, in this order:

1. authentication establishes which user or bank system the call represents;
2. authorization decides whether that user or bank system may perform the operation that the call requests.

Authentication starts from credentials, what a user or a bank system presents to prove who it is, such as a password. finmathly does not check credentials itself. It delegates that check to an identity provider, a separate system that checks credentials and issues tokens. The provider keeps an account for each user and a registration for each application allowed to call the API.

A token is a string that the provider issues after it checks the credentials. The application that calls the API, called the client, as explained in [3.10.1](#3101-clients-and-credentials), then presents an [access token](#3103-access-token-jwt-refresh-token-and-id-token) instead of the credentials, and the services check that token, as explained in [3.10.7](#3107-check-of-the-access-token).

The identity provider of finmathly is [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms). Production and staging use one (1) Keycloak, which a third party hosts, and the [local environment](#36-local-environment) has its own. This section holds for the three (3) environments, and [3.10.10](#31010-keycloak-the-identity-provider-and-its-realms) says what changes in each.

The sections below follow the token from the credentials to the API, and then the life of a user who stays signed in. They end with two (2) attacks and with the organization of Keycloak:

1. [who calls the API](#3101-clients-and-credentials), and with which credentials;
2. the [two (2) standards](#3102-oauth-20-and-openid-connect) by which a caller obtains tokens, and the [three (3) tokens](#3103-access-token-jwt-refresh-token-and-id-token) that they define;
3. what a caller may do, which its [scopes and its role](#3104-scopes-and-roles) decide;
4. how a [user](#3105-authorization-code-flow-and-pkce) and how a [bank system](#3106-client-credentials-flow) obtain a token, step by step;
5. how a service [checks the token](#3107-check-of-the-access-token) of each call;
6. how a user [stays signed in and signs out](#3108-token-renewal-session-and-sign-out), through the session, the record that the provider keeps of a browser that signed in;
7. [two (2) attacks](#3109-csrf-xss-and-the-bff) on applications that run in a browser;
8. how [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms) is organized in realms, its spaces apart from each other.

#### 3.10.1 Clients and credentials

Before a program calls the API, it must prove who it is or for whom it acts. The proof starts from credentials, such as a password, which the program or its user presents to the [identity provider](#310-authentication-and-authorization), and never to the API. This section explains which programs call finmathly, called its clients, and which credentials serve each one.

finmathly supports two (2) kinds of access:

1. in user access, a person uses finmathly through the browser, and the frontend calls the API on behalf of that person;
2. in machine access, also called machine-to-machine access, a bank system calls the API directly, with no person involved.

The credentials go to the identity provider. It checks them and returns [tokens](#3103-access-token-jwt-refresh-token-and-id-token).

The provider supports OAuth 2.0, an open standard that defines how an application obtains tokens to call an API, as explained in [3.10.2](#3102-oauth-20-and-openid-connect). OAuth 2.0 calls that application a client. In finmathly, the frontend is the client in user access, and the bank system is the client in machine access. The frontend acts on behalf of a user, while the bank system acts on its own behalf.

Each client has a registration with the provider, as explained in [3.10](#310-authentication-and-authorization). That registration gives the client a client ID, which identifies the application, and not a user. The frontend of each environment has one (1) client ID, the same for every user who signs in through it. What differs from one (1) user to another are the tokens that the provider issues to each.

The client ID is not a secret: it travels in the address that opens the sign-in page, as explained in [3.10.5](#3105-authorization-code-flow-and-pkce), and anyone who reads the code of the frontend can see it. It therefore identifies the client but does not authenticate it, as set in [RFC 6749↗](https://www.rfc-editor.org/rfc/rfc6749#section-2.2).

In finmathly, what authenticates a client is a client secret, which serves as its password. Only a client that can keep a secret has one, and whether it can depends on where the application runs. OAuth 2.0 therefore distinguishes two (2) kinds of client:

1. a confidential client runs on a server, so it can keep a secret, and it has a client secret besides its client ID. The bank system is a confidential client;
2. a public client runs where anyone can read its code, such as a browser, so it cannot keep a secret and has none. The frontend is a public client.

Each kind of access therefore has its own credentials. In user access, the user has user credentials: a username and a password. The frontend identifies itself only by its client ID, so the provider authenticates the user, not the frontend. In machine access, the bank system has machine credentials: its client ID and its client secret, which are the credentials of the client itself.

In both kinds of access, the credentials go only to the provider, which returns tokens in exchange. Neither the frontend nor the two (2) services ever receive the password of a user or a client secret.

#### 3.10.2 OAuth 2.0 and OpenID Connect

The [identity provider](#310-authentication-and-authorization) is the system that checks who calls finmathly. The programs that call the API, such as the frontend, must speak with it to obtain their proof. They do it by two (2) open standards, so each of them can use a library that already implements these standards:

1. through OAuth 2.0, a [client](#3101-clients-and-credentials) obtains the token that it presents to the API;
2. through OpenID Connect, a client learns who signed in.

This section explains them in this order. The three (3) types of tokens that they bring are explained in [3.10.3](#3103-access-token-jwt-refresh-token-and-id-token).

[OAuth 2.0↗](https://oauth.net/2/) defines how a client obtains an [access token](#3103-access-token-jwt-refresh-token-and-id-token) to call an API, on behalf of a user or on its own behalf. An access token represents the access granted to that client, and the client presents it to the API in every call.

OAuth 2.0 has more than one (1) way of obtaining a token. It calls each way a grant, and the steps of a grant are known as its flow. Which flow a client uses depends on whose behalf it acts on, so finmathly uses one (1) flow for each kind of access of [3.10.1](#3101-clients-and-credentials):

1. the authorization code flow is for user access, in which the frontend acts for a person, as explained in [3.10.5](#3105-authorization-code-flow-and-pkce);
2. the client credentials flow is for machine access, in which the program of a bank acts for itself, as explained in [3.10.6](#3106-client-credentials-flow).

A flow is not a kind of access. The kind of access says who calls the API, a person through the frontend or a bank system, while the flow says how the client obtains the token. A flow is not a kind of client either. A client is confidential when it can keep a secret and public when it cannot, as explained in [3.10.1](#3101-clients-and-credentials), and that depends on where the application runs, and not on the flow that it uses.

[OpenID Connect↗](https://openid.net/developers/how-connect-works/) is a layer on top of OAuth 2.0. OAuth 2.0 gives the client an access token, which is meant for the API, but does not define how the client learns who signed in. OpenID Connect adds the ID token, which is meant for the client and tells it who signed in. Of the two (2) flows, only the authorization code flow uses OpenID Connect, because the client credentials flow involves no person, as explained in [3.10.1](#3101-clients-and-credentials).

#### 3.10.3 Access token (JWT), refresh token and ID token

The [identity provider](#310-authentication-and-authorization) gives tokens to whoever proves who they are. A token is a string that stands for that proof. The caller then shows a token to the API in the place of its password, so the password never leaves the caller and the provider. This section explains what each type of token is for, then what the access token is made of, and last why it is valid for so short a time.

A caller obtains its tokens by one (1) of the two (2) [flows](#3102-oauth-20-and-openid-connect) of OAuth 2.0, the standard that defines them. In the authorization code flow, a user signs in through the frontend. In the client credentials flow, the program of a bank presents its own name and password.

finmathly uses three (3) types of token, which differ in who reads each one:

1. the access token, which the client sends to the API in every call. It says who calls and carries what that caller may do, its [scopes](#3104-scopes-and-roles). It is valid for a few minutes, and both the frontend and the bank systems use it;
2. the refresh token, which the frontend sends only to the provider, to obtain a new access token before the current one expires. It is valid for longer than the access token, for a time that the settings of the provider set, and exists only in the authorization code flow. A bank system needs none, because it can present its name and password again;
3. the ID token, which comes from OpenID Connect, the [standard](#3102-oauth-20-and-openid-connect) for signing users in, and tells the frontend who signed in, so that the page can, for example, show the name of the user. It exists only in the authorization code flow and is never sent to the API.

The access token is a [JSON Web Token (JWT)↗](https://jwt.io/introduction), a string that holds data about the user or the bank system, and a signature. Each field of that data is called a claim. The provider signs the token with its private key, and publishes the matching public key, with which the signature is checked. Anyone can read the data, but only the provider can produce the signature.

A service therefore checks an access token by itself, with the public key, and does not ask the provider about it. It does not learn that the provider cancelled a token, and keeps accepting that token until it expires, as explained in [3.10.7](#3107-check-of-the-access-token). The access token is short-lived for this reason: a stolen or cancelled one stops working within minutes. The refresh token exists so that the short life of the access token does not send the user back to the sign-in page every few minutes.

#### 3.10.4 Scopes and roles

Not everyone who signs in to finmathly may do everything: a user who only calculates prices should not be able to change the data from which they are calculated. Two (2) concepts decide what each one may do:

1. the scope, a permission that a token carries, is what the services check;
2. the role, a label that an account holds, decides the scopes of its tokens.

This section explains them in this order, and then what they give to a bank system.

A [scope↗](https://oauth.net/2/scope/) is a permission carried by an [access token](#3103-access-token-jwt-refresh-token-and-id-token). The name comes from OAuth 2.0, the [standard](#3102-oauth-20-and-openid-connect) by which a program obtains that token. finmathly has three (3), each named after the service it opens and what it allows there:

1. `registry:read` allows its holder to read the data of the [registry service](#322-write-side-the-registry-service): the [securities](#211-loan-and-security) and the rules and market values from which their prices are calculated. Every `GET` that reads this data needs it;
2. `registry:write` allows its holder to create and change this data, and to delete a part of it. Every `POST`, `PUT` and `DELETE` of that service needs it;
3. `calculation:read` allows its holder to use the [calculation service](#323-read-side-the-calculation-service): to calculate prices and to list the securities that it has received. Both operations need it.

Each scope is granted on its own, so that a user or a bank system does not receive every permission at once.

A role is a label that [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms) gives to an account, and it says what kind of user the account belongs to. Keycloak holds, for each scope, the list of the roles that may receive it, and grants a scope [only to a user with one (1) of those roles↗](https://www.keycloak.org/docs/latest/server_admin/#client-scopes-permissions). With the lists of finmathly, each role receives these scopes:

1. `calculator`, for a user who only calculates prices, receives `calculation:read`;
2. `reader`, for a user who calculates prices and reads the data of the registry service, receives `calculation:read` and `registry:read`;
3. `registrar`, for a user who calculates prices, and reads and changes the data of the registry service, receives the three (3).

Each role allows all that the one before it allows, and something more, but no role inherits from another. The role `reader` receives `calculation:read` because the list of that scope names `reader`, as it names `calculator` and `registrar`.

The two (2) concepts are easy to confuse, because one leads to the other, but they live in different places. A role is given to an account and stays in Keycloak. A scope is carried by a token and reaches the services, which read the scopes and never learn the role.

A user with the role `reader` shows how they work together. When that user signs in, the frontend asks for the three (3) scopes, as it does for every user, because it does not know the role yet. Keycloak looks up the role of the account, leaves out `registry:write`, which its list does not give to `reader`, and issues a token with the other two. If a call with that token then tried to change a security, the registry service does not find `registry:write` in the token and refuses the call.

Only `registrar` receives `registry:write`, and always together with `registry:read`, because a change starts from what was read: the user changes a record from the screen that shows it. No role gives `registry:write` alone. If the lists of Keycloak were changed so that an account had it alone, the frontend would treat that account as one without access to the registry service.

A bank system has no user to hold a role. Keycloak keeps for it a [service account↗](https://www.keycloak.org/docs/latest/server_admin/#_service_accounts), an account that stands for a program that signs in by itself, as explained in [3.10.6](#3106-client-credentials-flow), and the role is given to that account. The role of a bank system is `calculator`, because a bank system only calculates prices. The test client of the [local environment](#36-local-environment), which stands for a bank system there, is the exception: it has the role `registrar`, so that the developer can try any call, as explained in [3.6.2](#362-what-differs-from-staging).

#### 3.10.5 Authorization code flow and PKCE

The [authorization code flow↗](https://oauth.net/2/grant-types/authorization-code/) is the way in which a person signs in to finmathly. The frontend needs [tokens](#3103-access-token-jwt-refresh-token-and-id-token), one (1) of which it presents to the API as proof of who the user is, and must obtain them without ever seeing the password. The user therefore types it on a page of the [identity provider](#310-authentication-and-authorization).

The flow belongs to OAuth 2.0, the [standard](#3102-oauth-20-and-openid-connect) by which an application, called a client, obtains tokens. In finmathly, the client is the frontend. The flow takes four (4) steps:

1. the frontend sends the browser to the sign-in page of the provider, which has its own address and is not a page of the frontend. The address that opens that page carries the [client ID](#3101-clients-and-credentials). It also carries the permissions that the frontend asks for, the [scopes](#3104-scopes-and-roles);
2. the user types the user credentials on that page, and the provider checks them;
3. the provider sends the browser back to the frontend, with an authorization code in the address. The authorization code gives the flow its name, is short-lived and works only once;
4. the frontend exchanges the authorization code for the three (3) tokens listed in [3.10.3](#3103-access-token-jwt-refresh-token-and-id-token), in a direct call to the provider.

The tokens do not travel in the address of step 3, because the browser keeps addresses in its history. Once it has the tokens, the frontend removes the authorization code from the address with [`history.replaceState`↗](https://developer.mozilla.org/en-US/docs/Web/API/History/replaceState), so that the authorization code does not stay in the history either.

Someone may still intercept the authorization code in step 3. Before it returns the tokens in step 4, the provider must therefore be sure that the authorization code comes from the frontend that started the sign-in. [PKCE (Proof Key for Code Exchange)↗](https://www.rfc-editor.org/rfc/rfc7636) gives that proof, and works in three (3) parts:

1. at each sign-in, the frontend draws a code verifier, `code_verifier`, a random string of 43 to 128 characters, which it keeps in the tab until step 4, as explained below, and shows to no one before then;
2. in step 1, it sends the code challenge, `code_challenge`: the SHA-256 hash of the code verifier, a fingerprint calculated from its text, written in [Base64url↗](https://www.rfc-editor.org/rfc/rfc4648#section-5), with the parameter `code_challenge_method=S256`, which names that calculation;
3. in step 4, it sends the code verifier itself. The provider calculates the hash of that code verifier again, compares it with the code challenge of step 1, and returns the tokens only when the two match.

Whoever intercepts the authorization code in step 3 lacks the code verifier, and cannot work it out from the code challenge, because a hash cannot be reversed. That is also why step 1 carries the hash and not the code verifier. The address of step 1 passes through the browser and can be read on its way, such as in the history of the browser, and the code verifier must stay unknown until step 4.

Whether PKCE is needed depends on whether the program can keep a secret. By that, there are two (2) kinds of [client](#3101-clients-and-credentials). A confidential client runs on a server and can keep a secret, its password. A public client runs where anyone can read its code, as the frontend does in the browser, and cannot. PKCE belongs to the authorization code flow, and not to a kind of client: [RFC 9700↗](https://www.rfc-editor.org/rfc/rfc9700#section-2.1.1) makes it mandatory for a public client and recommends it for a confidential one.

PKCE does not replace the secret of a client, because the two prove different things. The secret shows which application asks for the tokens, and PKCE shows that whoever exchanges the authorization code is whoever started that sign-in. The frontend presents only PKCE, because it has no secret. A confidential client that uses this flow presents its client secret in step 4 and, as recommended, PKCE as well. An example is the [BFF](#3109-csrf-xss-and-the-bff), which finmathly does not have.

The rest of this section says how the frontend takes the four (4) steps: where the sign-in page opens, what is kept meanwhile, and what the frontend asks for.

The sign-in page opens in the tab of finmathly: in step 1, the page itself goes to the provider, and in step 3 it comes back. The frontend does not open a pop-up window, because browsers block one that a click did not open. The frontend also starts this flow with no click, when it opens, as explained in [3.10.8](#3108-token-renewal-session-and-sign-out).

Since the page leaves, its memory is lost in step 1, and the frontend needs some values back in step 4, such as the code verifier and the address that the user opened. It keeps them in the [`sessionStorage`↗](https://developer.mozilla.org/en-US/docs/Web/API/Window/sessionStorage) of the tab, which survives the trip to the provider and back but belongs to that tab alone, so that no other tab reads it. The frontend removes them from the `sessionStorage` as soon as it reads the answer of step 3, and keeps them only in the memory of the page for the exchange of step 4.

What the frontend asks for, in step 1, are the three (3) scopes of [3.10.4](#3104-scopes-and-roles) and two (2) more, `openid` and `profile`. These two belong to OpenID Connect, the [standard](#3102-oauth-20-and-openid-connect) that tells an application who signed in. The first brings the [ID token](#3103-access-token-jwt-refresh-token-and-id-token), which says who the user is, and the second adds the name of the user.

Of the three (3) scopes of finmathly, the provider grants only those that the [role](#3104-scopes-and-roles) of the user, a label that it gives to the account, allows.

The frontend reads the scopes granted in the answer of step 4, so that it shows only what the user can do. That answer lists them whenever they differ from the ones asked for, as set in [RFC 6749↗](https://www.rfc-editor.org/rfc/rfc6749#section-5.1), so an answer without the list grants all that the frontend asked for.

In step 1, the frontend also tells the provider the language that the user chose in finmathly, with the [`ui_locales`↗](https://openid.net/specs/openid-connect-core-1_0.html#AuthRequest) parameter of OpenID Connect, so that the sign-in page opens in that language, as far as the provider offers it.

#### 3.10.6 Client credentials flow

The [client credentials flow↗](https://oauth.net/2/grant-types/client-credentials/) is the way in which the program of a bank, called a bank system, gets access to the API, with no person to sign in. The program needs an [access token](#3103-access-token-jwt-refresh-token-and-id-token) and obtains it from the [identity provider](#310-authentication-and-authorization).

The flow belongs to OAuth 2.0, the [standard](#3102-oauth-20-and-openid-connect) by which an application, called a client, obtains tokens. Here the client acts on its own behalf. It presents its own credentials, its [client ID and its client secret](#3101-clients-and-credentials), which are its name and its password, and they give the flow its name.

It takes one (1) step: the bank system presents these credentials to the provider, in a direct call that names the [scopes](#3104-scopes-and-roles) that it needs, and receives an access token. The [authorization code flow](#3105-authorization-code-flow-and-pkce), by which a person signs in, takes four (4) steps instead. The client credentials flow has none of them, because there is no person, no browser and no sign-in page. It also needs no [PKCE](#3105-authorization-code-flow-and-pkce). The bank system receives no refresh token and no ID token, as explained in [3.10.3](#3103-access-token-jwt-refresh-token-and-id-token).

A client that can keep a secret, because it runs on a server, is called confidential. One that cannot, because it runs where anyone can read its code, is called public, as explained in [3.10.1](#3101-clients-and-credentials). Only a confidential client may use this flow, as set in [RFC 6749↗](https://www.rfc-editor.org/rfc/rfc6749#section-4.4), because its secret is all that proves who it is.

A confidential client that acts on behalf of a user does not use it either: the token would represent the client itself, and not the user, so the API could not tell which user made the call. Such a client uses the authorization code flow, as a [BFF](#3109-csrf-xss-and-the-bff) would, a server between a frontend and an API, which finmathly does not have.

Two (2) questions therefore place every client: (i) on whose behalf it acts, which decides the flow; and (ii) whether it can keep a secret, which decides the kind of client. Together, they decide what the client presents to the provider. The table crosses them:

| Flow | Public client | Confidential client |
| --- | --- | --- |
| Authorization code flow, on behalf of a user | the frontend of finmathly: client ID and PKCE | a [BFF](#3109-csrf-xss-and-the-bff): client ID, client secret and, as recommended, PKCE (finmathly has none) |
| Client credentials flow, on its own behalf | not allowed | the bank system: client ID and client secret |

#### 3.10.7 Check of the access token

To find out who makes a call and what that caller may do, a service has only the [access token](#3103-access-token-jwt-refresh-token-and-id-token) that comes with the call: a signed text that says who the caller is and which scopes it has. This section explains how the token arrives, how a service authenticates the call and how it authorizes the call. It ends with two (2) particular cases: the calls that need no token, and the name that the [registry service](#322-write-side-the-registry-service) records.

A token reaches the caller in one (1) of two (2) ways, as explained in [3.10.2](#3102-oauth-20-and-openid-connect): a person signs in through the frontend, or the program of a bank presents its own credentials. In both, an [identity provider](#310-authentication-and-authorization) issues the token. In both, too, the caller sends the access token in the `Authorization` header of every call, as the word `Bearer` followed by the token, so the services check a person and a program in the same way.

For authentication, each service checks six (6) things in the token:

1. the signature. The provider signs each token with a private key, which only it has, and the service checks the signature with the matching [public key](#3103-access-token-jwt-refresh-token-and-id-token), and only with the algorithm that the service expects. It shows that the provider issued the token and that nobody changed it;
2. the expiry, the time until which the token is valid, and the not-before time, the time from which it is valid, when the token has one. In both, the service allows for a difference of up to sixty (60) seconds between clocks;
3. the token issuer, the address that names who issued the token. Each environment, such as production, has a setting with the address that it accepts;
4. the audience, the API for which the token was issued. It must be the API of the environment that receives the call, so a token of staging does not open production;
5. the type that the token declares, when it declares one, which must be `JWT`, the [format](#3103-access-token-jwt-refresh-token-and-id-token) of the token;
6. that the token is not bound to a client certificate, a digital document with which a program identifies itself when it connects. A bound token is valid only in a call that presents that certificate. finmathly uses none, so a call never presents one.

A call without a valid token receives the status 401, as explained in [3.8.2](#382-status-codes).

The service does not call the provider for each check. The token holds the data that the check needs, and the service keeps the public key of the provider in a cache, fetching it again from time to time and when a token names a key it does not know. The services therefore keep no session, that is, no record of who has signed in, so any [pod](#343-kubernetes-cluster-nodes-pods-deployments-and-services) can answer any call.

This has a cost. A service does not learn that the provider cancelled a token, and keeps accepting it until it expires. That is why an access token is valid for only a few minutes.

Authorization depends on the [scopes](#3104-scopes-and-roles) of the token, the permissions that it carries. The service reads them in the `scope` [claim](#3103-access-token-jwt-refresh-token-and-id-token), the field of the token that [RFC 9068↗](https://www.rfc-editor.org/rfc/rfc9068#section-2.2.3) sets for them, and compares them with the scope that the operation needs. A call without that scope receives the status 403, as explained in [3.8.2](#382-status-codes). The services make this check on every call to an operation of the API, even though the frontend hides what the user cannot do, because a call can also come from another program, without passing through the frontend.

A [preflight request](#356-cors-and-https), which the browser sends before a call of the frontend, carries no token, and the service answers it before this check. One (1) path of each service also asks for no token: its [health check](#345-health-checks-and-probes), `/actuator/health`, with which other programs ask whether the service can answer. There are three (3) reasons:

1. it is not an operation of the API;
2. it answers only whether the service is up;
3. what calls it has no token to present. It is called by [Kubernetes](#343-kubernetes-cluster-nodes-pods-deployments-and-services). In production, the [load balancer](#346-load-balancing-and-ingress), which spreads the calls, calls it too.

The registry service reads one (1) more value from the token: the name of the user, which it records in the audit attributes of every row that the call creates or changes, as explained in [4.2.5](#425-audit-attributes-and-times). No standard requires an access token to carry that name, and providers differ in the claim that holds it, so the claim is a [setting](#364-settings-environment-variables-configmaps-and-secrets) of each environment. By default it is [`preferred_username`↗](https://openid.net/specs/openid-connect-core-1_0.html#StandardClaims), the claim that OpenID Connect, the [standard](#3102-oauth-20-and-openid-connect) for signing users in, sets for the name by which the user is known. A token without the configured claim records its [`sub`↗](https://www.rfc-editor.org/rfc/rfc9068#section-2.2) claim instead, the identifier of the user.

#### 3.10.8 Token renewal, session and sign-out

A user who signs in to finmathly obtains an [access token](#3103-access-token-jwt-refresh-token-and-id-token). It is valid for only a few minutes, and a user may work for longer than that. The frontend must therefore obtain new ones from the [identity provider](#310-authentication-and-authorization), which is [Keycloak](#31010-keycloak-the-identity-provider-and-its-realms), without asking for the password of the user every time. This section explains how the frontend renews the tokens, how it obtains new ones after it loses them, and how a user signs out.

The frontend keeps the tokens only in the memory of the page. Besides the access token, it holds the [refresh token](#3103-access-token-jwt-refresh-token-and-id-token), which serves only to obtain new tokens. One (1) minute before the access token expires, the frontend sends the refresh token to the provider and receives a new access token and a new refresh token. The user notices nothing. The frontend does this again for each new access token, while the refresh token is valid.

The settings of the provider say that [a refresh token works once↗](https://www.keycloak.org/docs/latest/server_admin/#_timeouts). At each renewal, the provider cancels the refresh token that it receives and issues another, so the frontend runs one (1) renewal at a time.

When a refresh token that was already used arrives again, a second use may come from someone who stole it. The provider then refuses it and cancels every token that it issued to that frontend since the user signed in. The session, the record that the provider keeps of the browser where the user signed in, stays, so the user can obtain new tokens as explained below.

When the API refuses an access token with the status 401, the frontend also renews the token and repeats the call once.

Apart from the sign-out, explained below, the frontend loses the tokens in three (3) cases:

1. the user closes, reloads or leaves the page, which erases the memory of the page. When the page opens again, the frontend starts again the [authorization code flow](#3105-authorization-code-flow-and-pkce), as explained below;
2. the refresh token expires or is cancelled;
3. the API refuses the access token again right after a renewal.

In cases 2 and 3, the screen stays open, and the call that failed tells the user that the session ended, which here means that the frontend has no valid token left. The user starts the authorization code flow again, from step 1 of [3.10.5](#3105-authorization-code-flow-and-pkce), with the button that signs in. The browser keeps nothing that the user typed, so the changes not yet saved on that screen are lost when the browser goes to the provider.

Starting that flow again does not always make the user type the user credentials again, because of the session with the provider. The provider opens it on the first sign-in, and keeps it for a limited time, set in the settings of the provider.

The browser keeps a cookie that identifies that session. The cookie belongs to the address of the provider, so the browser sends it back on every visit to the sign-in page, and neither the frontend nor the API ever receives it.

When the authorization code flow starts again, the session decides whether the user types the user credentials:

1. while the session is valid, the provider skips step 2 of [3.10.5](#3105-authorization-code-flow-and-pkce). It does not show the form, and sends the browser back at once with a new authorization code, which the frontend exchanges for new tokens. The browser goes to the sign-in page and comes back, and the user types nothing;
2. when the session has expired, or the user never signed in, the provider shows the form, and the user types the user credentials.

The frontend can also ask whether there is a valid session without showing the form to someone who has none. For that, it starts the authorization code flow with the parameter `prompt=none` of OpenID Connect, one of the two (2) [standards](#3102-oauth-20-and-openid-connect) by which the frontend speaks with the provider. It asks the provider never to show its form. While the session is valid, the provider sends the browser back with an authorization code, as above. When there is no valid session, it sends the browser back at once with the error `login_required` instead of an authorization code.

When the frontend opens with no tokens, the address that the user opened decides how it starts the flow:

1. the root address is the landing page of the frontend, so the frontend starts the flow with `prompt=none`. A user who is still signed in goes straight to finmathly, and any other user sees the landing page, from which the user starts the sign-in. The exception is when the provider sends the browser back to this address after a sign-out: the frontend then does not check the session;
2. the address of any other screen, such as a link to a [security](#211-loan-and-security) that someone shared, starts the flow without `prompt=none`, because the user who opens that address wants that screen and not the landing page. The provider shows its form only when there is no valid session, and after step 4 of [3.10.5](#3105-authorization-code-flow-and-pkce) the frontend opens the address that the user opened;
3. an address that names no screen of the frontend checks the session with `prompt=none`, as the root address does. The frontend then shows that the page does not exist, whether or not the user is signed in.

Signing out ends the session with the provider too, and not only the tokens in the frontend. Otherwise, the next person to open finmathly in the same browser would enter without typing any credentials, because the session would still be valid. When the user signs out, the frontend does three (3) things:

1. it tells every other tab of finmathly in the same browser to erase its tokens, through a [`BroadcastChannel`↗](https://developer.mozilla.org/en-US/docs/Web/API/BroadcastChannel);
2. it asks the provider to cancel the access token and the refresh token, through the [revocation endpoint↗](https://www.rfc-editor.org/rfc/rfc7009) of [OAuth 2.0](#3102-oauth-20-and-openid-connect);
3. it erases its own tokens and sends the browser to the provider to end the session, as set in the standard for a sign-out that starts in the application, [RP-initiated logout↗](https://openid.net/specs/openid-connect-rpinitiated-1_0.html), in which RP, relying party, is the application. It sends along the [ID token](#3103-access-token-jwt-refresh-token-and-id-token), which says who signed in and so shows the provider which session to end, and the address of finmathly to which the provider sends the browser back.

The two (2) cancelled tokens do not stop working at the same time. The provider refuses the refresh token from then on, so nobody obtains new tokens with it. The services do not ask the provider about an access token, so they would still accept the cancelled one until it expires, a few minutes later, as explained in [3.10.7](#3107-check-of-the-access-token).

After a sign-out, nothing else has to be ended. The session with the provider is the only one in the authentication of finmathly, because the services keep none, as explained in [3.10.7](#3107-check-of-the-access-token).

All of this applies only to a person who signs in. The program of a bank has no refresh token and no session. When its access token expires, it presents its credentials again, as explained in [3.10.6](#3106-client-credentials-flow), and receives a new one.

#### 3.10.9 CSRF, XSS and the BFF

The frontend of finmathly runs in a browser, beside pages that finmathly does not control, and holds an [access token](#3103-access-token-jwt-refresh-token-and-id-token). An attacker may try to use the access of the user in two (2) ways. In cross-site request forgery (CSRF), another site makes the browser call the API. In cross-site scripting (XSS), a script of the attacker runs inside the page. This section explains how finmathly answers each one, and then a server that some systems add against the second, the BFF.

In [cross-site request forgery (CSRF)↗](https://developer.mozilla.org/en-US/docs/Web/Security/Attacks/CSRF), a page of another site makes the browser of a signed-in user call the API. The [same-origin policy](#356-cors-and-https) of the browser keeps that page from reading the response, but it may let the call itself go, and the call is all that this attack needs. The attacker never sees the credentials of the user, so the attack works only when the browser attaches a credential to the call by itself.

A browser attaches three (3) kinds of credentials by itself:

1. cookies, the most common;
2. [HTTP authentication↗](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Authentication), a username and a password that the user typed in a window of the browser itself, and that the browser repeats on every call to the same site;
3. a [client certificate↗](https://en.wikipedia.org/wiki/Client_certificate) installed in the browser.

The API of finmathly accepts none of these credentials. It accepts only the access token, which the browser never attaches by itself: only the frontend puts it in the call, as explained in [3.10.7](#3107-check-of-the-access-token). A call that another site makes through the browser therefore carries no token, and the API refuses it.

The browser does keep a cookie for the session. It belongs to the [identity provider](#310-authentication-and-authorization), which knows by it that the user has already signed in, as explained in [3.10.8](#3108-token-renewal-session-and-sign-out). The cookie does not change what is said above, because the browser sends it only to the provider, never to the API.

In [cross-site scripting (XSS)↗](https://developer.mozilla.org/en-US/docs/Web/Security/Attacks/XSS), an attacker exploits a flaw in a page to run a script inside it. An example is a text typed by the attacker that contains a script. When another user opens the page that shows that text, the browser of that user runs the script.

The frontend prevents it: it shows every text through React, which treats it as text and never as code, so such a script does not run. It also avoids the two (2) main cases in which React does not give this protection:

1. it never uses `dangerouslySetInnerHTML`, the property by which React puts a text in the page as HTML, scripts included;
2. it never builds the address of a link, `href`, that starts with a text received from outside, because an address that starts with `javascript:` runs what follows it when the user clicks.

If a flaw still let a script run, that script would act as the frontend, so it could read the tokens that the frontend keeps in the memory of the page, as explained in [3.10.8](#3108-token-renewal-session-and-sign-out). Two (2) facts can limit the damage of a stolen token:

1. a stolen access token expires in a few minutes;
2. a [refresh token](#3103-access-token-jwt-refresh-token-and-id-token), with which the frontend obtains new access tokens, works only once. If the frontend and the attacker both use a stolen one, the provider sees it a second time and cancels the tokens of that frontend, as explained in [3.10.8](#3108-token-renewal-session-and-sign-out). An access token already issued still works until it expires, and an attacker who keeps the frontend from using its token again escapes this protection.

Neither fact stops a script from starting a new [authorization code flow](#3105-authorization-code-flow-and-pkce). While the session with the provider is valid, the script obtains new tokens of its own. Stopping a script from obtaining tokens would take a server between the frontend and the API.

That server is called a [backend for frontend (BFF)↗](https://www.rfc-editor.org/rfc/rfc10017.html#section-6.1). It signs the user in with the same flow, but it runs on a server, so it can also keep a [client secret](#3101-clients-and-credentials) and present it to the provider. It keeps the tokens to itself, and gives the browser only a session cookie that scripts cannot read. The browser then sends every call to the BFF with that cookie, and the BFF calls the API with the access token.

A BFF does not solve everything:

1. a script injected by XSS can still make calls through the page while the page is open, although it cannot take the tokens away;
2. the session cookie brings back the risk of CSRF, so the BFF needs its own protection against it.

finmathly has no BFF: its frontend is a set of static files that calls the API directly, as explained in [3.4](#34-production-on-aws). That is a limit that finmathly chose: a BFF would add a server between the frontend and the API, with its own session and its own protection against CSRF, and finmathly leaves it out.

#### 3.10.10 Keycloak, the identity provider, and its realms

The [identity provider](#310-authentication-and-authorization) of finmathly is [Keycloak↗](https://www.keycloak.org/), an open-source program that does the work of an identity provider: it keeps the accounts, shows the sign-in page and issues the tokens. Keycloak is a program, so someone has to run it, as someone runs the services of finmathly. Keycloak does the same work in the three (3) environments. What changes from one (1) to another, as explained below, is who runs it, the space that it keeps for finmathly, with its clients and users, and where it is managed.

For production and staging, [Cloud-IAM↗](https://www.cloud-iam.com/) runs it. Cloud-IAM is not an identity provider: it is a company that hosts Keycloak for its customers, which means that it provides the machines, runs Keycloak on them and keeps it up to date. finmathly therefore runs no identity provider of its own in these two (2) environments. In the local environment, the developer runs Keycloak on the same machine as the rest of finmathly, as explained in [3.6.2](#362-what-differs-from-staging), and Cloud-IAM takes no part.

Neither the frontend nor the services depend on Keycloak itself. They depend on two (2) open standards that Keycloak follows, [OAuth 2.0 and OpenID Connect](#3102-oauth-20-and-openid-connect), for obtaining tokens and for signing users in.

The [access token](#3103-access-token-jwt-refresh-token-and-id-token) that the services accept, the proof that comes with every call to the API, is also of a standard kind, a JWT. It is signed with RS256, an algorithm in which the provider signs with a private key and the services check with the matching [public key](#3103-access-token-jwt-refresh-token-and-id-token). Its field `scope` holds its scopes, and it declares the type `JWT`, or no type, as explained in [3.10.7](#3107-check-of-the-access-token). The [settings](#364-settings-environment-variables-configmaps-and-secrets) of the frontend and of the services hold the addresses of the provider, so another provider that issues such tokens could take its place.

Keycloak keeps what belongs to finmathly in a [realm↗](https://www.keycloak.org/docs/latest/server_admin/#core-concepts-and-terms). A realm is a space inside a Keycloak, with its own users, clients, [scopes and roles](#3104-scopes-and-roles), apart from the other realms that the same Keycloak holds. One (1) Keycloak can therefore serve several systems, each in its own realm, and a user of one (1) realm does not exist in another.

A realm also has its own sign-in page, its own key to sign tokens and its own address, which ends in its name, as in `/realms/finmathly`. That address is the token issuer that the services check, as explained in [3.10.7](#3107-check-of-the-access-token).

finmathly has two (2) realms, both named `finmathly`. Production and staging share one (1), because the plan of Cloud-IAM that finmathly uses holds one (1) realm, and the local environment has the other, in its own Keycloak. Each of them holds, among other things:

1. the [clients](#3101-clients-and-credentials) for each environment that uses the realm. They are its frontend, through which a user signs in, as explained in [3.10.5](#3105-authorization-code-flow-and-pkce), and each bank system that calls its API with credentials of its own, as explained in [3.10.6](#3106-client-credentials-flow). In the local environment, the [test client](#362-what-differs-from-staging) stands for a bank system;
2. the three (3) scopes of [3.10.4](#3104-scopes-and-roles), the permissions that a token carries;
3. the three (3) roles of [3.10.4](#3104-scopes-and-roles), the labels of the accounts that decide those scopes;
4. the accounts of the users and of the bank systems, each with one (1) role.

In the realm that production and staging share, each of these two (2) environments has its own clients, and a token names the API of the environment of its client as its audience. A service of production therefore refuses a token of staging, and the other way round, by the check of [3.10.7](#3107-check-of-the-access-token).

The account of a bank system belongs to its client, so each environment has its own too. The accounts of the users, the roles and the scopes, by contrast, are the same for both environments: a user signs in to both with the same account, and receives the same scopes in both. The [session](#3108-token-renewal-session-and-sign-out) with the provider belongs to the realm too, so a user who signs in to staging is signed in to production in the same browser, and a sign-out in either one ends the session of both.

The realm of the local environment is apart, so an account or a token of the local environment has no use in the other two. It has the same scopes and roles, and its users are three (3) test users, one (1) for each role, as explained in [3.6.2](#362-what-differs-from-staging).

Keycloak and Cloud-IAM each have a console, and the two manage different things:

1. the console of Cloud-IAM manages the hosting, such as the plan of finmathly and its use;
2. the administration console of Keycloak manages the realm, that is, its users, roles, clients and scopes, such as which role each user and each bank system holds.

Production and staging have both. The local environment has only the console of Keycloak, as shown in [3.6.7](#367-how-to-use-it-in-the-browser-and-from-a-terminal), because no company hosts its Keycloak.

### 3.11 Distributed systems and microservices

The [registry service](#322-write-side-the-registry-service), the [calculation service](#323-read-side-the-calculation-service), their databases and the [queue](#324-synchronization-snapshots-and-the-queue) between them are separate programs, which work together over a network. One of them may stop, or fail to answer, while the others go on. Several subsections of [section 3](#3-system-design) deal with what follows from that. This section names the two (2) concepts of the market that describe such a system, and says what finmathly has of each. It explains, in this order:

1. what a [distributed system](#3111-distributed-systems-and-partial-failure) is, and how a part of it fails;
2. what [microservices](#3112-microservices) are, and why not every distributed system is made of them;
3. why finmathly is a distributed system, and how far it uses microservices, in [3.11.3](#3113-finmathly-as-a-distributed-system-with-microservices).

#### 3.11.1 Distributed systems and partial failure

A program that runs whole in one (1) process fails whole: when the process stops, everything stops with it. A [distributed system↗](https://en.wikipedia.org/wiki/Distributed_computing) is different. Its parts are separate programs, usually on different computers, that work together by exchanging messages over a network. A part, or the communication between two (2) of them, may therefore fail while the rest goes on, which is a partial failure.

A partial failure takes forms such as these two (2): (i) a part stops, while the others keep running; and (ii) every part keeps running, but the communication between two (2) of them fails.

For a part that waits for an answer, both forms may look the same, because in both the answer may not come. The [registry service](#322-write-side-the-registry-service), for example, publishes a message to a [queue](#324-synchronization-snapshots-and-the-queue) and waits for the queue to confirm that it stored the message. When the confirmation does not come, the cause may be one such as these four (4):

1. the message was lost on the way, and never reached the queue;
2. the message reached the queue, which stopped before storing it;
3. the queue stored the message, but the confirmation was lost on the way back;
4. the queue stored the message, and the confirmation is only late.

The registry service cannot tell these cases apart, so [it does not know↗](https://builder.aws.com/content/3F08f7GPFiZMCgXD8gny6OjxR0Z/challenges-with-distributed-systems) whether the queue has the message. It can do one (1) of two (2) things, and each has a risk. If it does not send the message again, the message may be lost. If it sends the message again, the message may arrive twice. finmathly sends it again, as explained in [3.3.2](#332-solution-the-outbox-and-the-relay), and makes the repeated message harmless, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

#### 3.11.2 Microservices

When a system is one (1) application, a change to any part of it asks for a new version of the whole. [Microservices↗](https://martinfowler.com/articles/microservices.html) avoid that by dividing the system into services. Each service runs in a process of its own, takes care of one (1) part of the business and communicates with the others over the network. Each one is also independently deployable: a new version of it can start to run without a new version of the others.

A process of its own is not enough for that. Suppose that two (2) services read and write the same table, and that a new version of the first renames a column. The second still looks for the old name, so it fails until it changes too. For this reason, each service usually keeps its data where the others do not reach it, and the messages between them follow a format that changes without breaking the one that reads it.

Data of its own [does not require a database server of its own↗](https://microservices.io/patterns/data/database-per-service.html). Several services may share one (1) database, as long as each one has its own tables, which the others neither read nor write.

Microservices are one (1) kind of [distributed system](#3111-distributed-systems-and-partial-failure), since they are separate programs that communicate over a network. The reverse does not hold: a distributed system may have no microservices. An application that runs as three (3) copies on three (3) machines, with its database on a fourth, is an example. Its parts are on different computers, and one may fail without the others. It is still a single application, though, and a change to any part of it asks for a new version of the whole.

#### 3.11.3 finmathly as a distributed system with microservices

finmathly is a [distributed system](#3111-distributed-systems-and-partial-failure), and its architecture is one of [microservices](#3112-microservices). It does not use everything that this architecture allows, though: its two (2) services could be updated one without the other, and they are published together. This section explains each of these statements, and then lists some of the problems that come from being distributed, with the section that explains each one.

finmathly is distributed because its parts are separate programs that work together over a network. The frontend runs in the browser of the user. The two (2) services, their [databases](#348-databases-backups-and-restore) and the [queue](#324-synchronization-snapshots-and-the-queue) run apart from it and from each other. When the [registry service](#322-write-side-the-registry-service) stops, for example, nobody can change the data, but the [calculation service](#323-read-side-the-calculation-service) keeps answering the price queries, because it reads only its own copy of the data and never calls the registry service.

In [staging](#35-staging) and in the [local environment](#36-local-environment), one (1) machine runs the services, the databases and the queue. They are still separate programs that exchange messages over a network, so a [partial failure](#3111-distributed-systems-and-partial-failure) is possible there too.

The architecture is one of microservices because of four (4) traits of the two (2) services:

1. each one takes care of one (1) part of the business: the registry service records the data, and the calculation service calculates the prices;
2. each one runs in [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services) of its own, made from an [image](#342-images-and-containers) of its own;
3. each one has a database of its own, which the other never reads or writes;
4. the layout of the [snapshots](#432-snapshots), which the messages between them carry, only changes in ways that let one (1) service be updated before the other, as explained in [4.3.3](#433-changes-to-the-layout-of-a-snapshot).

The last three (3) traits would let finmathly update one (1) service without the other. In staging and in [production](#34-production-on-aws), it does not: one (1) [version](#373-version-numbers-of-builds-and-releases) covers the whole system, and each new version brings both services, even when only one of them changed.

The two (2) services share that version for the same reason as the frontend and the backend, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases).

Being distributed brings problems that a program in one (1) process does not have. Those of finmathly include these three (3):

1. a change that the calculation service needs must be written to the database of the registry service and to the queue, and one of the two may fail without the other, which is the [dual write](#331-problem-the-dual-write);
2. a message may arrive twice or out of order, which finmathly makes harmless, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue);
3. the two (2) services may disagree after such a change, usually for less than a second, and agree again once its message is processed, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue). This is [eventual consistency](#313-consistency).

The [transactional outbox](#33-transactional-outbox) solves the first, as explained in [3.3.2](#332-solution-the-outbox-and-the-relay). The third remains, as part of the cost of keeping the two (2) databases separate.

All three (3) exist because the calculation service keeps a copy of the data in a database of its own, by the pattern [CQRS](#32-cqrs), and receives the changes to it through a queue. What finmathly gains from that pattern, and what it costs, is explained in [3.2.6](#326-why-cqrs-and-its-cost).

## 4. Data model

The data model describes how finmathly organizes and stores its data. It has two (2) main kinds of record. A [security](#211-loan-and-security) is a tradable loan. An [index value](#224-index-and-index-values) is a number of the market for one (1) date, such as the value of an inflation index in a month, on which what some securities pay depends.

Each service has a database of its own. The [registry service](#322-write-side-the-registry-service) receives the changes and stores the data in PostgreSQL. The [calculation service](#323-read-side-the-calculation-service) answers the price queries and stores in [DynamoDB](#348-databases-backups-and-restore) a copy of the part of that data that it needs. This section explains, in this order:

1. the classes of the registry service, in [4.1](#41-class-diagram), and the conventions by which they become tables in PostgreSQL, in [4.2](#42-conventions);
2. how each change to a security or to an index value produces a new [version](#431-versions) of it, and how a copy of that version, its [snapshot](#432-snapshots), reaches the calculation service, in [4.3](#43-versions-and-snapshots);
3. the tables of the registry service, in [4.4](#44-registry-tables), and those of the calculation service in DynamoDB, in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys);
4. the rules checked before the data is stored, and those by which the calculation service rejects a request, in [4.6](#46-validations);
5. the [transaction](#47-transactions) in which each change is saved, the group of operations that PostgreSQL applies as a whole or not at all, in [4.7](#47-transactions).

### 4.1 Class diagram

The class diagram below shows the classes whose objects the [registry service](#322-write-side-the-registry-service) stores, with their attributes, and the relationships between the classes. It follows UML (Unified Modeling Language), the common notation of such diagrams, except that each attribute shows its type before its name, as Java does. The diagram is drawn with [PlantUML↗](https://pdf.plantuml.net/PlantUML_Language_Reference_Guide_en.pdf).

Each box is a class, with its name on top and, below it, its attributes, each with its type. The attributes include those that the class inherits, such as the audit attributes, which record who created and last changed each object, and when, as explained in [4.2.5](#425-audit-attributes-and-times).

Three (3) of these classes serve as examples below. A [security](#211-loan-and-security) is a tradable loan. Its [modality](#232-modalities) is the set of rules that it shares with others of its kind. Its [index](#224-index-and-index-values), when it has one, is a market value, such as inflation, on which what it pays depends.

A line between two (2) boxes is a relationship, and the word beside it names the relationship, such as `schedule`, the [event schedule](#215-events-and-interest-periods) of a security. An attribute that refers to another class, such as the modality of a security, is not listed in the box: the line to that class stands for it.

The numbers at each end of a line are its multiplicity: how many objects of that end relate to one (1) object of the other end. `1` is exactly one (1), `0..1` at most one (1), `1..*` at least one (1) and `0..*` any number. A security, for example, follows exactly one (1) modality, is indexed to at most one (1) index and has at least one (1) version.

![Class diagram of the registry service](docs/data-model.svg)

The diagram uses two (2) kinds of UML relationship:

1. an association links a security to objects that exist on their own: its modality and its index. It is drawn as a line, with an arrow toward the class that the other one knows: a security knows its modality and its index, but neither of them lists its securities;
2. a composition links a whole to parts that exist only inside it: a security to its [events](#215-events-and-interest-periods) and its history, an index to its [values](#224-index-and-index-values), and an [index value](#224-index-and-index-values) to its history. It is drawn as a line with a filled diamond on the side of the whole.

In UML, deleting a whole deletes its parts, but in finmathly a whole with parts is never deleted: a security and an index value are never deleted, and an index with values cannot be deleted, as explained in [4.2.6](#426-deletion).

The history of a security or of an index value, drawn as its `versions`, is the list of its versions. finmathly saves its registration and each later change to it as a new [version](#431-versions). Each version is one (1) object, of the class `SecurityHistory` or `IndexValueHistory`, as explained in [4.4.4](#444-security_history) and [4.4.6](#446-index_value_history).

### 4.2 Conventions

The tables of the [registry service](#322-write-side-the-registry-service) store different records, but they follow the same conventions, so that whoever knows one (1) table knows how to read the others. This section explains those conventions, and [4.4](#44-registry-tables) describes what each table has of its own. It explains, in this order:

1. what a table is, and the [constraints](#421-tables-keys-and-constraints);
2. how the classes of the code [become tables](#422-from-classes-to-tables-jpa-hibernate-and-migrations), and how both are named;
3. the [id](#423-ids-uuid-version-7) of each row;
4. how the [values of a fixed list, the absent values and the decimals](#424-enumerations-absent-values-and-decimals) are stored;
5. how each row records [who created and last changed it](#425-audit-attributes-and-times), and when;
6. which records [can be deleted](#426-deletion).

#### 4.2.1 Tables, keys and constraints

[PostgreSQL](#348-databases-backups-and-restore) stores data in tables. The rows of a table must keep to the rules of finmathly even if the code that writes them has a mistake. This section explains what a table is and then the constraints, the rules that PostgreSQL itself checks.

A table holds rows, one (1) for each record, such as one (1) [security](#211-loan-and-security). Every row of a table has the same columns, each of which holds one (1) value of that record, such as its code.

A [constraint↗](https://www.postgresql.org/docs/current/ddl-constraints.html) is a rule that PostgreSQL checks on every row written, and it refuses a write that breaks the rule. [Section 4](#4-data-model) uses five (5) kinds of constraint:

1. a `NOT NULL` constraint demands a value in a column;
2. a primary key is the column whose value identifies each row, so no two (2) rows of a table share that value;
3. a foreign key is a column that refers to a row of another table. Its value, when present, is the primary key of that row, and that row must exist;
4. a unique constraint keeps a value, or a combination of values, from appearing in more than one (1) row;
5. a `CHECK` constraint states a condition that the values of every row must meet.

Every foreign key of finmathly uses `ON DELETE RESTRICT`, so PostgreSQL refuses to delete a row that another row still references.

A `CHECK` passes when its condition is true or unknown, and a comparison with `null`, the absence of a value, is unknown. Some securities have a [contractual rate](#223-contractual-rate-and-rate-factor), and others have none, so their column holds `null`. A rate may be negative, but one of $-1$, which is $-100$ per cent, would leave nothing of the value, so the rate must be greater than that. The condition `contractual_rate > -1` is unknown for the second ones, so its `CHECK` lets the `null` pass. Where a value must be present, a `NOT NULL` demands it always, and a `CHECK` that tests `IS NOT NULL` demands it when a condition holds, as listed in [4.6.2](#462-rules-that-postgresql-enforces).

#### 4.2.2 From classes to tables: JPA, Hibernate and migrations

The code of the [registry service](#322-write-side-the-registry-service) works with objects, and PostgreSQL with rows. [Hibernate↗](https://hibernate.org/orm/) is the library that maps one to the other. It implements JPA (Jakarta Persistence), the standard Java API that maps classes to tables.

Each class of the [class diagram](#41-class-diagram) becomes a table, and each attribute becomes a column, both named in `snake_case`, so `publishedAt` becomes `published_at`. Each association or composition becomes a foreign key named after the table it references, such as `modality_id`. In the diagram and in its tables, the form of a name of two (2) or more words therefore tells what it is. A name in `PascalCase` is a class, one in `camelCase` is an attribute, and one in `snake_case` is a table or a column.

Hibernate does not create the tables: the migrations of the registry service do. A migration is a change to the structure of the database, such as a new table, written as code. In finmathly, they are numbered SQL scripts that [Flyway↗](https://documentation.red-gate.com/flyway) runs in the order of their numbers when the service starts. Flyway records in the database each migration that it runs, so each start runs only the new ones. Hibernate only checks that the classes match the tables.

#### 4.2.3 Ids: UUID version 7

Every table of the [registry service](#322-write-side-the-registry-service) has a [primary key](#421-tables-keys-and-constraints), the column that identifies each row, called `id`. It is a [UUID version 7↗](https://www.postgresql.org/docs/current/datatype-uuid.html), an identifier of 128 bits that a program can generate without asking anyone whether it is free. The backend generates it, and PostgreSQL stores it in a `uuid` column.

The version of the UUID matters for the [database index](#448-database-indexes) of the primary key, the structure in which PostgreSQL finds a row by its id. Version 7 starts with the creation time, so new ids come out roughly in the order of creation, and that database index receives each new id at or near its end, as it would a sequential number. A UUID of version 4, which is random, would instead send each new id to a random place in it, which [RFC 9562↗](https://www.rfc-editor.org/rfc/rfc9562#section-2.1) says can slow the database down a great deal.

#### 4.2.4 Enumerations, absent values and decimals

A value can lose its meaning in the database: a number that stands for an option of a list says nothing by itself, a zero may be taken for a real value, and a decimal may lose its last places. This section explains how three (3) kinds of value are stored so that this does not happen, in this order: (i) those of a fixed list; (ii) those that do not apply; and (iii) the decimals.

An attribute whose value comes from a fixed list, such as the type of an [event](#215-events-and-interest-periods) of a [security](#211-loan-and-security), which can be only one (1) of three (3), is an enumeration. It is stored as text (`EnumType.STRING`), and a `CHECK` constraint accepts only the values of the list. Text keeps the meaning readable in the database and survives a reordering of the values of the enumeration. The alternative, storing the position of the value in the list (`EnumType.ORDINAL`), would not survive it, because a reordering changes the positions. The cost of the `CHECK` is that a new value of an enumeration needs a [migration](#422-from-classes-to-tables-jpa-hibernate-and-migrations) to replace that constraint.

The [day count convention](#222-day-count-conventions-and-holiday-calendar) is stored by its name too. In the code, by contrast, its values belong to two (2) enumerations and not to one, as explained in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract).

An attribute that does not apply to a row is left `null`, never zero, so that "not applicable" can never be mistaken for a real value.

Rates and percentages are stored as decimals, such as $0.10$ for $10$ per cent, as explained in [2](#2-business-domain-fixed-income-mathematics). Every number with decimal places, a `BigDecimal` in Java, is stored in a `numeric` column without precision or scale, the two (2) limits that a column may set on the digits of a number and on its decimal places. The column therefore keeps every digit and every decimal place as written. `1000.0` and `1000.00` stay apart, which matters because a change of decimal places alone produces a new version, as explained in [4.3.1](#431-versions).

#### 4.2.5 Audit attributes and times

A reference system must be able to say who changed each record, and when. Every table of the [registry service](#322-write-side-the-registry-service) therefore has four (4) audit attributes: `createdAt` and `createdBy` record when and by whom a row was created, and `updatedAt` and `updatedBy` record when and by whom it was last changed. They are stored in the columns `created_at`, `created_by`, `updated_at` and `updated_by`. The [auditing of Spring Data JPA↗](https://docs.spring.io/spring-data/jpa/reference/auditing.html), a part of the framework of the service, fills them when the service writes a record.

The user comes from the [access token](#3103-access-token-jwt-refresh-token-and-id-token) of the call, the signed text that says who makes it. An environment may configure which claim, a field of that token, holds the name of the user, as explained in [3.10.7](#3107-check-of-the-access-token). Changes made by the system itself record the user `system`, such as those of the [relay](#332-solution-the-outbox-and-the-relay).

The relay belongs to the registry service. It sends copies of the securities and of the values of the indexes, the [snapshots](#432-snapshots), to the [calculation service](#323-read-side-the-calculation-service), which calculates the prices. When it has sent one, it writes the time in the [history table](#431-versions) that holds that copy, and not in the record.

The audit columns stay in the registry service, and the snapshots do not carry them. The API of the registry service returns them with each record, except in three (3) cases:

1. the lists of [securities](#211-loan-and-security), of [modalities](#232-modalities) and of [indexes](#224-index-and-index-values) return only `updatedAt` and `updatedBy`;
2. a [version](#431-versions), one (1) of the states that a record had or has, returns only `createdAt` and `createdBy`, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields);
3. an [event](#215-events-and-interest-periods) comes inside its security, without them.

Three (3) attributes hold a time: `createdAt`, `updatedAt` and `publishedAt`. The last one is the moment in which the relay sent a snapshot, and only the two (2) tables that keep the versions have it, [`security_history`](#444-security_history) and [`index_value_history`](#446-index_value_history). The three (3) are of the Java type `Instant`, a point in time with no time zone, and are stored in `timestamptz` columns, which PostgreSQL keeps in UTC with microsecond precision. The clock of the registry service ticks in microseconds too, so every `Instant` that the service produces already has the precision that PostgreSQL keeps, and the value in memory and the value read back are the same.

#### 4.2.6 Deletion

Whether a record can be deleted depends on what finmathly would lose with it. finmathly keeps every state, the current one included, of a [security](#211-loan-and-security) and of an [index value](#224-index-and-index-values), called a [version](#431-versions), in tables of their own, the history tables. Each version there holds a [snapshot](#432-snapshots).

Securities and index values are never deleted, because finmathly keeps every state that each of them had, and a deletion would lose that history. The foreign keys of the history tables would also refuse to delete a row that has versions. A wrong security or index value is corrected instead, and the correction, like any change, produces a new snapshot, as explained in [4.3.1](#431-versions).

The events of a security can be deleted, because the `event` table holds only the current [event schedule](#215-events-and-interest-periods). When a change to a security leaves an event out of its schedule, the row of that event is deleted. The history keeps the event, since the snapshot of each earlier version holds the whole event schedule of that version.

A [modality](#232-modalities) or an [index](#224-index-and-index-values) can be deleted only while it is not locked. A modality is locked while a security references it, and an index while a security or an index value does, as explained in [4.4.7](#447-locked-modalities-and-indexes). The deletion of an unlocked one therefore affects no current data, although an older version in a history table may still hold a copy of its data.

The backend refuses to delete a locked modality or index, and the `ON DELETE RESTRICT` of the foreign keys is a second guard, such as for a modality with a security or an index with a value.

### 4.3 Versions and snapshots

A [security](#211-loan-and-security) or an [index value](#224-index-and-index-values) can change after it is registered, and finmathly keeps every state that each of them had. Each of these states is a version, with a number, and the [registry service](#322-write-side-the-registry-service) sends a copy of it, the [snapshot](#432-snapshots), to the [calculation service](#323-read-side-the-calculation-service). The sections below explain, in this order:

1. which changes produce a [version](#431-versions), and what its number serves;
2. what a snapshot carries, with an example of each of its two (2) kinds;
3. how the [layout of a snapshot](#433-changes-to-the-layout-of-a-snapshot) can change from one (1) release to the next without breaking either service.

#### 4.3.1 Versions

A version is one (1) state of a [security](#211-loan-and-security) or of an [index value](#224-index-and-index-values). Either of them may be corrected after a price was calculated from it, so finmathly keeps every version, to show what each one was before. Each version has a number, which is also called the version. This section explains what has versions of its own, which changes produce one, what the number serves and where the versions are kept.

A security and its [event schedule](#215-events-and-interest-periods) are versioned together: a change to either one produces a new version of the security. The user registers and corrects the contract of a security as a whole, events included, so each version is one (1) state of that contract.

An index value, by contrast, is versioned apart from its [index](#224-index-and-index-values). The values of an index arrive one (1) at a time, over its whole life, and some indexes have a new one on every [business day](#222-day-count-conventions-and-holiday-calendar). If they were versioned with the index, each new value would create a version of the whole index. Two (2) users who added values at once would also conflict, because both would change the same record. With a version of its own, each value has its own history and is sent alone to the [calculation service](#323-read-side-the-calculation-service).

A request produces a version only when it changes what is stored. One that carries the values already stored produces none. One that changes only the decimal places of a value, such as `1000.0` over `1000.00`, does produce one, because the [registry service](#322-write-side-the-registry-service) stores each value as the user typed it, as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages).

The number starts at $1$ and rises by $1$ with each new version. Take a security registered with the wrong [maturity date](#212-dates). Its registration is version $1$. The user corrects the date and saves, which makes version $2$. If the user then saves again without changing anything, the security stays at version $2$.

The number serves three (3) purposes:

1. it names one (1) state of a record. The result of a price, for example, says from which version of the security it was calculated, and the API returns that version by its number, as listed in [3.8.5](#385-rest-resources-and-the-names-of-their-fields);
2. it tells the calculation service which of two (2) [snapshots](#432-snapshots) of the same record is the newer, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue);
3. it lets the registry service refuse a change made over an old version, which is called [optimistic locking](#387-changes-optimistic-locking-and-idempotency).

A [modality](#232-modalities) and an index have the number only for the third purpose. Their earlier states are not kept, and they have no snapshot of their own: what the calculation needs of them travels in the snapshots of the securities and of the index values, as explained in [4.4.7](#447-locked-modalities-and-indexes).

[JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations) raises the number when it saves a change to the row of a record. The events of a security are rows of another table, so a change to them alone would leave the version of the security as it was. When the events change, the registry service therefore also updates the [audit attributes](#425-audit-attributes-and-times) of the security, which are in its row. The version then rises by $1$, whether the change was in the security, in its events or in both.

Each new version of a security or of an index value adds a row to its history table, [`security_history`](#444-security_history) or [`index_value_history`](#446-index_value_history). The row holds the snapshot of that version, who made the change and when. It is saved in the same [transaction](#47-transactions) as the change, so either both are saved or neither is.

This history does not model a contract that changes over time. A version has no date from which it applies, and a price is always calculated from the latest version that the calculation service holds. This is one (1) of the limits listed in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt).

#### 4.3.2 Snapshots

The [registry service](#322-write-side-the-registry-service) records the data, and the [calculation service](#323-read-side-the-calculation-service) calculates the prices from a copy of it. A snapshot is what carries that copy: all that the calculation needs of a [security](#211-loan-and-security), or of an [index value](#224-index-and-index-values), at one (1) [version](#431-versions). Each row of a [history table](#444-security_history) holds the snapshot of its version. finmathly has two (2) kinds:

1. the security snapshot carries the data of the security and its [event schedule](#215-events-and-interest-periods). Its [modality](#232-modalities) is the record with the rules shared by a kind of security, and the snapshot carries the id and the code of it, with the rules that the calculation needs. It also carries the id, the code and the [index value type](#224-index-and-index-values) of its index;
2. the index value snapshot carries the id and the code of the index, the [reference date](#224-index-and-index-values), the [index value type](#224-index-and-index-values), the value and the version of an index value.

Each snapshot is written as JSON, with every decimal as a JSON string, as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages). The registry service stores it in a history table and sends it to the [queue](#324-synchronization-snapshots-and-the-queue) as JSON. The calculation service then copies its fields into the attributes of an [item](#45-calculation-tables-items-partition-keys-and-sort-keys) in one (1) of its two (2) tables. The security snapshot goes through `security_history` and `security_snapshot`, and the index value snapshot through `index_value_history` and `index_value_snapshot`.

Both kinds travel in the same queue, each snapshot as the body of one (1) message. The [queue consumer](#324-synchronization-snapshots-and-the-queue) tells them apart by the id of the security, `securityId`, a field that only the security snapshot carries. An index value snapshot must therefore never gain a field with that name.

The two (2) examples below use real contract and index data, with illustrative ids, and refer to the same index, the [IPCA](#224-index-and-index-values). The security snapshot is that of the [NTN-B](#232-modalities) that was issued on 14 January 2026 and matures on 15 May 2031. It is a [hybrid](#231-categories) security, which means that it has both an index and a [contractual rate](#223-contractual-rate-and-rate-factor). The IPCA corrects its [face value](#213-face-value-and-face-value-at-issue-vne), the amount that it repays, and it pays interest at $6$ per cent a year on every 15 May and 15 November.

Three (3) dates tell from when each thing counts, as explained in [2.1.2](#212-dates):

1. `issueDate` is the date on which the bond was created;
2. `adjustmentStartDate` is the date from which the IPCA corrects it, 15 July 2000 in every NTN-B, whatever its [issue date](#212-dates);
3. `compoundingStartDate` is the date from which its interest accrues, 15 November 2025, the last payment date before the issue. It is earlier than the issue because each interest payment of an NTN-B pays for a whole period of six (6) months, the first one included.

Two (2) of its attributes do not apply and are `null`:

1. `marketRateDayCountConvention` says how to count the days of the [market rate](#244-unit-price-pu-and-market-rate). That rate serves only to calculate the [unit price](#244-unit-price-pu-and-market-rate) (PU), and finmathly calculates none for a hybrid security;
2. `amortizationBase` says of which value each [amortization](#214-amortizations) is a fraction. This bond has none before maturity, when it repays its whole face value.

Its event schedule, `events`, holds ten (10) [interest payments](#215-events-and-interest-periods), one (1) on every payment date from 15 May 2026 to 15 November 2030. The payment of 15 May 2031 falls at maturity, which is not part of the schedule, as explained in [2.1.5](#215-events-and-interest-periods). None of the events is an amortization, so the `amortizationFraction` of each one is `null`.

The [cut rules](#25-cut-rules) say at which decimal place each calculated value is cut, and `inputDecimalPlaces` how many places a typed value may have. These numbers are not of this bond alone: they come from its modality, for which a user chose them.

The names of the fields are formed as those of the API are, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields), and what each one holds is explained in [4.4](#44-registry-tables). In the snapshot below, the [index percentage](#2251-index-percentage-and-period-factor) `1.00` is $100$ per cent. The [index factor application](#2252-index-factor-application) `OUTSTANDING_FACE_VALUE` makes the index correct the face value, and `BUSINESS_SEMIANNUAL` is the [day count convention](#222-day-count-conventions-and-holiday-calendar) of business days over 2 times the semiannual interest period:

```json
{
  "securityId": "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03",
  "version": 1,
  "code": "NTN-B-150531",
  "name": "NTN-B May 2031",
  "modalityId": "0192f49f-1a2b-7c3d-8e4f-5a6b7c8d9e01",
  "modalityCode": "NTN-B",
  "category": "HYBRID",
  "indexFactorApplication": "OUTSTANDING_FACE_VALUE",
  "hasContractualRate": true,
  "contractualRateDayCountConvention": "BUSINESS_SEMIANNUAL",
  "marketRateDayCountConvention": null,
  "inputDecimalPlaces": 8,
  "intermediateCutRule": "TRUNCATE",
  "intermediateDecimalPlaces": 14,
  "outputCutRule": "TRUNCATE",
  "outputDecimalPlaces": 6,
  "faceValueAtIssue": "1000.00",
  "issueDate": "2026-01-14",
  "adjustmentStartDate": "2000-07-15",
  "compoundingStartDate": "2025-11-15",
  "maturityDate": "2031-05-15",
  "contractualRate": "0.06",
  "indexId": "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84",
  "indexCode": "IPCA",
  "indexValueType": "MONTHLY_INDEX_NUMBER",
  "indexPercentage": "1.00",
  "amortizationBase": null,
  "events": [
    { "eventDate": "2026-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2026-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2027-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2027-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2028-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2028-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2029-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2029-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2030-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
    { "eventDate": "2030-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null }
  ]
}
```

The index value snapshot carries the IPCA index number of April 2026, published by the IBGE, the Brazilian statistics office. A value of a whole month takes the first day of that month as its reference date, as explained in [2.2.4](#224-index-and-index-values), so this one has 1 April 2026. The first payment of the bond above, on 15 May 2026, uses this index number, because each date uses the index value of the month before its own, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months). An index value snapshot looks like this:

```json
{
  "indexId": "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84",
  "indexCode": "IPCA",
  "referenceDate": "2026-04-01",
  "valueType": "MONTHLY_INDEX_NUMBER",
  "value": "7596.09",
  "version": 1
}
```

A field that does not apply to a security is `null`, as `marketRateDayCountConvention` and `amortizationBase` show in the security snapshot above. Other fields hold what every security has, and a snapshot without one (1) of them would replace the last good version of the security in the copy of the calculation service. That service therefore rejects a snapshot that lacks one, or carries it as `null`, and stores nothing of it. Fifteen (15) of the twenty-eight (28) fields of a security snapshot hold what every security has, so each of them comes with a value:

1. the id, the version, the code and the name of the security;
2. the id, the code and the category of its modality, whether that modality has a contractual rate, and its two (2) cut rules;
3. the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE), the issue date, the [compounding start date](#212-dates) and the [maturity date](#212-dates);
4. the list of events, which may be empty, and in which each event has its date and its type.

The six (6) fields of an index value snapshot come with a value too, by the same rule.

The message of a rejected snapshot stays in the queue, fails again on each delivery and ends in the [dead-letter queue](#325-idempotency-message-order-and-the-dead-letter-queue), whose alarms, in production, show it.

#### 4.3.3 Changes to the layout of a snapshot

The layout of a [snapshot](#432-snapshots) is the list of its fields, each with its name and the kind of value that it holds. The [registry service](#322-write-side-the-registry-service) writes a snapshot by its layout, and the [calculation service](#323-read-side-the-calculation-service) reads it by the same one. The registry service also reads the snapshots that it stored, to answer the history of a record.

The two (2) services share no code, but they share the layouts, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue), so each layout is an agreement between them. If only one of them changed it, the calculation service could fail to read what it receives. This section explains how a layout changes without that.

When a release changes a layout, the old and the new layout coexist, in three (3) cases:

1. while a new version reaches the [pods](#343-kubernetes-cluster-nodes-pods-deployments-and-services), one (1) service may be updated before the other, and in production pods of both versions of a service run together for a time, as explained in [3.7.8](#378-updates-of-production-and-staging). A new pod of the calculation service may then read a snapshot written by an old pod of the registry service, or the other way round;
2. a snapshot stored before the change keeps the old layout;
3. after a [rollback](#379-rollback-and-build-promotion), the earlier version reads snapshots that the newer one already wrote.

Every change to a layout must therefore be compatible in both directions:

1. an older reader must accept a snapshot of the new layout, such as by ignoring a new field;
2. a newer reader must accept a snapshot of the old layout, such as one stored before the change, which lacks the new field.

A new field and a new value of an enumeration need one (1) more step. An older reader ignores the new field, and so loses it when it stores the snapshot, and it rejects the new value. Such a change therefore ships in two (2) releases: the first makes both services accept the new field or value, and the calculation service store it, and the second makes the registry service publish it.

The removal of a field takes two (2) releases too: the first makes both services work without the field, and the second makes the registry service stop sending it.

In the calculation service, a snapshot stored before the second release keeps the old layout until its record changes. That service replaces its copy only with one of a higher [version of the record](#431-versions), a number that rises with each change, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

With these rules, a change to a layout breaks neither service, so the snapshots carry no version of their layout.

The [security](#211-loan-and-security) snapshot is also part of the API, which returns it when one (1) version of a security is read on its own, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields). A change to its layout is therefore also a change to the [contract of the API](#383-the-contract-openapi-and-swagger). At each release after the first, that contract is compared with the one of the release before, to find whether the API breaks, as explained in [3.7.3](#373-version-numbers-of-builds-and-releases), and the layout is part of that comparison.

### 4.4 Registry tables

This section describes each table of the [registry service](#322-write-side-the-registry-service) in PostgreSQL: its primary key, its unique constraints and the columns of its own. The [audit columns](#425-audit-attributes-and-times) are the same in every table that has them. The rules on the values are listed in [4.6](#46-validations). The backend checks them. PostgreSQL checks part of them again, through its [constraints](#421-tables-keys-and-constraints), as listed in [4.6.2](#462-rules-that-postgresql-enforces).

The `index` and `index_value` tables are described together, in [4.4.5](#445-index-and-index_value). The `index` of these names is one of the market, such as the inflation index that corrects some [securities](#211-loan-and-security), and not a database index.

The last two (2) sections hold for more than one (1) table:

1. [4.4.7](#447-locked-modalities-and-indexes) explains when a [modality](#232-modalities) or an index can no longer be changed or deleted;
2. [4.4.8](#448-database-indexes) lists the database indexes, the structures with which PostgreSQL finds the rows.

#### 4.4.1 modality

The `modality` table holds the [modalities](#232-modalities). Its primary key is `id`, and its `code` is unique. A modality that [securities](#211-loan-and-security) use is [locked](#447-locked-modalities-and-indexes): it can be neither changed nor deleted.

Every modality has a `code`, a `name`, a [`category`](#231-categories) and a `version`. The category, which is `FIXED_RATE`, `FLOATING_RATE` or `HYBRID`, says how its securities are remunerated. The version serves only the [optimistic locking](#387-changes-optimistic-locking-and-idempotency) of its changes, the check that refuses a change made over a version that is no longer the current one.

The [`indexFactorApplication`](#2252-index-factor-application) says what the growth of the [index](#224-index-and-index-values) of the security, such as inflation, does. With `OUTSTANDING_FACE_VALUE`, it corrects the [face value](#213-face-value-and-face-value-at-issue-vne) still to be repaid. With `RATE_FACTOR`, it adds interest. It is filled if, and only if, the securities of the modality have an index, that is, in the [categories](#231-categories) [floating-rate](#231-categories) and hybrid. In the [fixed-rate](#231-categories) one, whose securities have no index, it is `null`.

The flag `hasContractualRate`, which says whether the securities have a [contractual rate](#223-contractual-rate-and-rate-factor), is always present, and its value depends on the category:

1. for fixed-rate modalities, the user chooses it, since a fixed-rate security may be with or without a contractual rate, as explained in [2.3.1](#231-categories);
2. for floating-rate modalities, it is always false;
3. for hybrid modalities, it is always true.

The [day count conventions](#222-day-count-conventions-and-holiday-calendar) take two (2) attributes, because a security may have two (2) rates. The contractual rate is set in its contract, and the [market rate](#244-unit-price-pu-and-market-rate) is the one that a buyer requires:

1. `contractualRateDayCountConvention` is `BUSINESS_252`, `ACTUAL_365`, `ACTUAL_360` or `BUSINESS_SEMIANNUAL`, and is filled if, and only if, `hasContractualRate` is true;
2. `marketRateDayCountConvention` is `BUSINESS_252`, `ACTUAL_365` or `ACTUAL_360`, and is filled if, and only if, the modality is fixed-rate.

Each code starts with the type of day that it counts: `BUSINESS` for business days, and `ACTUAL` for calendar days. In a code that ends in a number, that number is the base, the days that make a year. `BUSINESS_SEMIANNUAL` ends in no number, because its base is taken from the current [interest period](#215-events-and-interest-periods), as explained in [2.2.2](#222-day-count-conventions-and-holiday-calendar). It ends in the length of that period instead, six (6) months.

The [input limit and the cut rules](#25-cut-rules), which limit the decimal places of what the user types and cut those of what is calculated, take five (5) attributes:

1. `inputDecimalPlaces` is the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), the maximum number of decimal places of the numbers that the user types when registering a security or asking for a price. These numbers are the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE), the two (2) rates, the [percentage of the index](#2251-index-percentage-and-period-factor) that the security follows and the [fraction](#214-amortizations) that each amortization repays. It is at least $2$, or `null` for no limit;
2. `intermediateCutRule` and `outputCutRule` are the [cut rules](#25-cut-rules) of the values on the way to a price and of the prices themselves. Both are always filled, each with `ROUND`, `TRUNCATE` or `NONE`;
3. `intermediateDecimalPlaces` and `outputDecimalPlaces` are the number of places at which each rule cuts, from $0$ to $34$, filled if, and only if, the matching rule is not `NONE`.

The [event types](#215-events-and-interest-periods) a modality allows are recorded in three (3) boolean attributes, all false by default: (i) `allowsInterestPayment`, for `INTEREST_PAYMENT` events; (ii) `allowsAmortization`, for `AMORTIZATION` events; and (iii) `allowsInterestCapitalization`, for `INTEREST_CAPITALIZATION` events. The other rules of the modality limit them:

1. a modality without a [source of interest](#228-compounding-factor-of-a-security), that is, without anything that makes interest accrue, allows no [interest payment](#215-events-and-interest-periods) and no [interest capitalization](#215-events-and-interest-periods). It is either a fixed-rate modality without a contractual rate or a floating-rate modality whose index only corrects the face value, with `OUTSTANDING_FACE_VALUE`;
2. a fixed-rate modality without a contractual rate also allows no amortization, as explained in [2.3.2](#232-modalities).

These attributes are columns, and not a separate table with one (1) row for each event type that a modality allows, because the event types are few, defined by the market and rarely change, as explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code). That table would bring the queries that combine it with `modality` and the code that reads and writes it, without adding any rule.

#### 4.4.2 security

The `security` table holds each [security](#211-loan-and-security), with the values of its contract. Its primary key is `id`, its `code` is unique, and `modality_id` and `index_id` each have a database index, as explained in [4.4.8](#448-database-indexes).

Every security has a `code`, a `name`, a [`modality`](#232-modalities), a [`faceValueAtIssue`](#213-face-value-and-face-value-at-issue-vne), an [`issueDate`](#212-dates), a [`compoundingStartDate`](#212-dates), a [`maturityDate`](#212-dates) and a `version`. The `version` starts at $1$ and increases by $1$ on every change, as explained in [4.3.1](#431-versions). A security can be moved to another [modality](#232-modalities) or another index, as explained in [4.4.7](#447-locked-modalities-and-indexes).

The remuneration attributes depend on the [category](#231-categories) of the modality:

1. [fixed-rate](#231-categories): the security is without an index and an [index percentage](#2251-index-percentage-and-period-factor), and the [`contractualRate`](#223-contractual-rate-and-rate-factor) is present if, and only if, the modality has a [contractual rate](#223-contractual-rate-and-rate-factor), as explained in [4.4.1](#441-modality);
2. [floating-rate](#231-categories): the [`index`](#224-index-and-index-values) and the [`indexPercentage`](#2251-index-percentage-and-period-factor) are present, and the security is without a contractual rate;
3. [hybrid](#231-categories): the contractual rate, the index and the index percentage are all present.

Two (2) more attributes are present only in some securities, and do not follow from the category alone:

1. the [`adjustmentStartDate`](#212-dates) is present if, and only if, the security has [monetary adjustment](#226-adjustment-factor-and-monetary-adjustment). That is the case when the `indexFactorApplication` of its modality is `OUTSTANDING_FACE_VALUE`, as explained in [4.4.1](#441-modality);
2. the [`amortizationBase`](#214-amortizations) says of which value each amortization of the event schedule repays a fraction: the [face value](#213-face-value-and-face-value-at-issue-vne) set at issue, with `FACE_VALUE_AT_ISSUE`, or what remains to be repaid, with `OUTSTANDING_FACE_VALUE`. It is present if, and only if, that [schedule](#215-events-and-interest-periods) contains amortizations.

The frontend suggests three (3) values, which the user can change: (i) the [issue date](#212-dates) as the [compounding start date](#212-dates); (ii) the compounding start date as the [adjustment start date](#212-dates); and (iii) an index percentage of $1.00$, that is, $100$ per cent.

#### 4.4.3 event

The `event` table holds the [event schedule](#215-events-and-interest-periods), what happens to a [security](#211-loan-and-security) on each date. Its primary key is `id`, and the combination of `security_id`, `event_date` and `event_type` is unique, so a security never has two (2) events of the same type on the same date.

Every event has its `security`, an [`eventDate`](#215-events-and-interest-periods) and an [`eventType`](#215-events-and-interest-periods), and the [`amortizationFraction`](#214-amortizations) is filled if, and only if, the event is an `AMORTIZATION`, which repays that fraction of the [face value](#213-face-value-and-face-value-at-issue-vne). The event types are a fixed list in the code and not a table, because they are few, defined by the market and rarely change, as explained in [4.4.1](#441-modality).

Maturity is not a row in this table, because the same two (2) implicit events always happen on the [maturity date](#212-dates), an [interest payment](#215-events-and-interest-periods) and a [final amortization](#214-amortizations), as explained in [2.1.5](#215-events-and-interest-periods).

#### 4.4.4 security_history

The `security_history` table holds one (1) row per [version](#431-versions) of each [security](#211-loan-and-security), its state after each change, so that finmathly can show what the security was before. The row holds a [snapshot](#432-snapshots). The [calculation service](#323-read-side-the-calculation-service), which calculates the prices, works from these copies, so each one must reach it. The table therefore serves as an [outbox](#33-transactional-outbox) too: each snapshot waits in it until it is sent to the [queue](#324-synchronization-snapshots-and-the-queue) that takes it to that service. Its primary key is `id`, and the combination of `security_id` and `version` is unique.

Each row stores the `security`, the `version` and the `snapshot`, kept as JSON in a `jsonb` column. Its `publishedAt` is empty when the row is written and is filled once the snapshot is sent to the queue. A row never changes after it is written, except for `publishedAt` and the [audit columns](#425-audit-attributes-and-times) that record that change, `updated_at` and `updated_by`.

The rows without a `publishedAt` are the pending ones. The part of the service that sends them is the [relay](#332-solution-the-outbox-and-the-relay). It reads them by `created_at`, oldest first, through a database index that holds only the pending rows, as explained in [4.4.8](#448-database-indexes).

#### 4.4.5 index and index_value

An [index](#224-index-and-index-values) here is not a database index: it is a market value that changes over time, such as inflation or a daily interest rate. The [securities](#211-loan-and-security) of finmathly are tradable loans, and what some of them pay grows with an index. This section describes two (2) tables: `index`, which lists the indexes, and `index_value`, which holds the value of each one on each date.

The `index` table has primary key `id` and a unique `code`. Every index has a `code`, a `name`, a `valueType` and a `version`. The version serves only the [optimistic locking](#387-changes-optimistic-locking-and-idempotency) of its changes, the check that refuses a change made over a version that is no longer the current one.

The `valueType` stores the [index value type](#224-index-and-index-values) of the index, which says what its values are: a number for each month, with `MONTHLY_INDEX_NUMBER`, or a rate for each business day, with `DAILY_RATE`. The growth of the index is calculated from its values in a different way for each type.

Indexes are data, not code. A new index is registered, receives its values and can be used without a new deployment, as long as its index value type already exists.

The `index_value` table holds the current version of the [index values](#224-index-and-index-values), with primary key `id` and the combination of `index_id` and `reference_date` unique. Every value has its `index`, a [`referenceDate`](#224-index-and-index-values), a `value` and a `version`.

The `version` of a value starts at $1$ and increases by $1$ on every correction that changes the value, including one that writes the same number with more or fewer decimal places, as explained in [4.3.1](#431-versions). Every new value, and every correction that changes a value, inserts a row in [`index_value_history`](#446-index_value_history). A correction with the value already stored changes nothing, so nothing is saved and no version is produced.

The [calculation service](#323-read-side-the-calculation-service) calculates the prices from a copy of these values. Each version of a value, the first one included, therefore produces a [snapshot](#432-snapshots). The snapshot of a correction has the same index and date as the one before it, and a higher `version`. The calculation service replaces its copy only if that version is higher than the one it holds, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

An index that a value or a security references is [locked](#447-locked-modalities-and-indexes): it can be neither changed nor deleted. An index value is never locked in this sense, so a correction of it is never refused for that reason.

#### 4.4.6 index_value_history

The `index_value_history` table holds one (1) row per [version](#431-versions) of each [index value](#224-index-and-index-values), so that finmathly can show what the value was before a correction. The row holds a [snapshot](#432-snapshots). The [calculation service](#323-read-side-the-calculation-service), which calculates the prices, works from these copies, so each one must reach it. The table therefore serves as an [outbox](#33-transactional-outbox) too: each snapshot waits in it until it is sent to the queue that takes it to that service. Its primary key is `id`, and the combination of `index_value_id` and `version` is unique.

Each row stores the `indexValue`, the `version` and the `snapshot`, kept as JSON in a `jsonb` column. Its `publishedAt` is empty when the row is written and is filled once the snapshot is sent to the [queue](#324-synchronization-snapshots-and-the-queue). A row never changes after it is written, except for `publishedAt` and the audit columns that record that change, as in [`security_history`](#444-security_history).

The rows without a `publishedAt` are the pending ones, those still to be sent. The part of the service that sends them is the [relay](#332-solution-the-outbox-and-the-relay). It finds them through a database index that holds only these rows, as explained in [4.4.8](#448-database-indexes).

A correction overwrites the value in the table `index_value`. The value that it replaced is not lost: the row of the earlier version, in the history, keeps it.

#### 4.4.7 Locked modalities and indexes

A [security](#211-loan-and-security) is a tradable loan, and the securities of one (1) kind take their rules from a record called [modality](#232-modalities). What some of them pay also grows with an [index](#224-index-and-index-values) of the market, such as inflation. Modalities and indexes are shared: many securities follow one (1) modality, and many securities and values refer to one (1) index. A change to either would therefore reach records that nobody meant to change.

finmathly avoids that by locking them while they are in use. A modality is locked while at least one (1) security references it, and an index while at least one (1) security or [index value](#224-index-and-index-values) does. While it is locked, it can be neither changed nor deleted.

A change to the rules of a modality that already has securities would cause two (2) problems:

1. in the [calculation service](#323-read-side-the-calculation-service), a new rule of the calculation would reach each security late, and at a different time for each. A modality has no [snapshot](#432-snapshots) of its own, the copy that the [registry service](#322-write-side-the-registry-service) sends. Its code and the rules that the calculation needs travel only inside the snapshot of each security, and that copy is replaced only when the security gets a new version, made for another reason;
2. in the registry service, a security could stay registered under a rule that it breaks, because a change to a modality checks none of its securities. Each security is checked only when a call of its own reads it or changes it, as explained in [4.6.3](#463-rules-of-a-security) and [4.7.1](#471-the-transaction-of-a-call).

A change to the [index value type](#224-index-and-index-values) of an index would cause the same two (2) problems. Its code and its value type also travel only inside the snapshots of other records, those of the securities and of the values. The data already registered could also break the new value type: every stored value would be read under another rule, a [monthly index number](#224-index-and-index-values) as a [daily rate](#224-index-and-index-values) or the other way around. Take a security indexed to a daily rate, whose payments may fall on any day of the month. If its index became monthly, its payments would have to be a whole number of months apart, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months), and nothing would have checked that they are.

A change to the code of either one would cause only the first problem, and a change to the name would cause neither, because the name travels in no snapshot. finmathly still locks the whole record, name included, because one (1) rule for the whole record is simpler than one (1) for each attribute. The alternative, checking again every security of a changed modality and giving each one a new version with the new rules, was also set aside for simplicity.

To change a locked modality or index, a new one is registered, and the securities are then moved to it. A new index also needs its values registered first. Moving a security is an ordinary change of that security, checked in full against the rules of the new modality. A modality keeps no history of its own, because the rules that the calculation used for each version of a security are inside the snapshot of that version.

A deletion would leave the securities without their rules, or the values without their index. The registry service refuses to delete a locked record, with the status 409, as listed in [3.8.8](#388-errors), and PostgreSQL adds a second guard, as explained in [4.2.6](#426-deletion).

This lock is a rule of finmathly, which lasts while other records reference the locked one. It is not a [row lock](#472-row-locks-and-the-isolation-level), which lasts one (1) transaction. Row locks are used as well, so that nobody starts to use a modality or an index while another call changes or deletes it.

#### 4.4.8 Database indexes

A database index is a structure that PostgreSQL keeps to find rows without reading a whole table. In this section, an index of the domain, such as the [IPCA](#224-index-and-index-values), is called an [index](#224-index-and-index-values) of finmathly, to keep it apart from a database index. The section explains first the database indexes that PostgreSQL creates by itself, and then the seven (7) that finmathly creates.

PostgreSQL automatically creates one (1) database index for each [primary key](#421-tables-keys-and-constraints) and for each [unique constraint](#421-tables-keys-and-constraints), on its columns, and these database indexes cover most of the searches.

The unique database index of `code` holds the records in the order of the code. It therefore serves the pages of the lists of [securities](#211-loan-and-security), [modalities](#232-modalities) and indexes of finmathly, each of which starts after the code of the last record of the previous page, as explained in [3.8.6](#386-lists-pages-search-and-filters).

The unique constraints of [`event`](#443-event), [`index_value`](#445-index-and-index_value), [`security_history`](#444-security_history) and [`index_value_history`](#446-index_value_history) combine more than one (1) column. Their first column is the [foreign key](#421-tables-keys-and-constraints) that references the security, the index of finmathly or the [index value](#224-index-and-index-values), and their second column is a date or a version.

A database index on several columns [also serves a search on its first column alone↗](https://www.postgresql.org/docs/current/indexes-multicolumn.html), and it holds the rows that it finds in the order of its second column. These four (4) database indexes therefore return:

1. the values of an index of finmathly by [reference date](#224-index-and-index-values), which the pages of [3.8.6](#386-lists-pages-search-and-filters) need. With them comes the latest reference date of each index of finmathly, which the [registry service](#322-write-side-the-registry-service) returns with that index, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields);
2. the events of a security by date;
3. the versions of a security, or of an index value, by version.

The other seven (7) database indexes are created explicitly, in the [migrations](#422-from-classes-to-tables-jpa-hibernate-and-migrations). Two (2) of them are on `modality_id` and `index_id`, the two (2) foreign keys of `security`, because PostgreSQL creates no database index for a foreign key. They find the securities of a modality or of an index of finmathly, a search made in three (3) cases:

1. to check the [lock of a modality](#447-locked-modalities-and-indexes) and the [lock of an index of finmathly](#447-locked-modalities-and-indexes), which can be neither changed nor deleted while a security references them;
2. to filter the list of securities, as explained in [3.8.6](#386-lists-pages-search-and-filters);
3. by PostgreSQL, to refuse the deletion of a modality or of an index of finmathly that a security references, as explained in [4.2.6](#426-deletion).

The migration of the `security` table creates them:

```sql
CREATE INDEX security_modality_id_idx ON security (modality_id);

CREATE INDEX security_index_id_idx ON security (index_id);
```

Two (2) more serve the [relay](#332-solution-the-outbox-and-the-relay), which publishes to the queue the rows of the [outboxes](#33-transactional-outbox), the two (2) history tables. In each round, it looks for the rows without a publication time, oldest first. Each history table has a [partial index↗](https://www.postgresql.org/docs/current/indexes-partial.html) for that search, a database index that contains only the rows that meet a condition: here, the rows without a publication time. It is on `created_at`, so it already holds these rows in the order the relay reads them. Almost every row has already been published, so the partial indexes stay small while the history grows. The migrations of the two (2) tables create them:

```sql
CREATE INDEX security_history_pending_publication_idx
    ON security_history (created_at) WHERE published_at IS NULL;

CREATE INDEX index_value_history_pending_publication_idx
    ON index_value_history (created_at) WHERE published_at IS NULL;
```

The last three (3) serve the search of the lists of securities, modalities and indexes of finmathly, which finds the codes that start with the text typed, without regard to case, as explained in [3.8.6](#386-lists-pages-search-and-filters). A code holds no lowercase letter, as listed in [4.6.2](#462-rules-that-postgresql-enforces), so the registry service puts the text typed in capital letters and compares it with the code as stored, and not with a lowercase copy of it. A database index on the column `code` itself can therefore serve the search.

The unique database index of `code` is on that column, but it cannot serve this search in every database. The operator class of a database index tells it how to compare the values it holds. The default one, which the unique database index has, compares texts by the collation of the database, that is, the rules of its language for ordering texts. PostgreSQL uses such a database index for a search by the start of a text only when the database has the `C` collation, which compares texts character by character.

Each table with a code therefore has a second database index on `code`, with the [operator class `text_pattern_ops`↗](https://www.postgresql.org/docs/current/indexes-opclass.html), which always compares character by character, so that it serves the search whatever the collation of the database:

```sql
CREATE INDEX security_code_pattern_idx ON security (code text_pattern_ops);

CREATE INDEX modality_code_pattern_idx ON modality (code text_pattern_ops);

CREATE INDEX index_code_pattern_idx ON index (code text_pattern_ops);
```

### 4.5 Calculation tables: items, partition keys and sort keys

The [calculation service](#323-read-side-the-calculation-service) calculates prices from a copy of the data that the [registry service](#322-write-side-the-registry-service) records in its own database, PostgreSQL. Each piece of that copy is called a [snapshot](#432-snapshots). It holds what the calculation needs of one (1) [security](#211-loan-and-security), or one (1) [value of an index](#224-index-and-index-values) such as inflation. The service stores only the latest snapshot of each, in [DynamoDB](#348-databases-backups-and-restore).

There are two (2) tables, `security_snapshot` and `index_value_snapshot`. This section explains how DynamoDB finds a record by its key, then how the service reads the two (2) tables, and last the key and the content that each table takes from those reads.

In DynamoDB, each record is called an item, and each field of an item an attribute. Only the keys are declared when a table is created. The other attributes need no schema.

The primary key of a table has a partition key, by which DynamoDB finds the item. It may also have a sort key, which orders the items that share a partition key, as described in the [core components of DynamoDB↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/HowItWorks.CoreComponents.html). When a table has a sort key, DynamoDB finds one (1) item by both, and the partition key alone finds all the items that share it.

A key matters more here than in PostgreSQL, because the two (2) tables have no other database index: DynamoDB finds their items only by the key, and any other search reads the whole table, as explained in [3.2.6](#326-why-cqrs-and-its-cost). The keys of finmathly therefore follow the four (4) ways in which the calculation service reads its two (2) tables, three (3) of them by a key:

1. a price is requested for one (1) security, so `security_snapshot` is read by the id of the security;
2. the calculation reads the values of one (1) [index](#224-index-and-index-values) of the market between two (2) dates, so `index_value_snapshot` is read by the id of the index and a range of dates, in one (1) [query↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Query.html). DynamoDB returns its result in pages of at most 1 MB, and the service reads them to the end;
3. the list of the securities shows the date of the latest value of each index, so `index_value_snapshot` is also read by the id of the index alone. The query returns the items from the latest date and stops at the first one;
4. the same list needs every security that the service has received, so `security_snapshot` is also read whole, with a [scan↗](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Scan.html). It comes in pages of at most 1 MB too, and the service reads every page, since finmathly takes the list to be small enough to come whole, as explained in [3.2.6](#326-why-cqrs-and-its-cost).

The `security_snapshot` table holds one (1) item per [security](#211-loan-and-security), containing its latest [security snapshot](#432-snapshots). Its key is the partition key `securityId`, the registry UUID of the security written as text, which identifies one (1) security, as its primary key does in PostgreSQL. Each item carries every field of the security snapshot, including the `version` that the [conditional write](#325-idempotency-message-order-and-the-dead-letter-queue) compares, so that an older snapshot never replaces a newer one. The [event schedule](#215-events-and-interest-periods) is stored as a list attribute with one (1) map per event.

The event schedule is the only part of a snapshot that can grow. The registry service therefore rejects a security whose serialized snapshot exceeds 350 KB. A smaller one fits in an item of DynamoDB, whose limit is 400 KB, and in a message of SQS, the [queue](#324-synchronization-snapshots-and-the-queue) that brings the snapshots, whose limit is 1 MiB.

The `index_value_snapshot` table holds one (1) item per [index value](#224-index-and-index-values), containing its latest [index value snapshot](#432-snapshots). Its key combines two (2) attributes:

1. the partition key `indexId`, the registry UUID of the index written as text, groups the values of one (1) index;
2. the sort key `referenceDate`, written as `YYYY-MM-DD`, keeps those values in date order, because a text in that form sorts as its date does. It makes it possible to read all values between two (2) dates.

The pair of index and date identifies one (1) index value, as the unique constraint of [`index_value`](#445-index-and-index_value) does in PostgreSQL. Each item also carries the `indexCode`, the `valueType`, which says whether the index is published by month or by [business day](#222-day-count-conventions-and-holiday-calendar), the `value` and the `version` that the conditional write compares.

The items of both tables are denormalized: each one keeps the id of another record and also repeats data of that record, instead of only pointing to it. Every item of `security_snapshot` repeats the code of its [modality](#232-modalities), with the rules of that modality that the calculation needs, and, when the security has an index, the code and the [index value type](#224-index-and-index-values) of that index. One (1) read therefore finds everything the calculation needs from the security. Every item of `index_value_snapshot` repeats the code and the value type of its index, so that each item names its index on its own, although no calculation uses them.

The calculation service uses the codes of the modality and of the index in a security item in two (2) places:

1. it returns them in the list of the securities that it has received;
2. it names the modality or the index in some of the [errors](#388-errors) of a calculation.

The ids link the items to the records of the [registry service](#322-write-side-the-registry-service). DynamoDB has no foreign keys, so nothing in it checks that an index exists. The foreign keys of PostgreSQL check it in the registry service, before a snapshot is published.

### 4.6 Validations

A validation is the check of a rule that the data must meet, such as that a [security](#211-loan-and-security) is issued before it matures. finmathly checks the data before it stores it, and each request for a price before it calculates. The sections below explain, in this order:

1. [where each rule is checked](#461-where-a-rule-is-checked), and which error a broken rule causes;
2. the rules that [PostgreSQL enforces](#462-rules-that-postgresql-enforces), which the backend checks too;
3. those that the backend checks on a whole security and on [the other data](#464-rules-of-modalities-indexes-and-index-values);
4. those by which the [calculation service](#323-read-side-the-calculation-service) [rejects a request](#465-rejected-price-queries-and-calculations) or stops a calculation.

#### 4.6.1 Where a rule is checked

A wrong record would give wrong prices, so finmathly checks its data before storing it. A check in the frontend tells the user of a mistake while typing, one in the backend gives the caller of the API a clear error, and one in the database keeps a wrong record out of it. The rules on the data of the registry are therefore checked in up to three (3) places:

1. the backend of the [registry service](#322-write-side-the-registry-service) checks every rule, every time the data it involves is created, changed or deleted, and stores nothing of a change that breaks one. The one (1) exception is a check that needs a calculation, which the calculation service makes later, as explained in [4.6.3](#463-rules-of-a-security). It checks the rules before it writes the change, except one: the limit on the size of a [snapshot](#432-snapshots). It checks that limit right after writing, and undoes the change if the copy is too large, as explained in [4.7.1](#471-the-transaction-of-a-call);
2. PostgreSQL checks again part of the rules, through its [constraints](#421-tables-keys-and-constraints), which it applies to every row written. They cover the values of one (1) row, the keys and the foreign keys;
3. the frontend also checks part of the rules before it sends anything, as explained below.

PostgreSQL does not check the other rules, which are of kinds such as these four (4):

1. a rule that compares the values of several rows, other than one that asks for a value to be unique, such as a [security](#211-loan-and-security) with its [modality](#232-modalities) or a payment with the dates of its security;
2. a rule that depends on the clock or on the [holiday calendar](#222-day-count-conventions-and-holiday-calendar);
3. the limit on the size of a snapshot, as listed in [4.6.3](#463-rules-of-a-security);
4. the maximum length of a decimal.

The backend checks the rules of PostgreSQL too, and before it writes, so that a request that breaks one gets an error of the API, as listed in [3.8.8](#388-errors), and not a failure of the database.

Part of the rules is also written in the contract of the API, the document that describes each operation exactly. Its schemas, the parts that describe the data, explained in [3.8.3](#383-the-contract-openapi-and-swagger), carry groups of rules such as these six (6):

1. the fields that are always required, as required properties that cannot be `null`;
2. the rules of the code and the name of a security, a modality or an index, as a pattern and a minimum and a maximum length of each text;
3. the values of each enumeration, such as the three (3) types of [event](#215-events-and-interest-periods) of a security, as the list of the values allowed;
4. the limits of the numbers of a modality that set decimal places: the least value of the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), and the least and the greatest number of places of each [cut rule](#25-cut-rules);
5. the form of a decimal and its maximum length, as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages);
6. the form of a date, as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages).

The error of a request that breaks a rule depends on whether the contract carries that rule. Each error has a status and a `type`, the field that names it, as listed in [3.8.8](#388-errors):

1. the backend checks the rules of the contract as it reads a request. A request that breaks one is malformed and gets the status 400 with the `type` `/problems/invalid-request`, which every malformed request shares, instead of a `type` that names the rule;
2. every other rule, except those of the next item, gets the status 422 with the `type` that names it, or with the one (1) `type` that every contradiction between the rules of a modality shares;
3. a code already taken gets the status 409, and so does the change or the deletion of a [locked](#447-locked-modalities-and-indexes) record, one that can no longer change because others use it. A value whose [index](#224-index-and-index-values) of the market, such as inflation, is not registered gets the status 404. One added for a date that already has a value gets the status 412.

The frontend checks at the field, before it sends anything, rules that depend only on the value of that field, such as the pattern of a code and a rate greater than $-1$. It also checks there the input limit of the modality and the range that the type of an index allows, and asks for the fields that the modality or an event makes required, such as the [contractual rate](#223-contractual-rate-and-rate-factor). Where only some values are allowed, as in an enumeration, it offers only those.

The cost of checking a rule in several places is that each copy is written apart: in a migration of the registry service, in the backend or the contract, and in the frontend. A change to a rule must therefore change every copy, and no build finds every copy left behind. The tests check the copies of the backend and of the database, but not that of the frontend, which has no tests, as explained in [5.5](#55-tests).

The [calculation service](#323-read-side-the-calculation-service) checks other rules, by which it refuses a request for a price, as listed in [4.6.5](#465-rejected-price-queries-and-calculations).

#### 4.6.2 Rules that PostgreSQL enforces

The backend checks the rules of this section before it writes, but a defect in its code, or a write made without it, could still store a wrong row. PostgreSQL therefore enforces, with its [constraints](#421-tables-keys-and-constraints), part of the rules on every row written. These rules depend only on the values of one (1) row, on the keys and on the foreign keys. They are:

1. `NOT NULL` on the columns that are always required;
2. the primary keys and the unique constraints, as explained in [4.2.1](#421-tables-keys-and-constraints) and listed for each table in [4.4](#44-registry-tables);
3. `CHECK` constraints on the values of every enumeration. For the [day count conventions](#222-day-count-conventions-and-holiday-calendar), they accept all four (4) values for the [contractual rate](#223-contractual-rate-and-rate-factor), which the contract sets, and only the three (3) with a fixed base for the [market rate](#244-unit-price-pu-and-market-rate), which a buyer requires;
4. `CHECK` constraints on the code of each [security](#211-loan-and-security), [modality](#232-modalities) and [index](#224-index-and-index-values). A code, such as `NTN-B-150531`, has from one (1) to 30 characters, each a capital letter from A to Z, a digit or a hyphen. It neither starts nor ends with a hyphen and never has two (2) hyphens in a row;
5. `CHECK` constraints on the name of each security, modality and index. A name has from one (1) to 200 characters, neither starts nor ends with a blank, and has no line break;
6. `CHECK` constraints on each [modality](#232-modalities):
   1. the [index factor application](#2252-index-factor-application) is filled if, and only if, the modality is [floating-rate](#231-categories) or [hybrid](#231-categories);
   2. a floating-rate modality is without a [contractual rate](#223-contractual-rate-and-rate-factor), and a hybrid one has one;
   3. a modality without a [source of interest](#228-compounding-factor-of-a-security), that is, a modality without a contractual rate whose index factor application is not `RATE_FACTOR`, allows no [interest payment](#215-events-and-interest-periods) and no [interest capitalization](#215-events-and-interest-periods);
   4. a [fixed-rate](#231-categories) modality without a contractual rate allows no [intermediate amortization](#214-amortizations), because it is without a contractual remuneration;
   5. the day count convention of the contractual rate is filled if, and only if, the modality has a contractual rate;
   6. the day count convention of the market rate is filled if, and only if, the modality is fixed-rate;
   7. the decimal places of each [cut rule](#25-cut-rules), which says where a calculated value is cut, are filled if, and only if, that rule is not `NONE`, the value for no cut;
   8. every number of decimal places is not negative, that of each cut rule is at most $34$, and the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), when set, is at least $2$, as explained in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule);
7. `CHECK` constraints on each [security](#211-loan-and-security):
   1. the [issue date](#212-dates) and the [compounding start date](#212-dates) are before the [maturity date](#212-dates);
   2. the [adjustment start date](#212-dates), when present, is not after the compounding start date;
   3. the contractual rate, when present, is greater than $-1$;
   4. the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE) is greater than $0$;
   5. the [index percentage](#2251-index-percentage-and-period-factor), when present, is greater than $0$;
   6. the index and the index percentage are both present or both absent;
   7. the adjustment start date requires an index;
8. `CHECK` constraints on each [event](#215-events-and-interest-periods). The [amortization fraction](#214-amortizations) is present if, and only if, the event is an `AMORTIZATION`, and it is greater than $0$ and less than $1$, since an intermediate amortization repays only part of the [face value](#213-face-value-and-face-value-at-issue-vne);
9. foreign keys, which refuse a row that refers to a record that does not exist, such as a security whose modality or index does not exist. With `ON DELETE RESTRICT`, they also refuse the deletion of a record that another row refers to, as explained in [4.2.1](#421-tables-keys-and-constraints).

The rules of the code and of the name use three (3) words in a precise sense:

1. a character is a Unicode character, so the emoji 😀 counts as one (1);
2. a blank is any character that Unicode classes as white space, such as a space or a tab;
3. a line break is a line feed, a carriage return, a next line (U+0085), a line separator (U+2028) or a paragraph separator (U+2029).

Since a code holds no lowercase letter, two (2) codes never differ only in case. The unique constraint of the code therefore works as if it ignored case, as the search of a list does, as explained in [3.8.6](#386-lists-pages-search-and-filters).

#### 4.6.3 Rules of a security

A [security](#211-loan-and-security) is valid only as a whole: its dates, its events and the rules of its [modality](#232-modalities), which all the securities of its kind share, must agree. The backend of the [registry service](#322-write-side-the-registry-service) therefore validates the whole security every time it is created or changed. When the security moves to another modality, the rules are those of the new one.

The rules of [4.6.2](#462-rules-that-postgresql-enforces), such as an [issue date](#212-dates) before the [maturity date](#212-dates), look at one (1) row and at its keys. Those below compare the values of the security with those of other records, with its own events and with a limit on its size:

1. a [fixed-rate](#231-categories) security is without an index and an [index percentage](#2251-index-percentage-and-period-factor), and a [floating-rate or hybrid](#231-categories) security has an [index](#224-index-and-index-values) and an index percentage;
2. the [contractual rate](#223-contractual-rate-and-rate-factor) is present if, and only if, the modality has a contractual rate;
3. the [adjustment start date](#212-dates) is present if, and only if, the [index factor application](#2252-index-factor-application) of the modality is `OUTSTANDING_FACE_VALUE`, as explained in [4.4.2](#442-security);
4. the [face value at issue](#213-face-value-and-face-value-at-issue-vne) (VNE), the contractual rate, the index percentage and each [amortization fraction](#214-amortizations) have no more decimal places than the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) of the modality, when it has one, as explained in [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule);
5. every [event](#215-events-and-interest-periods) is of a type that the modality allows;
6. an [interest payment](#215-events-and-interest-periods) and an [interest capitalization](#215-events-and-interest-periods) never fall on the same date, as explained in [2.4.1](#241-accrued-interest-and-kept-interest);
7. the [snapshot](#432-snapshots) of the security, serialized as JSON, does not exceed 350 KB, as explained in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys);
8. every event falls after the issue date and the [compounding start date](#212-dates), and before the maturity date;
9. the [intermediate amortizations](#214-amortizations) never repay the whole [face value](#213-face-value-and-face-value-at-issue-vne), which only the [final amortization](#214-amortizations) does. In a schedule without interest capitalization, the amortization fractions on the face value at issue (VNE) therefore add up to less than $1$. The cases that this sum leaves out are explained below;
10. the [amortization base](#214-amortizations) is present if, and only if, the [event schedule](#215-events-and-interest-periods) contains an amortization, as explained in [4.4.2](#442-security);
11. for an index of [monthly index numbers](#224-index-and-index-values), every event date and the maturity date fall on a [monthly anniversary](#2253-lag-monthly-anniversaries-and-partial-months) of the date from which the months are counted, since finmathly accepts only whole months, as explained in [2.2.5.3](#2253-lag-monthly-anniversaries-and-partial-months). That date is the adjustment start date when the [index factor](#225-index-percentage-and-index-factor) multiplies the [outstanding face value](#216-outstanding-face-value-vne) (VNe), and the compounding start date when it multiplies the [rate factor](#223-contractual-rate-and-rate-factor);
12. when the convention of the contractual rate is [business days over 2 times the semiannual interest period](#222-day-count-conventions-and-holiday-calendar), every [interest period](#215-events-and-interest-periods) lasts exactly six (6) months, from a monthly anniversary to the sixth one after it, as explained in [2.2.2](#222-day-count-conventions-and-holiday-calendar). The anniversaries are taken from the date from which the months are counted, for an index of monthly index numbers, or from the compounding start date otherwise.

The sum of rule 9 leaves out two (2) cases:

1. a fraction on the outstanding face value (VNe) is already less than $1$, so it needs no sum;
2. in a schedule with interest capitalization, the sum alone no longer tells whether the face value is repaid, because an interest capitalization changes the outstanding face value (VNe), and positive interest raises it, as explained in [2.4.2](#242-payment-schedule). That check is made later, by the [calculation service](#323-read-side-the-calculation-service), when it calculates a price: it refuses a calculation that would leave the outstanding face value (VNe) zero or negative, as listed in [4.6.5](#465-rejected-price-queries-and-calculations).

#### 4.6.4 Rules of modalities, indexes and index values

This section lists the rules that keep three (3) kinds of record valid, since a price is calculated from them. A [modality](#232-modalities) is the set of rules shared by a kind of [security](#211-loan-and-security). An [index](#224-index-and-index-values) is an indicator of the market, such as inflation, and an index value is what it is worth on one (1) [reference date](#224-index-and-index-values).

PostgreSQL does not check some of their rules in full, such as one that depends on the clock, so the backend of the [registry service](#322-write-side-the-registry-service) checks them. Besides those of [4.6.2](#462-rules-that-postgresql-enforces) and those on the form of a decimal or a date, as explained in [3.9.1](#391-values-in-the-api-and-in-the-messages), there are four (4):

1. a modality or an index is changed or deleted only while it is not locked, that is, while no other record references it, as explained in [4.4.7](#447-locked-modalities-and-indexes). PostgreSQL refuses only the deletion;
2. the [reference date](#224-index-and-index-values) of an [index value](#224-index-and-index-values) is the first day of a month for a [monthly index number](#224-index-and-index-values) and a business day for a [daily rate](#224-index-and-index-values), as explained in [2.2.4](#224-index-and-index-values). Its value is greater than $0$ for a monthly index number and greater than $-1$ for a daily rate;
3. the reference date of a daily rate falls inside the years that the [holiday calendar](#222-day-count-conventions-and-holiday-calendar) covers, because outside them the registry service cannot tell whether that date is a business day;
4. the reference date of an index value is not in the future, in the time of Brasília. A daily rate is for a day up to today, and a monthly index number for a month before the current one. A value is known only once it is published, as explained in [2.2.4](#224-index-and-index-values), and finmathly does not project values.

A correction of an index value can change its value and nothing else. The index and the reference date are in the path of the correction, as explained in [3.8.5](#385-rest-resources-and-the-names-of-their-fields), and its body carries only the value.

That limit protects the copy that the [calculation service](#323-read-side-the-calculation-service) keeps in its own database, [DynamoDB](#45-calculation-tables-items-partition-keys-and-sort-keys). There, the index and the date together identify each value. A correction that changed one of them would add a second value to the copy and leave the wrong one in place.

#### 4.6.5 Rejected price queries and calculations

The [calculation service](#323-read-side-the-calculation-service) refuses what it cannot calculate, instead of answering with a wrong price. Its rules are about the [price query](#323-read-side-the-calculation-service), which names a [security](#211-loan-and-security) and a [calculation date](#212-dates) and may carry a [market rate](#244-unit-price-pu-and-market-rate). The service rejects a request, before it calculates, when:

1. the calculation date is before the [issue date](#212-dates) or the [compounding start date](#212-dates), or not before the [maturity date](#212-dates);
2. the security is indexed to a [monthly index number](#224-index-and-index-values) and the calculation date is not a [monthly anniversary](#2253-lag-monthly-anniversaries-and-partial-months);
3. a market rate, which asks for a [unit price](#244-unit-price-pu-and-market-rate) (PU), comes for a security that is not [fixed-rate](#231-categories);
4. a request without a market rate, which asks only for the [par unit price](#243-par-unit-price-pu-par) (PU par), names a fixed-rate security without a [contractual rate](#223-contractual-rate-and-rate-factor), which has no par unit price (PU par);
5. the market rate is less than or equal to $-1$;
6. the market rate has more decimal places than the [input limit](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) of the [modality](#232-modalities) of the security allows.

A malformed request and a security that the service does not hold are refused before these rules, with the errors of [3.8.8](#388-errors).

It also stops a calculation, and returns an error, when:

1. the calculation needs an [index value](#224-index-and-index-values) that the calculation service does not hold. That value is not yet published, or it was published but never registered, or it was registered but has not yet reached the calculation service, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue);
2. a count of [business days](#222-day-count-conventions-and-holiday-calendar), by a [day count convention](#222-day-count-conventions-and-holiday-calendar) or by the [index factor](#225-index-percentage-and-index-factor) of a [daily rate](#224-index-and-index-values), needs a date outside the years that the [holiday calendar](#222-day-count-conventions-and-holiday-calendar) covers;
3. an [intermediate amortization](#214-amortizations) that the calculation processes would leave the [outstanding face value](#216-outstanding-face-value-vne) (VNe) zero or negative, or the [debt](#241-accrued-interest-and-kept-interest) negative. A [compounding factor of the security](#228-compounding-factor-of-a-security) less than $1$, an [interest capitalization](#215-events-and-interest-periods) or the [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) can cause it, as explained in [2.4.2](#242-payment-schedule);
4. a [period factor](#2251-index-percentage-and-period-factor) of the index is less than or equal to $0$;
5. a factor by which the calculation divides becomes $0$ after the intermediate cut rule.

### 4.7 Transactions

One (1) change can take several writes. A change to a [security](#211-loan-and-security), for example, writes the security, its [events](#215-events-and-interest-periods) and a new row of its history, and a failure between two (2) of these writes would leave the change half saved. A [transaction↗](https://www.postgresql.org/docs/current/tutorial-transactions.html) prevents that. It is a group of operations that a database applies as a whole or not at all.

While a transaction runs, nobody else sees what it has written. It ends in one (1) of two (2) ways: (i) a commit, which makes all its operations permanent and visible at once; or (ii) a rollback, which undoes them all, as if the transaction had never started.

The [registry service](#322-write-side-the-registry-service) handles each call of its API in a transaction, as explained in [4.7.1](#471-the-transaction-of-a-call). Two (2) of these transactions can need the same row at the same time, and a row lock makes them take turns, as explained in [4.7.2](#472-row-locks-and-the-isolation-level).

The registry service also sends copies of the securities and of the [values of the indexes](#224-index-and-index-values) to the [calculation service](#323-read-side-the-calculation-service), which calculates the prices. The part that sends these copies, the [relay](#332-solution-the-outbox-and-the-relay), works in transactions too, one (1) for each round of sending.

The calculation service needs no transaction, because it stores each [snapshot](#432-snapshots) with a single write in its own database, [DynamoDB](#348-databases-backups-and-restore). One (1) write cannot be left half done. A condition on that write keeps an older snapshot from replacing a newer one, as explained in [3.2.5](#325-idempotency-message-order-and-the-dead-letter-queue).

#### 4.7.1 The transaction of a call

A call of the API that failed halfway could leave a change half saved, such as a [security](#211-loan-and-security) without its events. The [registry service](#322-write-side-the-registry-service) therefore handles each call in one (1) [transaction](#47-transactions). This section follows a call through its transaction, and ends with two (2) cases that need a second transaction and with what the response needs.

Some checks come before the transaction, so a call that one (1) of them refuses never reaches the database:

1. the service checks the [access token](#3103-access-token-jwt-refresh-token-and-id-token), as explained in [3.10.7](#3107-check-of-the-access-token);
2. it reads the parts of the call, such as its path and its body, against the [contract of the API](#383-the-contract-openapi-and-swagger);
3. it checks that a `PUT` carries its condition, as explained in [3.8.7](#387-changes-optimistic-locking-and-idempotency): that the record is still at the version that the user read or, for a new [index value](#224-index-and-index-values), that its date has no value yet;
4. for a new [modality](#232-modalities), it also checks its rules, as it reads the body.

A call that changes a record then does, inside its transaction, the steps that its change needs, in this order:

1. it reads the record that it changes or deletes with a [row lock](#472-row-locks-and-the-isolation-level), which keeps other transactions from changing that record before this one ends. A value of an [index](#224-index-and-index-values) of the market, such as inflation, belongs to the record of its index, and the transaction reads that record with a row lock too. A call that creates a record has none yet to read;
2. for a modality or an index, it checks that the record is not locked, that is, that no other record references it, as explained in [4.4.7](#447-locked-modalities-and-indexes);
3. for a `PUT`, it checks that the condition holds;
4. it checks the other rules of [4.6](#46-validations) on the data of the change, except the one that step 5 checks. For a security, it first reads its modality and its index, with a row lock on each, so that neither changes before the transaction ends;
5. it saves the record or deletes it. A new version of a security or of an index value also gets a row in its history table, with its [snapshot](#432-snapshots). That table is the [outbox](#33-transactional-outbox), from which another part of the service, the [relay](#332-solution-the-outbox-and-the-relay), later sends each snapshot. The size of the snapshot of a security, at most 350 KB, is checked only here. The snapshot carries the new version number, which exists only once the security is written.

If a step fails, such as a rule that the change breaks, the transaction rolls back, and the call answers with the [error](#388-errors) of that step. A change is therefore never half saved: a security or an index value never gets a new version without the snapshot that carries it to the [calculation service](#323-read-side-the-calculation-service), which is the atomicity of [3.1.3](#313-consistency).

Two (2) calls can also race over a row that does not exist yet, which no row lock can hold. It happens in two (2) cases: (i) two (2) calls give the same code to two (2) records of one (1) kind, by creating them or by changing their code; or (ii) two (2) calls add the value of the same index on the same date. Both calls find the code or the date free, and the unique constraint of PostgreSQL refuses the second one when it saves, so its transaction rolls back.

The service then reads, in a second transaction, the record that the first call saved, and answers with the error that the second call would have received had it come later. That is the status 409 of a code already taken, or the status 412 of a value that already exists.

The response is written after the transaction has ended, so the transaction must read everything that the response needs. The service reads its database through [JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations). In finmathly, JPA completes the objects that it read only while the transaction is open, so afterwards they cannot bring anything that the transaction left unread.

A call that returns one (1) security therefore reads it whole inside the transaction, with its modality, its index and its [event schedule](#215-events-and-interest-periods). The response carries only the id of the modality, but the whole modality is needed. The class that holds the attributes of a security, `SecurityAttributes`, refuses attributes that break a rule of the modality. The service creates an object of that class also to write the response, so the check runs again there.

#### 4.7.2 Row locks and the isolation level

Two (2) calls can arrive at the same time, each in a [transaction](#47-transactions) of its own, and a rule that each one checks alone can then be broken by the two together. A row lock prevents that, by making one of them wait.

Take two (2) calls about one (1) [modality](#232-modalities). One (1) call changes the modality, after it checks that no [security](#211-loan-and-security) references it. The other creates a security under the same modality, after it checks the security against the rules of that modality. Both checks pass, and the registry would keep a security that was never checked against the rules that its modality now has.

A [row lock↗](https://www.postgresql.org/docs/current/explicit-locking.html#LOCKING-ROWS) is a hold that a transaction takes on a row, when it changes the row or asks for the lock while reading it, and keeps until the transaction ends. A transaction that asks for a lock that conflicts with one already held waits for the other transaction to end, and then sees what that transaction saved.

What it then sees follows from the isolation level of the [registry service](#322-write-side-the-registry-service), the rule that says what one (1) transaction sees of the others while they run. The registry service keeps the level that PostgreSQL uses by default, [read committed↗](https://www.postgresql.org/docs/current/transaction-iso.html#XACT-READ-COMMITTED), which has two (2) effects here:

1. a `SELECT` that waited for a row lock returns the row as the transaction that held the lock left it, and not as it was when the `SELECT` started;
2. each later statement of the same transaction sees everything that was already saved when that statement starts, the changes of the transaction that held the lock included.

The registry service asks for a row lock by adding a clause to the `SELECT` that reads the row, and uses three (3) of them:

1. `FOR NO KEY UPDATE` is the lock of a transaction that will change the row. Only one (1) transaction holds it on a row at a time. A call that changes or deletes a record takes it on the row of that record. When the call deletes the row, or changes a unique column of it, such as the code, PostgreSQL then takes `FOR UPDATE`, the third lock below;
2. `FOR SHARE` is the lock of a transaction that only needs the row to stay as it is. Many transactions hold it on a row at the same time, but none takes `FOR NO KEY UPDATE` on that row while another holds `FOR SHARE`, and the other way round. An example is a security, which takes its rules from a [modality](#232-modalities) and may follow an [index](#224-index-and-index-values) of the market, such as inflation. A call that creates or changes a security takes the lock on the rows of these two (2), and a call that adds or corrects an [index value](#224-index-and-index-values) takes it on the row of its index;
3. `FOR UPDATE` is the strongest lock, which conflicts with every other. The [relay](#332-solution-the-outbox-and-the-relay) takes it on the rows that it is about to send. It uses the option `SKIP LOCKED`, which makes a transaction skip the rows that another holds, in place of waiting for them, so two (2) relays never take the same row at the same time.

In the example above, the two (2) calls ask for locks that conflict on the row of the modality, so one (1) of them waits for the other. If the change to the modality comes first, the security is checked against the new rules, because the row that it waited for comes back as changed, the first effect above. If the security comes first, the change is refused, as explained in [4.4.7](#447-locked-modalities-and-indexes), because its search for securities, a later statement, already finds the one just saved, the second effect.

PostgreSQL also takes locks by itself, but they would not prevent the problem of the example. When the new security is saved, PostgreSQL takes a fourth lock, `FOR KEY SHARE`, on the row of its modality, because the [foreign key](#421-tables-keys-and-constraints) of the security refers to that row. That lock protects only the key of the row. The change of a rule of the modality leaves that key as it is, and takes `FOR NO KEY UPDATE`. The two do not conflict, so neither call would wait for the other.

That is why the call that creates the security asks for `FOR SHARE`, which does conflict.

A row lock is not the lock of a modality or of an index, explained in [4.4.7](#447-locked-modalities-and-indexes). That lock is a business rule, which refuses to change or delete a record that others reference, for as long as they reference it. A row lock lasts only until its transaction ends, and only makes two (2) transactions take turns.

A row lock does not replace the [optimistic locking](#387-changes-optimistic-locking-and-idempotency) either, the check of the version that the user read, and the two (2) work together. When two (2) users change the same record at the same time, the row lock makes their calls take turns. The version check then refuses the second call, because the version that its user read is no longer the current one.

Without the row lock, both calls could check the version before either saved. The second save would then be refused by [JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations), which writes a change only where the row still holds the version that it read. The call would answer with the status 500, in place of the status 412 that tells the user who saved first.

## 5. Software design

Software design deals with how the code inside each service is organized: its classes, methods, names and tests. This section follows the five (5) steps of [strategic programming](#11-strategic-programming), from the quality that is wanted to the pattern that helps to reach it:

1. the [quality requirements](#51-quality-requirements) of the code;
2. the symptoms of [complexity](#52-complexity), which works against [maintainability](#511-maintainability), the central one of those requirements;
3. the causes of those symptoms, also in [5.2](#52-complexity);
4. the [principles](#53-principles) that remove those causes;
5. the [design patterns](#54-design-patterns) that apply some of these principles. A pattern appears only where a principle is applied through one.

The last part of the section describes the [tests](#55-tests) that protect the code.

### 5.1 Quality requirements

A quality requirement is a property that the code must have besides doing its work, and it guides each decision of design: of two (2) solutions that work, the better one serves these properties more. The code of finmathly has four (4):

1. maintainability, that the code is easy to understand and to change. It is the central one because the code is generated with the help of AI and read in full by a person, who must understand it and approve it before it is merged, as explained in [1.3](#13-review-of-the-code);
2. testability, that each part of the code can be tested on its own. It serves both maintainability and correctness, as explained in [5.1.2](#512-testability);
3. correctness, that each price is what the formulas of [section 2](#2-business-domain-fixed-income-mathematics) give, cut at the decimal places that its [cut rules](#25-cut-rules) set. It follows from the purpose of the code, which is to calculate those prices;
4. efficiency, an adequate use of time and memory. It comes after the other three.

#### 5.1.1 Maintainability

Maintainability combines two (2) parts: (i) analysability, meaning that the code is easy to understand; and (ii) modifiability, meaning that it is easy to change without breaking something else.

What works against both is [complexity](#52-complexity), anything in the structure of the software that makes it hard to understand and change. It shows through three (3) symptoms and has two (2) causes, dependencies and obscurity. Most of the [principles](#53-principles) of [section 5](#5-software-design) remove those causes.

#### 5.1.2 Testability

Testability means that each part of the code can be tested on its own. A test that needs only the part it checks is fast, and when it fails, it points to that part. The price calculation of finmathly is an example: it reads no database and parses no JSON, so a test of a formula needs neither.

The calculation still needs data that the service stores. It comes from [snapshots](#432-snapshots), copies of the [securities](#211-loan-and-security) and of the values of the indexes that they follow, such as inflation. The [calculation service](#323-read-side-the-calculation-service) keeps them in [DynamoDB](#348-databases-backups-and-restore), its database. The calculation reaches them only through two (2) interfaces, without knowing that DynamoDB exists: (i) `SecuritySnapshotReader`, for the securities, as explained in [5.3.7.5](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules); and (ii) `IndexValueReader`, for the [index values](#224-index-and-index-values), as explained in [5.4.2](#542-repository). The tests give the calculation other implementations of those interfaces, which keep the snapshots in memory, so the tests can run without a database.

Testability serves two (2) of the other requirements:

1. [correctness](#513-correctness-and-decimal-numbers), because the tests check the prices against reference values of the [Treasury](#212-dates), which issues the bonds of the Brazilian federal government;
2. [maintainability](#511-maintainability), because the tests make a change safe, as explained in [5.3.9](#539-refactoring-protected-by-tests).

#### 5.1.3 Correctness and decimal numbers

Correctness means that each price is what [section 2](#2-business-domain-fixed-income-mathematics) gives, through its formulas and its [cut rules](#25-cut-rules), which say how a value is rounded or truncated. That price may differ from the official one in its last decimal places, as explained in [2.5.3](#253-difference-from-the-official-price). Several choices serve correctness directly:

1. [precise names](#533-precise-and-consistent-names), so that a count of [business days](#222-day-count-conventions-and-holiday-calendar), without weekends and holidays, is never taken for a count of all days;
2. [errors](#536-errors-defined-out-of-existence-early-failure-and-messages) that are either made impossible or reported at once;
3. [tests](#55-tests) built on reference values published by the [Treasury](#212-dates);
4. `BigDecimal`, the Java type for decimal numbers, for every amount and rate, as explained below.

`BigDecimal` keeps a decimal number with the digits it is written with, such as $0.29$. The Java type `double` keeps a binary approximation of it, $0.28999999999999998$. Truncated at two (2) places, that approximation becomes $0.28$, when the right value is $0.29$.

With `BigDecimal`, the code must limit the digits of some results. A division needs a limit, because a division such as 1/365 never ends. A product needs one, because it can have as many digits as its two (2) factors together, so a chain of products grows with each one.

The limit is the working precision of [2.5.2](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), $34$ significant digits. Java offers it as [`MathContext.DECIMAL128`↗](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/MathContext.html#DECIMAL128), the precision of the decimal128 format. Each product and division that the calculation makes keeps this precision, as the division shown in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract) does, and so does each sum that adds values of the calculation, as the sum shown in [5.3.4](#534-functions-that-do-one-thing) does. A sum or a subtraction with $1$, such as $1 + i$ in the [compounding factor](#221-compound-interest-and-effective-annual-rates) of a rate $i$, is made without that limit, so it keeps every digit of the other value.

A result that is limited or cut may be a tie, a value exactly halfway between the two (2) nearest ones that can be kept. A tie is broken in one (1) of two (2) ways:

1. at the thirty-fourth (34th) digit, `MathContext.DECIMAL128` uses `HALF_EVEN`, which keeps the neighbor whose last digit is even;
2. at the places of a [cut rule](#25-cut-rules) that rounds, the code uses `RoundingMode.HALF_UP`, the tie rule that [2.5.1](#251-rounding-and-truncation) sets, which keeps the neighbor farther from zero.

`BigDecimal` cannot calculate a fractional power, such as the compounding factor $(1 + i)^n$ over a [term in years](#221-compound-interest-and-effective-annual-rates) of $n = 124/252$, which is 124 business days in a year of 252. Each one comes from the [big-math↗](https://github.com/eobermuhlner/big-math) library, with the same precision of $34$ digits.

#### 5.1.4 Efficiency

Efficiency means an adequate use of time and memory. Its principle is to [optimize only after measuring↗](https://en.wikipedia.org/wiki/Program_optimization#When_to_optimize): the code is first made correct and clear, and only a part that a measurement shows to be slow is optimized. The use of `BigDecimal` is an example of this priority: it is slower than `double`, but with `double` a truncation at two (2) places turns $0.29$ into $0.28$, as explained in [5.1.3](#513-correctness-and-decimal-numbers).

### 5.2 Complexity

Complexity is anything in the structure of software that makes it hard to understand and change. The framework used here is the one of John Ousterhout, from *A Philosophy of Software Design*, cited in [1.1](#11-strategic-programming). This section gives steps 2 and 3 of [strategic programming](#11-strategic-programming) for the code: the symptoms that show [maintainability](#511-maintainability) is missing, and their causes. It ends with one (1) rule of the code taken through the five (5) steps.

Complexity is incremental: each shortcut adds a little, and none seems to matter alone. Tactical programming, which only makes the current change work, therefore adds complexity without anyone noticing. Strategic programming avoids it by investing a little in the design at every change, as explained in [1.1](#11-strategic-programming).

Complexity shows through three (3) symptoms:

1. change amplification, when a simple change requires edits in many places;
2. cognitive load, how much a developer needs to know in order to make a change;
3. unknown unknowns, when it is not even clear what must be known or changed. They are the worst of the three, because nothing warns the developer that something is missing.

The symptoms have two (2) causes:

1. dependencies exist when a piece of code cannot be understood or changed on its own. They produce change amplification and cognitive load. They cannot all be avoided, so the aim is to keep them few, concentrated and evident;
2. obscurity exists when important information is not visible, for example behind a vague name or an unexplained rule. It produces unknown unknowns and cognitive load.

Take a rule about a [security](#211-loan-and-security). The securities of one (1) kind share their rules, which are kept in a record called [modality](#232-modalities). One (1) of these rules says which [event types](#215-events-and-interest-periods) the modality allows, that is, what may happen to its securities on a date, such as an [interest payment](#215-events-and-interest-periods). The steps of [strategic programming](#11-strategic-programming) lead from the attribute wanted to the place of that rule:

1. the attribute wanted is modifiability, part of [maintainability](#511-maintainability);
2. the symptom would be change amplification. If the rule were repeated in `if` statements throughout the code, a new event type would require editing every copy;
3. the cause would be a scattered dependency, since every copy would depend on the three (3) boolean columns of the modality that say which event types it allows, as explained in [4.4.1](#441-modality);
4. the principle that removes the cause is [behavior with its data](#532-high-cohesion-low-coupling-and-behavior-with-its-data). The method `Modality.allows` applies it: it keeps the rule in the class that holds those columns;
5. no design pattern is needed.

### 5.3 Principles

Most of the principles of this section remove one (1) of the two (2) causes of [complexity](#52-complexity). They start at the scale of a whole module and end with the tests that make it safe to apply them. By the cause that each one removes:

1. dependencies, when one (1) piece of code cannot be understood or changed without another, are removed or concentrated by [deep modules and information hiding](#531-deep-modules-and-information-hiding), by [cohesion, low coupling and behavior with its data](#532-high-cohesion-low-coupling-and-behavior-with-its-data), and by the five (5) principles known as [SOLID](#537-solid);
2. obscurity, when important information is not visible, is removed by [precise names](#533-precise-and-consistent-names), by [functions that do one (1) thing](#534-functions-that-do-one-thing) and by the few [comments](#535-comments-that-say-what-the-code-cannot) that finmathly allows.

The other three (3) have another role:

1. [errors defined out of existence](#536-errors-defined-out-of-existence-early-failure-and-messages) are those that the design makes impossible, and this principle serves correctness;
2. [simplicity](#538-simplicity-simple-design-kiss-and-yagni) keeps the other principles from being applied where nothing needs them;
3. [refactoring](#539-refactoring-protected-by-tests) is how all of them are applied.

#### 5.3.1 Deep modules and information hiding

Whoever changes a system has to understand what the change touches, and the less each part shows of itself, the less there is to understand. That is what deep modules and information hiding are for.

A module is any unit of code with an interface, what other code must know to use it, and an implementation, the code that does its work. A method, a class, a package and a whole service are all modules. A deep module hides a lot of work behind a small interface, so its user learns little and gets much. A shallow module has an interface almost as complex as what it does, and therefore hides little.

[Information hiding↗](https://en.wikipedia.org/wiki/Information_hiding), a principle introduced by David Parnas, means that each module hides its internal decisions from the others. Its opposite is information leakage, which happens when the same decision is reflected in several modules, so that changing it requires changing all of them, the change amplification of [5.2](#52-complexity).

Information hiding is related to encapsulation, which a developer knows from classes with private fields, but the two are not the same. Encapsulation is a means, keeping data and methods out of reach. Information hiding is the end: that a decision, such as how the days of a term are counted, can change without the other modules noticing.

Deep modules exist at every scale. At the scale of the system, the [calculation service](#323-read-side-the-calculation-service) is a deep module, because its API hides all of the mathematics behind a few operations. Inside it, the class `PriceCalculator` is one too. `PriceService`, which answers a price query, finds the copy of the [security](#211-loan-and-security), a `SecuritySnapshot`, and calls the method `calculate` with it, a date and, when the query has one, a [market rate](#244-unit-price-pu-and-market-rate). That single call hides the work of classes such as these, some of which are examples in [section 5](#5-software-design):

1. `SecurityFactors` gives the [factors](#228-compounding-factor-of-a-security) of that security, the numbers by which its value grows between two (2) dates. One (1) of them, the [index factor](#225-index-percentage-and-index-factor), comes from an index such as inflation, and for it the class asks `IndexFactorCalculators` for the calculator of the [index value type](#224-index-and-index-values) of that index;
2. `PaymentSchedule` goes through the [events](#215-events-and-interest-periods) of the security, such as its [interest payments](#215-events-and-interest-periods), in date order and applies each one to a `PaymentScheduleState`. This state holds what is still to be repaid, the [kept interest](#241-accrued-interest-and-kept-interest) and the payment of the event;
3. `ParUnitPriceComponents` holds the values of the formula of the [par unit price](#243-par-unit-price-pu-par) (PU par), what the issuer owes for one (1) unit on a date, and calculates it;
4. when there is a market rate, `PriceCalculator` itself takes the payments that come after the [calculation date](#212-dates), and has the class `Payment` bring each one to its value on the calculation date. It then adds up the results and [cuts](#25-cut-rules) the sum to its decimal places. What results is the [unit price](#244-unit-price-pu-and-market-rate) (PU), what a buyer pays for one (1) unit.

A method that only called `calculate` with the same parameters would be the opposite, a shallow module: one (1) more interface to learn, with nothing hidden behind it.

Some leakages cannot be avoided. The two (2) services of finmathly share no code, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue), so both know, for example:

1. the [layouts of the snapshots](#433-changes-to-the-layout-of-a-snapshot). They are made explicit, as an agreement between the two (2) services;
2. the format of the list of national holidays, which both read to tell a business day. The list itself is one (1) file that the build copies into both services;
3. some rules of the domain, with a copy in each service, such as the rule of which event ends an [interest period](#215-events-and-interest-periods), as explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

#### 5.3.2 High cohesion, low coupling and behavior with its data

Where a behavior lives decides how many places a change to it reaches. Two (2) measures describe it. [Cohesion↗](https://en.wikipedia.org/wiki/Cohesion_(computer_science)) is how much the parts of one (1) module belong together: it is high when what changes together stays together. The class `HolidayCalendar` is an example, since it holds the holidays and the years that they cover, and a new list that covers other years changes both.

[Coupling↗](https://en.wikipedia.org/wiki/Coupling_(computer_programming)) is how much one (1) module depends on another, and it is kept low. The two (2) services of finmathly are an example: the [calculation service](#323-read-side-the-calculation-service) never calls the registry API, and reads only its own database, as explained in [3.2.3](#323-read-side-the-calculation-service).

One (1) principle serves both: behavior lives with the data it uses. The data and the code that must change with it are then in one (1) module, which raises cohesion, and the other modules need not know that data, which lowers coupling.

An example comes from the [securities](#211-loan-and-security). The rules of each kind of security are in a record called [modality](#232-modalities). One question about it is whether it allows a type of event, such as an [interest payment](#215-events-and-interest-periods). The answer depends on three (3) boolean columns of the modality, as explained in [4.4.1](#441-modality), so its method, `allows`, is in the class that holds them, `Modality`. The annotations `@Entity` and `@Table` say in which table [JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations) stores the objects of the class, and `VersionedEntity` holds what every record that a user changes has, such as the version:

```java
@Entity
@Table(name = "modality")
public class Modality extends VersionedEntity {

    // ...

    private boolean allowsInterestPayment;
    private boolean allowsAmortization;
    private boolean allowsInterestCapitalization;

    // ...

    public boolean allows(EventType type) {
        return switch (type) {
            case INTEREST_PAYMENT -> allowsInterestPayment;
            case AMORTIZATION -> allowsAmortization;
            case INTEREST_CAPITALIZATION -> allowsInterestCapitalization;
        };
    }

    // ...
}
```

The class that needs the answer only asks. When a security is registered or changed, the class `SecurityAttributes` of the [registry service](#322-write-side-the-registry-service) calls `allows` for each event, and rejects the security when the modality does not allow the type of one, as explained in [4.6.3](#463-rules-of-a-security):

```java
public record SecurityAttributes(/* ... */) {
    // ...
    private void requireEventsThatTheModalityAllowsInsideTheTerm() {
        for (Event event : eventSchedule.events()) {
            // ...
            if (!modality.allows(event.getEventType())) {
                // Rejects an event not allowed.
            }
            // ...
        }
    }
    // ...
}
```

Thus `SecurityAttributes` does not know the three (3) columns. Without the principle, `SecurityAttributes` would read them itself and decide, and it would have to change with them. A method that works more with the data of another class than with its own shows [feature envy↗](https://www.informit.com/articles/article.aspx?p=2952392&seqNum=9), and it usually belongs in that other class.

#### 5.3.3 Precise and consistent names

A [name↗](https://en.wikipedia.org/wiki/Naming_convention_(programming)) must be precise: where a reader meets it, it must leave only one (1) meaning. A variable called `days`, in a method that handles both [business days](#222-day-count-conventions-and-holiday-calendar) and [calendar days](#222-day-count-conventions-and-holiday-calendar), would leave open which one it counts. Both are integers, so a wrong guess compiles and silently produces a wrong price. The name `businessDays` leaves no doubt.

Factors and rates need the same care. A factor is a number that multiplies a value to make it grow or shrink over a time, and one taken for another also compiles and gives a wrong price. finmathly has several kinds of factor (such as the [compounding](#221-compound-interest-and-effective-annual-rates), [discounting](#221-compound-interest-and-effective-annual-rates), [rate](#223-contractual-rate-and-rate-factor), [index](#225-index-percentage-and-index-factor), [adjustment](#226-adjustment-factor-and-monetary-adjustment) and [period](#2251-index-percentage-and-period-factor) factors) and three (3) rates (the [contractual rate](#223-contractual-rate-and-rate-factor), the [market rate](#244-unit-price-pu-and-market-rate) and the [daily rate](#224-index-and-index-values) of an index). Wherever only one (1) of them is meant and another could be taken for it, the backend says `compoundingFactor` or `indexFactor`, and `contractualRate` or `marketRate`, instead of just `factor` or `rate`.

The full name is the rule. A short name is allowed where the context leaves a single meaning, such as inside a class that handles one (1) kind of day, factor or rate. It is also allowed where the code serves every kind, such as the method that calculates a compounding factor from any rate. Once the value of one (1) kind leaves that context, it usually takes the full name again.

A name must also be consistent: the same concept always has the same name, the one given in the [domain](#2-business-domain-fixed-income-mathematics), or its short form where the context allows it.

The reverse holds too: no name may have two (2) meanings in the same context. A reader who recognizes a word does not stop to check it, so nothing warns that reader of the second meaning, and the ambiguity becomes an [unknown unknown](#52-complexity). Whenever a new concept arrives, its name is therefore checked against the names already in use.

The word "base" shows these rules at work. In the domain, it means two (2) things:

1. the value of which an [amortization](#214-amortizations), a repayment of a part of the [face value](#213-face-value-and-face-value-at-issue-vne), takes a fraction;
2. the number of days that make a year in a [day count convention](#222-day-count-conventions-and-holiday-calendar).

Outside the day count conventions, the backend therefore never says just `base`, and names the first meaning with `amortizationBase`, as in `amortizationBaseValue`. The second meaning lives only inside the conventions, which name it in their types, `DaysOverFixedBase` and `DaysOverPeriodBase`, as shown in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract).

Rules that apply everywhere are stated once, as project rules, instead of being repeated in every name. Since all rates are decimals, as explained in [2](#2-business-domain-fixed-income-mathematics), no name needs to say so.

#### 5.3.4 Functions that do one thing

A function that mixes a formula with the details of each of its values forces the reader to understand everything at once. A good [function does one (1) thing↗](https://www.ciscopress.com/content/images/9780132350884/samplepages/9780132350884.pdf#page=8), at one (1) level of abstraction, so that the reader sees the whole idea first and each detail only when needed.

The calculation of the [par unit price](#243-par-unit-price-pu-par) (PU par), what the issuer owes for one (1) unit of a [security](#211-loan-and-security) on a date, is an example. Its formula is the [adjusted face value](#227-adjusted-face-value-vna) (VNA) multiplied by the [compounding factor](#228-compounding-factor-of-a-security), plus the [kept interest](#241-accrued-interest-and-kept-interest). When a part of the [face value](#213-face-value-and-face-value-at-issue-vne) is repaid early, the interest that this part had earned may not be paid with it, and the kept interest is that unpaid amount.

The class `ParUnitPriceComponents` holds the values of that formula. It is a record of Java, a class whose values do not change once it is created. Its method `parUnitPrice` reads like the formula. It receives a `SecuritySnapshot`, the data of the security, which also says at how many decimal places each value is cut:

```java
public record ParUnitPriceComponents(
        // ...
        BigDecimal adjustedFaceValue,
        // ...
        BigDecimal compoundingFactor,
        BigDecimal keptInterest) {

    // ...

    public BigDecimal parUnitPrice(SecuritySnapshot snapshot) {
        BigDecimal accruedValue = snapshot.intermediateCut().apply(adjustedFaceValue.multiply(compoundingFactor, MathContext.DECIMAL128));
        return snapshot.cutByOutputRule(accruedValue.add(keptInterest, MathContext.DECIMAL128));
    }
}
```

The first line of the method makes the product, at the [working precision](#513-correctness-and-decimal-numbers) of `MathContext.DECIMAL128`, and cuts it by the intermediate [cut rule](#25-cut-rules), the one for the values in the middle of a calculation. The second adds the kept interest and cuts the price by the [output cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule), the one for the result. Both lines stay at the level of the formula. Details such as counting [business days](#222-day-count-conventions-and-holiday-calendar), or applying the [index percentage](#2251-index-percentage-and-period-factor) to each daily variation of the DI rate, an index published for each business day, live in the classes that calculate each value. A reader therefore understands the whole formula in two (2) lines, and goes down into the details only when needed.

On the size of functions, two (2) authors disagree. [Robert C. Martin↗](https://en.wikipedia.org/wiki/Robert_C._Martin) argues for very small functions, while Ousterhout, the author of the framework of [5.2](#52-complexity), warns that splitting too much produces shallow functions, which force the reader to jump between them to follow a single idea.

finmathly reconciles the two by splitting a function when the extracted part has its own domain concept, with a domain name. An example is the method `adjustedFaceValue`, of the class [`PaymentScheduleState`](#531-deep-modules-and-information-hiding). It multiplies the [outstanding face value](#216-outstanding-face-value-vne) (VNe), what is still to be repaid, by the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment), and cuts the product. The result, though, is a concept of the domain, the [adjusted face value](#227-adjusted-face-value-vna) (VNA). A helper called `multiplyValues` would name no concept, so a multiplication without a concept of its own stays inline.

#### 5.3.5 Comments that say what the code cannot

finmathly writes no [comment↗](https://en.wikipedia.org/wiki/Comment_(computer_programming)) by default. A comment can become false when the code changes and nobody updates it, and it then misleads whoever reads it. A comment is therefore an exception, allowed only when it is strictly necessary, that is, when the code cannot be made clear enough to say what is needed.

Two (2) reasons set that default. The first is that a comment goes stale. A comment that says what the code already says is a second copy of it, and nothing checks the copy: the compiler and the tests check the code and never its comments. As the code changes, the copy ends up contradicting it.

The second reason is that a comment does not change what the program does, because only the code runs. A reader who trusts a stale comment and skips the code is therefore wrong about what the program does. An AI that reads the file may make the same mistake, since it takes the comment as part of the context it works from.

[CodeCrash↗](https://arxiv.org/abs/2504.14119) measured this effect on seventeen (17) language models: when comments that contradict the code were added to it, the models relied on them. Their accuracy in predicting the output of the code fell by 24.3% on average when they answered at once, and by 14.9% when they reasoned step by step before answering.

Practitioners report the same effect. [A post↗](https://dev.to/newellpaul/comments-considered-harmful-3oc2) describes a small test, of ten (10) runs of each of four (4) models on each of two (2) files. One (1) of the models, asked to fix any inconsistency in a file with a stale comment, reverted a change of permissions in every run. [Another↗](https://tianpan.co/blog/2026/04/26/ai-comments-rot-faster-than-code) explains that a comment that paraphrases the code is a second specification, which drifts from the first. A stale comment therefore costs more than no comment.

On comments, as on the size of functions, two (2) authors disagree. Robert C. Martin treats a comment as a failure to express oneself in code, and writes in [*Clean Code*↗](https://www.oreilly.com/library/view/clean-code-a/9780136083238/chapter04.xhtml), chapter 4, that the truth can only be found in one place: the code. John Ousterhout, in chapters 12 and 13 of *A Philosophy of Software Design*, the book of [5.2](#52-complexity), argues that good code is not enough by itself, and that comments should describe what is not obvious from the code. finmathly takes the default of Martin and the exceptions of Ousterhout, which are the cases in which the code cannot be made clear enough.

Before writing a comment, the author tries four (4) things, in this order, and writes the comment only if none of them says what is needed:

1. a name that says it, as explained in [5.3.3](#533-precise-and-consistent-names);
2. a function or a constant named after the concept, as explained in [5.3.4](#534-functions-that-do-one-thing);
3. a type that carries it, such as an enumeration or a class for the value, in place of a text or a number;
4. a test named after the business rule, when the comment would only say what the rule is, as explained in [5.5](#55-tests).

What none of the four says is the exception, and it has two (2) forms, each with one (1) job:

1. a contract states the facts of a type, or of a method that other classes call, that its name, its signature and its types cannot carry. Examples are the cases in which a method fails, the unit of a value, whether the end of an interval is included or what a `null` means in a field;
2. a reason says why some lines are written the way they are, when that reason lies outside the code, such as a business rule or the behavior of a system that the code talks to.

A comment never repeats the code. When the code beside a comment changes, the same commit changes or removes the comment, and a review treats a stale comment as a defect.

Java has two (2) kinds of comment, and finmathly gives each one (1) of those jobs:

1. the block comment states a contract. finmathly writes it in the [Javadoc↗](https://en.wikipedia.org/wiki/Javadoc) form, between `/**` and `*/`;
2. the line comment, which starts with `//`, gives the reason for the code beside it.

The contract of the method that calculates the prices of a [security](#211-loan-and-security) is an example of a block comment. Its terms are those of [section 2](#2-business-domain-fixed-income-mathematics), and they need not be known here: what matters is how much the comment says that the signature below it does not:

```java
public final class PriceCalculator {
    // ...
    /**
     * Calculates the prices of one unit of the security on the calculation
     * date: its par unit price (PU par), when it has one, and, at a market
     * rate, its unit price (PU) with the payments it discounts.
     * Rejects, with the code of the security and the calculation date, a
     * calculation date outside the term of the security or, for a monthly
     * index number, not on a monthly anniversary, a market rate that the
     * security does not take, of -1 or less or with more decimal places than
     * the input limit, a request without a market rate for a security
     * without a par unit price, a needed index value that is not held, a
     * count of business days that needs a date outside the holiday calendar,
     * a value it divides by that is cut to zero, and a schedule that leaves
     * an invalid outstanding face value, debt or period factor.
     *
     * @param snapshot        the security, with its contractual rules and its events
     * @param calculationDate the date of the prices
     * @param marketRate      an effective annual rate as a decimal, or null to ask for the par unit price alone
     */
    public Price calculate(SecuritySnapshot snapshot, LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        // ...
    }
    // ...
}
```

The signature alone does not say that the prices are for one (1) unit, that the [market rate](#244-unit-price-pu-and-market-rate) is a rate for a whole year, or when the method rejects a calculation. The comment says it.

Sometimes the reason for a line of code is how another system behaves. The comment then describes that behavior. The example is about a [queue](#324-synchronization-snapshots-and-the-queue), which brings copies of the data to the [calculation service](#323-read-side-the-calculation-service), where they are stored. In production, the product is SQS, of AWS, but the comment only says what a queue of this kind does, so it stays true if the product changes. Such a queue may deliver a message twice, or a newer message before an older one.

The comment is in the method `putIfNewer`, of the class `SnapshotTable`, which writes a [snapshot](#432-snapshots) in the database. The write is [conditional](#325-idempotency-message-order-and-the-dead-letter-queue): it happens only if no snapshot is stored or if the new one has a higher version. The first line of the comment says how the queue behaves, and the second says what the write does because of it:

```java
final class SnapshotTable {
    // ...
    void putIfNewer(Map<String, AttributeValue> item) {
        // ...
            // The queue delivers each message at least once and without ordering.
            // Only write if the version is higher, so a newer snapshot is never overwritten.
        // ...
    }
}
```

#### 5.3.6 Errors: defined out of existence, early failure and messages

The best way to handle an error is to [define it out of existence↗](https://web.stanford.edu/~ouster/cgi-bin/cs190-winter18/lecture.php?topic=exceptions): to model things so that the error cannot happen, which leaves every caller with one less case to handle. finmathly does this in four (4) places:

1. every [security](#211-loan-and-security) ends at its maturity, when the issuer repays what is left. The calculation takes that last event from the [maturity date](#212-dates), and the user never types it in the list of events, so nobody can forget it;
2. each [day count convention](#222-day-count-conventions-and-holiday-calendar) is one (1) value that fixes together which days it counts and how many of them make a year. A year has about $252$ [business days](#222-day-count-conventions-and-holiday-calendar), so business days over $365$ would give a wrong term, and no value exists for that pair;
3. the [market rate](#244-unit-price-pu-and-market-rate) applies to a term between any two (2) dates. One kind of convention takes its year from the [interest period](#215-events-and-interest-periods) and works only inside it, so it does not fit the market rate. The type of its convention leaves those out, as explained in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract);
4. a negative market rate greater than $-1$ is valid input, because the formula holds for it.

The second and the third do it with types: a wrong combination has no value that represents it, so the code cannot even write it.

When an error cannot be eliminated, the code fails early and clearly. The calculation stops at the error, and never answers it with zero, `null` or a wrong price, which would cause a failure far from its cause.

An error that stops the calculation helps only when its message lets the user go on. That message has three (3) parts: (i) what happened; (ii) why it happened; and (iii) how to fix it. In English, the third part always starts with "Please", because anything the system asks of the user is work, and the system exists to work for the user. In Portuguese, it starts with its verb in the imperative. In this example, each sentence is one (1) part. The security is corrected by the [IPCA](#224-index-and-index-values), whose value is published once a month, and a price in one month uses the value of the month before:

> No IPCA value for September 2026, needed for 10/15/2026. The last published value is for August 2026. Please register the September value once it is published, or use a [calculation date](#212-dates) on a [monthly anniversary](#2253-lag-monthly-anniversaries-and-partial-months) up to 09/15/2026.

The price of October needs the value of September, which is missing. The last value held is that of August, which serves a price in September, so 09/15/2026 is the last date that can be calculated. It is a monthly anniversary, a date a whole number of months after the start, the only kind of date that such a security accepts.

The API returns the error as [Problem Details](#388-errors) with each value of the message in its own field. The frontend then shows the message in the language of the user, with each date in the format of that language, as explained in [3.9.2](#392-values-in-the-frontend).

#### 5.3.7 SOLID

A change is expensive when it spreads: one (1) new rule, and many classes to edit and test again, the change amplification of [5.2](#52-complexity). [SOLID↗](https://en.wikipedia.org/wiki/SOLID) gathers five (5) principles, popularized by Robert C. Martin, that keep a change inside few classes. Each letter stands for one of them:

1. S, [single responsibility](#5371-single-responsibility-one-reason-to-change): each class has one (1) reason to change;
2. O, [open/closed](#5372-openclosed-new-variants-as-new-code): a new kind of something enters as new code, without editing the code that already works;
3. L, [Liskov substitution](#5373-liskov-substitution-implementations-that-keep-the-contract): every implementation of an interface keeps what the interface promises;
4. I, [interface segregation](#5374-interface-segregation-interfaces-shaped-by-their-clients): an interface offers to each caller only what that caller uses;
5. D, [dependency inversion](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules): the business rules define the interfaces, and the technology implements them.

They overlap, because most of them deal with the same thing, each from its own side: the interface, which is what a class offers to the code that calls it. Each subsection after the first therefore closes by saying how its principle overlaps with one (1) or more of those explained before it.

##### 5.3.7.1 Single responsibility: one reason to change

The [single responsibility principle↗](https://en.wikipedia.org/wiki/Single-responsibility_principle) (S) says that a class has one (1) reason to change, meaning a single source of change requests. It keeps a change made for one reason from breaking what serves another.

A class with two (2) reasons to change is edited for either one, and each edit risks what serves the other. If the class that calculates prices also counted the days, for example, a change to the count would mean editing, and testing again, the code of the prices.

The count of [business days](#222-day-count-conventions-and-holiday-calendar) follows the principle. What counts as a business day has nothing to do with the price formulas, so the count lives in its own class, `BusinessDayCounter`, outside the price calculation. Another calculation can then reuse it: the growth of an index published for each business day, such as the [DI](#224-index-and-index-values), also needs to know which days are business days.

Which dates are holidays changes for yet another reason, such as a new national holiday or a new source for the list. The list therefore lives in a class of its own too, `HolidayCalendar`, which `BusinessDayCounter` receives, as shown in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

This principle is close to [cohesion](#532-high-cohesion-low-coupling-and-behavior-with-its-data), and the two look at a class from opposite sides. Cohesion asks that what changes together be in one (1) class, and single responsibility asks that nothing else be there.

##### 5.3.7.2 Open/closed: new variants as new code

The [open/closed principle↗](https://en.wikipedia.org/wiki/Open%E2%80%93closed_principle) is the O of [SOLID](#537-solid). It says that code is open for extension and closed for modification: a new variant enters as new code, without editing code that already works. It solves change amplification, a simple change that requires edits in many places, as explained in [5.2](#52-complexity).

When the code that handles the kinds of something is spread over several places, a new kind requires editing every one of them, and a place that is forgotten fails.

A variant is one (1) of the kinds of something that the code handles differently, such as each way of counting days, or each [event type](#215-events-and-interest-periods), what may happen on a date to a [security](#211-loan-and-security). An operation is something the code does with every variant. Counting the days between two (2) dates is an operation on the ways of counting. Applying an event to the payments is an operation on the event types: depending on its type, the event pays the interest, repays a part of the [face value](#213-face-value-and-face-value-at-issue-vne) (an amortization) or adds the interest to that value (a capitalization).

There are two (2) approaches to writing the operations of a set of variants:

1. inside each variant, which follows the principle;
2. in a `switch` that lists the variants, which does not follow it, but is sometimes the better choice.

finmathly uses both. This section shows the first in the counting of days, and then the second in the event types, with the reasons for that choice.

Each way of counting days is a class that implements the interface `DayCounter`, whose main operation, `daysBetween`, counts the days between two (2) dates. In the code below, `CalendarDayCounter` and `BusinessDayCounter` each have a `daysBetween` of their own:

```java
public interface DayCounter {

    /**
     * Counts the days from start to end: start is counted, end is not.
     * Rejects an end before the start, and a day it cannot classify, such as
     * one outside the years of a holiday calendar.
     */
    long daysBetween(LocalDate start, LocalDate end);

    // ...

    static void requireNotBefore(LocalDate start, LocalDate end) {
        // Rejects an end before the start.
    }
}

public final class CalendarDayCounter implements DayCounter {

    public static final CalendarDayCounter INSTANCE = new CalendarDayCounter();

    private CalendarDayCounter() {
    }

    @Override
    public long daysBetween(LocalDate start, LocalDate end) {
        DayCounter.requireNotBefore(start, end);
        return ChronoUnit.DAYS.between(start, end);
    }

    // ...
}

public final class BusinessDayCounter implements DayCounter {

    public static final BusinessDayCounter NATIONAL = new BusinessDayCounter(HolidayCalendar.NATIONAL);

    private final HolidayCalendar calendar;

    BusinessDayCounter(HolidayCalendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public long daysBetween(LocalDate start, LocalDate end) {
        DayCounter.requireNotBefore(start, end);
        return start.datesUntil(end).filter(this::isBusinessDay).count();
    }

    // ...

    public boolean isBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !calendar.isHoliday(date);
    }
}
```

`BusinessDayCounter` knows what a business day is, and `HolidayCalendar` knows which dates are holidays. `HolidayCalendar.NATIONAL` holds the national holidays, the dates of the list of ANBIMA, the Brazilian association of the financial and capital markets, for the years from 2001 to 2099, as explained in [2.2.2](#222-day-count-conventions-and-holiday-calendar).

The code that needs a count of days holds a `DayCounter` and calls `daysBetween` without knowing which counter it is. A [day count convention](#222-day-count-conventions-and-holiday-calendar) is an example. It holds the counter of its type of day and what defines its base, the number of those days that make a year, and divides the days by the base to get the [term in years](#221-compound-interest-and-effective-annual-rates).

In the conventions below, each constant, such as `BUSINESS_252`, names its counter and its base, and `daysBetween` only calls that counter. The example leaves out details that [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract) shows:

```java
public enum DaysOverFixedBase implements DayCountConvention {
    BUSINESS_252(BusinessDayCounter.NATIONAL, 252),
    ACTUAL_365(CalendarDayCounter.INSTANCE, 365),
    ACTUAL_360(CalendarDayCounter.INSTANCE, 360);

    private final DayCounter counter;
    private final int base;

    // ...

    public long daysBetween(LocalDate start, LocalDate end) {
        return counter.daysBetween(start, end);
    }

    public BigDecimal termInYears(LocalDate start, LocalDate end) {
        return DayCountConvention.divide(daysBetween(start, end), base);
    }

    // ...
}
```

A new way of counting would be one (1) more class, and no method of the calculation that uses a convention would be edited. It would also need a convention that uses it, which would enter in three (3) places:

1. in each service, as one (1) more convention;
2. in the contract of the API and in the frontend, with its label;
3. in the database, as a wider [`CHECK`](#421-tables-keys-and-constraints) on each column that takes it.

An example is the 30/360 convention, which counts every month as 30 days and may still enter, as explained in [5.3.8](#538-simplicity-simple-design-kiss-and-yagni). The response of a price also names the days counted, as [business days](#222-day-count-conventions-and-holiday-calendar) or as calendar days, and those of 30/360 are neither. How it would name them is a decision still to take.

The calculation of the [index factor](#225-index-percentage-and-index-factor) follows the same approach, with one (1) class for each [index value type](#224-index-and-index-values). A single `switch` only chooses the class, and the calculation itself stays inside each one, as shown in [5.4.1](#541-strategy).

The event types follow the second approach. Applying an event is the method `apply` of [`PaymentScheduleState`](#531-deep-modules-and-information-hiding), the class that holds what is still to be repaid after each event. `apply` returns that state as the event leaves it. It is a single `switch` over the `EventType` of the event. It lists the three (3) event types and, for each one, calls the private method that does its work:

```java
public record PaymentScheduleState(BigDecimal outstandingFaceValue, BigDecimal keptInterestOnItsDate, LocalDate interestPeriodStart,
        LocalDate keptInterestDate, BigDecimal payment) {

    // ...

    PaymentScheduleState apply(Event event, EventContext context) {
        return switch (event.eventType()) {
            case INTEREST_PAYMENT -> payAccruedInterest(event.eventDate(), context);
            case AMORTIZATION -> amortize(event, context);
            case INTEREST_CAPITALIZATION -> capitalizeAccruedInterest(event.eventDate(), context);
        };
    }

    // ...

    private PaymentScheduleState payAccruedInterest(LocalDate eventDate, EventContext context) {
        // ...
    }

    private PaymentScheduleState capitalizeAccruedInterest(LocalDate eventDate, EventContext context) {
        // ...
    }

    private PaymentScheduleState amortize(Event amortization, EventContext context) {
        // ...
    }

    // ...
}
```

`context` carries what an event needs and the state does not hold, such as the [adjustment factor](#226-adjustment-factor-and-monetary-adjustment) on its date.

The second approach has a cost: a new event type would mean editing every `switch` over the event types. There are five (5):

1. in the [calculation service](#323-read-side-the-calculation-service), that of `apply`;
2. in the class `Event` of the same service, that of `endsAnInterestPeriod`, which says whether an event ends an [interest period](#215-events-and-interest-periods);
3. in the same class, that of `pays`, which says whether an event pays;
4. in the [registry service](#322-write-side-the-registry-service), that of `settlesTheAccruedInterest`, in its own class `Event`, which says the same as `endsAnInterestPeriod`;
5. in the registry service, that of `Modality.allows`, shown in [5.3.2](#532-high-cohesion-low-coupling-and-behavior-with-its-data). It says whether a [modality](#232-modalities) allows an event type, and it reads the answer from one (1) column for each type. A new type would need a new column, and a new case.

A new event type would also enter in places without a `switch`:

1. in the `EventType` of each service, as one (1) more constant;
2. in the database, in the [`CHECK`](#421-tables-keys-and-constraints) that lists the event types;
3. in the contract of the API and in the frontend.

The principle would avoid the edits of the `switch` statements, but not these, nor the new column of the modality.

The `switch` is still the better choice here. The event types are few, defined by the market and rarely change, so those edits almost never happen.

For `apply`, there is one (1) more reason: only the state knows how to pay, amortize and capitalize, because it holds the values that these operations change. A method in each event type would only call the state back, and the state would have to expose those operations to other classes. With the `switch` inside the state, they stay private. The two (2) other `switch` statements of the calculation service change no state, and they stay in the class `Event`.

The compiler also guards the edit: since the `switch` returns a value and has no `default` branch, the code does not compile until it handles the new type.

That guard works inside one (1) service. Each service has its own `EventType`, because the two (2) share no code, as explained in [3.2.4](#324-synchronization-snapshots-and-the-queue), so a type added to one does not stop the other from compiling. For the same reason, the rule of which event ends an interest period has one (1) copy in each service.

The second approach is good only while each operation has a single `switch` in each service. With two (2), the same decision would be written twice, and a new type would have to be handled in both, the change amplification that the principle avoids.

This principle overlaps with single responsibility, explained in [5.3.7.1](#5371-single-responsibility-one-reason-to-change). Both aim at changing the code in as few places as possible: single responsibility puts each reason to change in one (1) class, and open/closed makes a new variant a new class instead of an edit.

##### 5.3.7.3 Liskov substitution: implementations that keep the contract

The [Liskov substitution principle↗](https://en.wikipedia.org/wiki/Liskov_substitution_principle) is the L of [SOLID](#537-solid). It says that any implementation of an interface must work wherever the interface is expected. The interface has a contract, what it promises to whoever calls it beyond what its signature says, as explained in [5.3.5](#535-comments-that-say-what-the-code-cannot), and every implementation must keep that contract, with no hidden rule of its own. The code that uses the interface then never needs to know which implementation it received.

The counting of days in the [calculation service](#323-read-side-the-calculation-service) follows it. The interface `DayCounter`, shown in [5.3.7.2](#5372-openclosed-new-variants-as-new-code), has two (2) implementations, and both keep the same contract: given a start and an end date, each returns the days between them, or rejects the dates when it cannot count them. The counter of [business days](#222-day-count-conventions-and-holiday-calendar), for example, rejects a weekday outside the years of its [holiday calendar](#222-day-count-conventions-and-holiday-calendar), and the contract says that a counter may do so. The caller therefore treats both alike.

A check of which implementation was received, in code that should treat every implementation alike, is the symptom of a violation:

```java
if (counter instanceof BusinessDayCounter) {
    // ...
}
```

The [day count conventions](#222-day-count-conventions-and-holiday-calendar) show what to do when one (1) implementation cannot keep a contract. A convention divides the days of a term by a base, the number of days that make a year, and its base is one (1) of two (2) kinds. One of them depends on the [interest period](#215-events-and-interest-periods):

1. a fixed base is the same for every term, such as the $252$ business days of `BUSINESS_252`. It gives the term between any two (2) dates;
2. a period base is taken from the current interest period, as its business days multiplied by the $2$ periods of a year, as in `BUSINESS_SEMIANNUAL`. It gives the term only inside an interest period.

The [market rate](#244-unit-price-pu-and-market-rate) needs the [term in years](#221-compound-interest-and-effective-annual-rates) between any two (2) dates, such as the [calculation date](#212-dates) and a payment date, and those dates may be several interest periods apart. A convention with a period base gives the term only inside one (1) of them, so it cannot give that term. If the two (2) kinds shared one (1) type, `BUSINESS_SEMIANNUAL` would have to throw an exception whenever it was asked for that term, a hidden rule that every caller would have to know.

The counter of business days above also rejects some dates, but its case is different. The contract of `DayCounter` states that rejection for every implementation, so the caller expects it. A period base, which needs the end of the period and would not receive it, would refuse every call of an operation that its type promises.

finmathly therefore gives the two (2) kinds two (2) types, `DaysOverFixedBase` and `DaysOverPeriodBase`. Both implement the interface `DayCountConvention`. The calculation of interest uses it, with the [contractual rate](#223-contractual-rate-and-rate-factor). Its operation, `termInYears`, also receives the end of the interest period. Only `DaysOverFixedBase` adds two (2) operations that do not receive it: `daysBetween` and a `termInYears` for any two (2) dates:

```java
public interface DayCountConvention {

    /**
     * Returns the term in years from the start of an interest period to a
     * date inside it: the start is counted, the date is not.
     *
     * @param periodEnd the end of that interest period, from which a convention with a period base takes its base
     */
    BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd);

    // ...

    /** Divides at the working precision of every calculation: 34 significant digits. */
    static BigDecimal divide(long days, long base) {
        return BigDecimal.valueOf(days).divide(BigDecimal.valueOf(base), MathContext.DECIMAL128);
    }
}

public enum DaysOverFixedBase implements DayCountConvention {
    BUSINESS_252(BusinessDayCounter.NATIONAL, 252),
    ACTUAL_365(CalendarDayCounter.INSTANCE, 365),
    ACTUAL_360(CalendarDayCounter.INSTANCE, 360);

    private final DayCounter counter;
    private final int base;

    DaysOverFixedBase(DayCounter counter, int base) {
        this.counter = counter;
        this.base = base;
    }

    /** Counts the days of the convention from start to end: start is counted, end is not. */
    public long daysBetween(LocalDate start, LocalDate end) {
        return counter.daysBetween(start, end);
    }

    /** Returns the term in years between any two dates: start is counted, end is not. */
    public BigDecimal termInYears(LocalDate start, LocalDate end) {
        return DayCountConvention.divide(daysBetween(start, end), base);
    }

    @Override
    public BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        return termInYears(periodStart, end);
    }

    // ...
}

public enum DaysOverPeriodBase implements DayCountConvention {
    BUSINESS_SEMIANNUAL(BusinessDayCounter.NATIONAL, 2);

    private final DayCounter counter;
    private final int periodsPerYear;

    DaysOverPeriodBase(DayCounter counter, int periodsPerYear) {
        this.counter = counter;
        this.periodsPerYear = periodsPerYear;
    }

    @Override
    public BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        long days = counter.daysBetween(periodStart, end);
        if (days == 0) {
            return BigDecimal.ZERO;
        }
        long base = counter.daysBetween(periodStart, periodEnd) * periodsPerYear;
        return DayCountConvention.divide(days, base);
    }

    // ...
}
```

`DaysOverFixedBase` answers the operation of the interface by calling its own operation of two (2) dates. That call leaves out the end of the interest period, since a fixed base does not depend on it. It still gives the right term, so `DaysOverFixedBase` keeps the contract. `DaysOverPeriodBase` needs that end, because it counts the business days of the whole period to get its base. On the first day of the period, no day has passed, so it returns zero without counting them.

The example leaves out what the rest of the calculation service asks of a convention besides the term: its name, as written in the copy of the [security](#211-loan-and-security) that this service receives, and the days that it counted.

In the calculation service, each constant declares its counter and its base, or its number of interest periods in a year. In the [registry service](#322-write-side-the-registry-service), which counts no term, a constant declares its name alone. A new convention is therefore one (1) more constant in each of the two (2) services, with its value in the contract of the API, in the frontend and in the database, as listed in [5.3.7.2](#5372-openclosed-new-variants-as-new-code). It also needs a new counter when it counts days in a new way, and a rule on the length of the interest periods when it has a period base, as explained in [2.2.2](#222-day-count-conventions-and-holiday-calendar).

In the interface above, `divide` keeps a fixed number of digits, since a division such as that of $1$ by $3$ never ends. That number is the working precision of every calculation, as explained in [5.1.3](#513-correctness-and-decimal-numbers).

A [modality](#232-modalities) declares the convention of each rate with the type that the rate needs. In the class `Modality` of the registry service, the field of the contractual rate takes any convention, and the field of the market rate only a convention with a fixed base. The annotations above the two (2) fields only tell [JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations) how to store each one as text:

```java
@Entity
@Table(name = "modality")
public class Modality extends VersionedEntity {
    // ...
    @Convert(converter = DayCountConventionConverter.class)
    private DayCountConvention contractualRateDayCountConvention;
    @Enumerated(EnumType.STRING)
    private DaysOverFixedBase marketRateDayCountConvention;
    // ...
}
```

A market rate with a period base therefore does not compile, as explained in [5.3.6](#536-errors-defined-out-of-existence-early-failure-and-messages), and the database refuses it too, as explained in [4.6.2](#462-rules-that-postgresql-enforces).

This principle overlaps with open/closed, explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code). Open/closed lets a new variant enter as a new implementation, and Liskov substitution makes sure that the new implementation keeps the contract, so the code that uses the interface keeps working without being edited.

##### 5.3.7.4 Interface segregation: interfaces shaped by their clients

The [interface segregation principle↗](https://en.wikipedia.org/wiki/Interface_segregation_principle) is the I of [SOLID](#537-solid). It says that a client, the code that calls an interface, should not depend on methods it does not use. A method that a client can see but does not need can be called by mistake, and every test of that client has to supply it. A class with several kinds of client can therefore implement one (1) interface for each.

The [calculation service](#323-read-side-the-calculation-service) shows it. It keeps in its database, [DynamoDB](#348-databases-backups-and-restore), a copy of each [security](#211-loan-and-security). Each copy is a [snapshot](#432-snapshots), and it has a version number, which rises with each change of the security. The storage of the snapshots offers three (3) operations, and each has its own client:

1. `PriceService`, which answers a price query, reads the snapshot of one (1) security;
2. the list of the securities that the service has received, explained in [3.2.3](#323-read-side-the-calculation-service), reads the snapshots of all of them;
3. the [queue consumer](#324-synchronization-snapshots-and-the-queue) writes a snapshot.

Each client depends on an interface with only its operation, and a single class, `DynamoDbSecuritySnapshotRepository`, implements the three (3). Its annotation, `@Repository`, makes [Spring](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules), the framework of the services, create it. The example leaves out the comments of the interfaces:

```java
public interface SecuritySnapshotReader {
    Optional<SecuritySnapshot> find(UUID securityId);
}

public interface SecuritySnapshotLister {
    List<SecuritySnapshot> findAll();
}

public interface SecuritySnapshotWriter {
    void saveIfNewer(SecuritySnapshot snapshot);
}

@Repository
class DynamoDbSecuritySnapshotRepository implements SecuritySnapshotReader, SecuritySnapshotLister, SecuritySnapshotWriter {
    // ...
}
```

`saveIfNewer` writes a snapshot only if none is stored or its version is higher than the stored one. It does so through the method `putIfNewer`, shown in [5.3.5](#535-comments-that-say-what-the-code-cannot).

With a single interface holding the three (3) operations, the price calculation would depend on `saveIfNewer` without ever calling it. It could write a snapshot by mistake, and every in-memory implementation used in its tests would have to implement a write and a list that it never needs.

With three (3) interfaces, the price calculation sees only `find`. That is [least privilege↗](https://en.wikipedia.org/wiki/Principle_of_least_privilege) applied inside the code, the rule of giving each part only the access that it needs. A test of the calculation then needs an in-memory reader with a single method, as explained in [5.5.1](#551-unit-tests).

The storage of the [index values](#224-index-and-index-values) has its interface split by client too, into `IndexValueReader`, `LatestReferenceDateReader` and `IndexValueWriter`, as explained in [5.4.2](#542-repository).

Interfaces are not split when there are no different clients, because that would only produce [shallow modules](#531-deep-modules-and-information-hiding), whose interface is almost as complex as what they do.

This principle overlaps with two (2) others:

1. single responsibility, explained in [5.3.7.1](#5371-single-responsibility-one-reason-to-change), cuts a class by its reasons to change, while interface segregation cuts an interface by its clients. The storage of the snapshots is one (1) class with one (1) responsibility, but it has three (3) interfaces, because it has three (3) clients;
2. Liskov substitution, explained in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract), looks at the implementations of an interface, each of which must keep the contract. Interface segregation looks at its client, and asks that the contract hold only what the client uses.

The [day count conventions](#222-day-count-conventions-and-holiday-calendar) show interface segregation and Liskov substitution side by side. One (1) kind of convention gives the [term in years](#221-compound-interest-and-effective-annual-rates) only inside an [interest period](#215-events-and-interest-periods). It takes its year from the [business days](#222-day-count-conventions-and-holiday-calendar) of that period, so it cannot give the term between any two (2) dates. The interface that all of them implement, `DayCountConvention`, leaves that operation out, for two (2) reasons:

1. by Liskov substitution, because one of its implementations could not keep that promise;
2. by interface segregation, because its client, the calculation of interest, never needs the operation.

##### 5.3.7.5 Dependency inversion and dependency injection: interfaces owned by the business rules

The [dependency inversion principle↗](https://en.wikipedia.org/wiki/Dependency_inversion_principle) is the D of [SOLID](#537-solid). It says that the business rules define the interfaces they need, and technology implements them. Without it, the business code would call the technology directly, such as the [AWS SDK for Java↗](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html), the library with which Java code calls [AWS](#34-production-on-aws), and a change of technology would reach the business rules. With it, the dependency is inverted: the technology depends on an interface that the business side owns.

The outbox [relay](#332-solution-the-outbox-and-the-relay) shows it. Its messages go through a [queue](#324-synchronization-snapshots-and-the-queue) to the [calculation service](#323-read-side-the-calculation-service), and the queue is SQS, a service of AWS. The relay only needs to publish messages, so the business side defines the interface `MessagePublisher`. `SqsMessagePublisher`, the only class that sends anything to SQS, implements it. In the code below, only this class names a type of the SDK, `SqsClient`. The example leaves out details that [5.4.3](#543-adapter) shows:

```java
public interface MessagePublisher {
    void publish(String body);
}

class SqsMessagePublisher implements MessagePublisher {
    private final SqsClient sqs;
    // ...
}
```

The business side owns the interface because it wrote it for its own need. `publish` takes only a text to send, and says nothing of a queue or of an address, which are concerns of SQS.

The packages of the calculation service show the same. The interface `SecuritySnapshotReader`, which finds the stored copy of a [security](#211-loan-and-security), is in the package `security`, with the business rules. The class that implements it with [DynamoDB](#348-databases-backups-and-restore), the database, is in the package `storage`. That class names the interface, and the interface names nothing of `storage`.

The relay holds a `MessagePublisher` and calls `publish`, without importing anything from the AWS SDK. If another product took the place of SQS, another class would implement `MessagePublisher`, and the relay would not change. In the same way, `PriceService`, which answers each request for a price, uses `SecuritySnapshotReader`, shown in [5.3.7.4](#5374-interface-segregation-interfaces-shaped-by-their-clients), without knowing that DynamoDB exists.

Something must still hand the implementation to the class that needs the interface. In finmathly, it is Spring, the Java framework that the services use through [Spring Boot](#342-images-and-containers). What Spring does is called [dependency injection↗](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html). When the application starts, Spring creates one (1) object of each class marked with an annotation such as `@Component`, `@Service` or `@Repository`, and passes to its constructor an object of each type that the constructor asks for.

A class may also be created by a method marked with `@Bean`, in a configuration class. The one that creates `SqsMessagePublisher`, for example, passes to it the address of the queue.

The constructor of `PriceService` asks for a `SecuritySnapshotReader`, and Spring passes the only class of the service that implements it, that of DynamoDB. This is that constructor:

```java
@Service
public class PriceService {
    // ...
    public PriceService(SecuritySnapshotReader securitySnapshots, PriceCalculator calculator, Clock clock) {
        this.securitySnapshots = securitySnapshots;
        this.calculator = calculator;
        this.clock = clock;
    }
    // ...
}
```

The [unit tests](#551-unit-tests) have another implementation of `SecuritySnapshotReader`, in memory, which they pass to the constructor themselves, without Spring.

Injection is not the inversion, though. It is only the mechanism that hands over the implementation. The inversion lies in the fact that the business side owns the interfaces.

This principle overlaps with two (2) others:

1. interface segregation, explained in [5.3.7.4](#5374-interface-segregation-interfaces-shaped-by-their-clients), decides how interfaces are cut, one (1) for each client, while dependency inversion decides who owns them, the business side;
2. open/closed, explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code), makes a new variant a new class instead of an edit, and dependency inversion brings that to technology. If SQS is replaced, the relay stays as it is, because the relay depends on an interface and not on SQS.

#### 5.3.8 Simplicity: simple design, KISS and YAGNI

Code can also fail by excess: a class, an interface or an option that nothing needs still has to be read, tested and maintained. Simplicity avoids that, and three (3) sets of rules describe it: the rules of simple design, KISS and YAGNI.

Kent Beck gave four (4) [rules of simple design↗](https://martinfowler.com/bliki/BeckDesignRules.html), in order of priority, and Martin Fowler words them so. A simple design:

1. passes the tests;
2. reveals its intention;
3. has no duplication;
4. has the fewest elements.

Passing the tests comes first because, above all, the program must work as intended. Whether the second or the third rule comes first is debated, and finmathly chooses: when they conflict, clarity wins, because a little obvious repetition is better than an obscure abstraction.

When duplication can be removed without loss of clarity, it is removed. The [unit price](#244-unit-price-pu-and-market-rate) (PU), what a buyer pays for one (1) unit of a [security](#211-loan-and-security), is an example. It is the sum of the [present values](#221-compound-interest-and-effective-annual-rates) of the future payments, what each is worth today. Some securities make one (1) payment and others make many, and a function for each case would repeat the formula. A single function, `presentValue(paymentSchedule)`, serves both, and it is also the clearer one, because the sum over one (1) payment is the present value of that payment.

[KISS↗](https://en.wikipedia.org/wiki/KISS_principle) (keep it simple, stupid) asks for the simplest solution that works. [YAGNI↗](https://martinfowler.com/bliki/Yagni.html) (you aren't gonna need it) asks that nothing be built before it is needed. Code built for the future costs maintenance from the start, is usually built for a future that turns out differently, and adds [cognitive load](#52-complexity), what a developer needs to know in order to make a change.

finmathly therefore:

1. has no 30/360, a way of counting days in which every month has 30, as explained in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt);
2. stores no prices, since each one is calculated when it is asked for;
3. has no table for the [types of event](#215-events-and-interest-periods), such as an [interest payment](#215-events-and-interest-periods), as explained in [4.4.3](#443-event);
4. does not model changes to the contract of a security, such as a new [maturity date](#212-dates), as explained in [2.7](#27-what-finmathly-calculates-and-what-it-doesnt);
5. keeps in the [calculation service](#323-read-side-the-calculation-service) only the latest copy of each security, since the [registry service](#322-write-side-the-registry-service) already keeps the history, as explained in [4.3.1](#431-versions);
6. among the [day count conventions](#222-day-count-conventions-and-holiday-calendar) takes the year from the [interest period](#215-events-and-interest-periods) in only one (1), the semiannual one. No security that finmathly models so far needs another one.

YAGNI forbids building future features, but not keeping the code easy to change. Implementing 30/360 now would violate YAGNI, while keeping the code ready for it is simply good design. 30/360 can later enter as one (1) more counter of days and one (1) more convention, without editing the methods of the calculation that use a convention. How it would enter, and the decision that it would still need, are explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

These rules overlap with [SOLID](#537-solid). The third rule, no duplication, meets the [single responsibility principle](#5371-single-responsibility-one-reason-to-change), which gives each class one (1) reason to change. Both keep each rule in one (1) place, so that a change to it is made once.

YAGNI and the fourth rule, the fewest elements, limit how far SOLID goes. The open/closed principle, for example, asks for one (1) class for each variant of something, but finmathly uses a single `switch` where the variants are few and rarely change, as explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

The principles therefore never add classes or interfaces that nothing needs.

#### 5.3.9 Refactoring protected by tests

[Refactoring↗](https://martinfowler.com/books/refactoring.html) changes the structure of code without changing its behavior, and it is how every principle above is applied in practice, a little at a time. Tests check that a refactoring did not change that behavior. A refactoring therefore keeps the first of the [rules of simple design](#538-simplicity-simple-design-kiss-and-yagni), passing the tests, while it serves the other three (3), which ask for clear code without repetition or excess. Without tests, code that is risky to touch is never improved, and it only gets worse.

The tests that protect the code of finmathly are explained in [5.5](#55-tests).

### 5.4 Design patterns

A design pattern is a proven solution to a problem that comes back in many programs. Here, a pattern is a way to apply a principle, and it is the last of the five (5) steps by which finmathly designs and reviews its code, as explained in [1.1](#11-strategic-programming) and in [1.3](#13-review-of-the-code). The patterns of this section apply the principles of [5.3](#53-principles), and each subsection says which ones. Not every principle needs a pattern. [Behavior with its data](#532-high-cohesion-low-coupling-and-behavior-with-its-data), for example, only asks that a method be in the class whose data it uses.

[Strategy](#541-strategy) and [Adapter](#543-adapter) come from [*Design Patterns*↗](https://en.wikipedia.org/wiki/Design_Patterns). [Repository](#542-repository) comes from [*Patterns of Enterprise Application Architecture*↗](https://martinfowler.com/books/eaa.html), by Martin Fowler, where it is credited to Edward Hieatt and Rob Mee, and was later made central by Eric Evans in [*Domain-Driven Design*↗](https://www.domainlanguage.com/ddd/).

In the calculation, the three (3) patterns fit together, and each layer hides something from the layer above it, as [information hiding](#531-deep-modules-and-information-hiding) asks. The step that they share is the growth of an [index](#224-index-and-index-values) of the market, such as inflation, between two (2) dates, which some prices need:

1. one (1) class for each [index value type](#224-index-and-index-values) calculates that growth, the [index factor](#225-index-percentage-and-index-factor), and the price calculation calls it without knowing how. This is [Strategy](#541-strategy);
2. an interface finds the values of the index that those classes need, without telling them where the values are stored. This is [Repository](#542-repository);
3. a class implements that interface with [DynamoDB](#348-databases-backups-and-restore), translating each search into a query of the database. This is [Adapter](#543-adapter). Its package, `storage`, is the only part of this chain that knows DynamoDB exists.

If the [index values](#224-index-and-index-values) ever came from another source, such as a public API, the classes that calculate would not change.

#### 5.4.1 Strategy

The [Strategy↗](https://en.wikipedia.org/wiki/Strategy_pattern) pattern solves the problem of a step that can be done in several ways, when the caller should not need to know which way is running. It defines one (1) interface for the step and one (1) implementation for each way. It serves modifiability, part of [maintainability](#511-maintainability): a new way becomes a new class, instead of an edit to the calculation of the others, as explained in [5.3.7.2](#5372-openclosed-new-variants-as-new-code).

In finmathly, the step is the calculation of the [index factor](#225-index-percentage-and-index-factor). It is the product of the [period factors](#2251-index-percentage-and-period-factor), each made from the growth of the index in one (1) period, and there are two (2) ways to get that growth, one (1) for each [index value type](#224-index-and-index-values):

1. an index published once a month as a number, such as the inflation indexes [IPCA](#224-index-and-index-values) and IGP-M. The growth of a month is its number divided by that of the month before, minus $1$;
2. an index published for each business day as a rate, such as the interest rates DI and Selic. The growth of a day comes from its rate.

In the code below, each way is a calculator, and both have the same method, with the same parameters:

```java
public interface IndexFactorCalculator {

    /**
     * Returns the index factor from start to end, the product of the period
     * factors between them: start is included, end is not. The factor of no
     * period is 1. Rejects the dates when the index value type cannot handle
     * them, a value that is needed and not held, and a period factor that
     * is zero or negative.
     *
     * @param monthCountStart the date from which the months of a monthly index number are counted
     * @param indexPercentage the percentage of each variation that enters its period factor, as a decimal
     * @param cut             cuts each variation, each period factor and the index factor
     */
    BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut);
}

@Component
class MonthlyIndexNumberCalculator implements IndexFactorCalculator {
    private final IndexValueReader indexValueReader;

    // ...

    @Override
    public BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut) {
        // Product of the monthly period factors: IPCA, IGP-M.
    }
}

@Component
class DailyRateCalculator implements IndexFactorCalculator {
    private final IndexValueReader indexValueReader;

    // ...

    @Override
    public BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut) {
        // Product of the daily period factors: DI, Selic.
    }
}
```

Both calculators read the [index values](#224-index-and-index-values) through the repository of [5.4.2](#542-repository), the interface `IndexValueReader`. [Spring](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules), the framework of the services, hands it to each of them when it creates them.

The growth of an index is calculated one (1) period at a time, a month or a business day. The variation is that growth, such as $0.005$, and the [period factor](#2251-index-percentage-and-period-factor) is the multiplier that it gives, $1.005$ when the [security](#211-loan-and-security) takes all of it. `indexPercentage` says how much of each variation the security takes, as explained in [2.2.5.1](#2251-index-percentage-and-period-factor). Two (2) other parameters need an explanation:

1. `cut` applies the [intermediate cut rule](#252-input-limit-intermediate-cut-rule-and-output-cut-rule) of the security, which says at how many decimal places the values in the middle of a calculation are cut;
2. `monthCountStart` is the date from which the months are counted. The monthly calculator accepts only [monthly anniversaries](#2253-lag-monthly-anniversaries-and-partial-months), the dates a whole number of months after it.

`start` cannot take the place of `monthCountStart`. When the index counts as interest, the calculation asks for the factor of each [interest period](#215-events-and-interest-periods), so `start` may be later than the date from which the months are counted. Months counted from `start` could then complete on other days. When a month lacks the day of the start, its last day takes the place of that day. In a year without a 29 February, a count from 31 January therefore completes a month on 28 February and the next on 31 March, while a count that starts on that 28 February completes a month on 28 March.

The daily calculator does not use `monthCountStart`, which is a cost of the pattern: one (1) interface for every implementation makes each one receive what any of them needs.

Choosing the implementation for an index value type is a separate operation. It follows the second approach of [5.3.7.2](#5372-openclosed-new-variants-as-new-code): a single `switch` over the index value type, in the class `IndexFactorCalculators`:

```java
@Component
public class IndexFactorCalculators {
    private final MonthlyIndexNumberCalculator monthlyIndexNumberCalculator;
    private final DailyRateCalculator dailyRateCalculator;

    // ...

    public IndexFactorCalculator forType(IndexValueType indexValueType) {
        return switch (indexValueType) {
            case MONTHLY_INDEX_NUMBER -> monthlyIndexNumberCalculator;
            case DAILY_RATE -> dailyRateCalculator;
        };
    }
}
```

The method `indexFactor` of `SecurityFactors`, which the rest of the calculation calls, joins the two (2) operations. It asks `forType` for the calculator of the index value type of the security and calls `indexFactor` on it, without knowing which implementation it received. `snapshot` is the stored copy of the security, from which it takes the data of the index:

```java
public final class SecurityFactors {
    // ...
    public BigDecimal indexFactor(LocalDate start, LocalDate end) {
        // ...
            return calculators.forType(snapshot.indexValueType())
                    .indexFactor(snapshot.indexId(), snapshot.monthCountStartDate(), start, end, snapshot.indexPercentage(), cut);
        // ...
    }
    // ...
}
```

The two (2) operations follow different approaches on purpose. The calculation of each type is a complete algorithm, so it lives in its own class, as the first approach asks. The choice of the calculator takes one (1) line for each type, and there are only two (2) index value types, so a `switch` is simpler, as the second approach allows.

The pattern applies two (2) principles:

1. open/closed, since each type has a class of its own behind one (1) interface, the first approach of [5.3.7.2](#5372-openclosed-new-variants-as-new-code);
2. Liskov substitution, since both implementations keep the same contract, as explained in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract).

The pattern is used when each variant is a complete and different algorithm, as here. A "strategy" that would only forward a call back to its caller would be a [shallow module](#531-deep-modules-and-information-hiding), one (1) more interface to learn with nothing hidden behind it. In that case, a `switch` next to the data is clearer, as [5.3.7.2](#5372-openclosed-new-variants-as-new-code) shows.

A new index value type is one (1) more class and one (1) more branch of the `switch`, and, since the `switch` returns a value and has no `default` branch, the code does not compile until it handles the new type. The type also enters in the constants of each service, in the rules of the [registry service](#322-write-side-the-registry-service), in the [`CHECK`](#421-tables-keys-and-constraints) that lists the index value types in the database, in the contract of the API and in the frontend. Whoever adds it must also decide whether its securities accept only monthly anniversaries, a rule that each service applies only to `MONTHLY_INDEX_NUMBER`.

Another enumeration of finmathly needs no such `switch`: each constant of `DaysOverFixedBase`, which lists [day count conventions](#222-day-count-conventions-and-holiday-calendar), holds the object that counts its days, as shown in [5.3.7.3](#5373-liskov-substitution-implementations-that-keep-the-contract). An `IndexValueType` cannot hold its calculator in the same way: Java creates the constants of an enumeration by itself, so Spring injects nothing into them, and a calculator needs the repository that Spring creates.

#### 5.4.2 Repository

The [Repository↗](https://martinfowler.com/eaaCatalog/repository.html) pattern solves the problem of business rules that need to find and store objects without knowing how they are stored. It offers an interface that looks like a collection of the objects of the business, such as the values of an index, and speaks its language. It makes the code easier to change and to [test](#512-testability). Without it, a change of storage would also force changes in the business rules, and a test of those rules would need a database.

In finmathly, the calculation of a price may need the values of an [index](#224-index-and-index-values) of the market, such as inflation, which are stored in [DynamoDB](#348-databases-backups-and-restore), the database of the [calculation service](#323-read-side-the-calculation-service). The interfaces below speak of these values and of their [reference dates](#224-index-and-index-values), the dates for which they are published, and not of tables or keys:

```java
public interface IndexValueReader extends LatestReferenceDateReader {

    /** Returns the values from start to end, in the order of their reference date: start is included, end is not. */
    List<IndexValue> findBetween(UUID indexId, LocalDate start, LocalDate end);
}

public interface LatestReferenceDateReader {

    Optional<LocalDate> findLatestReferenceDate(UUID indexId);
}
```

The client of `IndexValueReader` is the calculation of the [index factor](#225-index-percentage-and-index-factor), shown in [5.4.1](#541-strategy). It asks for the values between two (2) dates, without knowing that DynamoDB exists. It does so through `IndexValuesNeeded`, a class that reads the values that one (1) index factor needs in a single call to `findBetween`, made in its constructor:

```java
final class IndexValuesNeeded {

    // ...

    IndexValuesNeeded(IndexValueReader reader, UUID indexId, LocalDate firstReferenceDate, LocalDate afterLast,
            LocalDate neededFor) {
        // ...
        this.valueByReferenceDate = reader.findBetween(indexId, firstReferenceDate, afterLast).stream()
                .collect(Collectors.toMap(IndexValue::referenceDate, IndexValue::value));
    }

    // ...
}
```

When a value is missing, the calculation cannot go on, and the same class rejects it with an error. The error names `neededFor`, the date up to which the index factor was asked for, and the latest reference date that the repository holds, for which the class asks `findLatestReferenceDate`.

These interfaces are the repository. Following [interface segregation](#5374-interface-segregation-interfaces-shaped-by-their-clients), finmathly splits it by its clients, and so names the interfaces by what each one does, such as `IndexValueReader`. The class that implements them all with DynamoDB, `DynamoDbIndexValueRepository`, has the name of the pattern, and is also an adapter, as explained in [5.4.3](#543-adapter). The [registry service](#322-write-side-the-registry-service), which records the data in PostgreSQL, has repositories too, such as `ModalityRepository`. They are interfaces as well, and no class of finmathly implements them: Spring Data [JPA](#422-from-classes-to-tables-jpa-hibernate-and-migrations), a library of the framework of the services, does it.

The pattern applies two (2) principles:

1. dependency inversion, since the interfaces belong to the business side, as explained in [5.3.7.5](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules);
2. interface segregation, since each kind of client has an interface of its own, as explained in [5.3.7.4](#5374-interface-segregation-interfaces-shaped-by-their-clients).

The clients of the [index values](#224-index-and-index-values) are three (3):

1. the calculation uses `IndexValueReader`;
2. the [list of the securities that the service has received](#323-read-side-the-calculation-service) uses `LatestReferenceDateReader`, because it needs only the latest date. `IndexValueReader` extends it, because the calculation needs that date too;
3. the [queue consumer](#324-synchronization-snapshots-and-the-queue), which receives the new values and stores them, uses a third interface, `IndexValueWriter`.

The pattern also lets the tests replace the storage with an in-memory reader, `InMemoryIndexValueReader`, as [5.5.1](#551-unit-tests) shows for the [snapshots](#432-snapshots) of the [securities](#211-loan-and-security), the copies from which the prices are calculated.

#### 5.4.3 Adapter

The [Adapter↗](https://en.wikipedia.org/wiki/Adapter_pattern) pattern solves the problem of a ready-made part, such as the SDK of [AWS](#34-production-on-aws) for Java, whose interface does not match the one the code expects. A class in between implements the interface the code expects and translates each call into a call to the ready-made part. It serves modifiability, part of [maintainability](#511-maintainability): without it, every class that sends a message would know the SDK, and a change of technology would require edits in all of them, the change amplification of [5.2](#52-complexity).

In the example below, the [registry service](#322-write-side-the-registry-service) sends messages to the [calculation service](#323-read-side-the-calculation-service) through a [queue](#324-synchronization-snapshots-and-the-queue) of SQS, a service of AWS. The code expects `MessagePublisher`, and the ready-made part is `SqsClient`, a type of the library of AWS for Java. `SqsMessagePublisher` is the class in between. The interface and the class in between are shown without their comments:

```java
public interface MessagePublisher {
    void publish(String body);
}

class SqsMessagePublisher implements MessagePublisher {
    private final SqsClient sqs;
    private final String queueUrl;

    SqsMessagePublisher(SqsClient sqs, String queueUrl) {
        this.sqs = sqs;
        this.queueUrl = queueUrl;
    }

    @Override
    public void publish(String body) {
        sqs.sendMessage(request -> request.queueUrl(queueUrl).messageBody(body));
    }
}
```

`publish` speaks the language of the code, which only has a message to send. `sendMessage` speaks the language of the SDK, which also needs the address of the queue. The adapter turns one (1) call into the other, and it keeps the address of the queue, so the [outbox](#33-transactional-outbox) [relay](#332-solution-the-outbox-and-the-relay), which publishes the messages, never sees it. The relay only calls `publish`, as explained in [5.3.7.5](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules).

A [repository](#542-repository) is an interface by which the business rules find and store their data. The classes that implement the repositories with [DynamoDB](#348-databases-backups-and-restore) are adapters as well, such as `DynamoDbSecuritySnapshotRepository`, shown in [5.3.7.4](#5374-interface-segregation-interfaces-shaped-by-their-clients). Another is `DynamoDbIndexValueRepository`, the implementation of `IndexValueReader`.

Its method `findBetween` returns the values of an [index](#224-index-and-index-values) of the market, such as inflation, between two (2) dates. DynamoDB, the database, knows nothing of indexes or dates, and here finds these records by their key. In the table of these values, the key is the index followed by the date, as explained in [4.5](#45-calculation-tables-items-partition-keys-and-sort-keys). The adapter therefore translates `findBetween` into a query for one (1) index and a range of dates.

The range of a DynamoDB query includes both of its ends, while `findBetween` leaves `end` out, so the range goes from `start` to the day before `end`.

The pattern applies two (2) principles:

1. dependency inversion, since the business side owns `MessagePublisher` and the adapter implements it, as explained in [5.3.7.5](#5375-dependency-inversion-and-dependency-injection-interfaces-owned-by-the-business-rules);
2. information hiding, since `SqsMessagePublisher`, with the configuration that creates its client, is the only code of the registry service that knows the ready-made part, as explained in [5.3.1](#531-deep-modules-and-information-hiding).

Like a [strategy](#541-strategy), an adapter implements an interface, but it does not offer another way of doing a step. It translates the calls to a part that the code does not own.

### 5.5 Tests

Tests check that the code does what this README describes, and they protect every [refactoring](#539-refactoring-protected-by-tests), a change to the structure of the code that keeps its behavior. finmathly has two (2) kinds of test, unit tests and integration tests, both in the backend, which [Maven](#365-build-tools-maven-yarn-and-vite), its build tool, runs in different phases. This section also explains how each integration test starts from clean data. The frontend has no tests of its own: its build checks its types against the [contract of the API](#383-the-contract-openapi-and-swagger), and its [linter](#365-build-tools-maven-yarn-and-vite) checks its code.

Each business rule has a test named after the rule, such as `rejectsADateThatIsNotAMonthlyAnniversaryAndNamesTheAnniversariesNextToIt`, so that the tests also document the rules.

#### 5.5.1 Unit tests

A unit test checks one (1) class, or a few classes that work together, and nothing outside its own process: no database, no queue and no network. It creates the objects, calls a method and compares the result with the expected one.

The rules of the domain and the calculations are tested this way. The test below checks the [compounding factor](#221-compound-interest-and-effective-annual-rates), the number by which a value grows at a rate over a term. At $10\%$ a year, it is $1.10 \cdot 1.10 = 1.21$ over two (2) years, and $1.10$ over one (1) year.

The term of one (1) year is written with fourteen (14) decimal places. The calculation passes it that way when it cuts the term at fourteen places, by a [cut rule](#25-cut-rules), and the zeros must not change the result. The name of the test states the rule, and each line compares a result with the expected factor. `@Test`, of [JUnit↗](https://junit.org/), marks a test, and `assertThat`, of [AssertJ↗](https://docs.assertj.dev/), makes the comparison:

```java
class CompoundInterestTest {

    @Test
    void theCompoundingFactorIsOnePlusTheRateRaisedToTheTerm() {
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("2"))).isEqualByComparingTo("1.21");
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("1.00000000000000"))).isEqualByComparingTo("1.1");
    }

    // ...
}
```

In the running service, the data of each [security](#211-loan-and-security) comes from [DynamoDB](#348-databases-backups-and-restore), a database, where it is stored as a [snapshot](#432-snapshots). The calculation asks for it through an interface, so its unit tests need no database, as [5.1.2](#512-testability) asks. They use in-memory readers, which implement the same interfaces as the DynamoDB classes, as explained in [5.3.7.4](#5374-interface-segregation-interfaces-shaped-by-their-clients).

An in-memory reader is not a mock, an object that returns answers prepared for one (1) test: it keeps snapshots and finds them, as the real one does. The reader below answers `find` from a map that the test gives it:

```java
public class InMemorySecuritySnapshotReader implements SecuritySnapshotReader {
    private final Map<UUID, SecuritySnapshot> snapshots;

    public InMemorySecuritySnapshotReader(Map<UUID, SecuritySnapshot> snapshots) {
        this.snapshots = new HashMap<>(snapshots);
    }

    // ...

    @Override
    public Optional<SecuritySnapshot> find(UUID securityId) {
        return Optional.ofNullable(snapshots.get(securityId));
    }
}
```

A unit test may start a part of [Spring Boot](#342-images-and-containers) when the class that it checks works only inside it. The error handler of each service, the class that turns an error into a response in [Problem Details](#388-errors), is such a class. Its test starts the web layer alone, the part of Spring Boot that receives the calls, with `@WebMvcTest`, and sends it calls in memory, with no network and no other part of the service.

The [registry service](#322-write-side-the-registry-service) uses mocks instead of in-memory readers. In its unit tests, a mock takes the place of a [repository](#542-repository), the object that reads and writes its database.

The tests include reference cases built from rates and prices published by the [Treasury](#212-dates), which issues the bonds of the Brazilian government. They check correctness against an outside source rather than against the opinion of the code itself. A price of finmathly may differ from the official price in its last decimal places, as explained in [2.5.3](#253-difference-from-the-official-price), and such a test states that difference.

The tests also include edge cases, the dates and values at the limit of what a rule accepts, such as:

1. a [calculation date](#212-dates) on the day on which the security ends, which the calculation rejects;
2. an [event](#215-events-and-interest-periods) of the security, such as an [interest payment](#215-events-and-interest-periods), on the calculation date;
3. a rate of $-1$, which every rate must exceed;
4. a date that needs a value of an [index](#224-index-and-index-values), such as inflation, that is not yet published.

#### 5.5.2 Integration tests

An integration test checks that the parts work together. It finds what a unit test cannot see, such as a query that the database refuses, or a column that does not match its class.

To do so, the test starts a whole service and uses the pieces that the service uses: PostgreSQL for the [registry service](#322-write-side-the-registry-service), [DynamoDB](#348-databases-backups-and-restore) for the [calculation service](#323-read-side-the-calculation-service), and the [queue](#324-synchronization-snapshots-and-the-queue) between them for both. DynamoDB and the queue of production are services of AWS, so two (2) programs that behave like them take their place: [DynamoDB local](#354-pods-of-staging-the-services-and-what-stands-in-for-aws) and [ElasticMQ](#354-pods-of-staging-the-services-and-what-stands-in-for-aws). On the machine of the developer, these are the pieces of the [local environment](#36-local-environment), where the integration tests have a database, queues and tables of their own, apart from those that the services use, as listed in [3.6.8](#368-how-to-change-and-test-the-code). In the [continuous integration](#377-from-a-pull-request-to-production), the same pieces start in containers that last only as long as the run.

The pieces start without tables, and the service that a test starts creates those that it needs. The registry service runs its [migrations](#422-from-classes-to-tables-jpa-hibernate-and-migrations) on the database of the tests, and the calculation service creates the [tables](#45-calculation-tables-items-partition-keys-and-sort-keys) of the tests, whose names start with `test_`. In the continuous integration, this happens on every run, because the containers are new each time.

The tests also need the addresses of these pieces, and the user and the password of PostgreSQL, which they read from environment variables. On the machine of the developer, the script `integration-test-variables.sh` sets these variables, as explained in [3.6.8](#368-how-to-change-and-test-the-code). In the continuous integration, the file that describes the run sets them, with values of its own.

A test of the API sends a request to the service in memory, through `MockMvc`, and compares fields of the response with what the [contract of the API](#383-the-contract-openapi-and-swagger) says. It sends the request as a caller that has already passed the [check of the access token](#3107-check-of-the-access-token), so it needs no token.

One (1) test of each service, `AccessTokenCheckIT`, checks that step itself: that the service accepts a valid token and refuses a token that it should refuse. In production, the [identity provider](#310-authentication-and-authorization) signs the tokens, and the service checks the signature with the public key that the provider publishes. The test publishes a key of its own in the same way, so it can sign the tokens that it sends.

The test of the API below registers a [modality](#232-modalities), and then tries to register another with the same code. The service must refuse the second one, and its error must say which modality holds the code, who last saved it and when, as explained in [3.8.8](#388-errors):

```java
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(EmptyTables.class)
class ModalitiesApiIT {

    // ...

    @Test
    void refusesACodeThatAnotherModalityHoldsAndNamesThatModality() throws Exception {
        String holder = pathOfTheRegistered(NTN_B);

        register(withName("Another NTN-B"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.code").value("NTN-B"))
                .andExpect(jsonPath("$.modalityId").value(holder.substring(MODALITIES.length() + 1)))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    // ...
}
```

Each name in it does one (1) part of the work:

1. `@SpringBootTest` starts the service;
2. `@AutoConfigureMockMvc` gives the test its `MockMvc`;
3. `pathOfTheRegistered` registers the modality `NTN_B` and returns its path, which is `MODALITIES`, the path of all the modalities, followed by a slash and the id. `substring` takes the id from it;
4. `withName` gives the same modality another name;
5. `register` sends a `POST` with the body of a modality on behalf of `maria`, a user that the test creates with the [scopes](#3104-scopes-and-roles) `registry:read` and `registry:write`, the permissions to read and to change the registry;
6. `@ExtendWith(EmptyTables.class)` empties the tables before and after each test, as explained in [5.5.3](#553-clean-data-for-each-test);
7. each `andExpect` checks one (1) part of the response: the status 409, the `type` of the error and its fields, among them the id of the modality that holds the code.

#### 5.5.3 Clean data for each test

A test must start from data that it knows. If the tables still held what another test saved, such as a [modality](#232-modalities) with the same code, a test could fail, or pass, for a reason that has nothing to do with what it checks. This section explains how the [integration tests](#552-integration-tests) of finmathly start clean. The way depends on the kind of test: first those of the [registry service](#322-write-side-the-registry-service) that call the database directly, then those of its API, and last those of the [calculation service](#323-read-side-the-calculation-service).

In the registry service, some tests call the database directly, such as those of its tables. Most of them run inside one (1) [transaction](#47-transactions) each. `@Transactional` opens it and undoes it when the test ends, so nothing that the test saved in the database remains. A test that publishes also empties the queue before it runs.

That does not work for a test about two (2) transactions at the same time, because neither sees what the other has not yet committed. An example is the test of the [relay](#332-solution-the-outbox-and-the-relay). Two (2) relays may run at once, and each must skip the rows that the other is sending. If the test saved those rows in a transaction that it later undoes, the relays would never see them. Such a test therefore commits its rows and deletes them when it ends.

The test of the [row locks](#472-row-locks-and-the-isolation-level), in which two (2) calls want the same row at the same time, commits its rows for the same reason.

A test of the API cannot run inside a transaction of its own either, because it would hide an error. In a real call, the transaction of the service ends before the response is written, and nothing more can be read from the database after it, as explained in [4.7.1](#471-the-transaction-of-a-call). If the service forgets to read something that the response needs, the call fails. Inside a transaction of the test, the database would stay open until the test ends, the missing data would still be read, and the test would pass.

A test of the API therefore saves its data as a real call does, and the tables of the test database must be emptied. `EmptyTables`, a class of the tests that JUnit calls around each test that uses it, does so twice:

1. before each test, so that the test starts from empty tables even after a run that stopped halfway;
2. after each test, so that the tests that undo their own transaction find nothing left.

Before it empties them, it checks that the name of the database ends in `_test`, so that it never empties the database of the services.

The calculation service has no transaction to roll back, because it needs none, as explained in [4.7](#47-transactions). Each of its integration tests empties the tables and the queue that it uses before it runs, so it starts from empty ones whatever the test before it left.
