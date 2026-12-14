# Spring AI Chat with Memory and Image Generation

A Spring Boot + Spring AI web app with three features: a chat that remembers each user's conversation, a travel guide built from a prompt template, and image generation.

## Features

- **Chat with per-session memory**: `MessageChatMemoryAdvisor` keeps history per HTTP session, so two browsers never share a conversation
- **Travel guide**: a `PromptTemplate` filled from a form (place, month, language, budget), sent on a client without memory
- **Image generation**: `ImageModel` with OpenAI `gpt-image-2` (the image comes back as base64 and is shown as a data URL)
- **Three providers by Spring profile**: GitHub Models (default, free), OpenAI, Azure AI Foundry

## Tech stack

| Part | Version |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.10 |
| Spring AI | 1.0.0-M6 (OpenAI starter) |
| UI | Thymeleaf |

## Run locally

Pick a provider and set its environment variable before starting the app:

| Profile | Env variable | Chat | Image |
|---|---|---|---|
| default (GitHub Models) | `GITHUB_TOKEN` | `openai/gpt-4o-mini` | off |
| `openai` | `OPENAI_API_KEY` | `gpt-4o-mini` | `gpt-image-2` |
| `azure` | `AZURE_FOUNDRY_KEY`, `AZURE_FOUNDRY_ENDPOINT` | your deployment | your deployment |

```
./mvnw spring-boot:run                                              # GitHub Models
./mvnw spring-boot:run -Dspring-boot.run.profiles=openai            # OpenAI
```

Then open `http://localhost:8080`.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET / POST | `/`, `/askAnything` | Chat with memory |
| GET / POST | `/showTravelGuide` | Travel guide form |
| GET / POST | `/imageGenerator` | Image generation |

## What I learned

- Chat memory in Spring AI is an advisor around the call; the conversation id decides whose history is used
- Keeping one-shot requests (travel guide) out of the chat memory saves tokens
- Switching providers with profiles and config only, without touching controllers
