# HitCounterApp

Java Servlet web app for MCA Semester II.

## What it does

- Counts visits using a browser cookie
- Shows a random motivational thought on each refresh
- Runs on Apache Tomcat 10 with Jakarta Servlet API

## Project files

```text
src/com/hitcounter/HitCounterServlet.java
webapp/index.html
webapp/thoughts.json
webapp/WEB-INF/web.xml
```

## One-time Tomcat port fix

Port `8080` was already used by Docker on this machine, so Tomcat was moved to `9090`.

```bash
sudo cp /etc/tomcat10/server.xml /etc/tomcat10/server.xml.bak
sudo sed -i 's/port="8080"/port="9090"/' /etc/tomcat10/server.xml
sudo systemctl restart tomcat10
```

## Build

Run from the project root:

```bash
cd ~/Workspace/MCA/HitCounterApp

rm -rf build
mkdir -p build/WEB-INF/classes
cp -r webapp/* build/

javac -encoding UTF-8 \
  -cp /usr/share/java/tomcat10-servlet-api-10.1.16.jar \
  -d build/WEB-INF/classes \
  src/com/hitcounter/HitCounterServlet.java

cd build
jar -cvf ../HitCounterApp.war *
cd ..
```

## Deploy

```bash
cd ~/Workspace/MCA/HitCounterApp

sudo cp HitCounterApp.war /var/lib/tomcat10/webapps/HitCounterApp.war
sudo systemctl restart tomcat10
sudo systemctl status tomcat10 --no-pager
```

## Open

```text
http://localhost:9090/HitCounterApp/
http://localhost:9090/HitCounterApp/hit
```

## Quick test

```bash
curl -I http://127.0.0.1:9090/HitCounterApp/
curl -I http://127.0.0.1:9090/HitCounterApp/hit
```
