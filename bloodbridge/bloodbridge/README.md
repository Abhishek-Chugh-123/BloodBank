# Blood Bridge - Blood Donation Management System

A Spring Boot web application that connects blood donors with patients in need, facilitating the life-saving process of blood donation.

## Features

### For Patients
- **User Registration**: Easy registration with personal details and blood group
- **Blood Request Creation**: Create detailed blood requests with urgency levels
- **Request Management**: View, edit, and cancel your blood requests
- **Donor Search**: Find available donors by blood group

### For Donors
- **Donor Registration**: Register as a blood donor to help others
- **Request Browsing**: View all active blood requests
- **Filtering**: Filter requests by blood group to find matching needs
- **Direct Contact**: Contact information available for coordination

### System Features
- **Responsive Design**: Works on desktop, tablet, and mobile devices
- **Real-time Updates**: See the latest requests and donor availability
- **Status Tracking**: Track request status (Active, Fulfilled, Cancelled)
- **Urgency Levels**: Priority system for critical blood needs

## Technology Stack

- **Backend**: Spring Boot 2.7.0
- **Database**: MySQL with Hibernate/JPA
- **Frontend**: Thymeleaf, Bootstrap 5, Font Awesome
- **Build Tool**: Maven
- **Java Version**: 11

## Prerequisites

Before running the application, make sure you have:

1. **Java 11** or higher installed
2. **Maven 3.6+** installed
3. **MySQL 8.0+** installed and running
4. **Git** (for cloning the repository)

## Database Setup

1. **Create MySQL Database**:
   ```sql
   CREATE DATABASE blood_bridge;
   ```

2. **Create MySQL User** (optional):
   ```sql
   CREATE USER 'bloodbridge'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON blood_bridge.* TO 'bloodbridge'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Update Database Configuration**:
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/blood_bridge
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```

## Installation & Running

1. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   cd bloodbridge
   ```

2. **Build the Application**:
   ```bash
   mvn clean install
   ```

3. **Run the Application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the Application**:
   Open your browser and navigate to `http://localhost:8080`

## Application Structure

```
bloodbridge/
├── src/main/java/com/example/
│   ├── controller/          # REST Controllers
│   │   ├── HomeController.java
│   │   ├── PatientController.java
│   │   └── RequestController.java
│   ├── entity/             # JPA Entities
│   │   ├── Patient.java
│   │   └── BloodRequest.java
│   ├── repository/         # Data Access Layer
│   │   ├── PatientRepository.java
│   │   └── BloodRequestRepository.java
│   ├── service/           # Business Logic
│   │   ├── PatientService.java
│   │   └── RequestService.java
│   └── App.java           # Main Application Class
├── src/main/resources/
│   ├── templates/         # Thymeleaf Templates
│   │   ├── layout/
│   │   ├── patient/
│   │   └── request/
│   └── application.properties
└── pom.xml               # Maven Dependencies
```

## Database Schema

The application will automatically create the following tables:

### patients
- `id` (Primary Key)
- `name`
- `email` (Unique)
- `password`
- `blood_group`
- `phone_number`
- `address`
- `age`
- `is_donor` (Boolean)

### blood_requests
- `id` (Primary Key)  
- `blood_group`
- `hospital`
- `units`
- `urgency_level`
- `needed_by`
- `contact_number`
- `additional_notes`
- `status`
- `created_at`
- `patient_id` (Foreign Key)

## Usage Guide

### Getting Started

1. **Visit the Homepage**: Navigate to `http://localhost:8080`
2. **Register as a Patient**: Click "Register" and fill in your details
3. **Mark as Donor**: Check "I want to be a blood donor" during registration if you want to donate
4. **Login**: Use your email and password to login

### Creating Blood Requests

1. **Login** to your account
2. **Go to Dashboard** and click "Create Blood Request"
3. **Fill in Details**:
   - Blood group needed
   - Number of units
   - Hospital name
   - Urgency level
   - Contact information
   - Additional notes
4. **Submit** the request

### Finding Donors

1. **Navigate** to "Find Donors" from the main menu
2. **Filter** by blood group if needed
3. **View** donor contact information
4. **Contact** donors directly for coordination

## API Endpoints

### Patient Management
- `GET /patients/register` - Registration form
- `POST /patients/register` - Create new patient
- `GET /patients/login` - Login form
- `POST /patients/login` - Authenticate patient
- `GET /patients/dashboard` - Patient dashboard
- `GET /patients/donors` - List all donors

### Blood Request Management
- `GET /requests/create` - Create request form
- `POST /requests/create` - Create new request
- `GET /requests/all` - List all active requests
- `GET /requests/my-requests` - List patient's requests
- `GET /requests/details/{id}` - View request details
- `POST /requests/fulfill/{id}` - Mark request as fulfilled
- `POST /requests/cancel/{id}` - Cancel request

## Configuration

### Application Properties

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/blood_bridge
spring.datasource.username=root
spring.datasource.password=your_password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Thymeleaf Configuration
spring.thymeleaf.cache=false

# Server Configuration
server.port=8080
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Troubleshooting

### Common Issues

1. **Database Connection Error**:
   - Ensure MySQL is running
   - Check database credentials in `application.properties`
   - Verify database exists

2. **Port Already in Use**:
   - Change port in `application.properties`: `server.port=8081`
   - Or kill the process using port 8080

3. **Build Errors**:
   - Ensure Java 11+ is installed
   - Run `mvn clean install` to resolve dependencies

## Future Enhancements

- Email notifications for blood requests
- SMS integration for urgent requests
- Blood bank integration
- Mobile application
- Advanced search and filtering
- User ratings and reviews
- Appointment scheduling

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support, please email help@bloodbridge.com or create an issue in the repository.

---

**Blood Bridge** - Connecting lives through the gift of blood donation. Every drop counts, every life matters.