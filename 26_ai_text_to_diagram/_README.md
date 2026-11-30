# AI Text-to-Diagram with Mermaid

Use a written system description to draft diagrams with AI, express the result as Mermaid, and review it like any other change to a technical artifact. AI can accelerate the first draft, but the system facts and final design remain the author's responsibility.

## Lesson roadmap

| Timestamp | Topic |
| --- | --- |
| 0:00 | Introduction and motivation |
| 0:27 | What is text-to-diagram? |
| 0:51 | Mermaid syntax basics |
| 3:35 | Core diagram types |
| 6:41 | Prompting: vague vs. precise |
| 8:14 | The critique loop |
| 9:53 | Diagram as code and keeping diagrams in sync |

## Text-to-diagram concept

Text-to-diagram turns a natural-language description into a visual representation. A useful workflow is:

1. Describe the goal, actors or components, important relationships, and boundaries.
2. Ask for Mermaid source, not only a rendered picture.
3. Check that the diagram represents the supplied facts and does not invent components or behavior.
4. Render it, critique it, and revise the source until it communicates clearly.

Treat generated content as a draft. Confirm names, data flows, failure paths, and security boundaries with the people or implementation that define the system.

## Mermaid syntax basics

Mermaid diagrams are plain text inside a fenced block. The first line selects the diagram grammar; subsequent lines declare nodes and relationships.

```mermaid
flowchart LR
    Client[Web client] --> API[API gateway]
    API --> Service[Order service]
    Service --> Database[(Orders database)]
```

In this flowchart, `LR` means left to right, `-->` is a directed connection, and bracket shapes provide node labels. Use simple identifiers such as `OrderService` for node IDs and put readable text in labels. Quote or simplify labels containing punctuation that Mermaid may parse as syntax.

## Core diagram types

Choose a diagram by the question it should answer:

| Diagram | Best for |
| --- | --- |
| Architecture diagram | Major components, external systems, stores, and their connections |
| Sequence diagram | Messages exchanged between participants over time |
| Flowchart | A process, decision, or control-flow path |

The system-design module has more worked examples in [System Design Diagrams](../25_design_patterns_and_system_design/09_system_design_examples/SystemDesignDiagrams.md).

### Architecture diagram

An architecture diagram gives a structural view. Group related responsibilities and show only the boundaries and connections needed to answer the current question.

```mermaid
flowchart LR
    User[Customer] --> Web[Web application]
    Web --> Gateway[API gateway]
    Gateway --> Orders[Order service]
    Orders --> Store[(Order database)]
    Orders --> Queue[Event queue]
    Queue --> Worker[Notification worker]
    Worker --> Email[Email provider]
```

### Sequence diagram

A sequence diagram focuses on interactions in time. Participants are declared near the top; arrows show calls and responses from top to bottom.

```mermaid
sequenceDiagram
    actor Customer
    participant API as Order API
    participant Service as Order service
    participant DB as Order database

    Customer->>API: Place order
    API->>Service: createOrder(request)
    Service->>DB: Save order
    DB-->>Service: Order ID
    Service-->>API: Order confirmation
    API-->>Customer: Confirmation response
```

Use `alt` and `else` for meaningful branches such as success and failure, rather than drawing every implementation detail.

### Flowchart

A flowchart is useful for decisions and process steps. Label decision exits so the reader can follow each path.

```mermaid
flowchart TD
    Start([Request received]) --> Valid{Request valid?}
    Valid -->|No| Reject[Return validation error]
    Valid -->|Yes| Save[Save order]
    Save --> Done([Return confirmation])
```

## Prompt specificity

A vague prompt leaves the model to guess the audience, boundaries, and level of detail:

> Draw an order system.

A more useful prompt supplies the diagram type, scope, known components, relationships, and output constraints:

> Create a Mermaid architecture diagram for an online order placement flow. Include the customer, web client, API gateway, order service, inventory service, payment provider, order database, and notification queue. Show synchronous calls with solid arrows and asynchronous notification delivery through the queue. Do not add components not listed. Keep the diagram left-to-right and return only a valid Mermaid flowchart.

For better results, specify:

- Audience and purpose: for example, onboarding, incident review, or design discussion.
- Diagram type and direction.
- In-scope and out-of-scope systems.
- Required actors, components, data stores, and relationships.
- Important conditions, errors, or trust boundaries.
- Desired level of detail and output format.

Do not ask the model to fill gaps silently. Mark unknown details as questions or assumptions for review.

## The critique loop

The first diagram is a draft. Treat AI as both the diagram author and a reviewer, and improve the result through a short feedback loop:

1. **Generate:** Prompt for Mermaid source, then render it to inspect the first draft.
2. **Critique:** Ask what is missing, unclear, or wrong. Check completeness, correctness, readability, and whether the Mermaid renders.
3. **Refine:** Feed the critique back and request specific fixes while preserving details that are already correct.
4. **Repeat:** Render and review again until the diagram is clear and accurate. Often one or two focused passes are enough.

Example critique prompt: “Critique this diagram. What is missing, unclear, or wrong? Check that it matches the requirements and that the Mermaid syntax is valid.”

Example refinement prompt: “Apply the critique: add the payment-failure path from the payment provider back to the order service, label it as a failure response, and return the complete Mermaid source. Keep all other correct components and paths unchanged.”

## Diagram as code

Keep the Mermaid source in Markdown or a dedicated `.mmd` file under version control. Review source changes alongside the design or code change they describe. When practical, render diagrams in documentation checks so syntax errors are caught before publication.

To keep diagrams in sync:

- Name an owner or owning document for each diagram.
- Update it when components, interfaces, or important flows change.
- Review it against implementation and design decisions; a diagram is not proof that the system behaves that way.
- Keep diagrams scoped to a question so that updates remain understandable.
- Prefer clear labels and a small number of relationships over visual decoration.

## Common pitfalls

- **Ambiguous scope:** State what is included and what is intentionally omitted.
- **Invented details:** Require the model to use provided facts and list assumptions separately.
- **Wrong diagram for the question:** Use architecture for structure, sequence for interactions over time, and flowcharts for decisions.
- **Misleading arrows:** Clarify whether an edge means a request, response, event, dependency, or data flow.
- **Overloaded diagrams:** Split unrelated concerns into separate diagrams and reduce incidental detail.
- **Invalid Mermaid:** Use supported syntax, stable node IDs, and render in the same viewer used by readers.
- **Stale diagrams:** Review diagrams whenever the documented design or implementation changes.
- **Treating a generated diagram as authoritative:** Verify it with the source of truth and relevant stakeholders.

### Common gotchas

- **Vague prompts create generic diagrams:** “Draw my app” may omit the cache, queue, or load balancer. Name every required component and describe the direction and meaning of each connection.
- **Using the wrong diagram type:** A flowchart is for process and decisions; a sequence diagram is for ordered messages; an architecture diagram is for static structure. Match the diagram to the question.
- **Skipping the critique loop:** Do not ship the first draft without review. Ask what is missing or unclear; a critique pass often catches missing error paths and unlabeled arrows.
- **Trusting the diagram blindly:** AI may invent or omit components. Verify the result against requirements, code, and design decisions; a confident but incorrect diagram can mislead more than no diagram.
- **Keeping only a static image:** Exported images are difficult to diff and maintain. Keep the diagram source in Git so it can be reviewed and regenerated with the documentation.
- **Overcrowding one diagram:** Do not cram the whole system into one chart. Split it by concern; a left-to-right (`LR`) layout is often easier to read when the flow is wide.

## Interview questions and sample answers

### Turn this description into an architecture diagram

First identify the system boundary, actors, major components, data stores, and important connections in the description. Ask about ambiguous or missing facts instead of inventing them. Then choose a clear direction and generate Mermaid, for example:

```mermaid
flowchart LR
    Client[Web client] --> API[API gateway]
    API --> Service[Order service]
    Service --> DB[(Order database)]
    Service --> Queue[Notification queue]
    Queue --> Worker[Notification worker]
```

Check that every node and arrow is supported by the requirements and that the diagram answers the intended question.

### Draw a sequence diagram for this login flow

Show the participants and messages in time order. A typical password login is: the user submits credentials, the application sends them over a protected connection, the authentication service verifies the password against a stored password hash, and the service returns a session or token on success. On failure it returns a generic authentication error. Never put real passwords, secrets, or tokens in the diagram.

```mermaid
sequenceDiagram
    actor User
    participant App as Web app
    participant Auth as Authentication service
    participant Store as User store

    User->>App: Submit credentials
    App->>Auth: Login request
    Auth->>Store: Find user and password hash
    Store-->>Auth: User record
    Auth->>Auth: Verify password
    alt valid credentials
        Auth-->>App: Session or token
        App-->>User: Login successful
    else invalid credentials
        Auth-->>App: Authentication error
        App-->>User: Show generic error
    end
```

Adapt the participants and steps to the actual system; for example, MFA adds another challenge and verification exchange.

### How do you keep diagrams in sync with code?

Store diagram source beside the documentation or code it describes, assign an owner, and update it in the same change that alters an important component, interface, or flow. Review it with the implementation and design decisions, and render it in documentation checks when possible. A diagram is a useful model, but it does not prove runtime behavior.

### Sketch this flow, then critique your own design

Start with the main happy path and show actors, decisions, and outcomes. Then inspect it for missing error paths, unclear arrow meanings, unsupported assumptions, and excessive detail. Render the Mermaid and simplify confusing crossings. State any unknown behavior explicitly rather than quietly guessing.

### Explain Mermaid and diagram-as-code in your workflow

Mermaid is a text syntax for describing diagrams. Keeping that source in Markdown or `.mmd` files makes diagrams diffable, reviewable, and maintainable with the rest of the project. I use AI to draft or critique the source, render it in the target viewer, verify it against the system, and commit the corrected source with the related design or code change.

### Use AI to draft a diagram, then justify the changes

Give AI the audience, diagram type, scope, known components, relationships, and output format. Treat its result as a draft. I keep changes that improve accuracy or readability, reject invented components or incorrect flows, and call out unresolved assumptions. I can justify each change by connecting it to a requirement or making the diagram easier to understand.

### Sketch the data flow for this feature end to end

Trace data from its source through each transformation and boundary to its destination. Name the producing and consuming components, storage or queues, and relevant synchronous or asynchronous handoffs. Include validation, authorization, failure handling, and sensitive-data boundaries where they matter. Confirm the arrows represent actual data movement, not just component dependencies.

## Quick checklist

- Does the diagram answer one clear question?
- Are components, participants, and boundaries named consistently?
- Are arrows directional and labeled where their meaning is not obvious?
- Are assumptions and unknowns visible?
- Does the Mermaid render in the target environment?
- Is the source stored where future changes will be reviewed?