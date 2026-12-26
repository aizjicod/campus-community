#!/bin/bash

set -e

echo "Building Campus Community..."
mvn clean package

echo "Stopping Tomcat..."
sudo service tomcat9 stop

echo "Deploying application..."
sudo cp target/campus-community.war /var/lib/tomcat9/webapps/
sudo chown tomcat:tomcat /var/lib/tomcat9/webapps/campus-community.war

echo "Starting Tomcat..."
sudo service tomcat9 start

echo "Deployment completed!"
echo "Visit: http://localhost:8080/campus-community/"