#!/bin/bash
# NetXperts DevOps LMS - EC2 Deployment Script
# Run this script on a fresh Amazon Linux 2 or Ubuntu instance

set -e

echo "=========================================="
echo "NetXperts DevOps LMS - EC2 Setup Script"
echo "=========================================="

# Detect OS
if [ -f /etc/os-release ]; then
    . /etc/os-release
    OS=$ID
fi

echo "Detected OS: $OS"

# Update system
echo "Updating system packages..."
if [ "$OS" == "amzn" ] || [ "$OS" == "rhel" ] || [ "$OS" == "centos" ]; then
    sudo yum update -y
elif [ "$OS" == "ubuntu" ] || [ "$OS" == "debian" ]; then
    sudo apt update && sudo apt upgrade -y
fi

# Install Java 17
echo "Installing Java 17..."
if [ "$OS" == "amzn" ]; then
    sudo amazon-linux-extras install java-openjdk17 -y
elif [ "$OS" == "ubuntu" ] || [ "$OS" == "debian" ]; then
    sudo apt install openjdk-17-jdk -y
fi

java -version

# Install MySQL
echo "Installing MySQL..."
if [ "$OS" == "amzn" ]; then
    sudo yum install mysql-server -y
    sudo systemctl start mysqld
    sudo systemctl enable mysqld
elif [ "$OS" == "ubuntu" ] || [ "$OS" == "debian" ]; then
    sudo apt install mysql-server -y
    sudo systemctl start mysql
    sudo systemctl enable mysql
fi

# Create application directory
echo "Creating application directory..."
sudo mkdir -p /opt/netxperts-lms
sudo chown $USER:$USER /opt/netxperts-lms

# Create database setup script
echo "Creating database setup..."
cat > /tmp/db_setup.sql << 'EOF'
CREATE DATABASE IF NOT EXISTS netxperts_lms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'lmsuser'@'localhost' IDENTIFIED BY 'NetXperts@2024!';
GRANT ALL PRIVILEGES ON netxperts_lms.* TO 'lmsuser'@'localhost';
FLUSH PRIVILEGES;
EOF

echo "Please enter MySQL root password to setup database:"
sudo mysql -u root -p < /tmp/db_setup.sql
rm /tmp/db_setup.sql

echo "Database created successfully!"

# Create application.properties
echo "Creating application configuration..."
cat > /opt/netxperts-lms/application.properties << 'EOF'
# Server Configuration
server.port=8080

# MySQL Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/netxperts_lms?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=lmsuser
spring.datasource.password=NetXperts@2024!
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Thymeleaf Configuration
spring.thymeleaf.cache=true

# File Upload Configuration
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=500MB
spring.servlet.multipart.max-request-size=500MB

# Admin Email
admin.email=pmauyooran@gmail.com

# Session Configuration
server.servlet.session.timeout=30m

# Logging
logging.level.com.netxperts=INFO
EOF

echo "Application configuration created!"

# Create systemd service
echo "Creating systemd service..."
sudo tee /etc/systemd/system/netxperts-lms.service > /dev/null << 'EOF'
[Unit]
Description=NetXperts DevOps LMS
After=syslog.target network.target mysql.service

[Service]
User=ec2-user
WorkingDirectory=/opt/netxperts-lms
ExecStart=/usr/bin/java -Xms512m -Xmx1024m -jar -Dspring.config.location=/opt/netxperts-lms/application.properties /opt/netxperts-lms/devops-lms-1.0.0.jar
SuccessExitStatus=143
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload

echo ""
echo "=========================================="
echo "Setup Complete!"
echo "=========================================="
echo ""
echo "Next Steps:"
echo "1. Upload your JAR file to /opt/netxperts-lms/"
echo "   scp devops-lms-1.0.0.jar ec2-user@YOUR_IP:/opt/netxperts-lms/"
echo ""
echo "2. Start the service:"
echo "   sudo systemctl start netxperts-lms"
echo "   sudo systemctl enable netxperts-lms"
echo ""
echo "3. Check status:"
echo "   sudo systemctl status netxperts-lms"
echo ""
echo "4. View logs:"
echo "   sudo journalctl -u netxperts-lms -f"
echo ""
echo "5. Access the application:"
echo "   http://YOUR_EC2_PUBLIC_IP:8080"
echo ""
echo "Default Admin Credentials:"
echo "   Username: admin"
echo "   Password: admin123"
echo ""
echo "IMPORTANT: Change the admin password after first login!"
echo "=========================================="
