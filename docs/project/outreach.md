# Volunteer Outreach

Owner: @Oliesta.

How to recruit volunteers under a project alias, without using anyone's personal profile. It follows [ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md). Each message names one role and one work package from [Roles](roles.md).

## Rules for the recruiter

- Recruit only from project accounts under the alias. Do not use personal LinkedIn, social media, phone numbers or work accounts.
- Never write from a personal account to vouch for the alias. It links the two.
- Lead with the purpose, the work and what the volunteer gains. Keep safety detail out of first messages: one line on privacy with a link is enough.
- Have the [safety conversation](roles.md#safety-conversation) during onboarding, before the volunteer agrees to the terms. Answer honestly at any time if someone asks about risk.
- Say that Oliesta is a project name, not a legal name. Never invent a name, photo, job or qualification.
- Never pressure someone who hesitates.
- Do not ask public officials or bidders' staff for inside information, and do not accept documents (PRV-014).
- Never name or accuse real people or organisations.
- Never thank, tag or list volunteers publicly without their written choice (PRV-006).

## Setting up contact channels

| Channel | Use for | Set up |
|---------|---------|--------|
| GitHub | Public calls for help, code and document reviews | The alias account. Issues describe the work, never the volunteer |
| Project email | First replies | Display name set to the alias. No personal recovery details visible, signature or photo |
| [Signal](https://signal.org/) | Private conversations | Alias as profile name. Share a username, set "Who can see my number" to "Nobody", and turn on disappearing messages |
| [Slack](https://slack.com/) | Day-to-day work with volunteers who have agreed to join | See [Using Slack](#using-slack) |
| Calls | Only when text is not enough | Audio only, through Signal. A voice can identify someone, so either side may choose text instead |

Do not use a calendar invitation, shared document or video meeting from a personal account. They show names and email addresses.

### Using Slack

Slack is for conversation. It is not a private channel and not a record.

- Volunteers join only after they agree in writing. Slack is optional: email and GitHub work too.
- Before joining, tell them that other members can see their Slack name, photo and time zone, and can message them. Suggest a pseudonym and a separate email address if they want privacy.
- Hide members' email addresses in the workspace settings before inviting anyone. Slack [shows them by default](https://slack.com/help/articles/228020667-Manage-email-display).
- Only the coordinator invites people. Do not share an open invitation link.
- Add each person only to the channels they need.
- Never post personal information, passwords, confidential documents, tip-offs, conflict of interest declarations or security problems. Security problems follow the [security policy](../../SECURITY.md).
- Record decisions in the repository the same week. On the free plan, Slack [hides messages after 90 days and deletes them after 1 year](https://slack.com/help/articles/27204752526611-Feature-limitations-on-the-free-version-of-Slack).
- Remove a person's access on the day they leave.

## Where to recruit

Ask for a community's permission, and follow its posting rules, before posting a call.

| Where | Good for | Approach |
|-------|----------|----------|
| Issues in this repository | R03, R04, R05, R08, R09 | One issue per role, labelled `help wanted`. People come to the project, so nobody needs to be approached |
| [ZATech](https://zatech.co.za/), a South African technology community | R03, R04, R09, R13 | Check that pseudonymous accounts and volunteer calls are allowed |
| [OpenUp](https://openup.org.za/), a South African civic technology non-profit | R09, R12, advice | Write to the organisation, not to its staff individually |
| University departments (computer science, quantity surveying, law) | R03, R04, R07, R10 | Write to the general departmental address. Offer it as portfolio or project experience |
| Law firms' pro bono programmes and [ProBono.Org](https://probono.org.za/) | R06 | Ask first whether they help projects that are not yet registered |
| A trusted go-between | R06, R12, R13 | See below |

These are suggestions. The project has no agreement with any organisation listed.

### Using a go-between

Some people will reasonably not work with someone they cannot identify. A trusted lawyer or civil society organisation can introduce the project, confirm that a real person is behind it, and carry out identity checks, without giving either side the other's name. Agree in writing what the go-between may say.

## Building trust in stages

An open call can attract people who want to identify or damage the project. Trust is earned through work, not claims.

| Stage | Requirement | Access |
|-------|-------------|--------|
| 1. Newcomer | None | Public repository only. Contributes through pull requests |
| 2. Regular contributor | At least 3 accepted contributions over at least 4 weeks, and volunteer terms accepted | Work package assigned |
| 3. Trusted role (R13, moderators, anyone with keys or personal information) | Stage 2, at least 3 months of contributions, and an identity check by a go-between (PRV-007) | Only what the role needs, reviewed every 6 months |

The numbers are proposed. The first co-maintainer starts by reviewing pull requests, which needs no special access. Write access to the repository comes at stage 3.

**Warning signs.** Stop and take advice if someone:

- asks who the coordinator or other volunteers are, where they live or where they work
- insists on a video call, a meeting in person or a phone number
- sends unexpected files or links, or asks you to install something
- offers money, inside information or confidential documents
- pushes for access or a quick decision.

Do not accuse them. Decline politely, keep the messages, and tell the co-maintainer once there is one.

## Templates

Replace everything in angle brackets.

### Public call for help

Use as a GitHub issue or community post.

```text
Help South Africans see how public money is spent

The ACB System is an open-source project that aims to show the public how tender funds are used, line by line, while projects are under way. Schools, clinics, roads and stadiums belong to all of us, and we should be able to see what they cost.

We're looking for a volunteer <role name> to help with <work package name>:
- <deliverable 1>
- <deliverable 2>

What you'd get:
- a real problem to work on, with a clear scope and end date
- a say in the design of a project at an early stage
- experience with <relevant skills, for example ledgers, open data or privacy by design>

Time: about 2 hours a week (at least 6 hours a month), remote and unpaid. AI coding tools are welcome. The design is documented and four technical spikes are complete, with working code.

You can contribute under your own name or a username. Take a look at our privacy options before you start:
https://github.com/Oliesta/acb-system/blob/main/CONTRIBUTING.md#contributing-privately

Interested? Comment here, or email <project email>.
```

### First private reply

```text
Hi <name or username>,

Thank you for offering to help with <work package name>. It's great to have you.

I'm Oliesta, the project coordinator. That's my project name, and you're welcome to use one too.

A good first task is <small first task>. It should take about <hours> hours and will show you how we work.

Before you start, please read the volunteer terms. They're short, and cover licensing, privacy and safety:
https://github.com/Oliesta/acb-system/blob/main/docs/project/roles.md#volunteer-terms

I'd also like a short chat, by text or call, to agree the scope and answer your questions. You can reach me on Signal: <Signal username>.

Oliesta
```

### Co-maintainer and second reviewer (R13)

```text
Hi <name or username>,

I coordinate the ACB System, an open-source project that aims to show South Africans how tender funds are spent, line by line. I go by Oliesta on the project.

I'm looking for an experienced engineer to become co-maintainer and help shape the project from the start:
- review pull requests, especially security, privacy and ledger changes
- share technical decisions with me, and keep things moving when I'm away.

There are interesting problems to work on: tamper-evident records, privacy by design, and unreliable public data. Four spikes are complete, with working code and tests.

It takes about 2 hours a week for 6 months, unpaid. You'd start by reviewing pull requests, and repository access would follow after about 3 months and an identity check by a trusted third party.

Have a look: https://github.com/Oliesta/acb-system

Would you be open to a chat?

Oliesta
```

### Public partner (R14)

Send only to people the recruiter or a go-between has reason to trust. Do not post it publicly.

```text
Hi <name>,

I coordinate the ACB System, an open-source project that aims to show South Africans how tender funds are spent, line by line. Oliesta is my project name.

I'm looking for a partner with a South African company to be the project's public face for funding. The first target is the UNICEF Venture Fund, which offers up to US$100,000 without taking a share of the company. Its last blockchain call asked for tools that improve accountability with tamper-proof records, which is what we are building.

What you'd bring:
- a registered private company (or willingness to start one) that does not bid for public tenders
- your name and voice on the application and pitch video
- about 2 hours a week, and more close to a deadline.

What we bring:
- the design, the working spikes and a prototype planned for March 2027
- a clear written agreement on money, roles and independence, checked by a lawyer.

There is no guarantee of funding. This is a visible role, so I'd like to talk through what that means before you decide.

The project is here: https://github.com/Oliesta/acb-system

Would you be open to a conversation?

Oliesta
```

### Legal adviser (R06), sent to a firm or clinic

```text
Dear <firm or clinic name>

I coordinate the ACB System, an open-source project that aims to show the public how South African tender funds are spent. Oliesta is a project name. I will gladly identify myself to an attorney once confidentiality is confirmed.

We would value pro bono advice on:
- which type of legal entity suits the project, and how a separate company could apply for grants without controlling what we publish
- publishing factual risk indicators about companies on public contracts (defamation and POPIA)
- protecting the personal information of volunteers and community observers.

We estimate 2 hours a week for 3 months. The project is not yet registered. Do you assist projects at this stage, and what would you need from us?

The design is public: https://github.com/Oliesta/acb-system

Oliesta
Project coordinator, ACB System
```

### Quantity surveyor (R07), sent to a department or professional body

```text
Dear <department or organisation name>

I coordinate the ACB System, an open-source project that aims to show the public how South African tender funds are spent. I go by Oliesta on the project.

We're looking for a quantity surveyor, or a senior student with supervision, to bring real-world pricing knowledge to our worked example, an invented R10,000,000 village stadium:
- turn a simple budget into a realistic bill of quantities
- suggest benchmark unit prices, so prices far off the market stand out.

It takes about 2 hours a week for 2 months, unpaid, and uses invented data only. It could suit a student project. Volunteers choose whether to be credited.

The example is here: https://github.com/Oliesta/acb-system/blob/main/docs/context/example-stadium.md

Could you share this with anyone who may be interested?

Oliesta
Project coordinator, ACB System
```

## After someone agrees

Follow the onboarding steps in [Roles](roles.md#onboarding-steps).
