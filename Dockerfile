FROM eclipse-temurin:17
WORKDIR /app
COPY . .
RUN mkdir -p out && javac -d out $(find src -name "*.java")
EXPOSE 8080
CMD ["java", "-cp", "out", "com.protein.Main"]
