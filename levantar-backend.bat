@echo off
rem levanta el microservicio de guias en el puerto 8080
rem si el jar no esta compilado, lo compila primero
cd /d "%~dp0backend-myciclo"
if not exist "target\api-guias-1.0.0.jar" (
    echo compilando el microservicio...
    call mvnw.cmd -q package -DskipTests
)
echo.
echo microservicio en http://localhost:8080/api/guias
echo consola de la base en http://localhost:8080/h2-console
echo para cortarlo: ctrl + c
echo.
java -jar "target\api-guias-1.0.0.jar"
