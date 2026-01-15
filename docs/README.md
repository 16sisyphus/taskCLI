# taskCLI

A simple **command-line task tracker** built in Java, based on the  
[roadmap.sh Task Tracker challenge](https://roadmap.sh/projects/task-tracker).

This project focuses on understanding **CLI programs, object modeling, and persistence**, rather than frameworks.

---

## Features

- Add tasks with a description
- List all tasks
- View task details by ID
- Update task description
- Update task status (`not_done`, `in_progress`, `done`)
- Delete tasks
- Persistent storage across program runs

Each task contains:
- a unique, sequential task ID
- task description
- task status
- creation timestamp
- last updated timestamp

---

## Commands

```bash
taskCLI add "Buy groceries"
taskCLI list
taskCLI task-detail 1
taskCLI update 1 "Buy groceries and fruits"
taskCLI mark-in-progress 1
taskCLI mark-done 1
taskCLI delete 1
taskCLI help
