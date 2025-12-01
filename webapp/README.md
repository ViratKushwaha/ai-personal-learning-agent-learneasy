# AI Personal Learning Agent - Angular Webapp

Angular Material-based frontend for the AI Personal Learning Agent system.

## Project Structure

```
webapp/
├── src/
│   ├── app/
│   │   ├── components/         # Reusable components
│   │   │   ├── dashboard/      # Dashboard component
│   │   │   ├── courses/        # Courses listing
│   │   │   ├── sessions/       # Agent sessions
│   │   │   └── settings/       # Settings
│   │   ├── models/             # TypeScript interfaces
│   │   ├── services/           # API services
│   │   ├── app.component.*     # Root component
│   │   ├── app.module.ts       # Root module
│   │   └── app-routing.module.ts # Routing configuration
│   ├── assets/                 # Static assets
│   ├── environments/           # Environment configs
│   ├── index.html              # HTML entry point
│   ├── main.ts                 # Bootstrap file
│   ├── styles.scss             # Global styles
│   └── test.ts                 # Test configuration
├── angular.json                # Angular CLI configuration
├── tsconfig.json               # TypeScript configuration
├── karma.conf.js               # Testing configuration
├── package.json                # Dependencies
└── README.md                   # This file
```

## Features

- **Dashboard**: Overview of courses and sessions
- **Courses Management**: View, create, and manage courses
- **Sessions Tracking**: Monitor agent session execution
- **Material Design**: Modern UI with Angular Material components
- **Responsive Layout**: Works on desktop and mobile devices

## Services

- `CourseService`: Manage courses
- `TopicService`: Manage course topics
- `ContentService`: Manage topic content
- `AgentSessionService`: Manage agent sessions
- `UserService`: User management

## Installation

```bash
npm install
```

## Development Server

```bash
npm start
```

Navigate to `http://localhost:4200/`. The app will automatically reload if you change any of the source files.

## Build

```bash
npm run build
```

Build artifacts will be stored in the `dist/` directory.

## Testing

```bash
npm test
```

Run unit tests via Karma.

## Environment Configuration

### Development (`src/environments/environment.ts`)
```typescript
apiBaseUrl: 'http://localhost:8080/api'
```

### Production (`src/environments/environment.prod.ts`)
```typescript
apiBaseUrl: '/api'
```

## Technologies

- **Angular 17**: Frontend framework
- **Angular Material**: UI component library
- **RxJS**: Reactive programming
- **TypeScript**: Type-safe development
- **SCSS**: Styling

## Material Components Used

- MatToolbar
- MatSidenav
- MatCard
- MatTable
- MatButton
- MatIcon
- MatMenu
- MatForm
- MatTabsGroup
- MatProgressSpinner
