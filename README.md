# Learnings

Full-stack apps I build while learning new technologies. Each app has its own frontend, backend and database, and is containerized with Docker, built with Jenkins and deployed to Google Cloud.

## Apps

| App | Description | Frontend | Backend | Database |
|-----|-------------|----------|---------|----------|
| [Bookmark Manager](bookmark-manager) | Save, tag and search useful links, with a personal account | React | Node.js, Express | Supabase (PostgreSQL) |
| [Habit Tracker](habit-tracker) | Track daily habits and see your streaks | Flutter | Spring Boot | PostgreSQL |

## DevOps

Every app uses the same setup:

- **Docker** and Docker Compose to run the whole app locally with one command
- **Jenkins** pipeline to build the images on every push
- **Google Cloud Run** to host the containers

## Structure

```
Learnings/
├── bookmark-manager/
│   ├── frontend/        React
│   ├── backend/         Express
│   ├── compose.yaml
│   └── Jenkinsfile
└── habit-tracker/
    ├── mobile/          Flutter
    ├── backend/         Spring Boot
    ├── compose.yaml
    └── Jenkinsfile
```

Each app folder has its own README with setup and run instructions.
