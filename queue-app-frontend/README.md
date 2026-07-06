# Smart Queue & Appointment Management System - Frontend

A web-based queue and appointment management platform for hospitals, banks, and government offices.

## Overview

Frontend web application using React 19 + TypeScript + Vite + Tailwind CSS. Built for responsive UI with desktop and mobile support. Includes authentication, real-time queue updates via WebSockets, and comprehensive queue management.

## Technology Stack

- **React 19**
- **TypeScript**
- **Vite**
- **Tailwind CSS**
- **Zustand** (state management)
- **Axios** (HTTP client)
- **Socket.IO Client** (WebSocket communication)

## Prerequisites

- Node.js 18+
- npm or yarn

## Installation

### Local Development

1. Navigate to frontend directory and install dependencies:
   ```bash
   cd queue-app-frontend
   npm install
   ```

2. Create `.env` file in project root:
   ```
   # Backend API Configuration
   VITE_API_URL=http://localhost:8080
   VITE_WS_URL=ws://localhost:8080/api/v1/queue/socket

   # Auth Configuration
   VITE_JWT_ACCESS_KEY=your-jwt-access-key

   # Environment
   VITE_ENV=development
   ```

3. Run the development server:
   ```bash
   npm run dev
   ```

### Production

```bash
npm run build
```

## Project Structure

```
queue-app-frontend/
├── public/              # Static assets
├── src/
│   ├── assets/          # Global assets
│   ├── components/      # Reusable UI components
│   ├── hooks/           # Custom hooks
│   ├── layouts/         # Page layouts
│   ├── pages/           # Application pages
│   ├── services/        # API service layers
│   ├── store/           # State management
│   └── types/           # TypeScript types
└── dist/                # Build output
```

## Key Features

### Authentication
- JWT-based authentication with role-based access control
- Staff and Admin login portals
- Protected routes with middleware

### Queue Management
- Real-time queue updates via WebSockets
- Live position tracking and estimated wait time
- Staff dashboard for queue operations

### Administration
- User (Staff/Admin) management
- Service configuration with duration and capacity
- Operating hours management

### Responsive Design
- Desktop and mobile-optimized interfaces
- Tailwind CSS for styling
- Keyboard navigation support

## API Documentation

The frontend communicates with the backend API at `VITE_API_URL`. All API endpoints are documented in the backend's OpenAPI/Swagger documentation.

## Testing

Run component tests:
```bash
npm test
```

Run end-to-end tests:
```bash
npm run test:e2e
```

## CI/CD

This project is designed to be deployed on Vercel with automatic CI/CD.

## Contributing

1. Create a feature branch
2. Make your changes
3. Commit following conventional commit format
4. Push and create a pull request

## License

MIT License
