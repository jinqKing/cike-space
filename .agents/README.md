# Project-local agent guidance

`skills/` contains the 18 PICO Spatial development Skills used by this project. Keep the copies versioned with the application so another development machine can use the same design, implementation, SDK, accessibility, performance and QA guidance without depending on a per-user AgentDock installation. Each Skill declares Apache-2.0 in its `SKILL.md` front matter.

`local/` is intentionally ignored by Git. It may contain host-specific PICO CLI/plugin instructions or environment state. Never copy `.pico-env.json`, operation tokens, local SDK paths or host credentials into the public repository.

Project-specific instructions remain in the root `AGENTS.md`.
