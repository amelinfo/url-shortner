#!/bin/bash

# URL Shortener - Development Setup Test
echo "🧪 Testing URL Shortener Setup..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✅ $2${NC}"
    else
        echo -e "${RED}❌ $2${NC}"
        exit 1
    fi
}

# Test 1: Check if Docker is running
echo "1. Checking Docker..."
docker version > /dev/null 2>&1
print_status $? "Docker is running"

# Test 2: Start Redis
echo "2. Starting Redis..."
docker-compose up -d redis
sleep 3

# Test 3: Check Redis connection
echo "3. Testing Redis connection..."
if docker-compose exec redis redis-cli ping | grep -q "PONG"; then
    print_status 0 "Redis is healthy"
else
    print_status 1 "Redis connection failed"
fi

# Test 4: Check Maven and Java
echo "4. Checking build environment..."
mvn --version > /dev/null 2>&1
print_status $? "Maven is available"

java -version > /dev/null 2>&1
print_status $? "Java is available"

# Test 5: Build application
echo "5. Building application..."
mvn clean compile > /dev/null 2>&1
print_status $? "Application compiles successfully"

# Test 6: Check if application can start (quick test)
echo "6. Testing application startup..."
timeout 10s mvn spring-boot:run > /dev/null 2>&1 &
SPRING_PID=$!
sleep 5

if ps -p $SPRING_PID > /dev/null; then
    kill $SPRING_PID 2>/dev/null
    print_status 0 "Spring Boot starts successfully"
else
    print_status 1 "Spring Boot failed to start"
fi

echo -e "\n${GREEN}🎉 All tests passed! Ready for development.${NC}"
echo -e "\nNext steps:"
echo -e "1. Run ${YELLOW}docker-compose up -d redis${NC} to start Redis"
echo -e "2. Run ${YELLOW}mvn spring-boot:run${NC} to start the application"
echo -e "3. Test the API endpoints"