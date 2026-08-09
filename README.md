# Crime Heatmap Application

## Overview
Crime Heatmap is a web application that enables citizens to anonymously report crimes and view crime hotspots across India. The application features an interactive map-based heatmap visualization, user authentication, and admin approval workflow for reported incidents.

The system is designed to help communities identify crime patterns and take preventive measures while maintaining reporter anonymity.

## Technology Stack

### Backend
- **Framework**: Spring Boot 2.7.12
- **Language**: Java 11+
- **Database**: PostgreSQL
- **Security**: Spring Security with JWT authentication
- **API**: RESTful API endpoints
- **Dependencies**: 
  - Spring Web
  - Spring Data JPA
  - Spring Security
  - JWT (jjwt)
  - PostgreSQL JDBC driver
  - Bean Validation

### Frontend
- **Framework**: Static HTML/CSS/JavaScript with Bootstrap 5
- **Mapping Library**: Leaflet.js with MarkerCluster and Heatmap plugins
- **Styling**: Custom CSS with light/dark theme support
- **Development Server**: http-server
- **Build Tool**: npm

## Architecture
The application follows a classic client-server architecture with separate frontend and backend components:

- **Backend**: Provides REST API endpoints for authentication, reporting, and data retrieval
- **Frontend**: Interactive web interface with map visualization and user forms

## Key Features

### User Features
- **Anonymous Reporting**: Submit crime reports without revealing identity
- **Interactive Heatmap**: Visualize crime density across India with severity-based coloring
- **Filtering**: Show/hide crime reports by severity level (Low, Medium, High)
- **Theme Support**: Light and dark mode options
- **Responsive Design**: Works on desktop and mobile devices

### Admin Features
- **Report Approval**: Review and approve/reject pending crime reports
- **User Management**: Admin users can manage accounts
- **Data Insights**: View statistics on total reports, hotspots, and pending items

## Application Flow

1. **User Registration/Login**: Users can register or log in to access additional features
2. **Crime Reporting**: Fill out form with title, description, location, and severity
3. **Admin Review**: Reports are initially marked as "PENDING" and require admin approval
4. **Heatmap Visualization**: Approved reports appear on the interactive map with color-coded severity indicators
5. **Statistics Dashboard**: View real-time statistics about reported crimes

## Installation and Setup

### Backend Setup
1. Install PostgreSQL and create a database named `crime_db`
2. Update database credentials in `backend/src/main/resources/application.properties` if needed
3. Navigate to the `backend` directory
4. Build and run: `mvn clean package && mvn spring-boot:run`
5. The backend will be available at `http://localhost:8080`

### Frontend Setup
1. Navigate to the `frontend` directory
2. Install dependencies: `npm install`
3. Start development server: `npm start`
4. The frontend will be available at `http://localhost:8081`

## Default Credentials
- **Admin User**: admin@example.com / Admin@123
- **Regular User**: user@example.com / User@123

## File Structure
```
├── backend/          # Spring Boot backend application
│   ├── src/          # Java source code
│   ├── pom.xml       # Maven configuration
│   └── README-backend.md  # Backend-specific documentation
├── frontend/         # Static frontend application
│   ├── css/          # Stylesheets
│   ├── js/           # JavaScript files (API integration, theme)
│   ├── *.html        # HTML pages (index, heatmap, report, login, etc.)
│   └── README-frontend.md  # Frontend-specific documentation
└── project.bat       # Windows batch script for project setup
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Authenticate user and get JWT token
- `POST /api/auth/forgot` - Request password reset token
- `POST /api/auth/reset` - Reset password with token

### Reports
- `POST /api/reports` - Create new crime report
- `GET /api/reports` - List approved reports (or all reports for admins)
- `GET /api/reports/my` - List user's own reports
- `PUT /api/reports/{id}/status` - Update report status (admin only)

## License
This application is provided under the MIT License.