<<<<<<< HEAD
# DevOpsProject2
DevOpsProject2
=======
# NetXperts DevOps LMS - Project Management System

A comprehensive Learning Management System for DevOps courses, built with Java Spring Boot, MySQL, and integrated with Google Drive for content storage.

![NetXperts Logo](src/main/resources/static/images/netxperts_logo.png)

## 🌟 Features

### Admin Features
- **Dashboard**: Overview of courses, students, and statistics
- **Course Management**: Create, edit, and manage courses
- **Project Management**: Add projects with videos, PPTs, notes, and assignments
- **Student Management**: View and manage registered students
- **Google Drive Integration**: Store all course materials in Google Drive

### Student Features
- **User Registration/Login**: Secure authentication system
- **Course Browser**: View and enroll in available courses
- **Learning Interface**: Watch videos, view presentations, read notes
- **Progress Tracking**: Visual progress bars for each course and project
- **Assignment System**: View and complete assignments
- **Certificates**: Automatic certificate generation upon course completion
- **Contact Admin**: Email admin for assignment queries

## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.2
- **Frontend**: Thymeleaf, HTML5, CSS3, JavaScript
- **Database**: MySQL 8.0
- **Security**: Spring Security with BCrypt password encoding
- **Cloud Storage**: Google Drive API
- **Email**: Spring Mail (SMTP)

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Google Cloud Console account (for Drive API)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/netxperts/devops-lms.git
cd devops-lms
```

### 2. Configure MySQL Database
```sql
-- Create the database (will be auto-created, but you can do it manually)
CREATE DATABASE netxperts_lms;
CREATE USER 'lmsuser'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON netxperts_lms.* TO 'lmsuser'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Update Application Properties
Edit `src/main/resources/application.properties`:
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/netxperts_lms
spring.datasource.username=lmsuser
spring.datasource.password=your_password

# Google Drive Configuration
google.drive.folder.id=YOUR_GOOGLE_DRIVE_FOLDER_ID

# Email Configuration
spring.mail.username=pmauyooran@gmail.com
spring.mail.password=your_app_password
```

### 4. Setup Google Drive API (Optional)
1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Create a new project
3. Enable Google Drive API
4. Create Service Account credentials
5. Download the JSON key file
6. Rename to `credentials.json` and place in `src/main/resources/`

### 5. Build and Run
```bash
# Build the project
mvn clean package -DskipTests

# Run the application
java -jar target/devops-lms-1.0.0.jar
```

### 6. Access the Application
- URL: `http://localhost:8080`
- Default Admin Login:
  - Username: `admin`
  - Password: `admin123`

⚠️ **Important**: Change the admin password after first login!

## 📁 Project Structure

```
netxperts-devops-lms/
├── src/
│   ├── main/
│   │   ├── java/com/netxperts/lms/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # Web controllers
│   │   │   ├── model/           # Entity classes
│   │   │   ├── repository/      # Data repositories
│   │   │   ├── security/        # Security configuration
│   │   │   └── service/         # Business logic
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/         # Stylesheets
│   │       │   ├── js/          # JavaScript files
│   │       │   └── images/      # Static images
│   │       └── templates/
│   │           ├── admin/       # Admin templates
│   │           └── student/     # Student templates
│   └── test/                    # Test files
├── pom.xml                      # Maven configuration
└── README.md                    # This file
```

## 🌐 Deployment on Amazon EC2

### Step 1: Launch EC2 Instance
1. Log in to AWS Console
2. Launch EC2 instance (Amazon Linux 2 or Ubuntu 22.04)
3. Instance type: t2.medium or higher recommended
4. Configure security group:
   - SSH (22) - Your IP
   - HTTP (80) - Anywhere
   - HTTPS (443) - Anywhere
   - Custom TCP (8080) - Anywhere

### Step 2: Connect to EC2
```bash
ssh -i your-key.pem ec2-user@your-ec2-public-ip
```

### Step 3: Install Java 17
```bash
# For Amazon Linux 2
sudo amazon-linux-extras install java-openjdk17 -y

# For Ubuntu
sudo apt update
sudo apt install openjdk-17-jdk -y

# Verify installation
java -version
```

### Step 4: Install MySQL
```bash
# For Amazon Linux 2
sudo yum install mysql-server -y
sudo systemctl start mysqld
sudo systemctl enable mysqld

# For Ubuntu
sudo apt install mysql-server -y
sudo systemctl start mysql
sudo systemctl enable mysql

# Secure installation
sudo mysql_secure_installation
```

### Step 5: Configure MySQL
```bash
sudo mysql -u root -p

# In MySQL shell:
CREATE DATABASE netxperts_lms;
CREATE USER 'lmsuser'@'localhost' IDENTIFIED BY 'StrongPassword123!';
GRANT ALL PRIVILEGES ON netxperts_lms.* TO 'lmsuser'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Step 6: Deploy Application
```bash
# Create application directory
sudo mkdir -p /opt/netxperts-lms
cd /opt/netxperts-lms

# Upload your JAR file (from local machine)
scp -i your-key.pem target/devops-lms-1.0.0.jar ec2-user@your-ec2-ip:/opt/netxperts-lms/

# Create application.properties for production
sudo nano /opt/netxperts-lms/application.properties
```

Add production configuration:
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/netxperts_lms
spring.datasource.username=lmsuser
spring.datasource.password=StrongPassword123!
spring.jpa.hibernate.ddl-auto=update
```

### Step 7: Create Systemd Service
```bash
sudo nano /etc/systemd/system/netxperts-lms.service
```

Add service configuration:
```ini
[Unit]
Description=NetXperts DevOps LMS
After=syslog.target network.target

[Service]
User=ec2-user
WorkingDirectory=/opt/netxperts-lms
ExecStart=/usr/bin/java -jar -Dspring.config.location=/opt/netxperts-lms/application.properties /opt/netxperts-lms/devops-lms-1.0.0.jar
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### Step 8: Start the Service
```bash
sudo systemctl daemon-reload
sudo systemctl start netxperts-lms
sudo systemctl enable netxperts-lms

# Check status
sudo systemctl status netxperts-lms

# View logs
sudo journalctl -u netxperts-lms -f
```

### Step 9: Configure Nginx (Optional - for domain/SSL)
```bash
sudo yum install nginx -y  # or apt install nginx
sudo nano /etc/nginx/conf.d/netxperts-lms.conf
```

Add Nginx configuration:
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

```bash
sudo systemctl start nginx
sudo systemctl enable nginx
```

## 📧 Email Configuration

For Gmail SMTP, create an App Password:
1. Go to Google Account settings
2. Security → 2-Step Verification → App passwords
3. Generate a new app password
4. Use this password in `spring.mail.password`

## 🔒 Security Recommendations

1. **Change default admin password immediately**
2. **Use strong database passwords**
3. **Enable HTTPS with SSL certificate**
4. **Configure firewall rules properly**
5. **Regular database backups**
6. **Keep dependencies updated**

## 📝 Adding Course Content

### Using Google Drive Links
1. Upload files to Google Drive
2. Set sharing to "Anyone with the link can view"
3. Copy the sharing link
4. Paste in the project form (Video URL, PPT URL, etc.)

### Supported URL Formats
- Google Drive: `https://drive.google.com/file/d/FILE_ID/view`
- Google Slides: `https://docs.google.com/presentation/d/PRESENTATION_ID/edit`
- Google Docs: `https://docs.google.com/document/d/DOC_ID/edit`
- YouTube: `https://www.youtube.com/watch?v=VIDEO_ID`

## 🎨 Color Scheme

The application uses NetXperts brand colors:
- Primary Blue: `#2E4A7D`
- Primary Green: `#6BBF4E`

## 📞 Support

For technical support or questions:
- Email: pmauyooran@gmail.com

## 📄 License

This project is proprietary software owned by NetXperts (Pvt) Ltd.

---

**Developed for NetXperts (Pvt) Ltd.**
>>>>>>> fb81dc9 (Add CI/CD pipeline for S3 deployment)
