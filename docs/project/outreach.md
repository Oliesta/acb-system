# Volunteer Outreach

Owner: @Oliesta.

How to recruit volunteers under a project alias, without using anyone's personal profile. It follows [ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md). Each message names one role and one work package from [Roles](roles.md).

## Rules for the recruiter

- Recruit only from project accounts under the alias. Do not use personal LinkedIn, social media, phone numbers or work accounts.
- Never write from a personal account to vouch for the alias. It links the two.
- Say openly that you use a pseudonym and why. Never invent a name, photo, job or qualification.
- Explain the risk before anyone agrees to help, and never pressure someone who hesitates.
- Do not ask public officials or bidders' staff for inside information, and do not accept documents (PRV-014).
- Never name or accuse real people or organisations.
- Never thank, tag or list volunteers publicly without their written choice (PRV-006).

## Setting up contact channels

| Channel | Use for | Set up |
|---------|---------|--------|
| GitHub | Public calls for help, code and document reviews | The alias account. Issues describe the work, never the volunteer |
| Project email | First replies | Display name set to the alias. No personal recovery details visible, signature or photo |
| [Signal](https://signal.org/) | Private conversations | Alias as profile name. Share a username, set "Who can see my number" to "Nobody", and turn on disappearing messages |
| Calls | Only when text is not enough | Audio only, through Signal. A voice can identify someone, so either side may choose text instead |

Do not use a calendar invitation, shared document or video meeting from a personal account. They show names and email addresses.

## Where to recruit

Ask for a community's permission, and follow its posting rules, before posting a call.

| Where | Good for | Approach |
|-------|----------|----------|
| Issues in this repository | R03, R04, R05, R08, R09 | One issue per role, labelled `help wanted`. People come to the project, so nobody needs to be approached |
| [ZATech](https://zatech.co.za/), a South African technology community | R03, R04, R09, R13 | Check that pseudonymous accounts and volunteer calls are allowed |
| [OpenUp](https://openup.org.za/), a South African civic technology non-profit | R09, R12, advice | Write to the organisation, not to its staff individually |
| University departments (computer science, quantity surveying, law) | R03, R04, R07, R10 | Write to the general departmental address. Students need the risk explained especially clearly |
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
Volunteer wanted: <role name>

The ACB System is an open-source project that aims to show the public how South African tender funds are spent, line by line, while projects are under way. It never handles money. It is at the concept stage, with four technical spikes completed.

We need help with <work package name>:
- <deliverable 1>
- <deliverable 2>

Time: about <hours> hours a week for <period>, remote and unpaid.

Before you reply: work on tender spending can carry personal risk. You can contribute under a pseudonym, and we never name anyone without their written choice. The project coordinator also uses a pseudonym. GitHub activity is public and permanent, so please read this BEFORE you comment, star or fork:
https://github.com/Oliesta/acb-system/blob/main/CONTRIBUTING.md#contributing-privately

To reply privately, email <project email>. Please do not send confidential documents or information about real tenders.
```

### First private reply

```text
Hi,

Thank you for offering to help with <work package name>.

I coordinate the project as Oliesta. That is a pseudonym, because people who work on tender corruption in South Africa have been harmed. You're welcome to use one too, and I won't ask for your real name for this role.

Before you decide, please know:
- we can lower the risk of being identified, but we can't guarantee anonymity
- if you work for a public body or a company that bids for tenders, please get independent legal advice first
- the role is unpaid, and you can stop at any time without giving a reason.

If you'd like to go ahead, please read the volunteer terms:
https://github.com/Oliesta/acb-system/blob/main/docs/project/roles.md#volunteer-terms

A good first task is <small first task>. I'm happy to talk by text on Signal: <Signal username>.

Oliesta
```

### Co-maintainer and second reviewer (R13)

```text
Hi,

I coordinate the ACB System, an open-source project that aims to show the public how South African tender funds are spent. Oliesta is a pseudonym, for safety.

I'm looking for an experienced engineer to become co-maintainer:
- review pull requests, especially security, privacy and ledger changes
- keep the project going if I can't, so it never depends on one person.

It takes about 2 to 4 hours a week for 6 months, unpaid. You'd start by reviewing public pull requests. Because the role later includes access to the repository, we'd ask a trusted go-between to confirm your identity after about 3 months. I would not be given your name.

This role carries more risk than most, because co-maintainers are visible on GitHub. You can use a pseudonym. Please think it over before you reply.

The design and working spikes are here: https://github.com/Oliesta/acb-system

Oliesta
```

### Legal adviser (R06), sent to a firm or clinic

```text
Dear <firm or clinic name>

I coordinate the ACB System, an open-source project that aims to show the public how South African tender funds are spent. I write under a pseudonym for safety. I am willing to identify myself to an attorney once confidentiality is confirmed.

We need pro bono advice on:
- which type of legal entity suits the project, and which exposes the fewest people publicly
- the defamation and POPIA risks of publishing factual risk indicators about companies on public contracts
- how to protect the identities of volunteers and community observers.

We estimate 2 hours a week for 3 months. The project is not yet registered. Do you assist projects at this stage, and what would you need from us?

The design is public: https://github.com/Oliesta/acb-system

Oliesta
Project coordinator, ACB System
```

### Quantity surveyor (R07), sent to a department or professional body

```text
Dear <department or organisation name>

I coordinate the ACB System, an open-source project that aims to show the public how South African tender funds are spent. I write under a pseudonym for safety.

We're looking for a quantity surveyor to improve our worked example, an invented R10,000,000 village stadium:
- turn a simple budget into a realistic bill of quantities
- suggest benchmark unit prices, so prices far off the market stand out.

It takes about 2 hours a week for 2 months, unpaid. The work uses invented data only. The volunteer can use a pseudonym and will not be named without written consent.

The example is here: https://github.com/Oliesta/acb-system/blob/main/docs/context/example-stadium.md

Could you share this with anyone who may be interested? They can read the safety guidance first:
https://github.com/Oliesta/acb-system/blob/main/CONTRIBUTING.md#contributing-privately

Oliesta
Project coordinator, ACB System
```

## After someone agrees

Follow the onboarding steps in [Roles](roles.md#onboarding-steps).
