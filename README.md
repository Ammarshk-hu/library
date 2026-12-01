# Online Book Store (Shopping Cart)

Pure Jakarta Servlet (`jakarta.servlet-api` 6.0.0) and plain HTML/CSS web application built with Maven (`packaging = war`, JDK 17+).

## Direct Localhost Links

Once Apache Tomcat is running with `BookStore.war` deployed:

- **Project Home (Welcome Page):** http://localhost:8080/BookStore/
- **Login:** http://localhost:8080/BookStore/login
- **Book Catalogue:** http://localhost:8080/BookStore/catalog
- **Shopping Cart:** http://localhost:8080/BookStore/cart

> Enter any non-empty username and password to sign in.

## Build the WAR

```powershell
cd BookStore
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3.0.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" clean package
```

*(Or run `mvn clean package` if Maven is on your `PATH`, or use the Maven sidebar in VS Code: **Lifecycle -> package**.)*

The output WAR is created at `target/BookStore.war`.

## Run on Apache Tomcat 10.1+

1. Copy `target/BookStore.war` into Tomcat's `webapps\` folder (e.g. `C:\Program Files\apache-tomcat-10.1.62\webapps\`).
2. Start Tomcat:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.5.1"
   $env:CATALINA_HOME = "C:\Program Files\apache-tomcat-10.1.62"
   & "$env:CATALINA_HOME\bin\startup.bat"
   ```
3. Open http://localhost:8080/BookStore/ in your browser.
4. Stop Tomcat when finished:
   ```powershell
   & "$env:CATALINA_HOME\bin\shutdown.bat"
   ```
